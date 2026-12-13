package com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.api.Bone;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneRequirement;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import com.lerdorf.kimetsunoyaibamultiplayer.client.particles.BonePositionTracker;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.config.InjuryConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.ModEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BreathingSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BeastSlashesSpawner;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.WhiteSlashesEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.WhiteSlashesSpawner;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BeastSlashesEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BeastBezierCurveEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BeastSwordProjectileEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.NinthFangArmEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities;
import com.lerdorf.kimetsunoyaibamultiplayer.events.BleedingHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.events.InjuryPenaltyHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.ModParticles;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.SoundHelper;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.UUID;

import org.joml.Vector3f;

/**
 * Enhanced Beast Breathing forms.
 * Enhanced implementation of all eleven Beast Breathing forms.
 * Form IDs in the 25000s range (25001-25011).
 */
public class EnhancedBeastForms {
    private static final UUID DUAL_WIELD_ATTACK_SPEED_MODIFIER_UUID =
            UUID.fromString("8df74f20-6d63-4e62-bef7-c6fd4cff3651");
    private static final Map<UUID, UUID> ACTIVE_NINTH_FANG_CONTROLLERS =
        new ConcurrentHashMap<>();

    private static final Vector3f WHITE = new Vector3f(255f/255f, 255f/255f, 255f/255f);
    private static final Vector3f CYAN = new Vector3f(128f/255f, 255f/255f, 255f/255f);
    
	/**
     * Unified animation helper that works with both players and GeckoLib entities.
     */
    private static void playEntityAnimation(LivingEntity entity, String animationName) {
        if (entity instanceof Player player) {
            AnimationHelper.playAnimation(player, animationName);
        } else if (entity instanceof BreathingSlayerEntity slayer) {
            slayer.playGeckoAnimation(animationName, 20);
        } else {
            AnimationHelper.playAnimation(entity, animationName);
        }
    }

    /**
     * Unified animation helper with layer and speed control.
     */
    private static void playEntityAnimationOnLayer(LivingEntity entity, String animationName, int maxTicks, float speed, int layer) {
        if (entity instanceof Player player) {
            AnimationHelper.playAnimationOnLayer(player, animationName, maxTicks, speed, layer);
        } else if (entity instanceof BreathingSlayerEntity slayer) {
            slayer.playGeckoAnimation(animationName, maxTicks);
        } else {
            AnimationHelper.playAnimationOnLayer(entity, animationName, maxTicks, speed, layer);
        }
    }

    /**
     * Helper method to set cancel attack swing state and sync to client
     */
    private static void setCancelAttackSwing(LivingEntity entity, boolean value) {
        if (!(entity instanceof Player player)) {
            return;
        }

        player.getCapability(KimetsunoyaibaMultiplayer.SWORD_WIELDER_DATA).ifPresent(data -> {
            data.setCancelAttackSwing(value);
        });

        if (player instanceof ServerPlayer serverPlayer) {
            com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking.sendToPlayer(
                new com.lerdorf.kimetsunoyaibamultiplayer.network.packets.SwordWielderSyncPacket(player.getUUID(), value),
                serverPlayer);
        }
    }

    private static void stopEntityAnimation(LivingEntity entity, String animationName) {
        if (entity instanceof Player player) {
            if (player.level().isClientSide) {
                return;
            }
            ResourceLocation animationLocation;
            if (animationName != null && animationName.contains(":")) {
                String[] parts = animationName.split(":", 2);
                animationLocation = ResourceLocation.fromNamespaceAndPath(parts[0], parts[1]);
            } else {
                animationLocation = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", animationName);
            }
            com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking.sendToAllClients(
                new com.lerdorf.kimetsunoyaibamultiplayer.network.packets.AnimationSyncPacket(
                    player.getUUID(), animationLocation, 0, 0, false, true
                )
            );
            return;
        }

        if (!entity.level().isClientSide) {
            com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking.sendToAllClients(
                new com.lerdorf.kimetsunoyaibamultiplayer.network.packets.MobAnimationSyncPacket(entity.getId(), "__stop__")
            );
        } else {
            com.lerdorf.kimetsunoyaibamultiplayer.entities.MobAnimationHelper.stopAnimationOnMob(entity);
        }
    }

    /** Entity look vectors are stored in the gravity provider's local basis. */
    private static Vec3 gravityLookLocal(LivingEntity entity) {
        return com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .lookDirection(entity).normalize();
    }

    private static Vec3 gravityLookWorld(LivingEntity entity) {
        return com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .world(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                .lookDirection(entity)).normalize();
    }

    /** Forward projected onto the entity's gravity-relative surface, then expressed in world space. */
    private static Vec3 gravityForwardLocal(LivingEntity entity) {
        Vec3 localLook = gravityLookLocal(entity);
        Vec3 localForward = new Vec3(localLook.x, 0.0D, localLook.z);
        if (localForward.lengthSqr() < 1.0E-6D) {
            double yaw = Math.toRadians(-com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.yaw(entity));
            localForward = new Vec3(Math.sin(yaw), 0.0D, Math.cos(yaw));
        }
        return localForward.normalize();
    }

    private static Vec3 gravityForwardWorld(LivingEntity entity) {
        return com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(
            gravityForwardLocal(entity)).normalize();
    }

    private static Vec3 horizontalRushDirectionLocal(LivingEntity entity, Vec3 worldDirection) {
        Vec3 localDirection = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .local(worldDirection);
        Vec3 horizontal = new Vec3(localDirection.x, 0.0D, localDirection.z);
        if (horizontal.lengthSqr() < 1.0E-6D) {
            return gravityForwardLocal(entity);
        }
        return horizontal.normalize();
    }

    private static void faceRushDirection(LivingEntity entity, Vec3 worldDirection) {
        Vec3 horizontal = new Vec3(worldDirection.x, 0.0D, worldDirection.z);
        if (horizontal.lengthSqr() < 1.0E-6D) {
            return;
        }
        horizontal = horizontal.normalize();
        float yaw = (float) (Math.atan2(horizontal.z, horizontal.x)
            * (180.0D / Math.PI)) - 90.0F;
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        entity.yBodyRot = yaw;
        entity.yHeadRot = yaw;
    }

    private static Vec3 gravityRightWorld(LivingEntity entity) {
        return com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(
            gravityRightLocal(entity)).normalize();
    }

    private static Vec3 gravityRightLocal(LivingEntity entity) {
        Vec3 localForward = gravityForwardLocal(entity);
        if (localForward.lengthSqr() < 1.0E-6D) {
            localForward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        localForward = localForward.normalize();
        return new Vec3(-localForward.z, 0.0D, localForward.x).normalize();
    }

    private static Vec3 gravityUpWorld(double amount) {
        return com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(
            new Vec3(0.0D, amount, 0.0D));
    }
    
    static SoundEvent CRACK2 = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("kimetsunoyaiba", "crack2"));

    public static String modelKey = "beast";
	
    public static boolean hasTwoSwords(LivingEntity entity) {
     	ItemStack mainHand = entity.getMainHandItem();
     	ItemStack offHand = entity.getOffhandItem();
     	return isBeastSword(mainHand) && isBeastSword(offHand)
            && BoneStatusManager.isAtLeast(entity, Bone.RIGHT_ARM, BoneStatus.BROKEN)
            && BoneStatusManager.isAtLeast(entity, Bone.LEFT_ARM, BoneStatus.BROKEN);
    }

    /**
     * Return whether a form belongs to the enhanced Beast technique.
     */
    public static boolean isBeastForm(BreathingForm form) {
        if (form == null) {
            return false;
        }
        return form.getFormId() >= 25001 && form.getFormId() <= 25011;
    }

    /**
     * Check the combat activation range and special combat rules for Beast
     * forms used by mob AI. Player activation remains unrestricted here.
     */
    public static boolean isCombatFormAllowed(BreathingForm form,
                                               LivingEntity entity,
                                               LivingEntity target) {
        if (form == null || entity == null) {
            return false;
        }

        // Tenth Fang can react defensively even when no target has been
        // assigned yet.
        if (target == null) {
            return form.getFormId() == 25010
                && (hasIncomingProjectile(entity) || isObscuredBySmokeOrMist(entity));
        }
        if (!target.isAlive()) {
            return false;
        }

        double distanceSq = entity.distanceToSqr(target);
        return switch (form.getFormId()) {
            case 25001 -> distanceSq <= 25.0D;       // First Fang: 5 blocks
            case 25002 -> distanceSq <= 100.0D;      // Second Fang: 10 blocks
            case 25003 -> distanceSq <= 16.0D;       // Third Fang: 4 blocks
            case 25004 -> distanceSq <= 144.0D;      // Fourth Fang: 12 blocks
            case 25005, 25006 -> distanceSq <= 25.0D; // Fifth/Sixth: 5 blocks
            case 25007 -> false;                     // Seventh Fang is not a combat form
            case 25008 -> shouldUseExplosiveRush(entity, target);
            case 25009 -> distanceSq > 100.0D && distanceSq < 400.0D;
            case 25010 -> distanceSq <= 16.0D
                || hasIncomingProjectile(entity)
                || isObscuredBySmokeOrMist(entity);
            case 25011 -> distanceSq >= 100.0D && distanceSq <= 3600.0D;
            default -> true;
        };
    }

    /**
     * Detect a projectile that is close enough and travelling toward the
     * entity to count as an incoming ranged attack.
     */
    public static boolean hasIncomingProjectile(LivingEntity entity) {
        if (entity == null || entity.level().isClientSide) {
            return false;
        }

        AABB searchArea = entity.getBoundingBox().inflate(16.0D);
        for (Projectile projectile : entity.level().getEntitiesOfClass(
            Projectile.class, searchArea, candidate -> candidate.isAlive()
                && candidate.getOwner() != entity)) {
            Vec3 velocity = GravityDirectionHelper.localToWorld(
                projectile, projectile.getDeltaMovement());
            Vec3 toEntity = entity.getEyePosition().subtract(projectile.position());
            double speed = velocity.length();
            double distance = toEntity.length();
            if (speed < 0.05D || distance < 0.5D) {
                continue;
            }

            // Require a meaningful forward component toward the entity rather
            // than reacting to every projectile merely passing nearby.
            double approach = velocity.dot(toEntity) / (speed * distance);
            if (approach > 0.35D) {
                return true;
            }
        }
        return false;
    }

    /**
     * Server-side indicators for the obscuring clouds used by Swamp and Mist
     * techniques. Their particles are client-only, while these effects are
     * synchronized and therefore reliable for mob AI.
     */
    public static boolean isObscuredBySmokeOrMist(LivingEntity entity) {
        return entity != null
            && (entity.hasEffect(MobEffects.BLINDNESS)
                || entity.hasEffect(MobEffects.DARKNESS));
    }

    /**
     * Explosive Rush is available either as a low-health retreat or as a
     * long-range gap closer. The distance limits for the latter are strict:
     * more than 50 and less than 100 blocks.
     */
    public static boolean shouldUseExplosiveRush(LivingEntity entity, LivingEntity target) {
        if (entity == null || target == null || !target.isAlive()) {
            return false;
        }

        double distanceSq = entity.distanceToSqr(target);
        boolean closingDistance = distanceSq > 2500.0D && distanceSq < 10000.0D;
        boolean retreating = shouldRetreatWithExplosiveRush(entity, target);
        return closingDistance || retreating;
    }

    public static boolean shouldRetreatWithExplosiveRush(LivingEntity entity, LivingEntity target) {
        return entity != null
            && target != null
            && target.isAlive()
            && entity.getMaxHealth() > 0.0F
            && entity.getHealth() < entity.getMaxHealth() * 0.5F
            && target.getHealth() > entity.getHealth();
    }

    public static boolean shouldCloseDistanceWithExplosiveRush(LivingEntity entity,
                                                               LivingEntity target) {
        if (entity == null || target == null || !target.isAlive()) {
            return false;
        }
        double distanceSq = entity.distanceToSqr(target);
        return distanceSq > 2500.0D && distanceSq < 10000.0D;
    }

    /**
     * Aim Eleventh Fang at the current target. Beyond 30 blocks, solve the
     * standard projectile equation for the lower launch angle that reaches the
     * target after accounting for the sword's 0.03 blocks/tick downward
     * acceleration and 1.7 blocks/tick launch speed.
     */
    public static Vec3 getEleventhFangDirection(LivingEntity entity) {
        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        if (entity == null) {
            return new Vec3(0.0D, 0.0D, 1.0D);
        }
        if (target == null || !target.isAlive()) {
            return gravityLookWorld(entity);
        }

        Vec3 localDelta = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .local(target.getEyePosition().subtract(entity.getEyePosition()));
        double horizontalDistance = Math.sqrt(localDelta.x * localDelta.x
            + localDelta.z * localDelta.z);
        if (horizontalDistance <= 30.0D) {
            return gravityLookWorld(entity);
        }

        final double launchSpeed = 1.7D;
        final double projectileGravity = 0.03D;
        double verticalDelta = localDelta.y;
        double speedSquared = launchSpeed * launchSpeed;
        double coefficient = projectileGravity * horizontalDistance * horizontalDistance
            / (2.0D * speedSquared);
        double discriminant = horizontalDistance * horizontalDistance
            - 4.0D * coefficient * (coefficient + verticalDelta);

        double angle;
        if (discriminant >= 0.0D && coefficient > 1.0E-6D) {
            double tangent = (horizontalDistance - Math.sqrt(discriminant))
                / (2.0D * coefficient);
            angle = Math.atan(tangent);
        } else {
            // If a moving/high target makes the low-angle solution
            // unreachable, use a safe elevated throw rather than aiming
            // downward or producing NaN.
            angle = Math.toRadians(35.0D);
        }
        angle = Math.max(Math.toRadians(5.0D), Math.min(Math.toRadians(65.0D), angle));

        Vec3 horizontal = new Vec3(localDelta.x, 0.0D, localDelta.z);
        if (horizontal.lengthSqr() < 1.0E-6D) {
            return gravityLookWorld(entity);
        }
        horizontal = horizontal.normalize();
        Vec3 localDirection = horizontal.scale(Math.cos(angle))
            .add(0.0D, Math.sin(angle), 0.0D).normalize();
        return com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
            .world(localDirection).normalize();
    }

    /**
     * Keep attack speed in sync with beast dual-wield state.
     * Adds +100% total attack speed only while both hands hold beast/inosuke swords.
     */
    public static void syncDualWieldAttackSpeed(LivingEntity entity) {
        if (entity == null) {
            return;
        }

        AttributeInstance attackSpeed = entity.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed == null) {
            return;
        }

        attackSpeed.removeModifier(DUAL_WIELD_ATTACK_SPEED_MODIFIER_UUID);
        if (!hasTwoSwords(entity)) {
            return;
        }

        attackSpeed.addTransientModifier(new AttributeModifier(
                DUAL_WIELD_ATTACK_SPEED_MODIFIER_UUID,
                "Beast dual-wield attack speed",
                1.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        ));
    }

    public static boolean isBeastSword(ItemStack stack) {
    	if (stack == null || stack.isEmpty()) {
    		return false;
    	}

    	ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
    	if (id == null) {
    		return false;
    	}

    	String key = id.toString();
      return key.equals("kimetsunoyaiba:nichirinsword_inosuke")
              || key.equals("kimetsunoyaibamultiplayer:nichirinsword_inosuke")
              || key.equals("kimetsunoyaibamultiplayer:nichirinsword_beast");
    }

    private static BeastSwordProjectileEntity launchBeastSword(LivingEntity owner, Level level,
                                                               ItemStack source, Vec3 direction, boolean dualWield) {
        if (source == null || source.isEmpty() || level.isClientSide) {
            return null;
        }
        if (direction.lengthSqr() < 1.0E-6D) {
            direction = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 0.0D, 1.0D));
        } else {
            direction = direction.normalize();
        }

        ItemStack thrownStack = source.copy();
        thrownStack.setCount(1);
        source.shrink(1);

        BeastSwordProjectileEntity projectile = new BeastSwordProjectileEntity(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.BEAST_SWORD_PROJECTILE.get(), owner, level);
        Vec3 launchPosition = owner.getEyePosition().add(direction.scale(0.8D));
        projectile.setPos(launchPosition.x, launchPosition.y, launchPosition.z);
        projectile.setSwordStack(thrownStack);
        projectile.setDualWield(dualWield);
        /*
         * Add the entity before initializing its gravity. The external gravity
         * provider does not reliably expose a newly-created entity's capability
         * until it has been added to the level.
         */
        level.addFreshEntity(projectile);
        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.inheritFixedGravity(
            projectile, owner);
        // Keep the launch direction in world space until it is converted into
        // the projectile's already-inherited gravity frame.
        Vec3 localDirection = GravityDirectionHelper.worldToLocal(projectile, direction);
        projectile.shoot(localDirection.x, localDirection.y, localDirection.z, 1.7F, 0.0F);
        projectile.initializeRotationAxis(direction, owner);
        // shoot() writes the direction directly as delta movement. Reapply the
        // intended world velocity through the gravity API so it is converted to
        // the projectile's newly inherited local basis instead of being canceled
        // or misinterpreted on the first tick.
        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity.setWorldVelocity(
            projectile, direction.scale(1.7D));
        level.playSound(null, owner.blockPosition(), SoundEvents.TRIDENT_THROW,
            SoundSource.PLAYERS, 0.8F, 1.25F);
        return projectile;
    }

    private static boolean hurtWithBeastBleeding(LivingEntity attacker, LivingEntity target, float damage, boolean dualWield) {
        boolean hurt = Damager.hurt(attacker, target, damage);
        if (hurt) {
            BleedingHandler.applyBeastBleeding(target, dualWield);
        }
        return hurt;
    }

    public static boolean hurtWithBeastBleeding(LivingEntity attacker, LivingEntity target, float damage, boolean resetInvulnerability, boolean dualWield) {
        boolean hurt = Damager.hurt(attacker, target, damage, resetInvulnerability, false, true);
        if (hurt) {
            BleedingHandler.applyBeastBleeding(target, dualWield);
        }
        return hurt;
    }
    
	public static BreathingForm firstForm() {
        return new BreathingForm(
        	25001,
            "First Fang: Pierce",
            "The user stabs the target's neck with both blades.",
            2, // 2 second cooldown
            (entity, level, formId) -> {
            	boolean twoSwords = hasTwoSwords(entity);
                float damage = (twoSwords ? 16.0F : 12.0F);
                GuardStateHelper.setGuardState(entity, twoSwords ? 15.0F : 11.0F, formId);
                playEntityAnimation(entity, "breath_beast1");
                setCancelAttackSwing(entity, true);
                ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;
                
                int formDuration = 10;
                
                final float[] yawRad = {(float) Math.toRadians(-entity.getYRot())};
                 Vec3 forward = gravityForwardLocal(entity);
                 Vec3 right = gravityRightLocal(entity);
                
                 // One shot ability
                 AbilityScheduler.scheduleOnce(entity, () -> {

                 	if (serverLevel != null) {
                        Vec3 eye = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                            .eye(entity);
                 		ParticleHelper.spawnParticleLine(serverLevel, eye.add(right),
                            eye.subtract(right.scale(0.5)).add(forward.scale(3)),
                            ParticleTypes.SWEEP_ATTACK, 20);
                 		if (twoSwords)
                 			ParticleHelper.spawnParticleLine(serverLevel, eye.subtract(right),
                                eye.add(right.scale(0.5)).add(forward.scale(3)),
                                ParticleTypes.SWEEP_ATTACK, 20);
                 	}
                 	
  					List<LivingEntity> targets = new ArrayList<LivingEntity>();
	                
	                Vec3 pos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                        .eye(entity).add(forward.scale(3));
                 	AABB hitBox = new AABB(pos.add(0, -1, 0), pos.add(0, 1, 0)).inflate(3);
                 	targets.addAll(level.getEntitiesOfClass(LivingEntity.class,
                        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(hitBox),
                        e -> e != entity && e.isAlive()));
                 	boolean hitTarget = false;
                 	for (LivingEntity target : targets) {
 	                	if (hurtWithBeastBleeding(entity, target, damage, twoSwords)) {
                            hitTarget = true;
                            if (twoSwords) {
                                MovementHelper.addVelocity(target,
                                    new Vec3(forward.x, forward.y < 0 ? 0 : forward.y, forward.z)
                                        .add(0, 0.1, 0).scale(0.1));
                            }
                        }
                 	}
                     level.playSound(null, entity.blockPosition(),
                         hitTarget
                             ? (twoSwords ? ModSounds.BEAST_PIERCE_DUAL_HIT.get()
                                 : ModSounds.BEAST_PIERCE_HIT.get())
                             : (twoSwords ? ModSounds.BEAST_PIERCE_DUAL_MISS.get()
                                 : ModSounds.BEAST_PIERCE_MISS.get()),
                         SoundSource.PLAYERS, 1.0F, 1.0F);
                 }, 2);

              // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {

                    // Clear guard state (only touches Damage, guard, attack - not skill/breathes/cnt1)
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                    
                    stopEntityAnimation(entity, "breath_beast1");

                }, formDuration + 1);
            }
                
        );
    }
	
	public static BreathingForm secondForm() {
        return new BreathingForm(
        	25002,
            "Second Fang: Slice",
            "The user unleashes a double slash with two blades in an X-shaped cut.",
            2, // 2 second cooldown
            (entity, level, formId) -> {
             	boolean twoSwords = hasTwoSwords(entity);
                float damage = (twoSwords ? 24.0F : 12.0F);
                 GuardStateHelper.setGuardState(entity, twoSwords ? 16.0F : 8F, formId);
                 ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;
                 setCancelAttackSwing(entity, false); // allow the form's sword swings
                 level.playSound(null, entity.blockPosition(), ModSounds.BEAST_DASH.get(),
                     SoundSource.PLAYERS, 1.0F, 1.4F);

                // Tick 0: summon pose and the initial forward/upward leap.
                playEntityAnimation(entity, "summon");
                Vec3 forward = gravityForwardLocal(entity);
                MovementHelper.setVelocity(entity, forward.scale(0.75D).add(0.0D, 0.8D, 0.0D));
                entity.fallDistance = 0.0F;

                final int formDuration = 10;
                final Vec3 initialForward = forward;
                final int[] currentTick = {0};

                AbilityScheduler.scheduleRepeating(entity, () -> {
                    int tick = currentTick[0]++;
                    if (tick != 8 || !entity.isAlive()) {
                        return;
                    }

                    // Tick 8: perform the overhead strike and launch forward/downward.
                    String swingAnimation = twoSwords
                        ? "double_sword_overhead" : "sword_overhead";
                    playEntityAnimation(entity, swingAnimation);
                    entity.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
                    if (twoSwords) {
                        entity.swing(net.minecraft.world.InteractionHand.OFF_HAND, true);
                    }

                    Vec3 strikeForwardLocal = gravityForwardLocal(entity);
                    Vec3 strikeForward = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                        .world(strikeForwardLocal).normalize();
                    if (strikeForward.lengthSqr() < 1.0E-6D) {
                        strikeForward = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                            .world(initialForward).normalize();
                    }
                    MovementHelper.setVelocity(entity,
                        strikeForwardLocal.scale(1.35D).add(0.0D, -0.85D, 0.0D));
                    entity.fallDistance = 0.0F;

                    if (serverLevel != null) {
                        int arcLength = 160;
                        int duration = Math.max(20, (int)(arcLength / 1.2F));
                        // Raw BonePositionTracker slashes are evaluated from the
                        // tracked entity every render frame, so this visual follows
                        // the user as the strike launches them forward. Keep it
                        // one additional block ahead of the user, plus the overhead
                        // height offset.
                         Vec3 slashOffset = strikeForwardLocal.add(0.0D, 0.5D, 0.0D);

                        BonePositionTracker.sendRawVerticalSlashToClients(
                            level, slashOffset, modelKey,
                            0.0F, false, arcLength, duration,
                            0.0F, 0.0F, twoSwords ? -20.0F : 0.0F,
                            1.0F, 2.0F, twoSwords ? -15.0F : 0.0F,
                            entity.getUUID(), "sword_overhead");

                        if (twoSwords) {
                            BonePositionTracker.sendRawVerticalSlashToClients(
                                level, slashOffset, modelKey,
                                0.0F, false, arcLength, duration,
                                0.0F, 0.0F, 20.0F,
                                1.0F, 2.0F, 15.0F,
                                entity.getUUID(), "left_sword_overhead");
                        }
                    }

                     Vec3 hitCenter = entity.getEyePosition().add(strikeForward.scale(3.0D));
                    AABB hitBox = new AABB(hitCenter.add(0, -1, 0), hitCenter.add(0, 1, 0)).inflate(3);
                     List<LivingEntity> targets = level.getEntitiesOfClass(
                         LivingEntity.class, hitBox, target -> target != entity && target.isAlive());
                    boolean hitTarget = false;
                     for (LivingEntity target : targets) {
                         if (hurtWithBeastBleeding(entity, target, damage, twoSwords)) {
                            hitTarget = true;
                             MovementHelper.addVelocity(target,
                                 com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                     .local(strikeForward).add(0, 0.1, 0)
                                     .scale(twoSwords ? 0.2 : 0.1));
                         }
                     }
                    level.playSound(null, entity.blockPosition(),
                        hitTarget
                            ? (twoSwords ? ModSounds.BEAST_SLICE_DUAL_HIT.get()
                                : ModSounds.BEAST_SLICE_HIT.get())
                            : (twoSwords ? ModSounds.BEAST_SLICE_DUAL_MISS.get()
                                : ModSounds.BEAST_SLICE_MISS.get()),
                        SoundSource.PLAYERS, 1.0F, 1.0F);
                 }, 1, formDuration);

                // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                    stopEntityAnimation(entity, "summon");
                    stopEntityAnimation(entity, twoSwords
                        ? "double_sword_overhead" : "sword_overhead");
                }, formDuration + 1);
            }
                
        );
    }
	
	public static BreathingForm thirdForm() {
        return new BreathingForm(
        	25003,
            "Third Fang: Devour",
            "The user releases two simultaneous horizontal slashes towards the target's throat to decapitate them.",
            2, // 2 second cooldown
            (entity, level, formId) -> {
            	boolean twoSwords = hasTwoSwords(entity);
                float damage = (twoSwords ? 21.0F : 10.5F);
                GuardStateHelper.setGuardState(entity, twoSwords ? 16.0F : 8.0F, formId);
                if (twoSwords)
                	playEntityAnimation(entity, "beast2");
                else
                	playEntityAnimation(entity, "sword_to_right");
                //setCancelAttackSwing(entity, true);
                setCancelAttackSwing(entity, false); // we want the sword slaashes to happen
                ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;
                
                int formDuration = 10;
                
                final float[] yawRad = {(float) Math.toRadians(-entity.getYRot())};
                Vec3 forward = gravityForwardWorld(entity);
                Vec3 right = gravityRightWorld(entity);
                
                 // One shot ability
                 AbilityScheduler.scheduleOnce(entity, () -> {

                	if (serverLevel != null) {
                		//ParticleHelper.spawnParticleLine(serverLevel, entity.getEyePosition().add(right), entity.getEyePosition().subtract(right.scale(0.5)).add(forward.scale(3)), ParticleTypes.SWEEP_ATTACK, 20);
                		//if (twoSwords)
                		//	ParticleHelper.spawnParticleLine(serverLevel, entity.getEyePosition().subtract(right), entity.getEyePosition().add(right.scale(0.5)).add(forward.scale(3)), ParticleTypes.SWEEP_ATTACK, 20);
                	
                		yawRad[0] = (float)Math.toRadians(entity.getYRot());
						double pitchRad = 0;
						Vec3 posOffset = new Vec3(0, 1.5f, 0);
						Vec3 pos = entity.position().add(posOffset);

						int arcLength = 160;
                		
						//renderHorizontalSlashModel(level, entityPos, yawRad, entityHeight, progress, modelKey, false, false, entityId, animationName, entity);
                		
                		if (!twoSwords) {
                			BonePositionTracker.sendRawHorizontalSlashToClients(
                				level,
                				new Vec3(0, 0.5, 0),
                				modelKey,
                				2.0f,
                				false,
                				arcLength,
                				Math.max(20, (int)(arcLength / 1.2f)),
                				0,
                				0,
                				20,
                				1.0f,
                				1.1f,
                				15,
                				entity.getUUID(),
                				"sword_to_right"
                			);
                		}
                		
                	}
                	
 					List<LivingEntity> targets = new ArrayList<LivingEntity>();
	                
	                Vec3 pos = entity.getEyePosition().add(forward.scale(3));
                	AABB hitBox = new AABB(pos.add(0, -1, 0), pos.add(0, 1, 0)).inflate(3);
                	targets.addAll(level.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != entity && e.isAlive()));
                    boolean hitTarget = false;
                 	for (LivingEntity target : targets) {
                 		if (hurtWithBeastBleeding(entity, target, damage, twoSwords)) {
                            hitTarget = true;
                             MovementHelper.addVelocity(target,
                                 com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                     .local(forward.multiply(1, forward.y < 0 ? 0 : 1, 1))
                                     .add(0, 0.1, 0).scale(twoSwords ? 2 : 1));
                        }
                 	}
                    level.playSound(null, entity.blockPosition(),
                        hitTarget
                            ? (twoSwords ? ModSounds.BEAST_DEVOUR_DUAL_HIT.get()
                                : ModSounds.BEAST_DEVOUR_HIT.get())
                            : (twoSwords ? ModSounds.BEAST_DEVOUR_DUAL_MISS.get()
                                : ModSounds.BEAST_DEVOUR_MISS.get()),
                        SoundSource.PLAYERS, 1.0F, 1.0F);

                 }, 2);
                
              // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {

                    // Clear guard state (only touches Damage, guard, attack - not skill/breathes/cnt1)
                    GuardStateHelper.clearGuardState(entity);
                        //setCancelAttackSwing(entity, false);
                    stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:beast2");
                    
                }, formDuration + 1);
            }
                
        );
    }
	
	public static BreathingForm fourthForm() {
        return new BreathingForm(
        	25004,
            "Fourth Fang: Slice 'n' Dice",
            "The user delivers multiple diagonal double slashes with both swords.",
            3, // 3 second cooldown
            (entity, level, formId) -> {
            	boolean twoSwords = hasTwoSwords(entity);
             	
             	playEntityAnimation(entity, "beast4");
                level.playSound(null, entity.blockPosition(), ModSounds.BEAST_DASH.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);
            	
                float damage = (twoSwords ? 30.0F : 15f);
                GuardStateHelper.setGuardState(entity, twoSwords ? 20.0F : 10.0F, formId);
                
                //setCancelAttackSwing(entity, true);
                setCancelAttackSwing(entity, false); // we want the sword slaashes to happen
                ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;
                
                final int formDuration = 35;
                
                final float[] yawRad = {(float) Math.toRadians(-entity.getYRot())};
                Vec3 forward = gravityForwardWorld(entity);
                Vec3 right = gravityRightWorld(entity);
                
                int[] currentTick = {0};
                
                
                AbilityScheduler.scheduleRepeating(entity, () -> {
                	
                	if (currentTick[0] <= 10) {
                		// Accelerate forward
                		MovementHelper.setVelocity(entity, gravityLookLocal(entity));
                	}
                	
                	if (currentTick[0] == 15) {
                		//playEntityAnimation(entity, "beast4");
                            // The 4 slashes (two on each side of different radiuses

                        // mainhand sword to right
                        //renderHorizontalSlashModel(level, entity.position(), yawRad, entity.getEyeHeight(), progress, modelKey, true, false, entityId, "sword_to_right", entity);
                        
                        // offhand sword to left
                        //renderHorizontalSlashModel(level, entity.position(), yawRad, entity.getEyeHeight(), progress, modelKey, false, true, entityId, "left_sword_to_left", entity);

                     List<LivingEntity> targets = new ArrayList<LivingEntity>();
    	                
    	                Vec3 tpos = entity.getEyePosition().add(forward.scale(5));
                     AABB hitBox = new AABB(tpos.add(0, -1, 0), tpos.add(0, 1, 0)).inflate(7.5D);
                    	targets.addAll(level.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != entity && e.isAlive()));
                    	boolean hitTarget = false;
                    	for (LivingEntity target : targets) {
                    		if (hurtWithBeastBleeding(entity, target, damage, twoSwords)) {
                                hitTarget = true;
                                MovementHelper.addVelocity(target,
                                    com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                        .local(forward.multiply(1, forward.y < 0 ? 0 : 1, 1))
                                        .add(0, 0.1, 0).scale(twoSwords ? 2 : 1));
                            }
                    	}
                        level.playSound(null, entity.blockPosition(),
                            hitTarget
                                ? (twoSwords ? ModSounds.BEAST_DICE_DUAL_HIT.get()
                                    : ModSounds.BEAST_DICE_HIT.get())
                                : (twoSwords ? ModSounds.BEAST_DICE_DUAL_MISS.get()
                                    : ModSounds.BEAST_DICE_MISS.get()),
                            SoundSource.PLAYERS, 1.0F, 1.0F);
                		
                		for (int i = 0; i < (twoSwords ? 4 : 2); i++)
                		{
                			// Spawn particles and slash models (server-side only)
        					if (serverLevel != null) {

        						double yaw_rad = Math.toRadians(entity.getYRot()+20);
        						float pitchDeg = (float)((Math.random()-0.5) * 20);
        						double pitchRad = Math.toRadians(pitchDeg);
        						
        						float heightRand = (float)( (Math.random() + 0.3) * 2 + pitchRad/Math.PI);
        						
         						Vec3 pos = entity.position().add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api
                                    .CombatGravityFrame.world(new Vec3(Math.random() - 0.5, heightRand,
                                        Math.random() - 0.5)));
        						
        						// Send raw slash render request to all clients
        						float slashAngle = (float)pitchRad;
                                boolean directionFlag = i % 2 == 0;
        						int arcLength = (int) (100 + Math.random() * 40);
        						
        						boolean biggerRad = twoSwords && (i >= 2);

        						BonePositionTracker.sendRawHorizontalSlashToClients(
        								level, // level
         								gravityUpWorld(heightRand - 1.0D),
        								modelKey, // model key
        								directionFlag ? -2 : 2, // hor
        								directionFlag, // reverse
        								arcLength, // arc range
        								(int)(arcLength*1.4f), // duration
        								0, // yaw offset
        								(float)pitchDeg, // pitch offset
        								directionFlag ? -20 : 20, // roll offset 
        								biggerRad ? 1.9f : 1f, // radius scalar
        								biggerRad ? 1.6f : 1.1f, // size scalar
        								directionFlag ? -15 : 15, // angle offset
        								entity.getUUID(), // entity id
        								directionFlag ? "sword_to_left" : "sword_to_right"); // animation name

        						double angle = directionFlag ? -20 : 20;
        						{
        							for (int j = 0; j < 2; j++) {
        								ParticleHelper.spawnHorizontalArc(serverLevel, pos, yaw_rad, pitchRad,
        										(biggerRad ? 4 : 2)+j*0.3f, 0.2, arcLength, Math.random()*10+10, angle, ParticleTypes.ENCHANTED_HIT,
        										1);

        								ParticleHelper.spawnHorizontalArc(serverLevel, pos, yaw_rad, pitchRad,
        										(biggerRad ? 4 : 2)+j*0.3f, 0.2, arcLength, Math.random()*15+15, angle, new DustParticleOptions(new Vector3f(255f / 255f, 255f / 255f, 255f / 255f),
        												(float) (Math.random()*0.9f + 0.2f)), 1
        											);
        							}
        						}
        					}

                 		}
                	}
                	
                	currentTick[0]++;
                	
                	
                }, 1, formDuration);
                
                
                // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {

                    // Clear guard state (only touches Damage, guard, attack - not skill/breathes/cnt1)
                    GuardStateHelper.clearGuardState(entity);
                    //setCancelAttackSwing(entity, false);
                    
                }, formDuration + 1);
            }
                
        );
    }
	
	public static BreathingForm fifthForm() {
        return new BreathingForm(
        	25005,
            "Fifth Fang: Crazy Cutting",
            "The user slices everything in all directions while in mid-air.",
            3, // 3 second cooldown
            (entity, level, formId) -> {
            	boolean twoSwords = hasTwoSwords(entity);
                 float damage = (4.0F);
                 GuardStateHelper.setGuardState(entity, twoSwords ? 11.0F : 5.5F, formId);
                 level.playSound(null, entity.blockPosition(), ModSounds.BEAST_CRAZY_CUTTING.get(),
                     SoundSource.PLAYERS, 1.0F, 1.0F);
                 entity.setNoGravity(true);
                
                //setCancelAttackSwing(entity, true);
                setCancelAttackSwing(entity, true);
                ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;
                
                int formDuration = 20;
                
                final float[] yawRad = {(float) Math.toRadians(-entity.getYRot())};
                Vec3 forward = gravityForwardWorld(entity);
                Vec3 right = gravityRightWorld(entity);
                
                
                Vec3 centerPos = entity.position();
                final int totalDuration = 35; // 1.5 seconds
                
                final Vec3[] circleVec = new Vec3[9];
                final int[] circleCounter = {0};
                final int maxCircleCount = 3;
                final float radius = 3.75f;
                
                final String[] animations = { "sword_to_left", "sword_to_right", "left_sword_to_left", "left_sword_to_right",
						"sword_to_left_reverse", "sword_to_right_reverse", "left_sword_to_left_reverse", "left_sword_to_right_reverse" };

                    int[] currentTick = { 0 };
                    final int[] index = { 0 };
                
                AbilityScheduler.scheduleRepeating(entity, () -> {
                    // Hold the user in place vertically during the form (hover, no falling).
                    Vec3 vel = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                        .velocity(entity);
                        MovementHelper.setVelocity(entity, vel.x, Math.max(0, vel.y), vel.z);
                    //entity.setDeltaMovement(vel.x, 0.0, vel.z);
                    entity.fallDistance = 0.0F;

                    //int tick = (int) entity.getPersistentData().getDouble("flower_form2_tick");
                    double progress = currentTick[0] / (double) totalDuration;
                    double rotAngle = progress * Math.PI * 6; // 3 full rotations

                    // Deflect/knockback enemies that get close
                    AABB deflectBox = entity.getBoundingBox().inflate(radius);
                    List<LivingEntity> nearbyTargets = level.getEntitiesOfClass(LivingEntity.class, deflectBox,
                        e -> e != entity && e.isAlive());
                    
                    List<Projectile> nearbyProjectiles = level.getEntitiesOfClass(Projectile.class, deflectBox);

                    int attackInterval = twoSwords ? 2 : 4;
                    if (currentTick[0] % attackInterval == 0)
                    {
                        String attackAnimation = animations[(int)(index[0] % animations.length)];
                     	playEntityAnimationOnLayer(entity, attackAnimation, 10, 4.0f, 4000);
                        index[0]++;

                        if (serverLevel != null) {
                            float randomYaw = (float) (Math.random() * 360.0D - 180.0D);
                            float randomPitch = (float) (Math.random() * 140.0D - 70.0D);
                            float randomRoll = (float) (Math.random() * 360.0D - 180.0D);
                            Vec3 slashOffset = new Vec3(
                                Math.random() * 2.0D - 1.0D,
                                Math.random() * 2.0D + 0.25D,
                                Math.random() * 2.0D - 1.0D);
                            int arcLength = 100 + (int) (Math.random() * 70.0D);

                            BonePositionTracker.sendRawHorizontalSlashToClients(
                                level,
                                slashOffset,
                                modelKey,
                                (float) (Math.random() * 20.0D - 10.0D),
                                Math.random() > 0.5D,
                                arcLength,
                                100,
                                randomYaw,
                                randomPitch,
                                randomRoll,
                                1.5F,
                                2.1F,
                                (float) (Math.random() * 360.0D - 180.0D),
                                entity.getUUID(),
                                attackAnimation);
                        }
                    	
                    	for (LivingEntity target : nearbyTargets) {
                            // Push enemies away with rotating slashes
                            Vec3 knockbackDir = target.position().subtract(centerPos).normalize();
                            MovementHelper.setVelocity(target,
                                com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                    .local(knockbackDir.scale(0.8)).add(0, 0.2, 0));

                            // Deal moderate damage on contact
                                //float damage = (6.0F);
                                if (hurtWithBeastBleeding(entity, target, damage, false, twoSwords)) {
                                    level.playSound(null, target.blockPosition(),
                                        ModSounds.BEAST_CUT_HIT.get(), SoundSource.PLAYERS,
                                        1.0F, 1.0F);
                                }
                        }
                    }
                    
                    for (Projectile target : nearbyProjectiles) { // deflect projectiles
                    	Vec3 knockbackDir = target.position().subtract(centerPos).normalize();
                    	Vec3 localVelocity = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                            .local(knockbackDir.scale(1.2)).add(0, 0.2, 0);
                        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                            .velocity(target, localVelocity);
                    	target.hasImpulse = true;
                    	target.hurtMarked = true; // Force velocity sync to clients
                    }

                    // Rotating particles
                    if (serverLevel != null) {
                        if (circleCounter[0] <= 0) {
                        	circleVec[0] = Vec3.directionFromRotation(
                        		    (float)(Math.random() * 360f),
                        		    (float)(Math.random() * 360f)
                        		).normalize();
                        	
                        	Vec3 helper = Vec3.directionFromRotation(
                        		    (float)(Math.random() * 360f),
                        		    (float)(Math.random() * 360f)
                        		).normalize();
                        	
                        	while (helper.dot(circleVec[0]) > 0.99) {
                        		helper = Vec3.directionFromRotation(
                            		    (float)(Math.random() * 360f),
                            		    (float)(Math.random() * 360f)
                            		).normalize();
                        	}

                        	circleVec[1] = circleVec[0].cross(helper).normalize();
                        	circleVec[2] = circleVec[0].cross(circleVec[1]).normalize();
                        	
                        	// AGAIN
                        	circleVec[3] = Vec3.directionFromRotation(
                        		    (float)(Math.random() * 360f),
                        		    (float)(Math.random() * 360f)
                        		).normalize();
                        	
                        	helper = Vec3.directionFromRotation(
                        		    (float)(Math.random() * 360f),
                        		    (float)(Math.random() * 360f)
                        		).normalize();
                        	
                        	while (helper.dot(circleVec[3]) > 0.99) {
                        		helper = Vec3.directionFromRotation(
                            		    (float)(Math.random() * 360f),
                            		    (float)(Math.random() * 360f)
                            		).normalize();
                        	}

                        	circleVec[4] = circleVec[3].cross(helper).normalize();
                        	circleVec[5] = circleVec[3].cross(circleVec[4]).normalize();
                        	
                        	// AGAIN
                        	circleVec[6] = Vec3.directionFromRotation(
                        		    (float)(Math.random() * 360f),
                        		    (float)(Math.random() * 360f)
                        		).normalize();
                        	
                        	helper = Vec3.directionFromRotation(
                        		    (float)(Math.random() * 360f),
                        		    (float)(Math.random() * 360f)
                        		).normalize();
                        	
                        	while (helper.dot(circleVec[6]) > 0.99) {
                        		helper = Vec3.directionFromRotation(
                            		    (float)(Math.random() * 360f),
                            		    (float)(Math.random() * 360f)
                            		).normalize();
                        	}

                        	circleVec[7] = circleVec[6].cross(helper).normalize();
                        	circleVec[8] = circleVec[6].cross(circleVec[7]).normalize();
                        }
                        	
                        	
                        	for (float theta = 0; theta < Math.PI * 2 * (((float)circleCounter[0]) / maxCircleCount); theta += 0.05) {
                        		Vec3 d =
                        		        circleVec[1].scale(radius*Math.cos(theta))
                        		        .add(circleVec[2].scale(radius*Math.sin(theta)));
                         		Vec3 p = entity.position().add(gravityUpWorld(1.0D)).add(
                                    com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(d));
                        		
                         		d =
                         		        circleVec[4].scale(radius*Math.cos(theta))
                        		        .add(circleVec[5].scale(radius*Math.sin(theta)));
                        		
                         		p = entity.position().add(gravityUpWorld(1.0D)).add(
                                    com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(d));
                        		
                        		serverLevel.sendParticles(
                                        new DustParticleOptions(WHITE, 1.2f),
                                        p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.01
                                    );
                        		
                        		d =
                        		        circleVec[7].scale(radius*Math.cos(theta))
                        		        .add(circleVec[8].scale(radius*Math.sin(theta)));
                        		
                         		p = entity.position().add(gravityUpWorld(1.0D)).add(
                                    com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(d));
                        		
                        		serverLevel.sendParticles(
                                        ParticleTypes.CRIT,
                                        p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.01
                                    );
                        	}
                        	
                        circleCounter[0]++;
                        if (circleCounter[0] > maxCircleCount) circleCounter[0] = 0;
                    }

                    //entity.getPersistentData().putDouble("flower_form2_tick", tick + 1);
                    currentTick[0]++;
                }, 1, totalDuration);
                
                
                // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {

                    // Clear guard state (only touches Damage, guard, attack - not skill/breathes/cnt1)
                    GuardStateHelper.clearGuardState(entity);
                    entity.setNoGravity(false);
                    setCancelAttackSwing(entity, false);
                    
                }, formDuration + 1);
            }
                
        );
    }
	
	public static BreathingForm sixthForm() {
        return new BreathingForm(
        	25006,
            "Sixth Fang: Palisade Bite",
            "The user releases simultaneous slashes with two swords from both directions in a saw-like movement.",
            6, // 6 second cooldown
            (entity, level, formId) -> {
                 boolean twoSwords = hasTwoSwords(entity);
                 float damage = (twoSwords ? 12.0F : 6.0F);
                 GuardStateHelper.setGuardState(entity, twoSwords ? 10.0F : 5.0F, formId);
                 level.playSound(null, entity.blockPosition(), ModSounds.PALISADE_STRIKE.get(),
                     SoundSource.PLAYERS, 1.0F, 1.0F);
                
                setCancelAttackSwing(entity, true);
                playEntityAnimation(entity, "kimetsunoyaibamultiplayer:beast6");
                
                final int formDuration = 40; // 2.0s total
                final int whiteSlashesDuration = 24; // 1.2s
                final int beastSlashesDuration = 15; // 0.75s
                final int fullHitTick = 30; // 1.5s

                final WhiteSlashesEntity[] whiteSlashesRef = new WhiteSlashesEntity[1];
                if (!level.isClientSide) {
                    Vec3 whiteSlashPosition = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                        .world(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                            .eye(entity).add(0.0D, -0.3D, 0.0D));
                    whiteSlashesRef[0] = WhiteSlashesSpawner.spawnWhiteSlashes(
                        level,
                        whiteSlashPosition,
                        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.yaw(entity),
                        -com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.pitch(entity)*0.5f,
                        twoSwords ? "white_slashes_saw" : "white_slashes_saw_1",
                        whiteSlashesDuration
                    );
                    com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                        .inheritVisual(whiteSlashesRef[0], entity);
                }

                final int[] tick = {0};
                AbilityScheduler.scheduleRepeating(entity, () -> {
                    if (!entity.isAlive()) {
                        return;
                    }

                     Vec3 look = gravityLookWorld(entity);
                     Vec3 centerPos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                         .world(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .eye(entity).add(gravityLookLocal(entity).scale(2.2D)));
                     if (tick[0] == 0) {
                         level.playSound(null, entity.blockPosition(), ModSounds.PALISADE_SAWING.get(),
                             SoundSource.PLAYERS, 1.0F, 1.0F);
                     }

                    if (!level.isClientSide && tick[0] < whiteSlashesDuration && whiteSlashesRef[0] != null && whiteSlashesRef[0].isAlive()) {
                        whiteSlashesRef[0].setPos(centerPos.x, centerPos.y, centerPos.z);
                         float localYaw = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .yaw(entity);
                         float localPitch = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .pitch(entity);
                         whiteSlashesRef[0].setYRot(localYaw);
                         whiteSlashesRef[0].setXRot(-localPitch);
                         whiteSlashesRef[0].yRotO = localYaw;
                         whiteSlashesRef[0].xRotO = -localPitch;
                    }

                    if (!level.isClientSide) {
                        Vec3 forwardNow = gravityForwardWorld(entity);
                        if (forwardNow.lengthSqr() < 1.0E-6) {
                            forwardNow = gravityForwardWorld(entity);
                        }

                        AABB hitBox = new AABB(centerPos.add(-3, -2, -3), centerPos.add(3, 2, 3)).inflate(2.0);
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != entity && e.isAlive());

                        for (LivingEntity target : targets) {
                            Vec3 toTarget = target.position().subtract(entity.position()).normalize();
                            if (toTarget.dot(forwardNow) < 0.15D) {
                                continue;
                            }
                            if (target instanceof WhiteSlashesEntity || target instanceof BeastSlashesEntity) {
                                continue;
                            }
                            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 4, true, false, true));

                            if (tick[0] % 5 == 0 && tick[0] < fullHitTick) {
                                Damager.hurt(entity, target, damage * 0.333334f, true, false, true);
                            }
                        }

                         if (tick[0] == fullHitTick) {
                             for (LivingEntity target : targets) {
                                Vec3 toTarget = target.position().subtract(entity.position()).normalize();
                                if (toTarget.dot(forwardNow) < 0.15D) {
                                    continue;
                                }
                                 if (Damager.hurt(entity, target, damage, true)) {
                                     level.playSound(null, target.blockPosition(),
                                         ModSounds.PALISADE_STRIKE_HIT.get(),
                                         SoundSource.PLAYERS, 1.0F, 1.0F);
                                 }
                             }
                         }

                        if (tick[0] == whiteSlashesDuration) {
                            if (whiteSlashesRef[0] != null && whiteSlashesRef[0].isAlive()) {
                                whiteSlashesRef[0].discard();
                            }
                        }
                         if (tick[0] == whiteSlashesDuration + 10) {
                             level.playSound(null, entity.blockPosition(),
                                 ModSounds.PALISADE_FINAL_SLASH.get(),
                                 SoundSource.PLAYERS, 1.0F, 1.0F);
                            
                             BeastSlashesEntity beastSlashes = BeastSlashesSpawner.spawnBeastSlashes(
                                 level,
                                 centerPos.subtract(gravityUpWorld(0.3D)),
                                 com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                     .yaw(entity),
                                 -com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                     .pitch(entity) * 0.5f,
                                 twoSwords ? "base" : "base_1",
                                 beastSlashesDuration
                             );
                             if (beastSlashes != null) {
                                 com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                     .inheritVisual(beastSlashes, entity);
                             }
                         }
                    }

                    tick[0]++;
                }, 1, formDuration);
                
                // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {

                    // Clear guard state (only touches Damage, guard, attack - not skill/breathes/cnt1)
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                    stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:beast6");
                    if (!level.isClientSide && whiteSlashesRef[0] != null && whiteSlashesRef[0].isAlive()) {
                        whiteSlashesRef[0].discard();
                    }
                    
                }, formDuration + 1);
            }
                
        );
    }
	
	public static BreathingForm seventhForm() {
        return new BreathingForm(
        	25007,
            "Seventh Form: Spatial Awareness",
            "The user utilizes their sense of touch to identify the position of enemies and their weaknesses by feeling small disturbances in the air. When using this technique, they crouch down with both arms extended and palms opened, sharpening their sensitivity to even the faintest shifts.",
            8, // 8 second cooldown
             (entity, level, formId) -> {
              level.playSound(null, entity.blockPosition(), ModSounds.SPATIAL_AWARENESS.get(),
                  SoundSource.PLAYERS, 1.0F, 1.0F);
             	entity.addEffect(new MobEffectInstance(ModEffects.SPATIAL_AWARENESS.get(), 20*8, 0));
             },
            new BoneRequirement(Bone.HEAD, BoneStatus.BROKEN)
                
        );
    }
	
	public static BreathingForm eigthForm() {
        return new BreathingForm(
        	25008,
            "Eighth Form: Explosive Rush",
            "The user charges towards their opponent at blinding speeds, ignoring all incoming attacks.",
            8, // 8 second cooldown
              (entity, level, formId) -> {
             	boolean twoSwords = hasTwoSwords(entity);
                float damage = 14F;
                GuardStateHelper.setGuardState(entity, 14F, formId);
                level.playSound(null, entity.blockPosition(), ModSounds.BEAST_TAKE_OFF.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);

                setCancelAttackSwing(entity, true);
                ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;

                 final int formDuration = 60; // 3 seconds
                 final double rushSpeed = twoSwords ? 1.9 : 1.35;
                 final float originalStepHeight = entity.maxUpStep();
                  final LivingEntity rushTarget = entity instanceof Mob mob ? mob.getTarget() : null;
                 final boolean retreatRush = shouldRetreatWithExplosiveRush(entity, rushTarget);
                 final boolean closingRush = shouldCloseDistanceWithExplosiveRush(entity, rushTarget);
                 final boolean targetDirectedRush = rushTarget != null
                     && (retreatRush || closingRush);
                 entity.setMaxUpStep(2.0F);

                 if (targetDirectedRush && rushTarget.isAlive()) {
                     Vec3 initialDirection = retreatRush
                         ? entity.position().subtract(rushTarget.position())
                         : rushTarget.position().subtract(entity.position());
                     faceRushDirection(entity, initialDirection);
                 }

                 // sprint2 is a short five-tick clip. Keep it on one action
                 // layer and refresh it before it expires, matching the
                 // regular Nichirin sprint handler's four-tick cadence.
                 playEntityAnimationOnLayer(entity, "kimetsunoyaiba:sprint2",
                     formDuration, 1.0F, 4000);
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, formDuration + 6,
                        twoSwords ? 2 : 1, false, false, true));

                if (serverLevel != null) {
                    Vec3 p = entity.position().subtract(gravityForwardWorld(entity).scale(1.2D));
                    serverLevel.sendParticles(
                                    ParticleTypes.EXPLOSION_EMITTER,
                                    p.x, p.y, p.z, 2, 0.15, 0.15, 0.15, 0.01
                                );

                    AABB blastBox = new AABB(p.add(-3.5, -1.5, -3.5), p.add(3.5, 2.5, 3.5));
                    List<LivingEntity> blastTargets = level.getEntitiesOfClass(
                        LivingEntity.class, blastBox, e -> e != entity && e.isAlive()
                    );

                    for (LivingEntity target : blastTargets) {
                        Vec3 away = target.position().subtract(entity.position());
                        Vec3 horizontalAway = new Vec3(away.x, 0.0, away.z);
                        if (horizontalAway.lengthSqr() < 1.0E-6) {
                            horizontalAway = new Vec3(0.0, 0.0, 1.0);
                        } else {
                            horizontalAway = horizontalAway.normalize();
                        }

                        MovementHelper.setVelocity(target,
                            com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.local(
                                horizontalAway.scale(twoSwords ? 1.35 : 1.05)).add(0.0D, 0.35D, 0.0D));
                         hurtWithBeastBleeding(entity, target, damage * 0.8f, true, twoSwords);
                    }
                }

                final int[] tick = {0};
                AbilityScheduler.scheduleRepeating(entity, () -> {
                    if (!entity.isAlive()) {
                        return;
                    }

                     Vec3 forward = gravityForwardLocal(entity);
                     if (targetDirectedRush && rushTarget.isAlive()) {
                         Vec3 directionWorld = retreatRush
                             ? entity.position().subtract(rushTarget.position())
                             : rushTarget.position().subtract(entity.position());
                         forward = horizontalRushDirectionLocal(entity, directionWorld);
                         // Keep the retreat pointed away from the opponent, or
                         // keep the gap-closing rush pointed at its target,
                         // throughout the entire form.
                         faceRushDirection(entity, directionWorld);
                     }
                     MovementHelper.setVelocity(entity, forward.scale(rushSpeed).add(
                         0, com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .velocity(entity).y, 0));
                        entity.fallDistance = 0.0F;

                    if (tick[0] % 4 == 0) {
                        playEntityAnimationOnLayer(entity, "kimetsunoyaiba:sprint2",
                            formDuration, 1.0F, 4000);
                    }

                    /*
                    if (tick[0] % hitInterval == 0) {
                        playEntityAnimationOnLayer(entity, "beast2", 8, 1.6f, 4000);

                        Vec3 center = entity.getEyePosition().add(forward.scale(1.6));
                        AABB hitBox = new AABB(center.add(-2.2, -1.3, -2.2), center.add(2.2, 1.3, 2.2));
                        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != entity && e.isAlive());

                        for (LivingEntity target : targets) {
                            Vec3 toTarget = target.position().subtract(entity.position()).normalize();
                            if (toTarget.dot(forward) < 0.1D) {
                                continue;
                            }
                            if (hurtWithBeastBleeding(entity, target, damage * 0.5f, true, twoSwords)) {
                                MovementHelper.setVelocity(target,
                                    com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                        .local(gravityForwardWorld(entity).scale(1.0)).add(0, 0.18, 0));
                            }
                        }

                        if (serverLevel != null) {
                            BonePositionTracker.sendRawHorizontalSlashToClients(
                                level,
                                new Vec3(0, 0.25, 0),
                                modelKey,
                                2.0f,
                                false,
                                120,
                                80,
                                0,
                                0,
                                25,
                                1.3f,
                                1.3f,
                                15,
                                entity.getUUID(),
                                "beast2"
                            );

                            if (twoSwords) {
                                BonePositionTracker.sendRawHorizontalSlashToClients(
                                    level,
                                    new Vec3(0, 0.25, 0),
                                    modelKey,
                                    -2.0f,
                                    true,
                                    120,
                                    80,
                                    0,
                                    0,
                                    -25,
                                    1.5f,
                                    1.4f,
                                    -15,
                                    entity.getUUID(),
                                    "breath_beast2"
                                );
                            }
                        }

                    }
                    */
                    tick[0]++;
                }, 1, formDuration);

                // ===== CLEANUP =====
                AbilityScheduler.scheduleOnce(entity, () -> {

                    // Clear guard state (only touches Damage, guard, attack - not skill/breathes/cnt1)
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                    entity.setMaxUpStep(originalStepHeight);
                         MovementHelper.setVelocity(entity,
                             com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                 .velocity(entity).multiply(0.2, 1.0, 0.2));
                     stopEntityAnimation(entity, "kimetsunoyaiba:sprint2");
                     stopEntityAnimation(entity, "kimetsunoyaiba:sprint");
                     stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:sprint_noob");

                 }, formDuration + 1);
             },
             new BoneRequirement(Bone.RIGHT_LEG, BoneStatus.DISLOCATED),
             new BoneRequirement(Bone.LEFT_LEG, BoneStatus.DISLOCATED)
                 
         );
    }
	
	public static BreathingForm ninthForm() {
         return new BreathingForm(
            25009,
            "Ninth Fang: Extending Bendy Slash",
            "The user dislocates the joints of their arm to increase the range of their attack, and then unleashing a fast swinging forward strike.",
            5, // 5 second cooldown
             (entity, level, formId) -> {
                //boolean twoSwords = hasTwoSwords(entity);
                float damage = 40.0F;
                  GuardStateHelper.setGuardState(entity, 15.0F, formId);
                  setCancelAttackSwing(entity, true);
                  BoneStatusManager.setStatus(entity, Bone.RIGHT_ARM, BoneStatus.INCAPACITATED);

                 final int formDuration = 26;
                 final int recoveryTicks = EnhancedBreathingConfig.ninthFangRecoveryTicks;
                 final int chargeupTicks = 9;
                 final int swingEndTick = 16;
                 final int swingTicks = swingEndTick - chargeupTicks;
                 final double slashRange = EnhancedBreathingConfig.ninthFangAttackRange;
                  final double slashAoeRadius = 4.5D;
                  final Vec3 forward = gravityForwardWorld(entity);
                 final Vec3 slashForward = forward.lengthSqr() < 1.0E-6D ? new Vec3(0, 0, 1) : forward;
                  final int[] tick = {0};
                  final UUID controlToken = UUID.randomUUID();
                  ACTIVE_NINTH_FANG_CONTROLLERS.put(entity.getUUID(), controlToken);
                  level.playSound(null, entity.blockPosition(), ModSounds.BEAST_DISLOCATING.get(),
                      SoundSource.PLAYERS, 1.0F, 1.0F);
                  playEntityAnimationOnLayer(entity, "beast9", formDuration, 1.0F, 3000);

                  final NinthFangArmEntity existingArm = level instanceof ServerLevel
                      ? findActiveNinthFangArm(entity) : null;
                  if (existingArm != null) {
                      existingArm.resetLifetime(swingTicks + recoveryTicks + 3);
                      existingArm.updateHeldItem(entity.getMainHandItem());
                  }
                  final NinthFangArmEntity[] arm = {existingArm};
                  final Vec3[] draggingEnd = {null};

                  AbilityScheduler.scheduleRepeating(entity, () -> {
                      if (!controlToken.equals(ACTIVE_NINTH_FANG_CONTROLLERS.get(entity.getUUID()))) {
                          return;
                      }
                      int currentTick = tick[0]++;
                       if (currentTick == chargeupTicks
                           && (arm[0] == null || !arm[0].isAlive())
                           && level instanceof ServerLevel serverLevel) {
                          NinthFangArmEntity visual = ModEntities.NINTH_FANG_ARM.get().create(serverLevel);
                         if (visual != null) {
                             Vec3 start = ninthFangStart(entity);
                             Vec3 right = ninthFangRight(slashForward);
                             Vec3 end = start.add(right.scale(0.8D));
                              visual.initialize(entity, start, end,
                                  swingTicks + recoveryTicks + 3,
                                  (float) EnhancedBreathingConfig.ninthFangWidth,
                                  EnhancedBreathingConfig.ninthFangSegmentCount);
                              com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                  .inheritVisual(visual, entity);
                              visual.setPhase(NinthFangArmEntity.SWING);
                             serverLevel.addFreshEntity(visual);
                             arm[0] = visual;
                         }
                     }
                     if (arm[0] != null && arm[0].isAlive()) {
                         Vec3 start = ninthFangStart(entity);
                         Vec3 end;
                         if (currentTick <= swingEndTick) {
                             double swingProgress = Math.min(1.0D,
                                 Math.max(0.0D, (currentTick - chargeupTicks)
                                     / (double) Math.max(1, swingTicks)));
                             Vec3 right = ninthFangRight(slashForward);
                             end = start
                                 .add(slashForward.scale(slashRange * swingProgress))
                                 .add(right.scale(0.8D - 1.6D * swingProgress));
                             arm[0].setPhase(NinthFangArmEntity.SWING);
                          } else {
                              if (draggingEnd[0] == null) {
                                  // Preserve the endpoint reached by the swing.
                                  // Recovery must begin from that exact point;
                                  // replacing it with the ground target causes a
                                  // visible teleport at the phase boundary.
                                  draggingEnd[0] = arm[0].getEnd();
                              }
                              Vec3 dragTarget = ninthFangGroundPoint(entity, start,
                                  slashForward, 1.5D);
                              draggingEnd[0] = ninthFangDragToward(
                                  draggingEnd[0], dragTarget, 0.5D);
                              end = draggingEnd[0];
                              arm[0].setPhase(NinthFangArmEntity.RECOVERY);
                          }
                         arm[0].updatePath(start, end);
                         arm[0].updateHeldItem(entity.getMainHandItem());
                     }
                      if (currentTick == swingEndTick) {
                        if (level instanceof ServerLevel serverLevel) {
                            BonePositionTracker.sendRawHorizontalSlashToClients(
                                level,
                                com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                    .local(slashForward.scale(slashRange)).add(0, 0.35D, 0),
                                modelKey,
                                0.0F,
                                false,
                                160,
                                16,
                                0.0F,
                                0.0F,
                                0.0F,
                                2.0F,
                                2.0F,
                                0.0F,
                                entity.getUUID(),
                                "beast9"
                            );
                            serverLevel.sendParticles(new DustParticleOptions(CYAN, 1.4F),
                                entity.getX() + slashForward.x * slashRange,
                                entity.getEyeY() + slashForward.y * slashRange,
                                entity.getZ() + slashForward.z * slashRange,
                                18, 0.35D, 0.35D, 0.35D, 0.08D);
                        }

                          LivingEntity crosshairTarget = findNinthFangCrosshairTarget(entity, slashRange);
                          Vec3 slashCenter = crosshairTarget == null
                              ? entity.getEyePosition().add(slashForward.scale(slashRange))
                              : crosshairTarget.position().add(0.0D, crosshairTarget.getBbHeight() * 0.5D, 0.0D);
                          AABB hitBox = new AABB(slashCenter, slashCenter).inflate(slashAoeRadius);
                         List<LivingEntity> hitTargets = new ArrayList<>();
                          InjuryPenaltyHandler.beginInjuryExemptAttack();
                          try {
                              for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, hitBox,
                                      target -> target != entity && target.isAlive())) {
                                 boolean hit = Damager.hurt(entity, target, damage,
                                     true, false, true, true);
                                  if (hit) {
                                      BleedingHandler.applyBeastBleeding(target, true);
                                      hitTargets.add(target);
                                  }
                              }
                          } finally {
                              InjuryPenaltyHandler.endInjuryExemptAttack();
                          }
                         if (hitTargets.isEmpty()) {
                             level.playSound(null, entity.blockPosition(), ModSounds.BEAST_NINE_MISS.get(),
                                 SoundSource.PLAYERS, 1.0F, 1.0F);
                             if (arm[0] != null && arm[0].isAlive()
                                 && level instanceof ServerLevel serverLevel) {
                                 SoundHelper.playAt(serverLevel, arm[0].getEnd(),
                                     ModSounds.BEAST_NINE_MISS.get(), SoundSource.PLAYERS,
                                     32.0D, 1.0F, 1.0F);
                             }
                         } else {
                             level.playSound(null, entity.blockPosition(), ModSounds.BEAST_NINE_HIT.get(),
                                 SoundSource.PLAYERS, 1.0F, 1.0F);
                             for (LivingEntity target : hitTargets) {
                                 level.playSound(null, target.blockPosition(), ModSounds.BEAST_NINE_HIT.get(),
                                     SoundSource.PLAYERS, 1.0F, 1.0F);
                             }
                         }

                         entity.invulnerableTime = 0;
                         entity.hurt(entity.damageSources().generic(), 5.0F);
                      }
                      if (currentTick == swingEndTick + 1) {
                          // The visual arm remains during recovery, but the
                          // one-shot swing animation must not lock movement
                          // animations for the recovery duration.
                          stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:beast9");
                          // Apply the movement penalty as recovery begins,
                          // rather than waiting until the arm has finished
                          // recovering.
                          entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3,
                              false, false, false));
                      }
                  }, 1, swingEndTick + recoveryTicks);

                 // ===== CLEANUP =====
                      AbilityScheduler.scheduleOnce(entity, () -> {
                      if (!controlToken.equals(ACTIVE_NINTH_FANG_CONTROLLERS.get(entity.getUUID()))) {
                          return;
                      }
                      ACTIVE_NINTH_FANG_CONTROLLERS.remove(entity.getUUID(), controlToken);
                     entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 3,
                            false, false, false));
                     GuardStateHelper.clearGuardState(entity);
                     setCancelAttackSwing(entity, false);
                      stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:beast9");
                       if (InjuryConfig.persistentInjuries) {
                           if (BoneStatusManager.getStatus(entity, Bone.RIGHT_ARM)
                               == BoneStatus.INCAPACITATED.getValue()) {
                               BoneStatusManager.setStatus(entity, Bone.RIGHT_ARM, BoneStatus.BROKEN);
                           }
                       } else {
                           BoneStatusManager.setStatus(entity, Bone.RIGHT_ARM, BoneStatus.HEALTHY);
                       }
                      if (arm[0] != null && arm[0].isAlive()) {
                         arm[0].discard();
                     }
                  }, swingEndTick + recoveryTicks + 1);
            }
                
         );
     }

    private static Vec3 ninthFangStart(LivingEntity entity) {
        Vec3 forward = gravityForwardWorld(entity);
        if (forward.lengthSqr() < 1.0E-6D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            forward = forward.normalize();
        }
        Vec3 right = forward.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        return entity.position()
            .add(gravityUpWorld(entity.getBbHeight() * 0.58D + EnhancedBreathingConfig.ninthFangOffsetY))
            .add(right.scale(EnhancedBreathingConfig.ninthFangOffsetX))
            .add(forward.scale(EnhancedBreathingConfig.ninthFangOffsetZ - 0.24D));
    }

    /**
     * Finds the living entity directly under the user's crosshair, stopping at
     * the first solid block. The slash still uses its normal endpoint when no
     * entity is aimed at, but a targeted entity becomes the impact point even
     * when it is closer than the maximum extension range.
     */
    private static LivingEntity findNinthFangCrosshairTarget(LivingEntity attacker, double range) {
        Vec3 start = attacker.getEyePosition();
        Vec3 end = start.add(gravityLookWorld(attacker).scale(range));
        BlockHitResult blockHit = attacker.level().clip(new ClipContext(
            start,
            end,
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            attacker
        ));
        Vec3 rayEnd = blockHit.getType() == HitResult.Type.MISS
            ? end
            : blockHit.getLocation();

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
            attacker.level(),
            attacker,
            start,
            rayEnd,
            new AABB(start, rayEnd).inflate(1.0D),
            target -> target != attacker
                && target instanceof LivingEntity living
                && living.isAlive()
                && !living.isSpectator()
                && living.isPickable()
        );
        return entityHit != null && entityHit.getEntity() instanceof LivingEntity living
            ? living
            : null;
    }

    private static NinthFangArmEntity findActiveNinthFangArm(LivingEntity owner) {
        return owner.level().getEntitiesOfClass(
                NinthFangArmEntity.class,
                owner.getBoundingBox().inflate(32.0D),
                arm -> arm.isAlive() && owner.getUUID().equals(arm.getOwnerUuid()))
            .stream()
            .findFirst()
            .orElse(null);
    }

    private static Vec3 ninthFangRight(Vec3 forward) {
        Vec3 localForward = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.local(forward);
        localForward = new Vec3(localForward.x, 0.0D, localForward.z);
        Vec3 localRight = localForward.cross(new Vec3(0.0D, 1.0D, 0.0D));
        Vec3 right = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(localRight);
        return right.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
    }

    private static Vec3 ninthFangGroundPoint(LivingEntity entity, Vec3 start,
                                             Vec3 forward, double length) {
        Vec3 ahead = start.add(forward.scale(length));
        Vec3 down = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(
            new Vec3(0.0D, -1.0D, 0.0D));
        Vec3 end = ahead.add(down.scale(16.0D));
        BlockHitResult hit = entity.level().clip(new ClipContext(
            ahead, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        return hit.getType() == HitResult.Type.MISS
            ? end
            : hit.getLocation().subtract(down.scale(EnhancedBreathingConfig.ninthFangWidth * 0.5D));
    }

    private static Vec3 ninthFangDragToward(Vec3 current, Vec3 target, double maxStep) {
        Vec3 difference = target.subtract(current);
        double distance = difference.length();
        if (distance < 1.0E-6D || distance <= maxStep) {
            return target;
        }
        return current.add(difference.scale(maxStep / distance));
    }
	
	public static BreathingForm tenthForm() {
        return new BreathingForm(
        	25010,
            "Tenth Fang: Whirling Fangs",
            "The user rapidly spins their swords in a circular motion, deflecting enemy attacks such as projectiles.",
            6, // 6 second cooldown
             (entity, level, formId) -> {
                 boolean twoSwords = hasTwoSwords(entity);
                  float damage = twoSwords ? 5.0F : 2.5F;
                 GuardStateHelper.setGuardState(entity, twoSwords ? 20.0F : 10.0F, formId);
                 setCancelAttackSwing(entity, true);
                 level.playSound(null, entity.blockPosition(),
                     twoSwords ? ModSounds.BEAST_WHIRLING_BLADE_DOUBLE.get()
                         : ModSounds.BEAST_WHIRLING_BLADE_SINGLE.get(),
                     SoundSource.PLAYERS, 1.0F, 1.0F);

                final int formDuration = 60;
                final int[] tick = {0};
                 final double[] curveRadii = {0.5D, 0.7D, 0.9D, 1.1D};
                 final double curveRotationSpeed = 1.92D;
                 final List<BeastBezierCurveEntity> curves = new ArrayList<>();

                 if (level instanceof ServerLevel serverLevel) {
                     com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking.sendToTrackingAndSelf(
                         new com.lerdorf.kimetsunoyaibamultiplayer.network.packets.TenthFangSmokeClearPacket(
                             entity.getUUID(), true), entity);
                      Vec3 initialAxis = gravityLookWorld(entity);
                    if (initialAxis.lengthSqr() < 1.0E-6D) {
                        initialAxis = new Vec3(0, 0, 1);
                    }
                     Vec3 initialRight = initialAxis.cross(gravityUpWorld(1.0D));
                    if (initialRight.lengthSqr() < 1.0E-6D) {
                        initialRight = new Vec3(1, 0, 0);
                    } else {
                        initialRight = initialRight.normalize();
                    }
                     Vec3 initialHead = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                         .world(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .eye(entity).add(0.0D, -0.375D, 0.0D));
                    Vec3 initialPoint1 = initialHead.add(initialAxis.scale(0.75D)).add(initialRight.scale(0.5D));
                    Vec3 initialPoint2 = initialHead.add(initialAxis.scale(0.75D)).subtract(initialRight.scale(0.5D));

                    for (int index = 0; index < curveRadii.length; index++) {
                        double radius = curveRadii[index];
                         BeastBezierCurveEntity curve = BeastBezierCurveEntity.create(
                             level, initialPoint1, initialAxis, radius, 0.0D, formDuration + 3);
                         com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .inheritVisual(curve, entity);
                         curve.setWhiteColor(index % 2 == 1);
                        serverLevel.addFreshEntity(curve);
                        curves.add(curve);
                    }
                    if (twoSwords) {
                        for (int index = 0; index < curveRadii.length; index++) {
                            double radius = curveRadii[index];
                         BeastBezierCurveEntity curve = BeastBezierCurveEntity.create(
                             level, initialPoint2, initialAxis, radius, 0.0D, formDuration + 3);
                         com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .inheritVisual(curve, entity);
                         curve.setWhiteColor(index % 2 == 1);
                            serverLevel.addFreshEntity(curve);
                            curves.add(curve);
                        }
                    }
                }

                AbilityScheduler.scheduleRepeating(entity, () -> {
                    int currentTick = tick[0]++;
                    Vec3 look = gravityLookWorld(entity);
                    Vec3 axis = look.lengthSqr() < 1.0E-6D ? new Vec3(0, 0, 1) : look;
                     Vec3 right = axis.cross(gravityUpWorld(1.0D));
                    if (right.lengthSqr() < 1.0E-6D) {
                        right = new Vec3(1, 0, 0);
                    } else {
                        right = right.normalize();
                    }

                     Vec3 head = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                         .world(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                             .eye(entity).add(0.0D, -0.375D, 0.0D));
                    Vec3 point1 = head.add(axis.scale(0.75D)).add(right.scale(0.5D));
                    Vec3 point2 = head.add(axis.scale(0.75D)).subtract(right.scale(0.5D));
                    if (level instanceof ServerLevel serverLevel) {
                        double phase = currentTick * curveRotationSpeed;
                         for (int index = 0; index < curveRadii.length; index++) {
                            if (index < curves.size() && curves.get(index).isAlive()) {
                                curves.get(index).setCurve(point1, axis, curveRadii[index], phase);
                            }
                             if (twoSwords) {
                                 int secondIndex = index + curveRadii.length;
                                 if (secondIndex < curves.size() && curves.get(secondIndex).isAlive()) {
                                     curves.get(secondIndex).setCurve(point2, axis, curveRadii[index], -phase);
                                 }
                             }
                        }
                    }

                     if (currentTick % 10 == 0) {
                         // Refresh the looping animation without letting it expire before the form ends.
                         playEntityAnimationOnLayer(entity, "beast10", formDuration, 1.0F, 3000);
                     }

                    double projectileDeflectionRange = twoSwords ? 5.0D : 3.0D;
                    for (Projectile projectile : level.getEntitiesOfClass(Projectile.class,
                            entity.getBoundingBox().inflate(projectileDeflectionRange))) {
                        Vec3 away = projectile.position().subtract(entity.position());
                        if (away.lengthSqr() < 1.0E-6D) {
                            away = axis;
                        }
                        Vec3 reflectedVelocity = away.normalize().scale(
                            Math.max(1.0D, projectile.getDeltaMovement().length() + 0.35D));
                        com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.velocity(
                            projectile,
                            com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                .local(reflectedVelocity));
                        projectile.hasImpulse = true;
                        projectile.hurtMarked = true;
                    }

                    if (currentTick % 5 == 0) {
                        AABB hitBox = entity.getBoundingBox().inflate(3.0D);
                        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, hitBox,
                                target -> target != entity && target.isAlive())) {
                             Vec3 awayLocal = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                 .local(target.position().subtract(entity.position()));
                             Vec3 horizontalAway = new Vec3(awayLocal.x, 0.0D, awayLocal.z);
                             if (horizontalAway.lengthSqr() < 1.0E-6D) {
                                 horizontalAway = new Vec3(0.0D, 0.0D, 1.0D);
                            } else {
                                horizontalAway = horizontalAway.normalize();
                             }
                              MovementHelper.setVelocity(target, horizontalAway.scale(0.8D).add(0, 0.18D, 0));
                             if (hurtWithBeastBleeding(entity, target, damage, false, twoSwords)) {
                                 level.playSound(null, target.blockPosition(),
                                     ModSounds.BEAST_WHIRLING_HIT.get(),
                                     SoundSource.PLAYERS, 1.0F, 1.0F);
                             }
                         }
                    }
                }, 1, formDuration);

                // ===== CLEANUP =====
                  AbilityScheduler.scheduleOnce(entity, () -> {
                      GuardStateHelper.clearGuardState(entity);
                      setCancelAttackSwing(entity, false);
                      if (level instanceof ServerLevel) {
                               com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking.sendToTrackingAndSelf(
                                  new com.lerdorf.kimetsunoyaibamultiplayer.network.packets.TenthFangSmokeClearPacket(
                                  entity.getUUID(), false), entity);
                      }
                      stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:beast10");
                     for (BeastBezierCurveEntity curve : curves) {
                         if (curve.isAlive()) {
                             curve.discard();
                         }
                     }
                  }, formDuration + 1);
             }
                  
         );
    }
	
	public static BreathingForm eleventhForm() {
         return new BreathingForm(
            25011,
            "Eleventh Fang: Sudden Throwing Strike",
            "The user throws both of their blades in a spinning motion at an enemy.",
            6, // 6 second cooldown
             (entity, level, formId) -> {
                boolean twoSwords = hasTwoSwords(entity);
                float damage = 15.0F;
                GuardStateHelper.setGuardState(entity, twoSwords ? 10.0F : 5.0F, formId);
                setCancelAttackSwing(entity, true);

                final int formDuration = 20;
                final int[] tick = {0};
                final List<BeastSwordProjectileEntity> thrownSwords = new ArrayList<>();
                playEntityAnimationOnLayer(entity, "biped11", formDuration, 1.0F, 3000);

                AbilityScheduler.scheduleRepeating(entity, () -> {
                    int currentTick = tick[0]++;
                    Vec3 look = getEleventhFangDirection(entity);
                    Vec3 direction = look.lengthSqr() < 1.0E-6D
                        ? GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 0.0D, 1.0D))
                        : look;

                    if (currentTick == 8) {
                        BeastSwordProjectileEntity projectile = launchBeastSword(entity, level,
                            entity.getMainHandItem(), direction, twoSwords);
                        if (projectile != null) {
                            thrownSwords.add(projectile);
                        }
                    }
                    if (currentTick == 11 && twoSwords) {
                        BeastSwordProjectileEntity projectile = launchBeastSword(entity, level,
                            entity.getOffhandItem(), direction, twoSwords);
                        if (projectile != null) {
                            thrownSwords.add(projectile);
                        }
                    }

                    if (level instanceof ServerLevel serverLevel) {
                         Vec3 trailAxis = direction.cross(GravityDirectionHelper.getLocalUp(entity));
                        if (trailAxis.lengthSqr() < 1.0E-6D) {
                            trailAxis = new Vec3(1, 0, 0);
                        } else {
                            trailAxis = trailAxis.normalize();
                        }
                        Vec3 trailPerpendicular = direction.cross(trailAxis).normalize();
                        for (BeastSwordProjectileEntity projectile : thrownSwords) {
                            if (!projectile.isAlive()) {
                                continue;
                            }
                            for (int i = 0; i < 5; i++) {
                                double angle = currentTick * 0.55D + i * Math.PI * 2.0D / 5.0D;
                                Vec3 offset = trailAxis.scale(Math.cos(angle) * 0.22D)
                                    .add(trailPerpendicular.scale(Math.sin(angle) * 0.22D));
                                Vec3 point = projectile.position().add(offset);
                                serverLevel.sendParticles(new DustParticleOptions(CYAN, 0.75F),
                                    point.x, point.y, point.z, 1, 0, 0, 0, 0);
                            }
                        }
                    }
                }, 1, formDuration);

                // ===== CLEANUP =====
                 AbilityScheduler.scheduleOnce(entity, () -> {
                     GuardStateHelper.clearGuardState(entity);
                     setCancelAttackSwing(entity, false);
                     stopEntityAnimation(entity, "kimetsunoyaibamultiplayer:biped11");
                 }, formDuration + 1);
            }
                
        );
    }
	
    public static BreathingTechnique createBeastBreathing() {
        return createBeastBreathing(3);
    }

    /** The generic enhanced Beast sword intentionally exposes only the first six forms. */
    public static BreathingTechnique createGenericBeastBreathing() {
        return new BreathingTechnique("Beast Breathing", List.of(
            firstForm(),
            secondForm(),
            thirdForm(),
            fourthForm(),
            fifthForm(),
            sixthForm()
        ), "§b", "§b");
    }

    /**
     * Inosuke progression unlocks the numbered Beast forms in groups:
     * level 1 = forms 1-5, level 2 = forms 1-8, level 3 = every form.
     */
    public static BreathingTechnique createBeastBreathing(int progressionLevel) {
        List<BreathingForm> forms = new ArrayList<>();

        forms.add(firstForm());
        forms.add(secondForm());
        forms.add(thirdForm());
        forms.add(fourthForm());
        forms.add(fifthForm());
        forms.add(sixthForm());
        forms.add(seventhForm());
        forms.add(eigthForm());
        forms.add(ninthForm());
        forms.add(tenthForm());
        forms.add(eleventhForm());

        int unlockedCount = progressionLevel <= 1 ? 5 : progressionLevel == 2 ? 8 : forms.size();
        forms = new ArrayList<>(forms.subList(0, Math.min(unlockedCount, forms.size())));
        return new BreathingTechnique("Beast Breathing", forms, "§b", "§b");
    }
}
