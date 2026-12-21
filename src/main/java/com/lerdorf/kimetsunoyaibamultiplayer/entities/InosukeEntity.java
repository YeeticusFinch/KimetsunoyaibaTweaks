package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.EnhancedBeastForms;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/**
 * Inosuke Hashibira using this mod's enhanced Beast Breathing implementation.
 *
 * <p>Inosuke fights with one of the mod's named swords in each hand, matching
 * the dual-wield behavior supported by the Beast forms.</p>
 */
public class InosukeEntity extends BreathingSlayerEntity {
    private static final BreathingTechnique BEAST_BREATHING =
        EnhancedBeastForms.createBeastBreathing();
    private static final ResourceLocation DEMONIZED_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "textures/entity/oni_inosuke.png");
    private static final ResourceLocation DEMONIZED_EYES_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "textures/entity/oni_inosuke_eyes.png");

    public InosukeEntity(EntityType<? extends BreathingSlayerEntity> entityType, Level level) {
        super(entityType, level);

        if (!level.isClientSide) {
            this.setItemSlot(EquipmentSlot.OFFHAND, getEquippedSword());
        }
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
        if (getProgressionLevel() <= 0) {
            return new BreathingTechnique("No Breathing", java.util.List.of());
        }
        return EnhancedBeastForms.createBeastBreathing(getProgressionLevel());
    }

    @Override
    public boolean canUseSlayerAbilities() {
        return getProgressionLevel() > 0;
    }

    @Override
    public boolean canUseSwordAttacks() {
        return getProgressionLevel() > 0 && !this.getMainHandItem().isEmpty();
    }

    /**
     * Inosuke's attack interval improves with every progression level.
     * Level 1 attacks twice as often, with each higher level increasing it
     * further.
     */
    @Override
    public int getMeleeAttackSpeedMultiplier() {
        return getProgressionLevel() > 0 ? getProgressionLevel() + 1 : 1;
    }

    /** Inosuke's dual blades can hit targets an additional half block away. */
    @Override
    public double getMeleeAttackRangeBonus() {
        return 0.5D;
    }

    @Override
    protected double getAttackSpeedAttributeMultiplier() {
        return getProgressionLevel() > 0 ? getProgressionLevel() + 1.0D : 1.0D;
    }

    @Override
    protected int getSpawnPowerLevel() {
        return Math.max(1, Math.min(4, getProgressionLevel()));
    }

    @Override
    protected void onProgressionLevelChanged() {
        refreshProgressionLoadout();
    }

    /** Use the base mod's authored keyframes for generic sword swings. */
    @Override
    public void playGeckoAnimation(String animationName, int durationTicks) {
        if ("sword_to_left".equals(animationName)
            || "sword_to_right".equals(animationName)
            || "sword_overhead".equals(animationName)) {
            super.playGeckoAnimation("kimetsunoyaiba:" + animationName, durationTicks);
        } else {
            super.playGeckoAnimation(animationName, durationTicks);
        }
    }

    @Override
    public ItemStack getEquippedSword() {
        return getProgressionLevel() > 0
            ? new ItemStack(ModItems.NICHIRINSWORD_INOSUKE.get())
            : ItemStack.EMPTY;
    }

    @Override
    public ItemStack[] getArmorEquipment() {
        return new ItemStack[] {
            stackOfBaseItem("boar_head"),
            ItemStack.EMPTY,
            ItemStack.EMPTY,
            ItemStack.EMPTY
        };
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        net.minecraft.world.entity.MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData,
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

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        refreshProgressionLoadout();
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 60.0D)
            .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 9.0D)
            .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.32D)
            .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, 10.0D)
            .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 100.0D);
    }

    private static ItemStack stackOfBaseItem(String path) {
        Item item = ForgeRegistries.ITEMS.getValue(
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", path));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void refreshProgressionLoadout() {
        if (this.level().isClientSide) {
            return;
        }

        if (getProgressionLevel() <= 0) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            apply2xAttackSpeed();
            return;
        }

        this.setItemSlot(EquipmentSlot.MAINHAND, getEquippedSword());
        this.setItemSlot(EquipmentSlot.OFFHAND, getEquippedSword());
        setPowerLevel(getProgressionLevel());
        applyPowerLevelBonuses(getPowerLevel());
        apply2xAttackSpeed();

        // Mizunoto buffs: Speed I, Resistance I, and Health Boost I.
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
}
