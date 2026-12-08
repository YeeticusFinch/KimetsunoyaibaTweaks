package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerTransformationRendererMixin {
    @Inject(
        method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD")
    )
    private void kimetsunoyaibamultiplayer$replacePlayerModel(
        AbstractClientPlayer player, float entityYaw, float partialTick,
        PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffer,
        int packedLight, CallbackInfo callbackInfo) {
        PlayerTransformationRenderer.beginRender(
            (PlayerRenderer) (Object) this, player);
    }

    @Inject(
        method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("RETURN")
    )
    private void kimetsunoyaibamultiplayer$restorePlayerModel(
        AbstractClientPlayer player, float entityYaw, float partialTick,
        PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffer,
        int packedLight, CallbackInfo callbackInfo) {
        PlayerTransformationRenderer.endRender((PlayerRenderer) (Object) this);
    }

    @Inject(
        method = "scale(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;F)V",
        at = @At("HEAD")
    )
    private void kimetsunoyaibamultiplayer$scaleTransformedPlayer(
        AbstractClientPlayer player, PoseStack poseStack, float partialTick,
        CallbackInfo callbackInfo) {
        float scale = PlayerTransformationRenderer.getScale(player);
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
    }

    @Inject(
        method = "getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void kimetsunoyaibamultiplayer$useTransformationTexture(
        AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation> callbackInfo) {
        ResourceLocation texture =
            PlayerTransformationRenderer.getTextureOverride(player);
        if (texture != null) {
            callbackInfo.setReturnValue(texture);
        }
    }
}
