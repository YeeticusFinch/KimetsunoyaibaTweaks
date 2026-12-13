package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.entities.NinthFangArmEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.client.BiokinesesArmRenderer;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.items.SlayerUniform2ArmorItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.SlayerUniformArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ForgeHooksClient;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Square, skin-textured arm tentacle for Ninth Fang. */
public final class NinthFangArmRenderer extends EntityRenderer<NinthFangArmEntity> {
    private static final int WALLS = 4;
    // Vanilla 64x64 skin layout for the base right arm:
    // front, right, back, left, top, bottom.
    private static final float[] ARM_U0 = {
        44.0F / 64.0F, 40.0F / 64.0F, 52.0F / 64.0F,
        48.0F / 64.0F, 44.0F / 64.0F, 48.0F / 64.0F
    };
    private static final float[] ARM_U1 = {
        48.0F / 64.0F, 44.0F / 64.0F, 56.0F / 64.0F,
        52.0F / 64.0F, 48.0F / 64.0F, 52.0F / 64.0F
    };
    private static final float[] ARM_V0 = {
        20.0F / 64.0F, 20.0F / 64.0F, 20.0F / 64.0F,
        20.0F / 64.0F, 16.0F / 64.0F, 16.0F / 64.0F
    };
    private static final float[] ARM_V1 = {
        32.0F / 64.0F, 32.0F / 64.0F, 32.0F / 64.0F,
        32.0F / 64.0F, 20.0F / 64.0F, 20.0F / 64.0F
    };
    private static final float[] ARM_OVERLAY_V0 = {
        36.0F / 64.0F, 36.0F / 64.0F, 36.0F / 64.0F,
        36.0F / 64.0F, 32.0F / 64.0F, 32.0F / 64.0F
    };
    private static final float[] ARM_OVERLAY_V1 = {
        48.0F / 64.0F, 48.0F / 64.0F, 48.0F / 64.0F,
        48.0F / 64.0F, 36.0F / 64.0F, 36.0F / 64.0F
    };

    public NinthFangArmRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(NinthFangArmEntity entity) {
        return texture(entity);
    }

    @Override
    public void render(NinthFangArmEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Vec3 networkStart = entity.getStart();
        Vec3 networkEnd = entity.getEnd();
        Vec3 start = networkStart;
        LivingEntity owner = entity.getOwner();
        if (owner != null) {
            start = BiokinesesArmRenderer.getTorsoAnchor(owner, partialTick,
                EnhancedBreathingConfig.ninthFangOffsetX,
                EnhancedBreathingConfig.ninthFangOffsetY,
                EnhancedBreathingConfig.ninthFangOffsetZ - 0.24D);
        }
        Vec3 end = start.add(networkEnd.subtract(networkStart));
        Vec3 gravityUp = owner == null
            ? new Vec3(0.0D, 1.0D, 0.0D)
            : GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        List<Vec3> path = buildPath(entity, partialTick, start, end, gravityUp);
        if (path.size() < 2) {
            return;
        }

        ResourceLocation texture = texture(entity);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        Vec3 entityPosition = entity.getPosition(partialTick);
        poseStack.pushPose();
        poseStack.translate(-entityPosition.x, -entityPosition.y, -entityPosition.z);
        Matrix4f matrix = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        boolean playerTexture = owner instanceof AbstractClientPlayer;
        renderTube(path, gravityUp, entity.getWidth(), matrix, normal, consumer,
            1.0F, packedLight, false);
        if (playerTexture) {
            // Player models render the base arm and its sleeve layer together.
            renderTube(path, gravityUp, entity.getWidth(), matrix, normal, consumer,
                1.0F, packedLight, true);
        }
        renderArmorArm(owner, path, start, matrix, normal, buffers, packedLight, entity);

        if (!entity.getHeldItem().isEmpty()) {
            Vec3 tip = path.get(path.size() - 1);
            Vec3 previous = path.get(path.size() - 2);
            Vec3 direction = tip.subtract(previous).normalize();
            poseStack.pushPose();
            poseStack.translate(tip.x, tip.y, tip.z);
            poseStack.mulPose(rotationForGravity(direction, gravityUp));
            poseStack.translate(
                EnhancedBreathingConfig.ninthFangItemTranslateX,
                EnhancedBreathingConfig.ninthFangItemTranslateY,
                EnhancedBreathingConfig.ninthFangItemTranslateZ);
            poseStack.mulPose(Axis.XP.rotationDegrees(
                (float) EnhancedBreathingConfig.ninthFangItemRotateX));
            poseStack.mulPose(Axis.YP.rotationDegrees(
                (float) EnhancedBreathingConfig.ninthFangItemRotateY));
            poseStack.mulPose(Axis.ZP.rotationDegrees(
                (float) EnhancedBreathingConfig.ninthFangItemRotateZ));
            poseStack.scale(
                (float) EnhancedBreathingConfig.ninthFangItemScaleX,
                (float) EnhancedBreathingConfig.ninthFangItemScaleY,
                (float) EnhancedBreathingConfig.ninthFangItemScaleZ);
            Minecraft.getInstance().getItemRenderer().renderStatic(
                entity.getHeldItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                LevelRenderer.getLightColor(entity.level(), BlockPos.containing(tip)),
                OverlayTexture.NO_OVERLAY, poseStack, buffers, entity.level(), entity.getId());
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderArmorArm(LivingEntity owner, List<Vec3> path, Vec3 start,
                                       Matrix4f matrix, Matrix3f normal,
                                       MultiBufferSource buffers, int packedLight,
                                       NinthFangArmEntity entity) {
        if (!EnhancedBreathingConfig.ninthFangRenderArmorArm || owner == null) {
            return;
        }
        ItemStack chest = owner.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof ArmorItem armorItem)) {
            return;
        }

        String textureName;
        if (armorItem instanceof SlayerUniform2ArmorItem uniform) {
            textureName = uniform.getChestTexturePath();
        } else if (armorItem instanceof SlayerUniformArmorItem uniform) {
            textureName = uniform.getChestTexturePath();
        } else {
            String material = armorItem.getMaterial().getName();
            String domain = "minecraft";
            String pathPart = material;
            String[] split = material.split(":", 2);
            if (split.length > 1) {
                domain = split[0];
                pathPart = split[1];
            }
            textureName = String.format("%s:textures/models/armor/%s_layer_1.png",
                domain, pathPart);
        }
        if (!textureName.contains(":")) {
            textureName = "kimetsunoyaibamultiplayer:" + textureName;
        }
        ResourceLocation texture = new ResourceLocation(
            ForgeHooksClient.getArmorTexture(owner, chest, textureName, EquipmentSlot.CHEST, ""));
        VertexConsumer armorConsumer = buffers.getBuffer(RenderType.armorCutoutNoCull(texture));

        List<Vec3> armorPath = new ArrayList<>(path.size());
        Vec3 offset = new Vec3(
            EnhancedBreathingConfig.ninthFangArmorOffsetX,
            EnhancedBreathingConfig.ninthFangArmorOffsetY,
            EnhancedBreathingConfig.ninthFangArmorOffsetZ);
        double scale = EnhancedBreathingConfig.ninthFangArmorScale;
        for (Vec3 point : path) {
            armorPath.add(start.add(point.subtract(start).scale(scale)).add(offset));
        }
        renderTube(armorPath, gravityUp(owner), entity.getWidth(), matrix, normal, armorConsumer,
            1.0F, packedLight, false);
    }

    private static Vec3 gravityUp(LivingEntity owner) {
        return owner == null
            ? new Vec3(0.0D, 1.0D, 0.0D)
            : GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
    }

    private ResourceLocation texture(NinthFangArmEntity entity) {
        LivingEntity owner = entity.getOwner();
        if (owner instanceof AbstractClientPlayer player) {
            return player.getSkinTextureLocation();
        }
        if (owner != null) {
            EntityRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher()
                .getRenderer(owner);
            return renderer.getTextureLocation(owner);
        }
        return ResourceLocation.withDefaultNamespace("textures/entity/steve.png");
    }

    private static List<Vec3> buildPath(NinthFangArmEntity entity, float partialTick,
                                        Vec3 start, Vec3 end, Vec3 gravityUp) {
        int segments = Mth.clamp(entity.getSegments(), 3, 8);
        Vec3 forward = end.subtract(start);
        if (forward.lengthSqr() < 1.0E-6D) {
            return List.of(start, end);
        }
        forward = forward.normalize();
        Vec3 side = forward.cross(gravityUp);
        if (side.lengthSqr() < 1.0E-6D) {
            side = forward.cross(new Vec3(1, 0, 0));
        }
        side = side.normalize();
        Vec3 up = side.cross(forward).normalize();
        List<Vec3> path = new ArrayList<>();
        for (int i = 0; i <= segments; i++) {
            double progress = i / (double) segments;
            Vec3 point = start.lerp(end, progress);
            double envelope = Math.sin(progress * Math.PI);
            // Use a triangle wave rather than a sine wave so each joint
            // alternates sharply: left, right, left, right. The envelope
            // keeps the torso attachment and tip centered.
            double trianglePhase = progress * segments * 0.5D;
            double triangle = triangleWave(trianglePhase);
            double bend = triangle * envelope * EnhancedBreathingConfig.ninthFangBend;
            if (entity.getPhase() == NinthFangArmEntity.RECOVERY) {
                bend += -0.42D * progress * progress;
            } else if (entity.getPhase() == NinthFangArmEntity.SWING) {
                bend += Math.sin(entity.tickCount * 0.8D + progress * 5.0D) * 0.18D
                    * envelope;
            }
            path.add(point.add(side.scale(bend)).add(up.scale(envelope * 0.12D)));
        }
        return path;
    }

    private static double triangleWave(double phase) {
        double fraction = phase - Math.floor(phase);
        return 1.0D - 4.0D * Math.abs(fraction - 0.5D);
    }

    private static void renderTube(List<Vec3> path, Vec3 gravityUp, float width, Matrix4f matrix,
                                   Matrix3f normal, VertexConsumer buffer, float alpha,
                                   int packedLight, boolean overlay) {
        float radius = Math.max(0.025F, width * 0.5F);
        for (int i = 0; i < path.size() - 1; i++) {
            Vec3 a = path.get(i);
            Vec3 b = path.get(i + 1);
            Vec3 direction = b.subtract(a).normalize();
            Vec3 side = direction.cross(Math.abs(direction.dot(gravityUp)) < 0.9 ? gravityUp
                : new Vec3(1, 0, 0)).normalize();
            Vec3 other = direction.cross(side).normalize();
            Vec3[] corners = corners(a, side, other, radius);
            Vec3[] next = corners(b, side, other, radius);
            for (int wall = 0; wall < WALLS; wall++) {
                int nextWall = (wall + 1) % WALLS;
                quad(corners[wall], next[wall], next[nextWall], corners[nextWall],
                    wall, i / (float) (path.size() - 1),
                    (i + 1) / (float) (path.size() - 1),
                    matrix, normal, buffer, alpha, packedLight, overlay);
            }
            if (i == 0) {
                quad(corners[3], corners[2], corners[1], corners[0],
                    4, 0, 1, matrix, normal, buffer, alpha, packedLight, overlay);
            }
            if (i == path.size() - 2) {
                quad(next[0], next[1], next[2], next[3],
                    5, 0, 1, matrix, normal, buffer, alpha, packedLight, overlay);
            }
        }
    }

    private static Vec3[] corners(Vec3 center, Vec3 side, Vec3 other, float radius) {
        return new Vec3[] {
            center.add(side.scale(radius)).add(other.scale(radius)),
            center.subtract(side.scale(radius)).add(other.scale(radius)),
            center.subtract(side.scale(radius)).subtract(other.scale(radius)),
            center.add(side.scale(radius)).subtract(other.scale(radius))
        };
    }

    private static void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int face,
                             float along0, float along1, Matrix4f matrix, Matrix3f normal,
                             VertexConsumer buffer, float alpha, int packedLight,
                             boolean overlay) {
        float v0 = Mth.lerp(along0, overlay ? ARM_OVERLAY_V0[face] : ARM_V0[face],
            overlay ? ARM_OVERLAY_V1[face] : ARM_V1[face]);
        float v1 = Mth.lerp(along1, overlay ? ARM_OVERLAY_V0[face] : ARM_V0[face],
            overlay ? ARM_OVERLAY_V1[face] : ARM_V1[face]);
        float u0 = ARM_U0[face];
        float u1 = ARM_U1[face];
        // The arm's length runs vertically in the skin atlas. The previous
        // implementation ran the length along U, producing stripes.
        vertex(a, matrix, normal, buffer, u0, v0, alpha, packedLight);
        vertex(b, matrix, normal, buffer, u0, v1, alpha, packedLight);
        vertex(c, matrix, normal, buffer, u1, v1, alpha, packedLight);
        vertex(d, matrix, normal, buffer, u1, v0, alpha, packedLight);
    }

    private static void vertex(Vec3 point, Matrix4f matrix, Matrix3f normal,
                               VertexConsumer buffer, float u, float v, float alpha,
                               int packedLight) {
        buffer.vertex(matrix, (float) point.x, (float) point.y, (float) point.z)
            .color(255, 255, 255, (int) (255 * alpha))
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight)
            .normal(normal, 0, 1, 0).endVertex();
    }

    private static Quaternionf rotationBetween(Vec3 from, Vec3 to) {
        Vector3f source = new Vector3f((float) from.x, (float) from.y, (float) from.z).normalize();
        Vector3f target = new Vector3f((float) to.x, (float) to.y, (float) to.z).normalize();
        float dot = source.dot(target);
        if (dot > 0.9999F) {
            return new Quaternionf();
        }
        if (dot < -0.9999F) {
            return new Quaternionf().rotateY((float) Math.PI);
        }
        return new Quaternionf().rotationTo(source, target);
    }

    private static Quaternionf rotationForGravity(Vec3 forward, Vec3 gravityUp) {
        Vec3 up = gravityUp.subtract(forward.scale(gravityUp.dot(forward)));
        if (up.lengthSqr() < 1.0E-6D) {
            up = Math.abs(forward.y) < 0.9D
                ? new Vec3(0.0D, 1.0D, 0.0D)
                : new Vec3(1.0D, 0.0D, 0.0D);
            up = up.subtract(forward.scale(up.dot(forward)));
        }
        up = up.normalize();
        Vec3 right = up.cross(forward).normalize();
        up = forward.cross(right).normalize();
        return new Quaternionf().setFromNormalized(new Matrix3f(
            (float) right.x, (float) right.y, (float) right.z,
            (float) up.x, (float) up.y, (float) up.z,
            (float) forward.x, (float) forward.y, (float) forward.z));
    }
}
