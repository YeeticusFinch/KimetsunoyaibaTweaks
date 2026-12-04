package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Hides normal leg roots on GeckoLib-rendered biped entities. */
@Mixin(value = GeoEntityRenderer.class, remap = false)
public abstract class ArachnidLegsGeoEntityRendererMixin<T extends net.minecraft.world.entity.Entity & GeoAnimatable> {
    @Inject(method = "renderRecursively*", at = @At("HEAD"), cancellable = true, require = 0)
    private void kimetsunoyaibamultiplayer$hideBipedLegBone(
        PoseStack poseStack,
        GeoAnimatable animatable,
        GeoBone bone,
        RenderType renderType,
        MultiBufferSource bufferSource,
        com.mojang.blaze3d.vertex.VertexConsumer buffer,
        boolean isReRender,
        float partialTick,
        int packedLight,
        int packedOverlay,
        float red,
        float green,
        float blue,
        float alpha,
        CallbackInfo callbackInfo) {
        if (!(animatable instanceof LivingEntity living)
            || !ArachnidLegsItem.isEquipped(living)
            || !isBipedLegRoot(bone.getName())) {
            return;
        }

        callbackInfo.cancel();
    }

    private static boolean isBipedLegRoot(String boneName) {
        return "left_leg".equals(boneName)
            || "right_leg".equals(boneName)
            || "leftLeg".equals(boneName)
            || "rightLeg".equals(boneName)
            || "bipedLeftLeg".equals(boneName)
            || "bipedRightLeg".equals(boneName)
            || "armorLeftLeg".equals(boneName)
            || "armorRightLeg".equals(boneName)
            || "armorLeftBoot".equals(boneName)
            || "armorRightBoot".equals(boneName);
    }
}
