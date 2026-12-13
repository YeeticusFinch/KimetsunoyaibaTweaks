package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtForm;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.SwampDemonArt;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.RuiBloodDemonArt;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.KnYEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.util.LocalizationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.util.PlayerAbilityCooldowns;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BloodDemonArtItem extends Item {
    private static final String FORM_INDEX_TAG = "SelectedBloodDemonArtForm";

    private final String artId;
    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public BloodDemonArtItem(String artId, Properties properties) {
        this(artId, 0.0F, 4.0F, properties);
    }

    public BloodDemonArtItem(String artId, float attackDamage, float attackSpeed, Properties properties) {
        super(properties);
        this.artId = artId;

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        if (attackDamage != 0.0F) {
            builder.put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", attackDamage, AttributeModifier.Operation.ADDITION));
        }
        builder.put(Attributes.ATTACK_SPEED,
            new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", attackSpeed - 4.0D, AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (com.lerdorf.kimetsunoyaibamultiplayer.effects.FearEffectHandler.isParalyzed(player)) {
            return InteractionResultHolder.fail(stack);
        }

        BloodDemonArtRegistry.RegisteredBloodDemonArt art = BloodDemonArtRegistry.getArt(artId);
        if (art == null) {
            return InteractionResultHolder.pass(stack);
        }

        BloodDemonArtTechnique technique = art.getTechnique();
        if (technique.getFormCount() <= 0) {
            return InteractionResultHolder.pass(stack);
        }

        if (!canUseBloodDemonArt(player)) {
            player.displayClientMessage(Component.literal("You must be a demon to use this ability")
                .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        if (player.isShiftKeyDown() && !"biokineses".equals(artId)) {
            if (!level.isClientSide) {
                cycleForm(player, stack, 1);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        if (com.lerdorf.kimetsunoyaibamultiplayer.effects.PuppetryHandler.isAbilityUseBlocked(player)) {
            return InteractionResultHolder.fail(stack);
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            if (level.isClientSide) {
                player.displayClientMessage(Component.literal("This ability is still on cooldown")
                    .withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        BloodDemonArtForm form = technique.getForm(getSelectedFormIndexInternal(stack));
        if (form == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && !form.canUse(player)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            SwampDemonArt.markAbilityUse(player);
            if (RuiBloodDemonArt.ART_ID.equals(artId)) {
                RuiBloodDemonArt.markRightClickFormUse(player, form.getFormId());
            }
            SwampDemonArt.handleAbilityItemUse(player, stack, form.getFormId());
            if (!form.execute(player, level)) {
                return InteractionResultHolder.fail(stack);
            }
            PlayerAbilityCooldowns.addCooldown(player, this, Math.max(20, form.getCooldownSeconds() * 20));
        }

        int displayColor = getArtDisplayColor(artId);
        player.displayClientMessage(formatFormName(artId, form)
            .withStyle(style -> style.withColor(displayColor)), true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        BloodDemonArtRegistry.RegisteredBloodDemonArt art = BloodDemonArtRegistry.getArt(artId);
        if (art == null) {
            return;
        }

        BloodDemonArtTechnique technique = art.getTechnique();
        BloodDemonArtForm selectedForm = technique.getForm(getSelectedFormIndexInternal(stack));
        tooltip.add(LocalizationHelper.bloodDemonArt(artId).copy().withStyle(style -> style.withColor(getArtDisplayColor(artId))));
        if (selectedForm != null) {
            tooltip.add(Component.translatable("tooltip.kimetsunoyaibamultiplayer.blood_demon_art.selected", formatFormName(artId, selectedForm))
                .withStyle(ChatFormatting.GRAY));
        }
        if ("biokineses".equals(artId)) {
            tooltip.add(Component.literal("Press Z to use Biokineses Tentacles").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (!"biokineses".equals(artId)) {
            tooltip.add(Component.literal("Sneak-right click: Cycle forms").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.literal("Right click: Use selected form").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getDefaultAttributeModifiers(slot);
    }

    private static MutableComponent formatFormName(String artId, BloodDemonArtForm form) {
        return LocalizationHelper.bloodDemonArt(artId).copy()
            .append(Component.literal(": "))
            .append(form.getDisplayName());
    }

    public void cycleForm(Player player, ItemStack stack, int direction) {
        if (com.lerdorf.kimetsunoyaibamultiplayer.effects.FearEffectHandler.isParalyzed(player)) {
            return;
        }

        BloodDemonArtRegistry.RegisteredBloodDemonArt art = BloodDemonArtRegistry.getArt(artId);
        if (art == null) {
            return;
        }

        BloodDemonArtTechnique technique = art.getTechnique();
        if (technique.getFormCount() <= 0) {
            return;
        }

        int current = getSelectedFormIndex(stack);
        int next = Math.floorMod(current + (direction < 0 ? -1 : 1), technique.getFormCount());
        selectForm(player, stack, next);
    }

    public boolean selectForm(Player player, ItemStack stack, int index) {
        BloodDemonArtRegistry.RegisteredBloodDemonArt art = BloodDemonArtRegistry.getArt(artId);
        if (art == null || art.getTechnique() == null
            || index < 0 || index >= art.getTechnique().getFormCount()) {
            return false;
        }

        setSelectedFormIndex(stack, index);

        BloodDemonArtForm form = art.getTechnique().getForm(index);
        if (form != null) {
            int displayColor = getArtDisplayColor(artId);
            player.sendSystemMessage(formatFormName(artId, form)
                .withStyle(style -> style.withColor(displayColor).withBold(true)));
        }
        return form != null;
    }

    public String getArtId() {
        return artId;
    }

    public int getSelectedFormIndex(ItemStack stack) {
        return getSelectedFormIndexInternal(stack);
    }

    public String getDisplayText(ItemStack stack) {
        BloodDemonArtRegistry.RegisteredBloodDemonArt art = BloodDemonArtRegistry.getArt(artId);
        if (art == null) {
            return null;
        }
        BloodDemonArtForm form = art.getTechnique().getForm(getSelectedFormIndexInternal(stack));
        return form == null ? null : formatFormName(artId, form).getString();
    }

    private static int getSelectedFormIndexInternal(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        return Math.max(0, tag.getInt(FORM_INDEX_TAG));
    }

    private static int getArtDisplayColor(String artId) {
        BloodDemonArtRegistry.RegisteredBloodDemonArt art = BloodDemonArtRegistry.getArt(artId);
        if (art == null || art.getTechnique() == null) {
            return 0xAA1E2F;
        }
        return art.getTechnique().getDisplayColor();
    }

    private static boolean canUseBloodDemonArt(Player player) {
        return !KnYEffects.hasSuffocation(player)
            && (player.getAbilities().instabuild || Damager.isDemon(player));
    }

    private static void setSelectedFormIndex(ItemStack stack, int index) {
        stack.getOrCreateTag().putInt(FORM_INDEX_TAG, Math.max(0, index));
    }
}
