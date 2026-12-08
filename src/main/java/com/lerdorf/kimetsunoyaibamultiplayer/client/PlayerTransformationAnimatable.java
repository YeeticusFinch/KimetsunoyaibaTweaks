package com.lerdorf.kimetsunoyaibamultiplayer.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GeckoLib's animatable side of a replaced player render.
 *
 * <p>This is deliberately not an Entity.  GeckoLib receives the real player
 * through {@link DataTickets#ENTITY}; this object only supplies the animation
 * cache and controller while the renderer is processing that player.</p>
 */
public final class PlayerTransformationAnimatable implements GeoAnimatable {
    private static final RawAnimation IDLE =
        RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK =
        RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation RUN =
        RawAnimation.begin().thenLoop("sprint");
    private static final RawAnimation SWIM =
        RawAnimation.begin().thenLoop("swim");
    private static final RawAnimation SIT =
        RawAnimation.begin().thenLoop("sit");
    private static final RawAnimation CROUCH =
        RawAnimation.begin().thenLoop("kneel");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private volatile AbstractClientPlayer currentPlayer;

    public void setCurrentPlayer(AbstractClientPlayer player) {
        this.currentPlayer = player;
    }

    public AbstractClientPlayer getCurrentPlayer() {
        return currentPlayer;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(
            this, "player_locomotion", 0, this::locomotionPredicate));
    }

    private PlayState locomotionPredicate(
        software.bernie.geckolib.core.animation.AnimationState<PlayerTransformationAnimatable> state) {
        Entity entity = state.getData(DataTickets.ENTITY);
        if (!(entity instanceof AbstractClientPlayer player)) {
            return PlayState.STOP;
        }

        String action = AnimationSyncHandler.getActiveAnimationName(player);
        if (action != null && !isLocomotionAnimation(action)) {
            return state.setAndContinue(RawAnimation.begin().thenPlay(action));
        }

        if (player.isSleeping() || player.isPassenger()) {
            return state.setAndContinue(SIT);
        }

        if (player.getPose() == Pose.SWIMMING && player.isInWater()) {
            return state.setAndContinue(SWIM);
        }

        if (player.isCrouching()) {
            return state.setAndContinue(CROUCH);
        }

        if (state.isMoving()) {
            return state.setAndContinue(player.isSprinting() ? RUN : WALK);
        }

        return state.setAndContinue(IDLE);
    }

    private static boolean isLocomotionAnimation(String animation) {
        return "idle".equals(animation)
            || "walk".equals(animation)
            || "sprint".equals(animation)
            || "swim".equals(animation)
            || "sit".equals(animation)
            || "kneel".equals(animation);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        AbstractClientPlayer player = currentPlayer;
        return player == null ? 0.0D : player.tickCount;
    }
}
