package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.FamiliarCageBlock;
import com.lerdorf.kimetsunoyaibamultiplayer.meditation.MeditationMenuService;
import com.lerdorf.kimetsunoyaibamultiplayer.quest.QuestProgressionManager;
import com.lerdorf.kimetsunoyaibamultiplayer.util.FamiliarEntityHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FamiliarCageItem extends BlockItem {
    private static final String FAMILIAR_OWNER_NAME_TAG = "FamiliarOwnerName";

    public FamiliarCageItem(FamiliarCageBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(
        java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = createRenderer();
                }
                return renderer;
            }
        });
    }

    private static net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer createRenderer() {
        try {
            Class<?> rendererClass = Class.forName(
                "com.lerdorf.kimetsunoyaibamultiplayer.client.renderer.FamiliarCageItemRenderer");
            return (net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer)
                rendererClass.getConstructor().newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to create FamiliarCageItemRenderer", exception);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("FamiliarEntity")) {
            return super.use(level, player, hand);
        }

        // The air-use action is deliberately server-authoritative, just like
        // interacting with the live familiar. The item is not consumed.
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.pass(stack);
        }

        Entity familiar = EntityType.create(tag.getCompound("FamiliarEntity").copy(), level).orElse(null);
        if (!(familiar instanceof TamableAnimal tamable)
            || !FamiliarEntityHelper.isOwnedQuestFamiliar(familiar)
            || !serverPlayer.getUUID().equals(tamable.getOwnerUUID())) {
            return InteractionResultHolder.pass(stack);
        }

        if (QuestProgressionManager.handleQuestEntityInteract(
                serverPlayer,
                MeditationMenuService.resolveRoleForProgression(serverPlayer),
                familiarWaypointSpeaker(tag.getCompound("FamiliarEntity")))) {
            return InteractionResultHolder.success(stack);
        }

        return InteractionResultHolder.pass(stack);
    }

    private static String familiarWaypointSpeaker(CompoundTag tag) {
        return switch (tag.getString("id")) {
            case "kimetsunoyaibamultiplayer:orochi", "orochi" -> "Orochi";
            case "kimetsunoyaibamultiplayer:eye_familiar", "eye_familiar" -> "Eye Familiar";
            case "kimetsunoyaibamultiplayer:princess", "princess" -> "Princess Poodle";
            case "kimetsunoyaiba:kasugai_crow", "kasugai_crow",
                 "kimetsunoyaibamultiplayer:geckolib_crow", "geckolib_crow" -> "Crow";
            default -> "Crow";
        };
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                   InteractionHand hand) {
        if (!FamiliarEntityHelper.isOwnedQuestFamiliar(target)
            || !(target instanceof net.minecraft.world.entity.TamableAnimal tamable)
            || !player.getUUID().equals(tamable.getOwnerUUID())
            || (stack.hasTag() && stack.getTag().contains("FamiliarEntity"))) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide
            && stack.getItem() instanceof FamiliarCageItem
            && target.isAlive()) {
            CompoundTag tag = new CompoundTag();
            target.saveWithoutId(tag);
            tag.putString("id", net.minecraft.world.entity.EntityType.getKey(target.getType()).toString());
            tag.putString(FAMILIAR_OWNER_NAME_TAG, player.getName().getString());
            stack.getOrCreateTag().put("FamiliarEntity", tag);
            target.discard();
            return InteractionResult.CONSUME;
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("FamiliarEntity")) {
            CompoundTag entityTag = tag.getCompound("FamiliarEntity");
            String name = entityTag.contains("CustomName")
                ? entityTag.getString("CustomName")
                : entityTag.getString("id");
            tooltip.add(Component.literal("Contains: " + name)
                .withStyle(ChatFormatting.GRAY));

            String ownerName = entityTag.getString(FAMILIAR_OWNER_NAME_TAG);
            if (ownerName.isBlank() && level != null) {
                Entity storedEntity = EntityType.create(entityTag.copy(), level).orElse(null);
                if (storedEntity instanceof TamableAnimal tamable && tamable.getOwnerUUID() != null) {
                    Player owner = level.getPlayerByUUID(tamable.getOwnerUUID());
                    if (owner != null) {
                        ownerName = owner.getName().getString();
                    }
                }
            }
            if (ownerName.isBlank()) {
                ownerName = "Unknown";
            }
            tooltip.add(Component.literal("Owner: " + ownerName)
                .withStyle(ChatFormatting.GRAY));
        }
    }
}
