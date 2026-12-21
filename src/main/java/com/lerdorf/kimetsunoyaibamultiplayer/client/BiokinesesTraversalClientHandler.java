package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.BiokinesesArmController;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BiokinesesTraversalInputPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Sends movement input for Biokineses traversal and emergency flight. */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, value = Dist.CLIENT)
public final class BiokinesesTraversalClientHandler {
    private BiokinesesTraversalClientHandler() {
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean emergency = player != null
            && PlayerTransformationRenderer.isBiokinesesEmergency(player);
        boolean traversal = player != null
            && BiokinesesArmController.isTraversalActive(player);
        if (player == null || (!emergency && !traversal)) {
            return;
        }

        var input = event.getInput();
        ModNetworking.sendToServer(new BiokinesesTraversalInputPacket(
            input.forwardImpulse, input.leftImpulse, input.jumping, input.shiftKeyDown));
        input.forwardImpulse = 0.0F;
        input.leftImpulse = 0.0F;
        input.jumping = false;
        input.shiftKeyDown = false;
    }
}
