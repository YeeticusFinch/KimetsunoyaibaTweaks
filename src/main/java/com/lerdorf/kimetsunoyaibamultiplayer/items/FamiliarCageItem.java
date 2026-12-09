package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.FamiliarCageBlock;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.FamiliarCageBlockEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.util.FamiliarEntityHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class FamiliarCageItem extends BlockItem {
    public FamiliarCageItem(FamiliarCageBlock block, Properties properties) {
        super(block, properties);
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
        }
    }
}
