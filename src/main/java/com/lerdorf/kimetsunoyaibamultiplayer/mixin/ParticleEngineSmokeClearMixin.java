package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.client.TenthFangSmokeClearance;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleEngineSmokeClearMixin {
    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void removeTenthFangCounteredSmoke(CallbackInfo callbackInfo) {
        TenthFangSmokeClearance.clearExistingSmokeParticles(this);
    }
}
