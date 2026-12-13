package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.VisualDreamRibbonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Smooth procedural renderer for the four colorful Visual Dream ribbons.
 */
public class VisualDreamRibbonRenderer extends EntityRenderer<VisualDreamRibbonEntity> {
    private static final ResourceLocation SOLID_TEXTURE = ResourceLocation.fromNamespaceAndPath(
        KimetsunoyaibaMultiplayer.MODID, "textures/entity/solid_color.png");
    private static final RenderType RIBBON_RENDER_TYPE =
        RenderType.entityTranslucentEmissive(SOLID_TEXTURE);
    private static final int POINTS = 72;
    private static final double RIBBON_HALF_WIDTH = 0.5175D;

    public VisualDreamRibbonRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.0F;
    }

    @Override
    public void render(VisualDreamRibbonEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Vec3 entityPosition = entity.getPosition(partialTick);
        Vec3 center = entity.getRibbonCenter(partialTick);
        poseStack.pushPose();
        poseStack.translate(-entityPosition.x, -entityPosition.y, -entityPosition.z);
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normalMatrix = poseStack.last().normal();
        VertexConsumer buffer = buffers.getBuffer(RIBBON_RENDER_TYPE);
        double age = entity.tickCount + partialTick;
        Camera camera = entityRenderDispatcher.camera;
        Vec3 cameraPosition = camera == null ? Vec3.ZERO : camera.getPosition();

        for (int ribbon = 0; ribbon < 4; ribbon++) {
            float[] color = VisualDreamRibbonEntity.ribbonColor(ribbon);
            Vec3 previous = VisualDreamRibbonEntity.getRibbonPoint(center, ribbon, 0.0D, age);
            for (int index = 1; index <= POINTS; index++) {
                double progress = index / (double) POINTS;
                Vec3 current = VisualDreamRibbonEntity.getRibbonPoint(center, ribbon, progress, age);
                renderRibbonSegment(entity, previous, current, cameraPosition, color,
                    matrix, normalMatrix, buffer);
                previous = current;
            }
        }
        poseStack.popPose();
    }

    private static void renderRibbonSegment(VisualDreamRibbonEntity entity, Vec3 start, Vec3 end,
                                            Vec3 cameraPosition, float[] color,
                                            Matrix4f matrix, Matrix3f normalMatrix,
                                            VertexConsumer buffer) {
        Vec3 axis = end.subtract(start);
        if (axis.lengthSqr() < 1.0E-8D) {
            return;
        }
        axis = axis.normalize();
        Vec3 toCamera = cameraPosition.subtract(start);
        Vec3 side = axis.cross(toCamera);
        if (side.lengthSqr() < 1.0E-8D) {
            side = axis.cross(new Vec3(0.0D, 1.0D, 0.0D));
        }
        if (side.lengthSqr() < 1.0E-8D) {
            side = axis.cross(new Vec3(1.0D, 0.0D, 0.0D));
        }
        side = side.normalize().scale(RIBBON_HALF_WIDTH);
        Vec3 normal = side.cross(axis).normalize();
        quad(entity, start.add(side), end.add(side), end.subtract(side), start.subtract(side),
            normal, color, matrix, normalMatrix, buffer);
    }

    private static void quad(VisualDreamRibbonEntity entity, Vec3 first, Vec3 second,
                             Vec3 third, Vec3 fourth, Vec3 normal, float[] color,
                             Matrix4f matrix, Matrix3f normalMatrix, VertexConsumer buffer) {
        vertex(entity, first, 0.0F, 0.0F, normal, color, matrix, normalMatrix, buffer);
        vertex(entity, second, 1.0F, 0.0F, normal, color, matrix, normalMatrix, buffer);
        vertex(entity, third, 1.0F, 1.0F, normal, color, matrix, normalMatrix, buffer);
        vertex(entity, fourth, 0.0F, 1.0F, normal, color, matrix, normalMatrix, buffer);
    }

    private static void vertex(VisualDreamRibbonEntity entity, Vec3 position, float u, float v,
                               Vec3 normal, float[] color, Matrix4f matrix, Matrix3f normalMatrix,
                               VertexConsumer buffer) {
        buffer.vertex(matrix, (float) position.x, (float) position.y, (float) position.z)
            .color(color[0], color[1], color[2], 0.94F)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(LightTexture.FULL_BRIGHT)
            .normal(normalMatrix, (float) normal.x, (float) normal.y, (float) normal.z)
            .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(VisualDreamRibbonEntity entity) {
        return SOLID_TEXTURE;
    }
}
