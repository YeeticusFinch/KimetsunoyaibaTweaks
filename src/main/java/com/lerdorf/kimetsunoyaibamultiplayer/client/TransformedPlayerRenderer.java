package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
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

        TransformationAppearance appearance = TransformationAppearanceRegistry.get(
            PlayerTransformationRenderer.getAppearanceId(player));
        if (appearance != null) {
            this.scaleWidth = appearance.scale();
            this.scaleHeight = appearance.scale();
        }

        try {
            super.render(player, entityYaw, partialTick, poseStack, buffers, packedLight);
        } finally {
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
    public void preRender(PoseStack poseStack, PlayerTransformationAnimatable animatable,
                          BakedGeoModel model, MultiBufferSource bufferSource,
                          VertexConsumer buffer, boolean isReRender, float partialTick,
                          int packedLight, int packedOverlay, float red, float green,
                          float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
            partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
