package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives arachnid legs wearers vanilla ladder-style climbing behavior. */
@Mixin(LivingEntity.class)
public abstract class ArachnidLegsLivingEntityMixin {
    @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
    private void kimetsunoyaibamultiplayer$arachnidLegsClimb(CallbackInfoReturnable<Boolean> callbackInfo) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (ArachnidLegsItem.isEquipped(entity)
            && (entity.horizontalCollision || isInsideCobweb(entity))) {
            callbackInfo.setReturnValue(true);
        }
    }

    private static boolean isInsideCobweb(LivingEntity entity) {
        net.minecraft.core.BlockPos feet = entity.blockPosition();
        for (int x = feet.getX() - 1; x <= feet.getX() + 1; x++) {
            for (int y = feet.getY(); y <= feet.getY() + 1; y++) {
                for (int z = feet.getZ() - 1; z <= feet.getZ() + 1; z++) {
                    if (entity.level().getBlockState(new net.minecraft.core.BlockPos(x, y, z))
                        .is(net.minecraft.world.level.block.Blocks.COBWEB)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
