package com.lerdorf.kimetsunoyaibamultiplayer.entities.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Keeps a mob at a preferred ranged-combat distance instead of closing for
 * melee. The mob advances when its target is too far away and backs away when
 * the target gets too close.
 */
public class RangedDistanceGoal extends Goal {
    private final PathfinderMob mob;
    private final double speedModifier;
    private final double preferredDistance;
    private final double minimumDistance;
    private final double maximumDistance;

    public RangedDistanceGoal(PathfinderMob mob, double speedModifier, double preferredDistance) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.preferredDistance = preferredDistance;
        this.minimumDistance = Math.max(1.0D, preferredDistance - 2.0D);
        this.maximumDistance = preferredDistance + 2.0D;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive() && !target.isSpectator();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) {
            mob.getNavigation().stop();
            return;
        }

        faceTarget(target);

        double distance = mob.distanceTo(target);
        if (distance < minimumDistance) {
            Vec3 away = mob.position().subtract(target.position());
            away = new Vec3(away.x, 0.0D, away.z);
            if (away.lengthSqr() < 1.0E-6D) {
                away = new Vec3(
                    Mth.cos(mob.getYRot() * ((float) Math.PI / 180.0F)),
                    0.0D,
                    Mth.sin(mob.getYRot() * ((float) Math.PI / 180.0F))
                );
            } else {
                away = away.normalize();
            }

            Vec3 retreat = mob.position().add(away.scale(preferredDistance - distance + 3.0D));
            mob.getNavigation().moveTo(retreat.x, retreat.y, retreat.z, speedModifier);
        } else if (distance > maximumDistance) {
            mob.getNavigation().moveTo(target, speedModifier);
        } else {
            mob.getNavigation().stop();
            mob.setDeltaMovement(0.0D, mob.getDeltaMovement().y, 0.0D);
        }
    }

    private void faceTarget(LivingEntity target) {
        Vec3 look = target.getEyePosition().subtract(mob.getEyePosition());
        double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
        float yaw = (float) (Mth.atan2(look.z, look.x) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Mth.atan2(look.y, horizontal) * 180.0D / Math.PI);
        mob.setYRot(yaw);
        mob.setXRot(pitch);
        mob.setYHeadRot(yaw);
        mob.yBodyRot = yaw;
        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
    }
}
