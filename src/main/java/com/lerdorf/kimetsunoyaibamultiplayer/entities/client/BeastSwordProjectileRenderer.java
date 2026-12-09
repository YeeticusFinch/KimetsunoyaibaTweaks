package com.lerdorf.kimetsunoyaibamultiplayer.entities.client;

import com.lerdorf.kimetsunoyaibamultiplayer.entities.BeastSwordProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Quaternionf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/** Renders thrown Beast swords with a visual spin independent of flight direction. */
public final class BeastSwordProjectileRenderer extends EntityRenderer<BeastSwordProjectileEntity> {
    public BeastSwordProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.15F;
    }

    @Override
    public void render(BeastSwordProjectileEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        Vec3 rotationAxis = entity.getRotationAxis();
        if (rotationAxis.lengthSqr() > 1.0E-6D) {
            float spin = (float) ((entity.tickCount + partialTick)
                * BeastSwordProjectileEntity.VISUAL_SPIN_RADIANS_PER_TICK);
            poseStack.mulPose(new Quaternionf().rotateAxis(spin,
                (float) rotationAxis.x, (float) rotationAxis.y, (float) rotationAxis.z));
        }
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        Minecraft.getInstance().getItemRenderer().renderStatic(
            entity.getItem(), ItemDisplayContext.GROUND, packedLight,
            OverlayTexture.NO_OVERLAY, poseStack, buffers, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(BeastSwordProjectileEntity entity) {
        return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
    }
}
