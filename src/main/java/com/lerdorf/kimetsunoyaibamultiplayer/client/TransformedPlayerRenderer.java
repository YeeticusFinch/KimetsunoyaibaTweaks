package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.client.GeoEquipmentLayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.client.GeoSwordDisplayLayer;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

/**
 * GeckoLib renderer for the real player entity.
 *
 * <p>GeoReplacedEntityRenderer requires a non-entity animatable, so the
 * wrapper carries only GeckoLib state while {@code currentEntity} remains the
 * actual Minecraft player supplied by the dispatcher.</p>
 */
public final class TransformedPlayerRenderer
    extends GeoReplacedEntityRenderer<AbstractClientPlayer, PlayerTransformationAnimatable> {
    private final PlayerTransformationAnimatable animatable;

    public TransformedPlayerRenderer(EntityRendererProvider.Context context) {
        this(context, new PlayerTransformationAnimatable());
    }

    private TransformedPlayerRenderer(EntityRendererProvider.Context context,
                                      PlayerTransformationAnimatable animatable) {
        super(context, new PlayerTransformationGeoModel(), animatable);
        this.animatable = animatable;
        this.shadowRadius = 0.5F;
        this.addRenderLayer(new PlayerTransformationArmorLayer(this));
        this.addRenderLayer(new GeoEquipmentLayer<>(this));
        this.addRenderLayer(new GeoSwordDisplayLayer<>(this));
        this.addRenderLayer(
            new com.lerdorf.kimetsunoyaibamultiplayer.entities.client.SkinLayersGeoLayer<>(
                this));
    }

    @Override
    public void render(AbstractClientPlayer player, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        animatable.setCurrentPlayer(player);
        EntityRenderContext.setCurrentEntity(player);
        float previousShadowRadius = this.shadowRadius;

        TransformationAppearance appearance = TransformationAppearanceRegistry.get(
            PlayerTransformationRenderer.getAppearanceId(player));
        boolean emergency = PlayerTransformationRenderer.isBiokinesesEmergency(player);
        if (emergency) {
            this.scaleWidth = 1.0F;
            this.scaleHeight = 1.0F;
            this.shadowRadius = 0.0F;
        } else if (appearance != null) {
            float scale = appearance.scaleForSkin(
                PlayerTransformationRenderer.getSkinIndex(player));
            this.scaleWidth = scale;
            this.scaleHeight = scale;
            this.shadowRadius = 0.5F;
        } else {
            this.scaleWidth = 1.0F;
            this.scaleHeight = 1.0F;
            this.shadowRadius = 0.5F;
        }

        try {
            super.render(player, entityYaw, partialTick, poseStack, buffers, packedLight);
        } finally {
            this.shadowRadius = previousShadowRadius;
            EntityRenderContext.clearCurrentEntity();
            animatable.setCurrentPlayer(null);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractClientPlayer player) {
        TransformationAppearance appearance = TransformationAppearanceRegistry.get(
            PlayerTransformationRenderer.getAppearanceId(player));
        return appearance == null
            ? super.getTextureLocation(player)
            : PlayerTransformationRenderer.getTransformationTexture(
                player, appearance, PlayerTransformationRenderer.getSkinIndex(player));
    }

    @Override
    public Vec3 getRenderOffset(AbstractClientPlayer player, float partialTick) {
        Vec3 offset = player.isCrouching()
            ? new Vec3(0.0, -0.125, 0.0)
            : super.getRenderOffset(player, partialTick);
        return offset.add(PlayerTransformationRenderer
            .getBiokinesesEmergencyRenderOffset(player, partialTick));
    }

    /**
     * GeoReplacedEntityRenderer has no PlayerRenderer.setupRotations override.
     * Preserve vanilla's swim/crawl root transform here; the Gecko animation
     * controllers then only animate the limbs.
     */
    @Override
    protected void applyRotations(PlayerTransformationAnimatable animatable,
                                  PoseStack poseStack,
                                  float ageInTicks,
                                  float rotationYaw,
                                  float partialTick) {
        AbstractClientPlayer player = animatable.getCurrentPlayer();
        if (player == null) {
            super.applyRotations(animatable, poseStack, ageInTicks,
                rotationYaw, partialTick);
            return;
        }

        float swimAmount = player.getSwimAmount(partialTick);
        if (player.isFallFlying() || swimAmount <= 0.0F) {
            super.applyRotations(animatable, poseStack, ageInTicks,
                rotationYaw, partialTick);
            return;
        }

        super.applyRotations(animatable, poseStack, ageInTicks,
            rotationYaw, partialTick);
        float viewXRot = player.getViewXRot(partialTick);
        float swimRotation = player.isInWater() ? -90.0F - viewXRot : -90.0F;
        poseStack.mulPose(Axis.XP.rotationDegrees(
            Mth.lerp(swimAmount, 0.0F, swimRotation)));

        if (player.isVisuallySwimming()) {
            poseStack.translate(0.0F, -1.0F, 0.3F);
        }
    }

    @Override
    public void preRender(PoseStack poseStack, PlayerTransformationAnimatable animatable,
                          BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick,
                          int packedLight, int packedOverlay, float red, float green,
                          float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
            partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
