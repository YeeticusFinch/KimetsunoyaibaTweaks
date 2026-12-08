package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Player renderers are stored in EntityRenderDispatcher.playerRenderers
 * instead of the normal entity-type renderer map.  Select the GeckoLib
 * replacement before vanilla performs that lookup.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class PlayerTransformationGeoRendererMixin {
    @Inject(
        method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void kimetsunoyaibamultiplayer$getTransformationRenderer(
        Entity entity, CallbackInfoReturnable<EntityRenderer<?>> callbackInfo) {
        EntityRenderer<?> renderer =
            PlayerTransformationRenderer.getGeoRenderer(entity);
        if (renderer != null) {
            callbackInfo.setReturnValue(renderer);
        }
    }
}
