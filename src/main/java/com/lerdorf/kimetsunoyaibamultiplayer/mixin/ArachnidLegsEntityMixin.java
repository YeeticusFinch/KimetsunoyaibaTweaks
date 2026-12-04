package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes vanilla cobweb movement damping for arachnid legs wearers. */
@Mixin(Entity.class)
public abstract class ArachnidLegsEntityMixin {
    @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
    private void kimetsunoyaibamultiplayer$ignoreCobwebSlowdown(BlockState state, Vec3 motionMultiplier,
                                                                 CallbackInfo callbackInfo) {
        Entity entity = (Entity) (Object) this;
        if (state.is(Blocks.COBWEB)
            && entity instanceof LivingEntity living
            && ArachnidLegsItem.isEquipped(living)) {
            callbackInfo.cancel();
        }
    }
}
