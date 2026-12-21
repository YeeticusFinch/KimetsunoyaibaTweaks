package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.ModEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ai.SunlightShelterGoal;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Base class for breathing technique slayer entities
 * Uses GeckoLib for animations (biped.geo.json)
 * Uses PlayerAnimator/MobPlayerAnimator for breathing technique animations
 */
public abstract class BreathingSlayerEntity extends PathfinderMob implements GeoEntity {
    protected static final int MAX_RESISTANCE_AMPLIFIER = 2; // Resistance III
    private static final int NATURAL_REGEN_INTERVAL_TICKS = 100;
    private static final float NATURAL_REGEN_AMOUNT = 1.0F;
    private static final String ONI_TAG = "oni";
    private static final String DEMON_SLAYER_CORPS_TAG = "kisatsutai";
    private static final String DEMON_EYES_INDEX_TAG = "DemonEyesIndex";
    private static final String DEMON_EYES_HUE_TAG = "DemonEyesHue";
    private static final double DEMONIZED_HEALTH_MULTIPLIER = 1.20D;
    private static final int DEMONIZED_EFFECT_REFRESH_TICKS = 120;
    private static final int[] DEMONIZED_EYE_CHOICES = {0, 1, 7};
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // Synced data for current breathing form index
    private static final EntityDataAccessor<Integer> CURRENT_FORM_INDEX =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.INT);

    // Synced data for current animation state
    private static final EntityDataAccessor<String> CURRENT_ANIMATION =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Integer> ANIMATION_TICKS =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> ANIMATION_NAMESPACE =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.STRING);

    // Synced data for power level (0-4 for generic slayers, 1-4 for named slayers)
    protected static final EntityDataAccessor<Integer> POWER_LEVEL =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PROGRESSION_LEVEL =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DEMONIZED =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DEMON_EYES_INDEX =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DEMON_EYES_HUE =
        SynchedEntityData.defineId(BreathingSlayerEntity.class, EntityDataSerializers.INT);

    // Cooldown tracking for breathing forms (in ticks)
    private int breathingFormCooldown = 0;
    private int demonizedSunlightBurnTicks = 0;
    private int progressionLevel = 1;
    private boolean progressionDataDefined = false;

    // UUID for attribute modifiers (must be unique per attribute)
    private static final UUID SPEED_MODIFIER_UUID = UUID.fromString("7f3e5c6d-1a2b-4f9e-8d7c-6b5a4e3d2c1b");
    private static final UUID ATTACK_SPEED_MODIFIER_UUID = UUID.fromString("9a8b7c6d-5e4f-3d2c-1b0a-9f8e7d6c5b4a");

    // Animation procedure field (required for base KnY mod compatibility)
    // The base mod uses reflection to access this field for animation synchronization
    public String animationprocedure = "empty";
    public String prevAnim = "empty";

    public BreathingSlayerEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10; // Same as zombie
        this.setPersistenceRequired(); // Prevent despawning

        // Initialize animation fields
        this.animationprocedure = "empty";
        this.prevAnim = "empty";

        // Set equipment immediately (will be re-set in finalizeSpawn)
        if (!level.isClientSide) {
            this.setItemSlot(EquipmentSlot.MAINHAND, getEquippedSword());
            ItemStack[] armor = getArmorEquipment();
            this.setItemSlot(EquipmentSlot.HEAD, armor[0]);
            this.setItemSlot(EquipmentSlot.CHEST, armor[1]);
            this.setItemSlot(EquipmentSlot.LEGS, armor[2]);
            this.setItemSlot(EquipmentSlot.FEET, armor[3]);
        }
    }

    /**
     * Get the breathing technique for this slayer
     */
    public abstract BreathingTechnique getBreathingTechnique();

    /**
     * Get the equipped sword for this slayer
     */
    public abstract ItemStack getEquippedSword();

    /**
     * Get armor equipment for this slayer [head, chest, legs, feet]
     */
    public abstract ItemStack[] getArmorEquipment();

    /** Whether this entity has access to the slayer abilities supplied here. */
    public boolean canUseSlayerAbilities() {
        return true;
    }

    /** Whether the melee goal may perform a weapon attack. */
    public boolean canUseSwordAttacks() {
        return !this.getMainHandItem().isEmpty();
    }

    /** Direct melee-goal attack interval multiplier for progression entities. */
    public int getMeleeAttackSpeedMultiplier() {
        return 1;
    }

    /**
     * Additional melee reach used by the custom melee goal.
     *
     * <p>This is separate from Forge's interaction reach attribute because it
     * controls the entity AI's attack distance.</p>
     */
    public double getMeleeAttackRangeBonus() {
        return 0.0D;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CURRENT_FORM_INDEX, 0);
        this.entityData.define(CURRENT_ANIMATION, "idle");
        this.entityData.define(ANIMATION_TICKS, 0);
        this.entityData.define(ANIMATION_NAMESPACE, KimetsunoyaibaMultiplayer.MODID);
        this.entityData.define(POWER_LEVEL, 1); // Default to power level 1
        this.entityData.define(PROGRESSION_LEVEL, progressionLevel);
        this.progressionDataDefined = true;
        this.entityData.define(DEMONIZED, false);
        this.entityData.define(DEMON_EYES_INDEX, DEMONIZED_EYE_CHOICES[0]);
        this.entityData.define(DEMON_EYES_HUE, 0);
    }

    public int getCurrentFormIndex() {
        return this.entityData.get(CURRENT_FORM_INDEX);
    }

    public void setCurrentFormIndex(int index) {
        this.entityData.set(CURRENT_FORM_INDEX, index);
    }

    public void cycleForm() {
        if (!canUseSlayerAbilities()) {
            return;
        }
        BreathingTechnique technique = getBreathingTechnique();
        if (technique == null || technique.getFormCount() == 0) {
            return;
        }
        int currentIndex = getCurrentFormIndex();
        int newIndex = (currentIndex + 1) % technique.getFormCount();
        setCurrentFormIndex(newIndex);
    }

    public int getPowerLevel() {
        return this.entityData.get(POWER_LEVEL);
    }

    public void setPowerLevel(int level) {
        if (level < 1) level = 1;
        if (level > 4) level = 4;
        this.entityData.set(POWER_LEVEL, level);
    }

    public int getProgressionLevel() {
        return progressionDataDefined
            ? this.entityData.get(PROGRESSION_LEVEL)
            : progressionLevel;
    }

    public void setProgressionLevel(int level) {
        int clamped = Math.max(0, Math.min(4, level));
        this.progressionLevel = clamped;
        if (progressionDataDefined) {
            this.entityData.set(PROGRESSION_LEVEL, clamped);
        }
        onProgressionLevelChanged();
    }

    /** Hook for named entities whose equipment or effects depend on progression. */
    protected void onProgressionLevelChanged() {
    }

    public boolean isDemonized() {
        return this.entityData.get(DEMONIZED) || this.getPersistentData().getBoolean(ONI_TAG);
    }

    public void demonize() {
        setDemonized(true);
    }

    public void setDemonized(boolean demonized) {
        boolean wasDemonized = isDemonized();
        this.entityData.set(DEMONIZED, demonized);
        if (demonized) {
            this.getPersistentData().putBoolean(ONI_TAG, true);
            this.getPersistentData().remove(DEMON_SLAYER_CORPS_TAG);
            if (!wasDemonized || !isAllowedDemonizedEyesIndex(getDemonEyesIndex())) {
                assignRandomDemonizedEyes();
            }
        } else {
            this.getPersistentData().remove(ONI_TAG);
            setDemonEyesHue(0);
            this.demonizedSunlightBurnTicks = 0;
        }
        refreshPowerStateForDemonizedChange();
    }

    protected void refreshPowerStateForDemonizedChange() {
        applyPowerLevelBonuses(getPowerLevel());
        apply2xAttackSpeed();
    }

    public int getDemonEyesIndex() {
        return this.entityData.get(DEMON_EYES_INDEX);
    }

    public void setDemonEyesIndex(int index) {
        this.entityData.set(DEMON_EYES_INDEX, isAllowedDemonizedEyesIndex(index) ? index : DEMONIZED_EYE_CHOICES[0]);
    }

    public int getDemonEyesHue() {
        return this.entityData.get(DEMON_EYES_HUE);
    }

    public void setDemonEyesHue(int hue) {
        this.entityData.set(DEMON_EYES_HUE, Math.floorMod(hue, 360));
    }

    public ResourceLocation getDemonizedTextureOverride() {
        return null;
    }

    public ResourceLocation getDemonizedEyesTextureOverride() {
        return null;
    }

    protected double getDemonizedHealthMultiplier() {
        return DEMONIZED_HEALTH_MULTIPLIER;
    }

    protected boolean shouldRandomizeDemonizedEyeHue() {
        return false;
    }

    private void assignRandomDemonizedEyes() {
        setDemonEyesIndex(randomDemonizedEyesIndex());
        setDemonEyesHue(randomDemonizedEyesHue());
    }

    private int randomDemonizedEyesIndex() {
        return DEMONIZED_EYE_CHOICES[this.random.nextInt(DEMONIZED_EYE_CHOICES.length)];
    }

    private int randomDemonizedEyesHue() {
        if (!shouldRandomizeDemonizedEyeHue() || !this.random.nextBoolean()) {
            return 0;
        }
        return 1 + this.random.nextInt(359);
    }

    private static boolean isAllowedDemonizedEyesIndex(int index) {
        for (int allowed : DEMONIZED_EYE_CHOICES) {
            if (allowed == index) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SunlightShelterGoal(this));

        // Priority 0: Breathing form attacks (highest priority)
        this.goalSelector.addGoal(0, new com.lerdorf.kimetsunoyaibamultiplayer.entities.ai.BreathingFormAttackGoal(this));

        // Priority 1: Float in water
        this.goalSelector.addGoal(1, new FloatGoal(this));

        // Priority 2: Animated melee attack (plays attack animations)
        this.goalSelector.addGoal(2, new com.lerdorf.kimetsunoyaibamultiplayer.entities.ai.AnimatedMeleeAttackGoal(this, 1.0D, false));

        // Priority 3: Random stroll
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));

        // Priority 4: Look at player
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));

        // Priority 5: Random look around
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        // Target goals
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));

        // Target demons from kimetsunoyaiba mod (using comprehensive demon detection)
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
            target -> canUseSlayerAbilities() && !this.isDemonized() && DemonSlayerAggroHandler.isDemonTarget(target)));

        // Target players who are demons (check NBT data)
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
            (player) -> canUseSlayerAbilities() && !this.isDemonized() && player.getPersistentData().getBoolean("oni")));
    }

    /**
     * Create default attributes for breathing slayers
     */
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 40.0D) // 2x player health
            .add(Attributes.ATTACK_DAMAGE, 7.5D) // Matches sword damage
            .add(Attributes.MOVEMENT_SPEED, 0.3D) // Slightly slower than player
            .add(Attributes.ARMOR, 10.0D) // Some natural protection
            .add(Attributes.FOLLOW_RANGE, 32.0D); // Aggressive pursuit
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide) {
            com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.EnhancedBeastForms
                .syncDualWieldAttackSpeed(this);

            if (shouldApplyNaturalRegen()) {
                this.heal(NATURAL_REGEN_AMOUNT);
            }
            if (isDemonized()) {
                tickDemonizedState();
            } else {
                this.demonizedSunlightBurnTicks = 0;
            }
        }

        // Tick down breathing form cooldown
        if (this.breathingFormCooldown > 0) {
            this.breathingFormCooldown--;
        }
    }

    protected boolean shouldApplyNaturalRegen() {
        return canUseSlayerAbilities()
            && this.isAlive()
            && !this.isDeadOrDying()
            && this.tickCount % NATURAL_REGEN_INTERVAL_TICKS == 0
            && this.getHealth() > 0.0F
            && this.getHealth() < this.getMaxHealth();
    }

    public boolean isBreathingFormOnCooldown() {
        return this.breathingFormCooldown > 0;
    }

    public void setBreathingFormCooldown(int ticks) {
        this.breathingFormCooldown = ticks;
    }

    public int getBreathingFormCooldown() {
        return this.breathingFormCooldown;
    }

    /** Multiplier applied to a form's normal cooldown for progression entities. */
    public double getBreathingFormCooldownMultiplier() {
        return 1.0D;
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                       MobSpawnType reason, @Nullable SpawnGroupData spawnData,
                                       @Nullable CompoundTag dataTag) {
        spawnData = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);

        // Randomly assign power level (1-4) unless a named entity derives it
        // from its progression level.
        int powerLevel = getSpawnPowerLevel();
        setPowerLevel(powerLevel);

        // Apply power level bonuses
        applyPowerLevelBonuses(powerLevel);

        // Apply 2x attack speed to all entities
        apply2xAttackSpeed();

        // Equip sword in main hand
        this.setItemSlot(EquipmentSlot.MAINHAND, getEquippedSword());

        // Equip armor
        ItemStack[] armor = getArmorEquipment();
        this.setItemSlot(EquipmentSlot.HEAD, armor[0]);
        this.setItemSlot(EquipmentSlot.CHEST, armor[1]);
        this.setItemSlot(EquipmentSlot.LEGS, armor[2]);
        this.setItemSlot(EquipmentSlot.FEET, armor[3]);

        // Prevent equipment from dropping and make it permanent
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 0.2F);
        }

        return spawnData;
    }

    protected int getSpawnPowerLevel() {
        return this.random.nextInt(4) + 1;
    }

    /**
     * Apply bonuses based on power level
     * Level 1: Speed 2, Resistance 1, 40 HP
     * Level 2: Speed 3, Resistance 2, Strength 1, 60 HP
     * Level 3: Speed 4, Resistance 3, Strength 1, 70 HP
     * Level 4: Speed 6, Resistance 3, Strength 2, 80 HP
     */
    protected void applyPowerLevelBonuses(int powerLevel) {
        // Set max health based on power level
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            double health = switch (powerLevel) {
                case 1 -> 40.0;
                case 2 -> 60.0;
                case 3 -> 70.0;
                case 4 -> 80.0;
                default -> 40.0;
            };
            if (isDemonized()) {
                health *= getDemonizedHealthMultiplier();
            }
            maxHealth.setBaseValue(health);
            this.setHealth((float) health);
        }

        // Apply speed effect based on power level
        int speedLevel = switch (powerLevel) {
            case 1 -> 1; // Speed 2 (1 + 1)
            case 2 -> 2; // Speed 3
            case 3 -> 3; // Speed 4
            case 4 -> 5; // Speed 6 (5 + 1)
            default -> 1;
        };
        // ambient=true (no particles), showParticles=false
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, speedLevel, true, false));

        // Apply resistance effect based on power level
        int resistanceLevel = Math.min(MAX_RESISTANCE_AMPLIFIER, powerLevel - 1);
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, resistanceLevel, true, false));

        // Apply strength effect for power levels 2-4
        if (powerLevel >= 2) {
            int strengthLevel = ((powerLevel >= 4) ? 1 : 0) + (isDemonized() ? 1 : 0);
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, strengthLevel, true, false));
        } else if (isDemonized()) {
            int strengthLevel = 0;
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, strengthLevel, true, false));
        }
    }

    /** Apply the entity's configured attack speed multiplier. */
    protected void applyAttackSpeedMultiplier(double totalMultiplier) {
        AttributeInstance attackSpeed = this.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed != null) {
            // Remove existing modifier if present
            attackSpeed.removeModifier(ATTACK_SPEED_MODIFIER_UUID);

            if (totalMultiplier > 1.0D) {
                AttributeModifier speedModifier = new AttributeModifier(
                    ATTACK_SPEED_MODIFIER_UUID,
                    "Power level attack speed bonus",
                    totalMultiplier - 1.0D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
                );
                attackSpeed.addPermanentModifier(speedModifier);
            }
        }
    }

    protected void apply2xAttackSpeed() {
        applyAttackSpeedMultiplier(getAttackSpeedAttributeMultiplier());
    }

    /**
     * Attribute-level attack speed multiplier used by the entity.
     * Named progression entities may override this independently of the
     * generic melee-goal interval multiplier.
     */
    protected double getAttackSpeedAttributeMultiplier() {
        return 2.0D;
    }

    @Override
    protected void populateDefaultEquipmentSlots(net.minecraft.util.RandomSource random, DifficultyInstance difficulty) {
        // Override to prevent default equipment from replacing ours
        // Equipment is set in finalizeSpawn instead
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CurrentFormIndex", getCurrentFormIndex());
        tag.putInt("BreathingFormCooldown", this.breathingFormCooldown);
        tag.putInt("PowerLevel", getPowerLevel());
        tag.putInt("ProgressionLevel", getProgressionLevel());
        tag.putBoolean("Demonized", isDemonized());
        tag.putInt(DEMON_EYES_INDEX_TAG, getDemonEyesIndex());
        tag.putInt(DEMON_EYES_HUE_TAG, getDemonEyesHue());
        tag.putInt("DemonizedSunlightBurnTicks", this.demonizedSunlightBurnTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCurrentFormIndex(tag.getInt("CurrentFormIndex"));
        this.breathingFormCooldown = tag.getInt("BreathingFormCooldown");
        if (tag.contains("ProgressionLevel")) {
            setProgressionLevel(tag.getInt("ProgressionLevel"));
        }
        if (tag.contains(DEMON_EYES_INDEX_TAG)) {
            setDemonEyesIndex(tag.getInt(DEMON_EYES_INDEX_TAG));
        }
        if (tag.contains(DEMON_EYES_HUE_TAG)) {
            setDemonEyesHue(tag.getInt(DEMON_EYES_HUE_TAG));
        }
        if (tag.contains("DemonizedSunlightBurnTicks")) {
            this.demonizedSunlightBurnTicks = Math.max(0, tag.getInt("DemonizedSunlightBurnTicks"));
        }
        boolean demonized = tag.getBoolean("Demonized") || this.getPersistentData().getBoolean(ONI_TAG);
        this.entityData.set(DEMONIZED, demonized);
        if (demonized) {
            this.getPersistentData().putBoolean(ONI_TAG, true);
            this.getPersistentData().remove(DEMON_SLAYER_CORPS_TAG);
            if (!isAllowedDemonizedEyesIndex(getDemonEyesIndex())) {
                assignRandomDemonizedEyes();
            }
        } else {
            this.getPersistentData().remove(ONI_TAG);
            setDemonEyesHue(0);
        }

        // Restore power level and apply bonuses
        int powerLevel = tag.getInt("PowerLevel");
        if (powerLevel > 0) {
            setPowerLevel(powerLevel);
            applyPowerLevelBonuses(powerLevel);
            apply2xAttackSpeed();
        }
    }

    private void tickDemonizedState() {
        this.getPersistentData().putBoolean(ONI_TAG, true);
        this.getPersistentData().remove(DEMON_SLAYER_CORPS_TAG);

        if (this.tickCount % DEMONIZED_EFFECT_REFRESH_TICKS == 0 || !this.hasEffect(ModEffects.DEMON_TRANSFORMATION.get())) {
            this.addEffect(new MobEffectInstance(ModEffects.DEMON_TRANSFORMATION.get(), DEMONIZED_EFFECT_REFRESH_TICKS + 40, 0, true, false, false));
        }
        if (this.tickCount % DEMONIZED_EFFECT_REFRESH_TICKS == 0 || !this.hasEffect(MobEffects.REGENERATION)) {
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DEMONIZED_EFFECT_REFRESH_TICKS + 40, 0, true, false, false));
        }

        tickDemonizedSunlightBurn();
    }

    private void tickDemonizedSunlightBurn() {
        if (com.lerdorf.kimetsunoyaibamultiplayer.alchemy.AlchemyMedicineHandler.hasSunlightImmunity(this)) {
            this.demonizedSunlightBurnTicks = 0;
            this.clearFire();
            return;
        }

        if (isInBurningSunlight()) {
            this.demonizedSunlightBurnTicks++;
            this.setSecondsOnFire(2);

            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FLAME, getX(), getY(0.5D), getZ(), 4, 0.3D, 0.4D, 0.3D, 0.01D);
                serverLevel.sendParticles(ParticleTypes.LAVA, getX(), getY(0.2D), getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
            }

            if (this.demonizedSunlightBurnTicks % 10 == 0 && this.demonizedSunlightBurnTicks <= 40) {
                com.lerdorf.kimetsunoyaibamultiplayer.util.SunlightImmunityHelper.hurtSunlightBurn(this, 10.0F);
            }

            if (this.demonizedSunlightBurnTicks >= 40) {
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(0.6D), getZ(), 12, 0.3D, 0.4D, 0.3D, 0.02D);
                }
                this.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.1F);
                this.discard();
            }
        } else {
            this.demonizedSunlightBurnTicks = 0;
        }
    }

    private boolean isInBurningSunlight() {
        return com.lerdorf.kimetsunoyaibamultiplayer.util.SunlightImmunityHelper.isInBurningSunlight(this);
    }

    /**
     * Trigger a GeckoLib animation (for attacks and abilities)
     * @param animationName Animation name from biped.animation.json
     * @param durationTicks How long to play the animation (in ticks)
     */
    public void playGeckoAnimation(String animationName, int durationTicks) {
        String resolvedNamespace = KimetsunoyaibaMultiplayer.MODID;
        String resolvedAnimation = animationName;
        int namespaceSplit = animationName != null ? animationName.indexOf(':') : -1;
        if (namespaceSplit > 0 && namespaceSplit < animationName.length() - 1) {
            resolvedNamespace = animationName.substring(0, namespaceSplit);
            resolvedAnimation = animationName.substring(namespaceSplit + 1);
        }
        if (resolvedAnimation == null || resolvedAnimation.isEmpty()) {
            resolvedAnimation = "idle";
        }

        // Sync to client via entity data
        this.entityData.set(CURRENT_ANIMATION, resolvedAnimation);
        this.entityData.set(ANIMATION_NAMESPACE, resolvedNamespace);
        this.entityData.set(ANIMATION_TICKS, durationTicks);

        // Debug logging
        if (!this.level().isClientSide) {
            Log.debug("[BreathingSlayerEntity] Playing animation: " + resolvedNamespace + ":" + resolvedAnimation + " for " + durationTicks + " ticks");
        }
    }

    /** Namespace used for idle/walk state animations selected by an entity controller. */
    protected String getAnimationNamespaceForMovement(String animation) {
        return KimetsunoyaibaMultiplayer.MODID;
    }

    @Override
    public void tick() {
        super.tick();

        // Get synced animation data
        int animTicks = this.entityData.get(ANIMATION_TICKS);

        // Tick down animation timer
        if (animTicks > 0) {
            animTicks--;
            this.entityData.set(ANIMATION_TICKS, animTicks);

            if (animTicks == 0) {
                // Animation finished, return to idle/walk
                String newAnim = this.getDeltaMovement().horizontalDistanceSqr() > 0.0001 ? "walk" : "idle";
                this.entityData.set(CURRENT_ANIMATION, newAnim);
                this.entityData.set(ANIMATION_NAMESPACE, getAnimationNamespaceForMovement(newAnim));
            }
        } else {
            // No special animation playing, update based on movement
            String newAnim = this.getDeltaMovement().horizontalDistanceSqr() > 0.0001 ? "walk" : "idle";
            String currentAnim = this.entityData.get(CURRENT_ANIMATION);
            if (!currentAnim.equals(newAnim)) {
                this.entityData.set(CURRENT_ANIMATION, newAnim);
                this.entityData.set(ANIMATION_NAMESPACE, getAnimationNamespaceForMovement(newAnim));
            }
        }
    }

    public String getCurrentAnimation() {
        return this.entityData.get(CURRENT_ANIMATION);
    }

    public int getAnimationTicks() {
        return this.entityData.get(ANIMATION_TICKS);
    }

    public String getCurrentAnimationNamespace() {
        String namespace = this.entityData.get(ANIMATION_NAMESPACE);
        if (namespace == null || namespace.isEmpty()) {
            return KimetsunoyaibaMultiplayer.MODID;
        }
        return namespace;
    }

    // GeckoLib animation methods
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Main controller - handles ALL animations (walk, idle, attacks, abilities)
        controllers.add(new AnimationController<>(this, "controller", 0, state -> {
            // Death animation (highest priority)
            if (this.isDeadOrDying()) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("death"));
            }

            String anim = getCurrentAnimation();
            int animTicks = getAnimationTicks();

            // Attack and ability animations (play once)
            if (animTicks > 0 && !anim.equals("idle") && !anim.equals("walk")) {
                return state.setAndContinue(RawAnimation.begin().thenPlay(anim));
            }

            // Movement animations (loop)
            if (state.isMoving()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("walk"));
            } else {
                return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
            }
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
