package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.client.events.NinthFangArmRenderHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the right arm of vanilla humanoid armor from being rendered on the
 * player's shoulder while Ninth Fang is using that arm as a tentacle.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class NinthFangHumanoidArmorLayerMixin {
    @Unique
    private static final ThreadLocal<LivingEntity> KNY_NINTH_FANG_OWNER = new ThreadLocal<>();

    @Inject(method = "renderArmorPiece", at = @At("HEAD"))
    private void kimetsunoyaibamultiplayer$beginArmorRender(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        LivingEntity entity,
        EquipmentSlot slot,
        int packedLight,
        HumanoidModel<?> armorModel,
        CallbackInfo callbackInfo) {
        if (NinthFangArmRenderHandler.isArmHidden(entity)) {
            KNY_NINTH_FANG_OWNER.set(entity);
        }
    }

    @Inject(method = "setPartVisibility", at = @At("TAIL"))
    private void kimetsunoyaibamultiplayer$hideRightArmorArm(
        HumanoidModel<?> armorModel,
        EquipmentSlot slot,
        CallbackInfo callbackInfo) {
        if (slot == EquipmentSlot.CHEST && KNY_NINTH_FANG_OWNER.get() != null) {
            armorModel.rightArm.visible = false;
        }
    }

    @Inject(method = "renderArmorPiece", at = @At("TAIL"))
    private void kimetsunoyaibamultiplayer$endArmorRender(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        LivingEntity entity,
        EquipmentSlot slot,
        int packedLight,
        HumanoidModel<?> armorModel,
        CallbackInfo callbackInfo) {
        KNY_NINTH_FANG_OWNER.remove();
    }
}
