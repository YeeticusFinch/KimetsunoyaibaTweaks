package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsAnimationData;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Maintains gravity-aware arachnid legs animation state on both logical sides. */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArachnidLegsHandler {
    private ArachnidLegsHandler() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        try {
            ArachnidLegsAnimationData.tick(event.getEntity());

            if (event.getEntity().level().isClientSide()) {
                return;
            }

            if (ArachnidLegsItem.isEquipped(event.getEntity())
                && ArachnidLegsAnimationData.shouldPlayStepSound(event.getEntity())) {
                event.getEntity().level().playSound(
                    null,
                    event.getEntity().getX(),
                    event.getEntity().getY(),
                    event.getEntity().getZ(),
                    SoundEvents.SPIDER_STEP,
                    SoundSource.HOSTILE,
                    0.15F,
                    0.85F + event.getEntity().getRandom().nextFloat() * 0.3F);
            }
        } catch (Exception exception) {
            System.err.println("Failed to update arachnid legs state: " + exception.getMessage());
        }
    }
}
