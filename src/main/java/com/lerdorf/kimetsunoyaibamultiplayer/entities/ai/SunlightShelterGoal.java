package com.lerdorf.kimetsunoyaibamultiplayer.entities.ai;

import com.lerdorf.kimetsunoyaibamultiplayer.entities.AbstractDemonEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BreathingSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.util.SunlightImmunityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;

/**
 * Moves a sunlight-sensitive demon into shade during the day and just before
 * sunrise.
 */
public class SunlightShelterGoal extends Goal {
    private static final int SEARCH_RADIUS = 16;
    private static final int SEARCH_VERTICAL_RANGE = 8;
    private static final int SEARCH_ATTEMPTS = 12;
    private static final double MOVE_SPEED = 1.15D;

    private final PathfinderMob mob;
    private final BooleanSupplier shouldAvoidSunlight;
    private Vec3 shelterPosition;
    private int searchCooldown;

    public SunlightShelterGoal(AbstractDemonEntity demon) {
        this(demon, demon::shouldAvoidSunlight);
    }

    public SunlightShelterGoal(BreathingSlayerEntity slayer) {
        this(slayer, () -> slayer.isDemonized()
            && !SunlightImmunityHelper.hasSunlightImmunity(slayer));
    }

    private SunlightShelterGoal(PathfinderMob mob, BooleanSupplier shouldAvoidSunlight) {
        this.mob = mob;
        this.shouldAvoidSunlight = shouldAvoidSunlight;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (searchCooldown > 0) {
            searchCooldown--;
            return false;
        }
        if (mob.level().isClientSide
            || !shouldAvoidSunlight.getAsBoolean()
            || !SunlightImmunityHelper.isSunlightThreatened(mob)) {
            return false;
        }

        searchCooldown = 10;
        shelterPosition = findShelter();
        return shelterPosition != null;
    }

    @Override
    public boolean canContinueToUse() {
        return shelterPosition != null
            && !mob.getNavigation().isDone()
            && shouldAvoidSunlight.getAsBoolean()
            && SunlightImmunityHelper.isSunlightThreatened(mob);
    }

    @Override
    public void start() {
        if (shelterPosition != null) {
            mob.getNavigation().moveTo(
                shelterPosition.x,
                shelterPosition.y,
                shelterPosition.z,
                MOVE_SPEED
            );
        }
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        shelterPosition = null;
    }

    private Vec3 findShelter() {
        for (int attempt = 0; attempt < SEARCH_ATTEMPTS; attempt++) {
            Vec3 candidate = LandRandomPos.getPos(
                mob,
                SEARCH_RADIUS,
                SEARCH_VERTICAL_RANGE
            );
            if (candidate == null) {
                continue;
            }

            BlockPos blockPos = BlockPos.containing(candidate);
            if (SunlightImmunityHelper.isSkyExposedAt(mob.level(), blockPos)) {
                continue;
            }

            Path path = mob.getNavigation().createPath(blockPos, 0);
            if (path != null && !path.isDone()) {
                return candidate;
            }
        }
        return null;
    }
}
