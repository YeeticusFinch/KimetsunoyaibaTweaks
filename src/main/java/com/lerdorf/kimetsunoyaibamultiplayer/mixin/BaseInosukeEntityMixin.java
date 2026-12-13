package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.entities.ai.InosukeEnhancedBreathingGoal;

import net.mcreator.kimetsunoyaiba.entity.InosukeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds enhanced Beast Breathing to the base mod's Inosuke mob without
 * replacing the base entity or its renderer.
 */
@Mixin(InosukeEntity.class)
public abstract class BaseInosukeEntityMixin {
    /*
     * The base Kimetsunoyaiba jar is shipped with its obfuscated/SRG method
     * name here. It does not expose a method named registerGoals at runtime,
     * so leaving this as the mapped name makes the required mixin fail before
     * the client finishes loading.
     */
    @Inject(method = "m_8099_", at = @At("TAIL"), remap = false)
    private void kimetsunoyaibamultiplayer$addEnhancedBreathingGoal(CallbackInfo ci) {
        InosukeEntity inosuke = (InosukeEntity) (Object) this;
        inosuke.goalSelector.addGoal(0, new InosukeEnhancedBreathingGoal(inosuke));
    }
}
