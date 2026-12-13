package com.lerdorf.kimetsunoyaibamultiplayer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.model.GeoModel;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Shared GeckoLib model for all player transformations.  Only the model and
 * texture resources vary; the animation resource and skeleton are shared.
 */
public final class PlayerTransformationGeoModel
    extends GeoModel<PlayerTransformationAnimatable> {
    private static final int[] BIOKINESES_FRAGMENT_GROUP_COUNTS =
        {136, 136, 112, 112, 112, 112};
    private static final ResourceLocation BASE_BIPED_ANIMATION =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaiba", "animations/biped.animation.json");
    private static final ResourceLocation MOD_BIPED_ANIMATION =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "animations/biped.animation.json");
    private static final ResourceLocation PLAYER_ANIMATION =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "animations/player.animation.json");
    private static final ResourceLocation SHREDDED_MODEL =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "geo/biped_shredded.geo.json");
    private static final ResourceLocation SHREDDED_ANIMATION =
        ResourceLocation.fromNamespaceAndPath(
            "kimetsunoyaibamultiplayer", "animations/biped_shredded.animation.json");

    @Override
    public ResourceLocation getModelResource(PlayerTransformationAnimatable animatable) {
        AbstractClientPlayer player = animatable.getCurrentPlayer();
        if (PlayerTransformationRenderer.isBiokinesesEmergency(player)) {
            return SHREDDED_MODEL;
        }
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
        return PlayerTransformationRenderer.getTransformationTexture(
            player, appearance, PlayerTransformationRenderer.getSkinIndex(player));
    }

    @Override
    public ResourceLocation getAnimationResource(PlayerTransformationAnimatable animatable) {
        return PlayerTransformationRenderer.isBiokinesesEmergency(animatable.getCurrentPlayer())
            ? SHREDDED_ANIMATION : BASE_BIPED_ANIMATION;
    }

    @Override
    public ResourceLocation[] getAnimationResourceFallbacks(
        PlayerTransformationAnimatable animatable) {
        return new ResourceLocation[] {MOD_BIPED_ANIMATION, PLAYER_ANIMATION};
    }

    @Override
    public void setCustomAnimations(PlayerTransformationAnimatable animatable,
                                     long instanceId,
                                     AnimationState<PlayerTransformationAnimatable> state) {
        Entity entity = state.getData(DataTickets.ENTITY);

        super.setCustomAnimations(animatable, instanceId, state);

        if (!(entity instanceof AbstractClientPlayer player)) {
            return;
        }

        float partialTick = state.getPartialTick();
        String[] fragmentGroups = {
            "head", "torso", "right_arm", "left_arm", "right_leg", "left_leg"
        };
        for (int groupIndex = 0; groupIndex < fragmentGroups.length; groupIndex++) {
            String group = fragmentGroups[groupIndex];
            for (int number = 1; number <= BIOKINESES_FRAGMENT_GROUP_COUNTS[groupIndex]; number++) {
                String boneName = group + "_bb_main_" + String.format("%03d", number);
                CoreGeoBone fragment = getAnimationProcessor().getBone(boneName);
                if (fragment != null) {
                    fragment.setHidden(
                        PlayerTransformationRenderer.isBiokinesesEmergency(player)
                            && PlayerTransformationRenderer.isBiokinesesFragmentDestroyed(
                                player, boneName));
                }
            }
        }
        CoreGeoBone head = getAnimationProcessor().getBone("head");
        boolean authoredHeadPose = player.isSleeping();
        if (head != null && !authoredHeadPose) {
            float pitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
            float yaw = Mth.wrapDegrees(
                Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot)
                    - Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot));
            applyHeadLookRelativeToParent(head, pitch, yaw);
        }

    }

    private void applyHeadLookRelativeToParent(
        CoreGeoBone head, float pitchDegrees, float yawDegrees) {
        Quaternionf desiredWorldRotation = new Quaternionf().rotateXYZ(
            -pitchDegrees * Mth.DEG_TO_RAD,
            -yawDegrees * Mth.DEG_TO_RAD,
            0.0F);

        CoreGeoBone body = getAnimationProcessor().getBone("body");
        if (body != null) {
            Quaternionf parentRotation = new Quaternionf().rotateXYZ(
                body.getRotX(), body.getRotY(), body.getRotZ());
            desiredWorldRotation = parentRotation.conjugate().mul(desiredWorldRotation);
        }

        Vector3f localEuler = desiredWorldRotation.getEulerAnglesXYZ(new Vector3f());
        head.setRotX(localEuler.x);
        head.setRotY(localEuler.y);
        head.setRotZ(localEuler.z);
    }

    /**
     * Supplies the player-specific values used by player.animation.json.
     *
     * <p>This must run from GeckoLib's Molang phase rather than from
     * setCustomAnimations. The JSON uses explicit {@code variable.} and
     * {@code query.} namespaces, so those namespaces are included in every
     * registration.</p>
     */
    @Override
    public void applyMolangQueries(PlayerTransformationAnimatable animatable,
                                   double animTime) {
        super.applyMolangQueries(animatable, animTime);

        AbstractClientPlayer player = animatable.getCurrentPlayer();
        if (player == null) {
            return;
        }

        float partialTick = Minecraft.getInstance().getFrameTime();
        MolangParser parser = MolangParser.INSTANCE;

        float attackTime = player.getAttackAnim(partialTick);
        float limbSwing = player.walkAnimation.position(partialTick);
        float limbSwingAmount = Mth.clamp(
            Math.abs(player.walkAnimation.speed(partialTick)), 0.0F, 1.0F);
        double tcos0 = Math.toDegrees(
            Mth.cos(limbSwing * 0.6662F) * limbSwingAmount);
        double crawlPhase = Mth.sin(
            limbSwing * 0.6662F) * limbSwingAmount;

        boolean crawling = player.getPose() == Pose.SWIMMING
            && !player.isInWater();
        double swimAmount = player.getSwimAmount(partialTick);
        double swimPhase = Mth.cos(
            (player.tickCount + partialTick) * 0.34F);
        float lookPitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
        double swimPitch = 90.0D + lookPitch;
        double swimY = Mth.sin(lookPitch * Mth.DEG_TO_RAD) * 17.0D + 5.0D;
        double swimZ = Mth.cos(lookPitch * Mth.DEG_TO_RAD) * 17.0D;

        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        boolean holdingRight = rightHanded
            ? !player.getMainHandItem().isEmpty()
            : !player.getOffhandItem().isEmpty();
        boolean holdingLeft = rightHanded
            ? !player.getOffhandItem().isEmpty()
            : !player.getMainHandItem().isEmpty();

        double useProgress = 0.0D;
        if (player.isUsingItem()) {
            int duration = player.getUseItem().getUseDuration();
            if (duration > 0) {
                useProgress = Mth.clamp(
                    (duration - player.getUseItemRemainingTicks()) / (double) duration,
                    0.0D, 1.0D);
            }
        }
        double normalizedUseProgress = useProgress;
        boolean usingLeftHand = player.isUsingItem()
            && player.getUsedItemHand()
                == net.minecraft.world.InteractionHand.OFF_HAND;
        double useSwing = player.isUsingItem()
            ? Mth.sin((player.tickCount + partialTick) * 0.45F)
            : 0.0D;

        double attackTorsoRotation = Math.toDegrees(
            Mth.sin(Mth.sqrt(attackTime) * Mth.TWO_PI) * 0.2F);

        parser.setValue("variable.tcos0", () -> tcos0);
        parser.setValue("variable.attack_time", () -> (double) attackTime);
        parser.setValue("variable.attack_torso_rot_y",
            () -> attackTorsoRotation);
        parser.setValue("variable.crawl_amount",
            () -> crawling ? 1.0D : 0.0D);
        parser.setValue("variable.crawl_phase", () -> crawlPhase);
        parser.setValue("variable.swim_amount", () -> swimAmount);
        parser.setValue("variable.swim_phase", () -> swimPhase);
        parser.setValue("variable.swim_pitch", () -> swimPitch);
        parser.setValue("variable.swim_y_offset", () -> swimY);
        parser.setValue("variable.swim_z_offset", () -> swimZ);
        parser.setValue("variable.riding_y_offset", () -> 0.0D);
        parser.setValue("variable.sleep_rotation", () -> 0.0D);
        parser.setValue("variable.torso_y_rotation", () -> 0.0D);
        parser.setValue("variable.modified_distance_moved",
            () -> (double) limbSwing);
        parser.setValue("variable.is_holding_left",
            () -> holdingLeft ? 1.0D : 0.0D);
        parser.setValue("variable.is_holding_right",
            () -> holdingRight ? 1.0D : 0.0D);
        parser.setValue("variable.item_use_normalized",
            () -> normalizedUseProgress);
        parser.setValue("variable.is_using_left",
            () -> usingLeftHand ? 1.0D : 0.0D);
        parser.setValue("variable.is_using_right",
            () -> usingLeftHand ? 0.0D : 1.0D);
        parser.setValue("variable.item_use_swing", () -> useSwing);

        parser.setValue("query.is_sneaking",
            () -> player.isCrouching() ? 1.0D : 0.0D);
        parser.setValue("query.is_swimming",
            () -> player.getPose() == Pose.SWIMMING ? 1.0D : 0.0D);
        parser.setValue("query.target_x_rotation",
            () -> (double) lookPitch);
        parser.setValue("query.target_y_rotation",
            () -> (double) Mth.wrapDegrees(
                Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot)
                    - Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot)));
    }

    private static TransformationAppearance appearance(AbstractClientPlayer player) {
        return player == null ? null
            : TransformationAppearanceRegistry.get(
                PlayerTransformationRenderer.getAppearanceId(player));
    }
}
