package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.FleshSeedEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Procedural opaque dark-red sphere and tether renderer for Flesh Seeds.
 */
public class FleshSeedRenderer extends EntityRenderer<FleshSeedEntity> {
    private static final ResourceLocation SOLID_TEXTURE = ResourceLocation.fromNamespaceAndPath(
        KimetsunoyaibaMultiplayer.MODID, "textures/entity/solid_color.png");
    private static final RenderType SOLID_RENDER_TYPE = RenderType.entitySolid(SOLID_TEXTURE);

    private static final int SPHERE_RINGS = 10;
    private static final int SPHERE_SEGMENTS = 18;
    private static final int SPIKE_RINGS = 5;
    private static final int SPIKE_SEGMENTS = 6;

    public FleshSeedRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.0F;
    }

    @Override
    public void render(FleshSeedEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Vec3 entityPosition = entity.getPosition(partialTick);
        Vec3 sphereCenter = entity.getSpherePosition(partialTick);

        poseStack.pushPose();
        poseStack.translate(-entityPosition.x, -entityPosition.y, -entityPosition.z);
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normalMatrix = poseStack.last().normal();
        VertexConsumer buffer = buffers.getBuffer(SOLID_RENDER_TYPE);

        renderSphere(entity, sphereCenter, 0.35D, matrix, normalMatrix, buffer);
        if (entity.getStage() == 1) {
            int index = 0;
            float progress = entity.getSpikeProgress();
            for (FleshSeedEntity.Spike spike : entity.getSpikes()) {
                Vec3 endpoint = entity.getSpikeEndpoint(spike, partialTick);
                renderSpike(entity, sphereCenter, endpoint, progress, entity.getSeed() + index * 101,
                    matrix, normalMatrix, buffer);
                index++;
            }
        }

        poseStack.popPose();
    }

    private static void renderSphere(FleshSeedEntity entity, Vec3 center, double radius,
                                     Matrix4f matrix, Matrix3f normalMatrix,
                                     VertexConsumer buffer) {
        for (int ring = 0; ring < SPHERE_RINGS; ring++) {
            double phi0 = Math.PI * ring / SPHERE_RINGS;
            double phi1 = Math.PI * (ring + 1.0D) / SPHERE_RINGS;
            for (int segment = 0; segment < SPHERE_SEGMENTS; segment++) {
                double theta0 = Math.PI * 2.0D * segment / SPHERE_SEGMENTS;
                double theta1 = Math.PI * 2.0D * (segment + 1.0D) / SPHERE_SEGMENTS;
                Vec3 p00 = spherePoint(center, radius, phi0, theta0);
                Vec3 p10 = spherePoint(center, radius, phi0, theta1);
                Vec3 p11 = spherePoint(center, radius, phi1, theta1);
                Vec3 p01 = spherePoint(center, radius, phi1, theta0);
                Vec3 normal = p00.add(p10).add(p11).add(p01)
                    .subtract(center.scale(4.0D)).normalize();
                quad(entity, p00, p10, p11, p01, normal, matrix, normalMatrix, buffer,
                    0.48F, 0.015F, 0.025F, 1.0F);
            }
        }
    }

    private static void renderSpike(FleshSeedEntity entity, Vec3 start, Vec3 target,
                                    float progress, int seed, Matrix4f matrix,
                                    Matrix3f normalMatrix, VertexConsumer buffer) {
        Vec3 full = target.subtract(start);
        double fullLength = full.length();
        if (fullLength < 1.0E-4D || progress <= 0.0F) {
            return;
        }

        Vec3 direction = full.scale(1.0D / fullLength);
        Vec3 reference = Math.abs(direction.y) < 0.9D
            ? new Vec3(0.0D, 1.0D, 0.0D)
            : new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 side = direction.cross(reference);
        if (side.lengthSqr() < 1.0E-7D) {
            side = direction.cross(new Vec3(0.0D, 0.0D, 1.0D));
        }
        side = side.normalize();
        Vec3 otherSide = direction.cross(side).normalize();

        Vec3 end = start.add(full.scale(Math.min(1.0F, progress)));
        int points = Math.max(2, (int) Math.ceil(start.distanceTo(end) * 1.5D));
        Vec3 previous = start;
        for (int pointIndex = 1; pointIndex <= points; pointIndex++) {
            double pointProgress = pointIndex / (double) points;
            Vec3 point = start.lerp(end, pointProgress);
            double wave = Math.sin(seed * 0.071D + pointProgress * Math.PI * 3.0D) * 0.035D
                * Math.sin(pointProgress * Math.PI);
            point = point.add(side.scale(wave))
                .add(otherSide.scale(Math.cos(seed * 0.043D + pointProgress * 5.0D)
                    * 0.025D * Math.sin(pointProgress * Math.PI)));
            drawTubeSegment(entity, previous, point, 0.075D * (1.0D - pointProgress * 0.62D),
                matrix, normalMatrix, buffer);
            previous = point;
        }
    }

    private static void drawTubeSegment(FleshSeedEntity entity, Vec3 start, Vec3 end,
                                        double radius, Matrix4f matrix, Matrix3f normalMatrix,
                                        VertexConsumer buffer) {
        Vec3 direction = end.subtract(start);
        if (direction.lengthSqr() < 1.0E-8D) {
            return;
        }
        direction = direction.normalize();
        Vec3 reference = Math.abs(direction.y) < 0.9D
            ? new Vec3(0.0D, 1.0D, 0.0D)
            : new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 side = direction.cross(reference).normalize();
        Vec3 binormal = direction.cross(side).normalize();
        for (int index = 0; index < SPIKE_SEGMENTS; index++) {
            double angle0 = Math.PI * 2.0D * index / SPIKE_SEGMENTS;
            double angle1 = Math.PI * 2.0D * (index + 1.0D) / SPIKE_SEGMENTS;
            Vec3 startA = start.add(side.scale(Math.cos(angle0) * radius))
                .add(binormal.scale(Math.sin(angle0) * radius));
            Vec3 startB = start.add(side.scale(Math.cos(angle1) * radius))
                .add(binormal.scale(Math.sin(angle1) * radius));
            Vec3 endA = end.add(side.scale(Math.cos(angle0) * radius * 0.82D))
                .add(binormal.scale(Math.sin(angle0) * radius * 0.82D));
            Vec3 endB = end.add(side.scale(Math.cos(angle1) * radius * 0.82D))
                .add(binormal.scale(Math.sin(angle1) * radius * 0.82D));
            Vec3 normal = endA.subtract(startA).cross(startB.subtract(startA)).normalize();
            quad(entity, startA, endA, endB, startB, normal, matrix, normalMatrix, buffer,
                0.42F, 0.008F, 0.018F, 1.0F);
        }
    }

    private static Vec3 spherePoint(Vec3 center, double radius, double phi, double theta) {
        double sinPhi = Math.sin(phi);
        return center.add(new Vec3(
            Math.cos(theta) * sinPhi * radius,
            Math.cos(phi) * radius,
            Math.sin(theta) * sinPhi * radius
        ));
    }

    private static void quad(FleshSeedEntity entity, Vec3 first, Vec3 second, Vec3 third,
                             Vec3 fourth, Vec3 normal, Matrix4f matrix, Matrix3f normalMatrix,
                             VertexConsumer buffer, float red, float green, float blue,
                             float alpha) {
        vertex(entity, first, 0.0F, 0.0F, normal, matrix, normalMatrix, buffer, red, green, blue, alpha);
        vertex(entity, second, 1.0F, 0.0F, normal, matrix, normalMatrix, buffer, red, green, blue, alpha);
        vertex(entity, third, 1.0F, 1.0F, normal, matrix, normalMatrix, buffer, red, green, blue, alpha);
        vertex(entity, fourth, 0.0F, 1.0F, normal, matrix, normalMatrix, buffer, red, green, blue, alpha);
    }

    private static void vertex(FleshSeedEntity entity, Vec3 position, float u, float v,
                               Vec3 normal, Matrix4f matrix, Matrix3f normalMatrix,
                               VertexConsumer buffer, float red, float green, float blue,
                               float alpha) {
        buffer.vertex(matrix, (float) position.x, (float) position.y, (float) position.z)
            .color(red, green, blue, alpha)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(LevelRenderer.getLightColor(entity.level(), BlockPos.containing(position)))
            .normal(normalMatrix, (float) normal.x, (float) normal.y, (float) normal.z)
            .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(FleshSeedEntity entity) {
        return SOLID_TEXTURE;
    }
}
