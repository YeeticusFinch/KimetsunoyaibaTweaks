package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.client.models.BallOfGenocideModel;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BallOfGenocideEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.engine.RotationUtil;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Renderer that applies the server-authoritative ball quaternion. */
public final class BallOfGenocideRenderer extends GeoEntityRenderer<BallOfGenocideEntity> {
    public BallOfGenocideRenderer(EntityRendererProvider.Context context) {
        super(context, new BallOfGenocideModel());
        shadowRadius = 0.0F;
    }

    @Override
    public RenderType getRenderType(BallOfGenocideEntity animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    public int getPackedOverlay(BallOfGenocideEntity animatable, float u, float partialTick) {
        return OverlayTexture.NO_OVERLAY;
    }

    @Override
    protected void applyRotations(BallOfGenocideEntity animatable, PoseStack poseStack,
                                  float ageInTicks, float rotationYaw, float partialTick) {
        Vec3 up = animatable.getGravityUp();
        Direction gravity = Direction.getNearest(-up.x, -up.y, -up.z);
        poseStack.translate(up.x * BallOfGenocideEntity.RADIUS,
            up.y * BallOfGenocideEntity.RADIUS,
            up.z * BallOfGenocideEntity.RADIUS);

        /*
         * The server roll is accumulated around world-space axes. GeckoLib's
         * model, however, is authored with +Y as its local up axis. Apply the
         * gravity basis before the roll so the entire globe (including its
         * tentacles) is oriented with the owner's surface. The camera
         * quaternion is the local-model-to-world transform used by the
         * gravity renderer; using the world quaternion here would invert the
         * sideways basis.
         */
        Quaternionf modelToWorld = new Quaternionf(animatable.getInterpolatedRotation(partialTick))
            .mul(RotationUtil.getCameraRotationQuaternion(gravity));
        poseStack.mulPose(modelToWorld);
        // The inverse pivot is still in the model's authored (+Y) basis.
        poseStack.translate(0.0D, -BallOfGenocideEntity.RADIUS, 0.0D);
    }

    @Override
    public void preRender(PoseStack poseStack, BallOfGenocideEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, float red, float green,
                          float blue, float alpha) {
        boolean firstPersonOwner = false;
        if (Minecraft.getInstance().cameraEntity instanceof Player cameraPlayer
            && Minecraft.getInstance().options.getCameraType().isFirstPerson()
            && animatable.getOwner() != null
            && animatable.getOwner().getUUID().equals(cameraPlayer.getUUID())) {
            firstPersonOwner = true;
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
            partialTick, packedLight, packedOverlay, red, green, blue,
            firstPersonOwner ? 0.4F : alpha);
    }
}
