package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import net.minecraft.world.entity.WalkAnimationState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WalkAnimationState.class)
public interface WalkAnimationStateAccessor {
    @Accessor("position")
    float kimetsunoyaibamultiplayer$getPosition();

    @Accessor("position")
    void kimetsunoyaibamultiplayer$setPosition(float position);

    @Accessor("speed")
    float kimetsunoyaibamultiplayer$getSpeed();

    @Accessor("speed")
    void kimetsunoyaibamultiplayer$setSpeed(float speed);

    @Accessor("speedOld")
    float kimetsunoyaibamultiplayer$getSpeedOld();

    @Accessor("speedOld")
    void kimetsunoyaibamultiplayer$setSpeedOld(float speedOld);
}
