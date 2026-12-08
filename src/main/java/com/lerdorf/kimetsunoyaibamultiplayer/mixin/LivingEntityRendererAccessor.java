package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Allows the scoped transformed-player model swap without replacing the
 * renderer or cancelling PlayerRenderer.render.
 */
@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccessor {
    @Accessor("model")
    EntityModel<?> kimetsunoyaibamultiplayer$getModel();

    @Accessor("model")
    @Mutable
    void kimetsunoyaibamultiplayer$setModel(EntityModel<?> model);
}
