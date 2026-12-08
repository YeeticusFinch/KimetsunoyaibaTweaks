package com.lerdorf.kimetsunoyaibamultiplayer.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.model.GeoModel;

/**
 * Shared GeckoLib model for all player transformations.  Only the model and
 * texture resources vary; the animation resource and skeleton are shared.
 */
public final class PlayerTransformationGeoModel
    extends GeoModel<PlayerTransformationAnimatable> {
    private static final ResourceLocation ANIMATION =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "animations/biped.animation.json");

    @Override
    public ResourceLocation getModelResource(PlayerTransformationAnimatable animatable) {
        AbstractClientPlayer player = animatable.getCurrentPlayer();
        TransformationAppearance appearance = appearance(player);
        return appearance == null
            ? ResourceLocation.fromNamespaceAndPath(
                "kimetsunoyaibamultiplayer", "geo/biped.geo.json")
            : appearance.modelForSkin(PlayerTransformationRenderer.getSkinIndex(player));
    }

    @Override
    public ResourceLocation getTextureResource(PlayerTransformationAnimatable animatable) {
        AbstractClientPlayer player = animatable.getCurrentPlayer();
        TransformationAppearance appearance = appearance(player);
        ResourceLocation texture = appearance == null
            ? null
            : appearance.textureForSkin(PlayerTransformationRenderer.getSkinIndex(player));
        return texture == null
            ? ResourceLocation.fromNamespaceAndPath(
                "kimetsunoyaibamultiplayer", "textures/entity/mob_slayer_1.png")
            : texture;
    }

    @Override
    public ResourceLocation getAnimationResource(PlayerTransformationAnimatable animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(PlayerTransformationAnimatable animatable,
                                    long instanceId,
                                    AnimationState<PlayerTransformationAnimatable> state) {
        super.setCustomAnimations(animatable, instanceId, state);

        Entity entity = state.getData(DataTickets.ENTITY);
        if (!(entity instanceof AbstractClientPlayer player)) {
            return;
        }

        float partialTick = state.getPartialTick();
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        if (head != null) {
            float pitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
            head.setRotX(pitch * Mth.DEG_TO_RAD);
            head.setRotY(Mth.wrapDegrees(
                Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot)
                    - Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot))
                * Mth.DEG_TO_RAD);
        }

        // PlayerAnimator/ability animations own the arm bones while active.
        if (AnimationSyncHandler.hasActiveAbilityAnimation(player)) {
            return;
        }

        // Vanilla's attack progress covers punching, mining, ordinary item
        // attacks, attack speed changes, and either hand.
        float swing = player.getAttackAnim(partialTick);
        if (swing > 0.0F) {
            boolean rightArm = player.getMainArm() == HumanoidArm.RIGHT;
            if (player.swingingArm == InteractionHand.OFF_HAND) {
                rightArm = !rightArm;
            }

            CoreGeoBone arm = getAnimationProcessor().getBone(
                rightArm ? "right_arm" : "left_arm");
            if (arm != null) {
                arm.setRotX(arm.getRotX() - Mth.sin(swing * Mth.PI) * 1.4F);
            }
        }

        // The shared animation file contains swim/walk/sprint/idle/sit
        // animations. These small procedural additions cover vanilla poses
        // that do not have a dedicated authored clip.
        if (!player.onGround() && !player.isFallFlying()
            && player.getPose() != net.minecraft.world.entity.Pose.SWIMMING) {
            rotateBone("right_arm", -0.25F);
            rotateBone("left_arm", -0.25F);
        }
    }

    private void rotateBone(String name, float amount) {
        CoreGeoBone bone = getAnimationProcessor().getBone(name);
        if (bone != null) {
            bone.setRotX(bone.getRotX() + amount);
        }
    }

    private static TransformationAppearance appearance(AbstractClientPlayer player) {
        return player == null ? null
            : TransformationAppearanceRegistry.get(
                PlayerTransformationRenderer.getAppearanceId(player));
    }
}
