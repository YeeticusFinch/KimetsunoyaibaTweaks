package com.lerdorf.kimetsunoyaibamultiplayer.client.renderer;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.LotusBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Renders lotus geometry after translucent terrain. Water is drawn after the
 * normal block-entity pass, so a no-depth render type alone is not sufficient:
 * water would still blend over the lotus afterward.
 */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID,
    bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LotusLateRenderer {
    private static final double MAX_RENDER_DISTANCE_SQR = 128.0D * 128.0D;

    private LotusLateRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        Vec3 cameraPosition = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);

        try {
            for (LotusBlockEntity lotus : LotusBlockEntity.getInstances()) {
                if (lotus.isRemoved() || lotus.getLevel() != minecraft.level) {
                    continue;
                }

                BlockPos pos = lotus.getBlockPos();
                double dx = pos.getX() + 0.5D - cameraPosition.x;
                double dy = pos.getY() + 0.5D - cameraPosition.y;
                double dz = pos.getZ() + 0.5D - cameraPosition.z;
                if (dx * dx + dy * dy + dz * dz > MAX_RENDER_DISTANCE_SQR) {
                    continue;
                }

                poseStack.pushPose();
                poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
                LotusRenderer.setLatePass(true);
                try {
                    minecraft.getBlockEntityRenderDispatcher().render(
                        lotus, event.getPartialTick(), poseStack, buffers);
                } finally {
                    LotusRenderer.setLatePass(false);
                }
                poseStack.popPose();
            }
            buffers.endBatch();
        } finally {
            LotusRenderer.setLatePass(false);
            poseStack.popPose();
        }
    }
}
