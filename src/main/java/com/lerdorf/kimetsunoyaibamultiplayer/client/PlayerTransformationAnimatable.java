package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.UseAnim;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.SwordParticleMapping;
import com.lerdorf.kimetsunoyaibamultiplayer.util.TrainingSwordHelper;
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
    private static final RawAnimation PLAYER_ATTACK =
        RawAnimation.begin().thenLoop("animation.player.attack.rotations");
    private static final RawAnimation PLAYER_BOB =
        RawAnimation.begin().thenLoop("animation.player.bob.stationary");
    private static final RawAnimation PLAYER_HOLDING =
        RawAnimation.begin().thenLoop("animation.player.holding");
    private static final RawAnimation PLAYER_MOVE_ARMS =
        RawAnimation.begin().thenLoop("animation.player.move.arms");
    private static final RawAnimation PLAYER_MOVE_LEGS =
        RawAnimation.begin().thenLoop("animation.player.move.legs");
    private static final RawAnimation PLAYER_STATIONARY_LEGS =
        RawAnimation.begin().thenLoop("animation.player.move.legs.stationary");
    private static final RawAnimation PLAYER_SWIM_LEGS =
        RawAnimation.begin().thenLoop("animation.player.swim.legs");
    private static final RawAnimation PLAYER_CRAWL_ARMS =
        RawAnimation.begin().thenLoop("animation.player.crawl.arms");
    private static final RawAnimation PLAYER_SWIM_ARMS =
        RawAnimation.begin().thenLoop("animation.player.swim.arms");
    private static final RawAnimation PLAYER_CRAWL_LEGS =
        RawAnimation.begin().thenLoop("animation.player.crawl.legs");
    private static final RawAnimation PLAYER_CRAWL_LEGS_STATIONARY =
        RawAnimation.begin().thenLoop("animation.player.crawl.legs.stationary");
    private static final RawAnimation PLAYER_GLIDE =
        RawAnimation.begin().thenLoop("animation.player.glide");
    private static final RawAnimation PLAYER_SLEEPING =
        RawAnimation.begin().thenLoop("animation.player.sleeping");
    private static final RawAnimation PLAYER_SNEAKING =
        RawAnimation.begin().thenLoop("animation.player.sneaking");
    private static final RawAnimation PLAYER_RIDING_BODY =
        RawAnimation.begin().thenLoop("animation.player.riding.body");
    private static final RawAnimation PLAYER_RIDING_ARMS =
        RawAnimation.begin().thenLoop("animation.player.riding.arms");
    private static final RawAnimation PLAYER_RIDING_LEGS =
        RawAnimation.begin().thenLoop("animation.player.riding.legs");
    private static final RawAnimation PLAYER_SHIELD_MAIN =
        RawAnimation.begin().thenLoop("animation.player.shield_block_main_hand");
    private static final RawAnimation PLAYER_SHIELD_OFF =
        RawAnimation.begin().thenLoop("animation.player.shield_block_off_hand");
    private static final RawAnimation PLAYER_BOW =
        RawAnimation.begin().thenLoop("animation.player.bow_equipped");
    private static final RawAnimation PLAYER_CROSSBOW_EQUIPPED =
        RawAnimation.begin().thenLoop("animation.player.crossbow_equipped");
    private static final RawAnimation PLAYER_CROSSBOW_HOLD =
        RawAnimation.begin().thenLoop("animation.player.crossbow_hold");
    private static final RawAnimation PLAYER_USE =
        RawAnimation.begin().thenLoop("animation.player.use");
    private static final RawAnimation PLAYER_SNEAKING_LEGS =
        RawAnimation.begin().thenLoop("animation.player.sneaking.legs");
    private static final RawAnimation PLAYER_SPRINT =
        RawAnimation.begin().thenLoop("sprint");
    private static final RawAnimation PLAYER_SPRINT_NOOB =
        RawAnimation.begin().thenLoop("sprint_noob");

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
            this, "player_pose", 0, this::playerPosePredicate));
        controllers.add(new AnimationController<>(
            this, "player_arms", 0, this::playerArmsPredicate));
        controllers.add(new AnimationController<>(
            this, "player_legs", 0, this::playerLegsPredicate));
        controllers.add(new AnimationController<>(
            this, "mod_action", 0, this::modActionPredicate));
    }

    private PlayState playerPosePredicate(
        software.bernie.geckolib.core.animation.AnimationState<PlayerTransformationAnimatable> state) {
        Entity entity = state.getData(DataTickets.ENTITY);
        if (!(entity instanceof AbstractClientPlayer player)) {
            return PlayState.STOP;
        }

        if (PlayerTransformationRenderer.isBiokinesesEmergency(player)
            || hasAbilityAnimation(player)) {
            return PlayState.STOP;
        }

        if (isNichirinSprint(player)) {
            return state.setAndContinue(
                TrainingSwordHelper.isTrainingSword(player.getMainHandItem())
                    ? PLAYER_SPRINT_NOOB : PLAYER_SPRINT);
        }

        if (player.isSleeping()) {
            return state.setAndContinue(PLAYER_SLEEPING);
        }

        if (player.isPassenger()) {
            return state.setAndContinue(PLAYER_RIDING_BODY);
        }

        if (player.isFallFlying()) {
            return state.setAndContinue(PLAYER_GLIDE);
        }

        if (player.getPose() == Pose.SWIMMING) {
            // PlayerRenderer.setupRotations is reproduced by the replacement
            // renderer. This controller is intentionally bone-only.
            return PlayState.STOP;
        }

        if (player.isCrouching()) {
            return state.setAndContinue(PLAYER_SNEAKING);
        }

        return PlayState.STOP;
    }

    private PlayState playerArmsPredicate(
        software.bernie.geckolib.core.animation.AnimationState<PlayerTransformationAnimatable> state) {
        Entity entity = state.getData(DataTickets.ENTITY);
        if (!(entity instanceof AbstractClientPlayer player)
            || PlayerTransformationRenderer.isBiokinesesEmergency(player)
            || hasAbilityAnimation(player)) {
            return PlayState.STOP;
        }

        if (player.isPassenger()) {
            return state.setAndContinue(PLAYER_RIDING_ARMS);
        }

        if (player.isSleeping() || player.isFallFlying()
            || player.isCrouching()
            || isNichirinSprint(player)) {
            return PlayState.STOP;
        }

        if (player.getPose() == Pose.SWIMMING) {
            if (player.isInWater()) {
                return state.setAndContinue(PLAYER_SWIM_ARMS);
            }
            return isMoving(player)
                ? state.setAndContinue(PLAYER_CRAWL_ARMS)
                : PlayState.STOP;
        }

        if (player.getAttackAnim(state.getPartialTick()) > 0.0F) {
            return state.setAndContinue(PLAYER_ATTACK);
        }

        if (player.getUseItem().getItem() instanceof ShieldItem
            && player.isUsingItem()) {
            return state.setAndContinue(
                player.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND
                    ? PLAYER_SHIELD_OFF : PLAYER_SHIELD_MAIN);
        }

        if (player.isUsingItem()) {
            UseAnim useAnimation = player.getUseItem().getUseAnimation();
            if (useAnimation == UseAnim.BOW) {
                return state.setAndContinue(PLAYER_BOW);
            }
            if (useAnimation == UseAnim.CROSSBOW) {
                return state.setAndContinue(
                    CrossbowItem.isCharged(player.getUseItem())
                        ? PLAYER_CROSSBOW_HOLD : PLAYER_CROSSBOW_EQUIPPED);
            }
            if (useAnimation == UseAnim.EAT
                || useAnimation == UseAnim.DRINK
                || useAnimation == UseAnim.BLOCK
                || useAnimation == UseAnim.SPEAR
                || useAnimation == UseAnim.BRUSH
                || useAnimation == UseAnim.SPYGLASS
                || useAnimation == UseAnim.TOOT_HORN) {
                return state.setAndContinue(PLAYER_USE);
            }
            // Some modded block and item interactions report UseAnim.NONE.
            // They still use the vanilla third-person use/swing pose.
            return state.setAndContinue(PLAYER_USE);
        }

        if (isMoving(player)) {
            return state.setAndContinue(PLAYER_MOVE_ARMS);
        }

        if (!player.getMainHandItem().isEmpty()
            || !player.getOffhandItem().isEmpty()) {
            return state.setAndContinue(PLAYER_HOLDING);
        }

        return state.setAndContinue(PLAYER_BOB);
    }

    private PlayState playerLegsPredicate(
        software.bernie.geckolib.core.animation.AnimationState<PlayerTransformationAnimatable> state) {
        Entity entity = state.getData(DataTickets.ENTITY);
        if (!(entity instanceof AbstractClientPlayer player)
            || PlayerTransformationRenderer.isBiokinesesEmergency(player)
            || hasAbilityAnimation(player)) {
            return PlayState.STOP;
        }

        if (player.isPassenger()) {
            return state.setAndContinue(PLAYER_RIDING_LEGS);
        }

        if (player.getPose() == Pose.SWIMMING) {
            if (player.isInWater()) {
                return state.setAndContinue(PLAYER_SWIM_LEGS);
            }
            return state.setAndContinue(
                isMoving(player)
                    ? PLAYER_CRAWL_LEGS : PLAYER_CRAWL_LEGS_STATIONARY);
        }

        if (player.isSleeping() || player.isFallFlying()
            || isNichirinSprint(player)) {
            return PlayState.STOP;
        }

        if (player.isCrouching()) {
            return state.setAndContinue(PLAYER_SNEAKING_LEGS);
        }

        return isMoving(player)
            ? state.setAndContinue(PLAYER_MOVE_LEGS)
            : state.setAndContinue(PLAYER_STATIONARY_LEGS);
    }

    private PlayState modActionPredicate(
        software.bernie.geckolib.core.animation.AnimationState<PlayerTransformationAnimatable> state) {
        Entity entity = state.getData(DataTickets.ENTITY);
        if (!(entity instanceof AbstractClientPlayer player)) {
            return PlayState.STOP;
        }

        if (PlayerTransformationRenderer.isBiokinesesEmergency(player)) {
            return switch (PlayerTransformationRenderer.getBiokinesesEmergencyPhase(player)) {
                case 0 -> state.setAndContinue(RawAnimation.begin().thenPlay("explode"));
                case 1 -> state.setAndContinue(RawAnimation.begin().thenLoop("exploded"));
                case 2 -> state.setAndContinue(RawAnimation.begin().thenPlay("reform"));
                default -> PlayState.STOP;
            };
        }

        String action = AnimationSyncHandler.getActiveAnimationName(player);
        if (action == null || isLocomotionAnimation(action)) {
            return PlayState.STOP;
        }

        return state.setAndContinue(RawAnimation.begin().thenPlay(action));
    }

    private static boolean hasAbilityAnimation(AbstractClientPlayer player) {
        String action = AnimationSyncHandler.getActiveAnimationName(player);
        return (action != null && !isLocomotionAnimation(action))
            || (action == null
                && AnimationSyncHandler.hasActiveAbilityAnimation(player));
    }

    private static boolean isMoving(AbstractClientPlayer player) {
        return player.getDeltaMovement().horizontalDistanceSqr() > 0.001D
            || (player.getX() - player.xo) * (player.getX() - player.xo)
                + (player.getZ() - player.zo) * (player.getZ() - player.zo)
                > 0.000001D
            || Math.abs(player.xxa) > 0.001F
            || Math.abs(player.zza) > 0.001F
            || Math.abs(player.walkDist - player.walkDistO) > 0.001F;
    }

    static boolean isNichirinSprint(AbstractClientPlayer player) {
        return Config.enableNichirinSprintAnimation
            && player.isSprinting()
            && SwordParticleMapping.isKimetsunoyaibaSword(player.getMainHandItem());
    }

    private static boolean isLocomotionAnimation(String animation) {
        return "idle".equals(animation)
            || "walk".equals(animation)
            || "sprint".equals(animation)
            || "swim".equals(animation)
            || "sit".equals(animation)
            || "kneel".equals(animation)
            || animation.startsWith("idle_")
            || animation.startsWith("walk_")
            || animation.startsWith("sprint_")
            || animation.startsWith("swim_");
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
