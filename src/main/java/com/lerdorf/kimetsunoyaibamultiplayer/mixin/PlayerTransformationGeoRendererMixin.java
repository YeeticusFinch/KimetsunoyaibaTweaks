package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Player renderers are stored in EntityRenderDispatcher.playerRenderers
 * instead of the normal entity-type renderer map. Replace the renderer only
 * for the dispatcher's third-person render path. First-person Minecraft hand
 * rendering directly casts getRenderer(player) to PlayerRenderer.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class PlayerTransformationGeoRendererMixin {
    @Redirect(
        method = "render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;"
        )
    )
    private EntityRenderer<?> kimetsunoyaibamultiplayer$getTransformationRenderer(
        EntityRenderDispatcher dispatcher, Entity entity) {
        EntityRenderer<?> renderer =
            PlayerTransformationRenderer.getGeoRenderer(entity);
        return renderer != null ? renderer : dispatcher.getRenderer(entity);
    }
}
