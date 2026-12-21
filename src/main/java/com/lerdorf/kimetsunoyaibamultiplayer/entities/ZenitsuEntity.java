package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.ThunderBreathingForms;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/** Zenitsu, using the named breathing-slayer AI and his enhanced First Form Thunder Breathing. */
public class ZenitsuEntity extends BreathingSlayerEntity {
    private static final ResourceLocation DEMONIZED_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "textures/entity/oni_zenitsu.png");
    private static final ResourceLocation DEMONIZED_EYES_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "textures/entity/oni_zenitsu_eyes.png");

    public ZenitsuEntity(EntityType<? extends BreathingSlayerEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public ResourceLocation getDemonizedTextureOverride() {
        return DEMONIZED_TEXTURE;
    }

    @Override
    public ResourceLocation getDemonizedEyesTextureOverride() {
        return DEMONIZED_EYES_TEXTURE;
    }

    @Override
    public BreathingTechnique getBreathingTechnique() {
        return switch (getProgressionLevel()) {
            case 0 -> new BreathingTechnique("No Breathing", java.util.List.of());
            case 4 -> ThunderBreathingForms.createZenitsuFullPotentialBreathing();
            default -> ThunderBreathingForms.createZenitsuBreathing(getProgressionLevel());
        };
    }

    @Override
    public boolean canUseSlayerAbilities() {
        return getProgressionLevel() > 0;
    }

    @Override
    public boolean canUseSwordAttacks() {
        return getProgressionLevel() > 0 && !this.getMainHandItem().isEmpty();
    }

    @Override
    public int getMeleeAttackSpeedMultiplier() {
        return getProgressionLevel() > 0 ? getProgressionLevel() + 1 : 1;
    }

    @Override
    protected int getSpawnPowerLevel() {
        return Math.max(1, getProgressionLevel());
    }

    @Override
    public double getBreathingFormCooldownMultiplier() {
        return switch (getProgressionLevel()) {
            // Mizunoto Zenitsu is already fast enough to chain his forms
            // aggressively; level 1 forms should be available in half their
            // normal cooldown time.
            case 1 -> 0.50D;
            case 2 -> 0.75D;
            case 3 -> 0.50D;
            case 4 -> 0.25D;
            default -> 1.0D;
        };
    }

    @Override
    protected void onProgressionLevelChanged() {
        refreshProgressionLoadout();
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData spawnData,
                                        @Nullable net.minecraft.nbt.CompoundTag dataTag) {
        if (dataTag != null) {
            if (dataTag.contains("ProgressionLevel")) {
                setProgressionLevel(dataTag.getInt("ProgressionLevel"));
            } else if (dataTag.contains("progressionLevel")) {
                setProgressionLevel(dataTag.getInt("progressionLevel"));
            }
        }
        spawnData = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        refreshProgressionLoadout();
        return spawnData;
    }

    /**
     * The local biped animation file contains the form-specific animations, but
     * its generic sword swing entries are placeholders. Use the base mod's
     * authored swing keyframes for Zenitsu's regular attacks and shared Thunder
     * attack animations.
     */
    @Override
    public void playGeckoAnimation(String animationName, int durationTicks) {
        if (usesBaseAnimation(animationName)) {
            super.playGeckoAnimation("kimetsunoyaiba:" + animationName, durationTicks);
        } else {
            super.playGeckoAnimation(animationName, durationTicks);
        }
    }

    @Override
    public ItemStack getEquippedSword() {
        return getProgressionLevel() >= 4
            ? new ItemStack(ModItems.NICHIRINSWORD_ZENITSU_FULL_POTENTIAL.get())
            : getProgressionLevel() > 0
                ? new ItemStack(ModItems.NICHIRINSWORD_ZENITSU.get())
                : ItemStack.EMPTY;
    }

    @Override
    public ItemStack[] getArmorEquipment() {
        if (getProgressionLevel() == 0) {
            return new ItemStack[] {
                ItemStack.EMPTY,
                stackOfBaseItem("clothes_zenitsu_chestplate"),
                ItemStack.EMPTY,
                ItemStack.EMPTY
            };
        }
        return new ItemStack[] {
            ItemStack.EMPTY,
            stackOfBaseItem("uniform_zenitsu_chestplate"),
            stackOfBaseItem("uniform_leggings"),
            stackOfBaseItem("uniform_zenitsu_boots")
        };
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        refreshProgressionLoadout();
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return BreathingSlayerEntity.createAttributes();
    }

    private static ItemStack stackOfBaseItem(String path) {
        Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryBuild("kimetsunoyaiba", path));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void refreshProgressionLoadout() {
        if (this.level().isClientSide) {
            return;
        }

        if (getProgressionLevel() == 0) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            ItemStack[] armor = getArmorEquipment();
            this.setItemSlot(EquipmentSlot.HEAD, armor[0]);
            this.setItemSlot(EquipmentSlot.CHEST, armor[1]);
            this.setItemSlot(EquipmentSlot.LEGS, armor[2]);
            this.setItemSlot(EquipmentSlot.FEET, armor[3]);
            removeProgressionEffects();
            net.minecraft.world.entity.ai.attributes.AttributeInstance maxHealth =
                this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                maxHealth.setBaseValue(20.0D);
                this.setHealth(20.0F);
            }
            net.minecraft.world.entity.ai.attributes.AttributeInstance armorAttribute =
                this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
            if (armorAttribute != null) {
                armorAttribute.setBaseValue(0.0D);
            }
            applyAttackSpeedMultiplier(1.0D);
            setCurrentFormIndex(0);
            setBreathingFormCooldown(0);
            return;
        }

        this.setItemSlot(EquipmentSlot.MAINHAND, getEquippedSword());
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        ItemStack[] armor = getArmorEquipment();
        this.setItemSlot(EquipmentSlot.HEAD, armor[0]);
        this.setItemSlot(EquipmentSlot.CHEST, armor[1]);
        this.setItemSlot(EquipmentSlot.LEGS, armor[2]);
        this.setItemSlot(EquipmentSlot.FEET, armor[3]);

        setPowerLevel(getProgressionLevel());
        applyPowerLevelBonuses(getPowerLevel());
        applyAttackSpeedMultiplier(getProgressionLevel() + 1.0D);

        if (getProgressionLevel() == 1) {
            removeProgressionEffects();
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,
                Integer.MAX_VALUE, 0, true, false));
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,
                Integer.MAX_VALUE, 0, true, false));
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.HEALTH_BOOST,
                Integer.MAX_VALUE, 0, true, false));
            this.setHealth(this.getMaxHealth());
        }
    }

    private void removeProgressionEffects() {
        this.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED);
        this.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
        this.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST);
        this.removeEffect(net.minecraft.world.effect.MobEffects.HEALTH_BOOST);
    }

    private static boolean usesBaseAnimation(String animationName) {
        return "sword_to_left".equals(animationName)
            || "sword_to_right".equals(animationName)
            || "sword_overhead".equals(animationName)
            || "sword_to_upper".equals(animationName)
            || "sword_rotate".equals(animationName)
            || "speed_attack_sword".equals(animationName)
            || "iai1".equals(animationName);
    }
}
