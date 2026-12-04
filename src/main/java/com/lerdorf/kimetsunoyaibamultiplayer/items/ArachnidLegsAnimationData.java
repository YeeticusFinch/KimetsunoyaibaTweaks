package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Gravity-relative values consumed by the arachnid legs GeckoLib animation. */
public final class ArachnidLegsAnimationData {
    private static final String EXTEND_UNTIL_TAG = "KnY arachnid legs extend until";
    private static final String WAS_AIRBORNE_TAG = "KnY arachnid legs was airborne";
    private static final String LAST_STEP_SOUND_TAG = "KnY arachnid legs last step sound";
    private static final long STEP_SOUND_INTERVAL = 7L;

    private ArachnidLegsAnimationData() {
    }

    public static boolean isMoving(LivingEntity entity) {
        return getSpeed(entity) > 0.001D;
    }

    public static double getSpeed(LivingEntity entity) {
        return localVelocity(entity).length();
    }

    public static double getForwardSpeed(LivingEntity entity) {
        Vec3 velocity = localVelocity(entity);
        Vec3 forward = localLook(entity);
        return velocity.dot(forward);
    }

    public static double getUpSpeed(LivingEntity entity) {
        return localVelocity(entity).y;
    }

    public static double getSideSpeed(LivingEntity entity) {
        Vec3 localLook = localLook(entity);
        Vec3 right = new Vec3(-localLook.z, 0.0D, localLook.x).normalize();
        return localVelocity(entity).dot(right);
    }

    public static double getBounce(LivingEntity entity) {
        return entity.isSprinting() ? 1.0D : 0.0D;
    }

    public static double getExtend(LivingEntity entity) {
        long until = entity.getPersistentData().getLong(EXTEND_UNTIL_TAG);
        long now = entity.level().getGameTime();
        if (until > now) {
            return Math.min(1.0D, (until - now) / 10.0D);
        }
        return isInNarrowHallway(entity) ? -0.6D : 0.0D;
    }

    /**
     * Returns true only when movement is supported by the ground or by a
     * climbable surface. In particular, ordinary falling never qualifies.
     */
    public static boolean shouldPlayStepSound(LivingEntity entity) {
        if (!isMoving(entity) || !isOnStepSurface(entity)) {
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
        return isInCobweb(entity) && getUpSpeed(entity) > 0.0D;
    }

    /**
     * Called on both logical sides so the landing animation is available to
     * the client copy of every rendered player.
     */
    public static void tick(LivingEntity entity) {
        if (!ArachnidLegsItem.isEquipped(entity)) {
            entity.getPersistentData().remove(EXTEND_UNTIL_TAG);
            entity.getPersistentData().remove(WAS_AIRBORNE_TAG);
            entity.getPersistentData().remove(LAST_STEP_SOUND_TAG);
            return;
        }

        boolean airborne = !entity.onGround();
        boolean wasAirborne = entity.getPersistentData().getBoolean(WAS_AIRBORNE_TAG);
        if (airborne) {
            entity.getPersistentData().putBoolean(WAS_AIRBORNE_TAG, true);
        } else {
            if (wasAirborne) {
                entity.getPersistentData().putLong(EXTEND_UNTIL_TAG, entity.level().getGameTime() + 10L);
            }
            entity.getPersistentData().putBoolean(WAS_AIRBORNE_TAG, false);
        }
    }

    private static Vec3 localVelocity(LivingEntity entity) {
        return GravityDirectionHelper.worldToLocal(entity, KNYGravity.getWorldVelocity(entity));
    }

    private static Vec3 localLook(LivingEntity entity) {
        Vec3 look = GravityDirectionHelper.worldToLocal(entity, GravityDirectionHelper.getLookDirection(entity));
        Vec3 surfaceLook = new Vec3(look.x, 0.0D, look.z);
        return surfaceLook.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, -1.0D) : surfaceLook.normalize();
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
        for (double height = -entity.getBbHeight() * 0.35D; height <= entity.getBbHeight() * 0.35D; height += 0.35D) {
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
}
