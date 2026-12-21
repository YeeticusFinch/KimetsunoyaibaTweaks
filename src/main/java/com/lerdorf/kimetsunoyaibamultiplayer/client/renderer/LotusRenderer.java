package com.lerdorf.kimetsunoyaibamultiplayer.client.renderer;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.LotusBlockEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.client.CustomRenderTypes;
import com.lerdorf.kimetsunoyaibamultiplayer.client.models.LotusModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class LotusRenderer implements BlockEntityRenderer<LotusBlockEntity> {
    private static final ThreadLocal<Boolean> LATE_PASS = ThreadLocal.withInitial(() -> false);
    private final GeoRendererImpl delegate;

    public LotusRenderer(BlockEntityRendererProvider.Context context) {
        delegate = new GeoRendererImpl();
    }

    public static void setLatePass(boolean latePass) {
        LATE_PASS.set(latePass);
    }

    public void render(LotusBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!LATE_PASS.get()) {
            return;
        }
        delegate.render(animatable, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }

    private static final class GeoRendererImpl extends GeoBlockRenderer<LotusBlockEntity> {
        private GeoRendererImpl() {
            super(new LotusModel<>());
            addRenderLayer(new LotusLilypadLayer(this));
        }

        @Override
        public RenderType getRenderType(LotusBlockEntity animatable, ResourceLocation texture,
                                        MultiBufferSource bufferSource, float partialTick) {
            return CustomRenderTypes.geoEntityTranslucentEmissiveNoDepth(texture);
        }
    }
}
