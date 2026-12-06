package com.lerdorf.kimetsunoyaibamultiplayer.client.events;

import com.lerdorf.kimetsunoyaibamultiplayer.client.KanrojiSwordAnimationHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.client.ShimmerCompat;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsAnimationData;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-side tick events.
 * (Whip physics and particles have been removed - Kanroji sword now uses GeckoLib animations)
 */
@Mod.EventBusSubscriber(
    modid = "kimetsunoyaibamultiplayer",
    bus = Mod.EventBusSubscriber.Bus.FORGE,
    value = Dist.CLIENT
)
public class ClientTickEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft minecraft = Minecraft.getInstance();
            if (!minecraft.isPaused() && minecraft.level != null) {
                ArachnidLegsAnimationData.tickClient(
                    minecraft.level,
                    minecraft.level.entitiesForRendering());
            }

            // Update Kanroji sword animations based on player/entity movement
            KanrojiSwordAnimationHandler.tick();
            ShimmerCompat.cleanupDynamicLights();
        }
    }
}
