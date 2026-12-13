package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.client.CustomRenderTypes;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.AbstractDemonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Emissive eye overlay for allied demons using their dedicated geometry. */
public class AlliedDemonEyesLayer<T extends AbstractDemonEntity> extends GeoRenderLayer<T> {
    private final ResourceLocation eyesTexture;
    private final GeoModel<T> overlayModel;

    public AlliedDemonEyesLayer(GeoRenderer<T> renderer,
                                ResourceLocation modelResource,
                                ResourceLocation eyesTexture,
                                ResourceLocation animationResource) {
        super(renderer);
        this.eyesTexture = eyesTexture;
        this.overlayModel = new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(T entity) {
                return modelResource;
            }

            @Override
            public ResourceLocation getTextureResource(T entity) {
                return AlliedDemonEyesLayer.this.eyesTexture;
            }

            @Override
            public ResourceLocation getAnimationResource(T entity) {
                return animationResource;
            }
        };
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        if (animatable == null || animatable.isInvisible()) {
            return;
        }

        BakedGeoModel overlayBakedModel =
            this.getGeoModel().getBakedModel(overlayModel.getModelResource(animatable));
        RenderType eyesRenderType = CustomRenderTypes.geoEntityTranslucentEmissive(eyesTexture);
        getRenderer().reRender(
            overlayBakedModel,
            poseStack,
            bufferSource,
            animatable,
            eyesRenderType,
            bufferSource.getBuffer(eyesRenderType),
            partialTick,
            0xF000F0,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F
        );
    }
}
