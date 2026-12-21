package com.lerdorf.kimetsunoyaibamultiplayer.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Harmful white-fog vision effect. The client-side fog presentation is handled
 * by {@code LightnessClientHandler}; the effect itself remains server-safe.
 */
public class LightnessEffect extends MobEffect {
    public static final int LIGHTNESS_COLOR = 0xFFFFFF;

    public LightnessEffect() {
        super(MobEffectCategory.HARMFUL, LIGHTNESS_COLOR);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
