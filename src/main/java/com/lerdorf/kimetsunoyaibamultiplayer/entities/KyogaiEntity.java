package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.KyogaiDrumsArt;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.items.KyogaiDrumsItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Custom Kyogai entity with the drums permanently attached to its equipment. */
public class KyogaiEntity extends Monster implements GeoEntity {
    private static final String QUEST_DAMAGE_PROTECTED = "KnYKyogaiQuestDamageProtected";
    private static final String QUEST_PHASE_THRESHOLD_REACHED = "KnYKyogaiPhaseThresholdReached";
    private static final EntityDataAccessor<String> CURRENT_ANIMATION =
        SynchedEntityData.defineId(KyogaiEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ANIMATION_TICKS =
        SynchedEntityData.defineId(KyogaiEntity.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public KyogaiEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();

        ItemStack drums = new ItemStack(ModItems.KYOGAI_DRUMS.get());
        this.setItemSlot(EquipmentSlot.MAINHAND, drums);
        // The chest slot is render-only; KyogaiDrumsItem is not wearable armor.
        this.setItemSlot(EquipmentSlot.CHEST, drums.copy());
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 100.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.0D)
            .add(Attributes.ATTACK_DAMAGE, 8.0D)
            .add(Attributes.ARMOR, 8.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(
            this, Player.class, 10, true, false,
            target -> !Damager.isDemon(target)));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CURRENT_ANIMATION, "idle");
        this.entityData.define(ANIMATION_TICKS, 0);
    }

    @Override
    public void tick() {
        super.tick();
        ensureDrumsEquipped();
        if (level() instanceof ServerLevel serverLevel
            && getPersistentData().getBoolean("KnYKyogaiCombatActive")
            && getTarget() != null && getTarget().isAlive()) {
            KyogaiDrumsArt.tryUseQuestDrumArt(this, serverLevel);
        }

        int animationTicks = getAnimationTicks();
        if (animationTicks > 0) {
            this.entityData.set(ANIMATION_TICKS, animationTicks - 1);
        }
    }

    public void playGeckoAnimation(String animationName, int durationTicks) {
        this.entityData.set(CURRENT_ANIMATION,
            animationName == null || animationName.isEmpty() ? "idle" : animationName);
        this.entityData.set(ANIMATION_TICKS, Math.max(0, durationTicks));
    }

    public String getCurrentAnimation() {
        return this.entityData.get(CURRENT_ANIMATION);
    }

    public int getAnimationTicks() {
        return this.entityData.get(ANIMATION_TICKS);
    }

    public void setQuestDamageProtected(boolean protectedPhase) {
        getPersistentData().putBoolean(QUEST_DAMAGE_PROTECTED, protectedPhase);
    }

    public void resetQuestPhaseThreshold() {
        getPersistentData().remove(QUEST_PHASE_THRESHOLD_REACHED);
    }

    public boolean hasQuestPhaseThresholdReached() {
        return getPersistentData().getBoolean(QUEST_PHASE_THRESHOLD_REACHED);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (getPersistentData().getBoolean(QUEST_DAMAGE_PROTECTED) && isAlive()) {
            float threshold = getMaxHealth() * 0.75F;
            float floor = getMaxHealth() * 0.65F;
            if (getHealth() - amount <= threshold) {
                getPersistentData().putBoolean(QUEST_PHASE_THRESHOLD_REACHED, true);
            }
            if (getHealth() <= floor) {
                return false;
            }
            amount = Math.min(amount, getHealth() - floor);
            if (amount <= 0.0F) {
                return false;
            }
            boolean damaged = super.hurt(source, amount);
            if (isAlive() && getHealth() < floor) {
                setHealth(floor);
            }
            return damaged;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    private void ensureDrumsEquipped() {
        if (!(this.getItemBySlot(EquipmentSlot.MAINHAND).getItem() instanceof KyogaiDrumsItem)) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.KYOGAI_DRUMS.get()));
        }
        if (!(this.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof KyogaiDrumsItem)) {
            this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.KYOGAI_DRUMS.get()));
        }
    }

    /** Prevent natural and chunk-generation spawning; commands and spawn eggs remain valid. */
    @Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class SpawnHandler {
        @SubscribeEvent
        public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
            if (event.getEntity().getType() != ModEntities.KYOGAI.get()) {
                return;
            }
            MobSpawnType spawnType = event.getSpawnType();
            if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
                event.setSpawnCancelled(true);
                event.setCanceled(true);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> {
            if (this.isDeadOrDying()) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("death"));
            }

            String animation = getCurrentAnimation();
            if (getAnimationTicks() > 0 && !"idle".equals(animation)
                && !"walk".equals(animation)) {
                return state.setAndContinue(RawAnimation.begin().thenPlay(animation));
            }

            if (state.isMoving()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("walk"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
