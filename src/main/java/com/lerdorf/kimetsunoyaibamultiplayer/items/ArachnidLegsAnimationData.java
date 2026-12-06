package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.client.animation.ArachnidMotionCore;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** Gravity-relative values consumed by the arachnid legs GeckoLib animation. */
public final class ArachnidLegsAnimationData {
    private static final String LAST_STEP_SOUND_TAG = "KnY arachnid legs last step sound";
    private static final long STEP_SOUND_INTERVAL = 7L;
    private static final double TELEPORT_DISTANCE_SQUARED = 16.0D;

    private static final Map<LivingEntity, MotionEntry> CLIENT_ENTRIES = new WeakHashMap<>();
    private static final Map<LivingEntity, MotionEntry> SERVER_ENTRIES = new WeakHashMap<>();
    private static Level clientLevel;

    private ArachnidLegsAnimationData() {
    }

    public static boolean isMoving(LivingEntity entity) {
        return physicalVelocity(entity).lengthSqr() > 0.000001D;
    }

    public static double getSpeed(LivingEntity entity) {
        return getMotion(entity).sample(0.0D).playbackRate();
    }

    public static double getForwardSpeed(LivingEntity entity) {
        return getMotion(entity).sample(0.0D).forwardSpeed();
    }

    public static double getUpSpeed(LivingEntity entity) {
        return getMotion(entity).sample(0.0D).upSpeed();
    }

    public static double getSideSpeed(LivingEntity entity) {
        return getMotion(entity).sample(0.0D).sideSpeed();
    }

    public static double getBounce(LivingEntity entity) {
        return getEntry(entity).bounceTarget;
    }

    public static double getExtend(LivingEntity entity) {
        return getEntry(entity).extendTarget;
    }

    /**
     * Returns this wearer's motion state without sampling, advancing, or
     * changing any timing information.
     */
    public static ArachnidMotionCore getMotion(LivingEntity entity) {
        return getEntry(entity).motion;
    }

    /**
     * Updates every loaded client-side wearer exactly once for the client tick.
     * The caller must skip this method while paused or without a client world.
     */
    public static void tickClient(Level level, Iterable<? extends Entity> entities) {
        if (level == null || !level.isClientSide()) {
            return;
        }

        if (clientLevel != level) {
            CLIENT_ENTRIES.clear();
            clientLevel = level;
        }

        long gameTime = level.getGameTime();
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity living) || !ArachnidLegsItem.isEquipped(living)) {
                continue;
            }

            MotionEntry entry = CLIENT_ENTRIES.computeIfAbsent(living, ignored -> new MotionEntry());
            entry.updateTargets(living, gameTime);
            entry.sampleClient(living, level, gameTime);
        }
    }

    /**
     * Returns true only when movement is supported by the ground or by a
     * climbable surface. In particular, ordinary falling never qualifies.
     */
    public static boolean shouldPlayStepSound(LivingEntity entity) {
        if (physicalVelocity(entity).lengthSqr() <= 0.000001D || !isOnStepSurface(entity)) {
            return false;
        }

        long now = entity.level().getGameTime();
        long last = entity.getPersistentData().getLong(LAST_STEP_SOUND_TAG);
        if (now - last < STEP_SOUND_INTERVAL) {
            return false;
        }

        entity.getPersistentData().putLong(LAST_STEP_SOUND_TAG, now);
        return true;
    }

    private static boolean isOnStepSurface(LivingEntity entity) {
        if (entity.onGround()) {
            return true;
        }

        if (!entity.onClimbable()) {
            return false;
        }

        if (entity.horizontalCollision) {
            return true;
        }

        // Cobwebs have no solid collision, so require upward movement there
        // to distinguish climbing from simply falling through a web.
        return isInCobweb(entity) && physicalVelocity(entity).y > 0.0D;
    }

    /**
     * Called on both logical sides for landing and target state. Motion itself
     * is sampled separately by the client tick handler.
     */
    public static void tick(LivingEntity entity) {
        Map<LivingEntity, MotionEntry> entries = entriesFor(entity);

        if (!ArachnidLegsItem.isEquipped(entity)) {
            entity.getPersistentData().remove(LAST_STEP_SOUND_TAG);
            entries.remove(entity);
            return;
        }

        MotionEntry entry = entries.computeIfAbsent(entity, ignored -> new MotionEntry());
        entry.updateTargets(entity, entity.level().getGameTime());
    }

    private static MotionEntry getEntry(LivingEntity entity) {
        return entriesFor(entity).computeIfAbsent(entity, ignored -> new MotionEntry());
    }

    private static Map<LivingEntity, MotionEntry> entriesFor(LivingEntity entity) {
        return entity.level().isClientSide() ? CLIENT_ENTRIES : SERVER_ENTRIES;
    }

    private static Vec3 physicalVelocity(LivingEntity entity) {
        return GravityDirectionHelper.worldToLocal(entity, KNYGravity.getWorldVelocity(entity));
    }

    private static Vec3 localLook(LivingEntity entity) {
        Vec3 look = GravityDirectionHelper.worldToLocal(entity, GravityDirectionHelper.getLookDirection(entity));
        Vec3 surfaceLook = new Vec3(look.x, 0.0D, look.z);
        return surfaceLook.lengthSqr() < 1.0E-6D
            ? new Vec3(0.0D, 0.0D, -1.0D)
            : surfaceLook.normalize();
    }

    private static boolean isInNarrowHallway(LivingEntity entity) {
        Vec3 look = localLook(entity);
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D));
        Vec3 side = GravityDirectionHelper.localToWorld(entity, right);
        Vec3 center = entity.position().add(up.scale(entity.getBbHeight() * 0.5D));

        return hasSolidSide(entity, center, side) && hasSolidSide(entity, center, side.scale(-1.0D));
    }

    private static boolean hasSolidSide(LivingEntity entity, Vec3 center, Vec3 side) {
        for (double height = -entity.getBbHeight() * 0.35D;
             height <= entity.getBbHeight() * 0.35D;
             height += 0.35D) {
            Vec3 sample = center.add(side.scale(entity.getBbWidth() * 0.5D + 0.12D)).add(
                GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, height, 0.0D)));
            BlockPos pos = BlockPos.containing(sample);
            BlockState state = entity.level().getBlockState(pos);
            if (!state.getCollisionShape(entity.level(), pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInCobweb(LivingEntity entity) {
        BlockPos feet = entity.blockPosition();
        for (int x = feet.getX() - 1; x <= feet.getX() + 1; x++) {
            for (int y = feet.getY(); y <= feet.getY() + 1; y++) {
                for (int z = feet.getZ() - 1; z <= feet.getZ() + 1; z++) {
                    if (entity.level().getBlockState(new BlockPos(x, y, z)).is(Blocks.COBWEB)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static final class MotionEntry {
        private final ArachnidMotionCore motion = new ArachnidMotionCore();
        private Level lastLevel;
        private long lastSampleTick = Long.MIN_VALUE;
        private boolean hasPreviousPosition;
        private double lastX;
        private double lastY;
        private double lastZ;
        private long targetTick = Long.MIN_VALUE;
        private double bounceTarget;
        private double extendTarget;
        private boolean wasAirborne;
        private double maximumFallDistance;
        private long landingTargetUntil = Long.MIN_VALUE;
        private double landingTarget;

        private void updateTargets(LivingEntity entity, long gameTime) {
            if (targetTick == gameTime) {
                return;
            }

            boolean airborne = !entity.onGround();
            if (airborne) {
                wasAirborne = true;
                maximumFallDistance = Math.max(maximumFallDistance, entity.fallDistance);
            } else {
                if (wasAirborne) {
                    double dropDistance = Math.max(maximumFallDistance, entity.fallDistance);
                    landingTarget = ArachnidMotionCore.landingPeak(dropDistance);
                    landingTargetUntil = gameTime + 3L;
                }
                wasAirborne = false;
                maximumFallDistance = 0.0D;
            }

            bounceTarget = entity.isSprinting() ? 1.0D : 0.0D;
            extendTarget = landingTargetUntil > gameTime
                ? landingTarget
                : (isInNarrowHallway(entity) ? -0.6D : 0.0D);
            targetTick = gameTime;
        }

        private void sampleClient(LivingEntity entity, Level level, long gameTime) {
            double x = entity.getX();
            double y = entity.getY();
            double z = entity.getZ();

            double dx = x - lastX;
            double dy = y - lastY;
            double dz = z - lastZ;

            boolean discontinuity = !hasPreviousPosition
                || lastLevel != level
                || lastSampleTick == Long.MIN_VALUE
                || gameTime != lastSampleTick + 1L
                || dx * dx + dy * dy + dz * dz > TELEPORT_DISTANCE_SQUARED;

            lastX = x;
            lastY = y;
            lastZ = z;
            lastLevel = level;
            lastSampleTick = gameTime;
            hasPreviousPosition = true;

            if (discontinuity) {
                motion.reset();
                return;
            }

            motion.update(dx, dy, dz, entity.yBodyRot, entity.onGround(),
                bounceTarget, extendTarget);
        }
    }
}
