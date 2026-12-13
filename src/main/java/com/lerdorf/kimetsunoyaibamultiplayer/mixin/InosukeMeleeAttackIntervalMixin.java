package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import net.mcreator.kimetsunoyaiba.entity.InosukeEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The base-mod Inosuke uses an anonymous vanilla MeleeAttackGoal, so the
 * custom AnimatedMeleeAttackGoal interval override cannot affect it.
 */
@Mixin(MeleeAttackGoal.class)
public abstract class InosukeMeleeAttackIntervalMixin {
    @Shadow
    @Final
    protected PathfinderMob mob;

    @Inject(method = "getAttackInterval", at = @At("RETURN"), cancellable = true)
    private void kimetsunoyaibamultiplayer$setInosukeAttackInterval(
            CallbackInfoReturnable<Integer> cir) {
        if (this.mob instanceof InosukeEntity) {
            cir.setReturnValue(7);
        }
    }
}
