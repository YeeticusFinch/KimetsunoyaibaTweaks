package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides boots while preserving the arachnid leggings-slot renderer. */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArachnidLegsHumanoidArmorLayerMixin {
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void kimetsunoyaibamultiplayer$hideBoots(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        LivingEntity entity,
        EquipmentSlot slot,
        int packedLight,
        HumanoidModel<?> armorModel,
        CallbackInfo callbackInfo) {
        if (slot == EquipmentSlot.FEET && ArachnidLegsItem.isEquipped(entity)) {
            callbackInfo.cancel();
        }
    }
}
