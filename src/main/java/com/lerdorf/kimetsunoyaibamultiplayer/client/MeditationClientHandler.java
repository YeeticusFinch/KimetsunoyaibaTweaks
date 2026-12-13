package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.events.CushionSeatHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.config.CustomProgressionConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.FinishMeditationPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "kimetsunoyaibamultiplayer", value = Dist.CLIENT)
public final class MeditationClientHandler {
    private static final Minecraft MC = Minecraft.getInstance();

    private static BlockPos heldCushion;
    private static int heldTicks;
    private static boolean completed;

    private static int requiredHoldTicks() {
        return CustomProgressionConfig.getMeditationSeconds() * 20;
    }

    private MeditationClientHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer player = MC.player;
        if (player == null || MC.screen != null) {
            reset();
            return;
        }

        BlockPos cushion = getCushionUnderCrosshair();
        boolean lookingAtCushion = cushion != null;
        boolean holdingUse = MC.options.keyUse.isDown();

        if (heldCushion != null && (!lookingAtCushion || !holdingUse)) {
            if (holdingUse && !lookingAtCushion) {
                reset();
            } else if (!completed) {
                ModNetworking.sendToServer(new FinishMeditationPacket(heldCushion, false));
                reset();
            } else {
                reset();
            }
            return;
        }

        if (!lookingAtCushion) {
            return;
        }

        if (!holdingUse) {
            return;
        }

        if (heldCushion == null) {
            heldCushion = cushion;
            heldTicks = 0;
            completed = false;
        }

        if (!heldCushion.equals(cushion)) {
            reset();
            return;
        }

        if (completed) {
            return;
        }

        heldTicks++;
        if (heldTicks >= requiredHoldTicks()) {
            completed = true;
            ModNetworking.sendToServer(new FinishMeditationPacket(heldCushion, true));
            reset();
        }
    }

    @SubscribeEvent
    public static void renderOverlay(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().toString().equals("minecraft:hotbar")) {
            return;
        }
        LocalPlayer player = MC.player;
        if (player == null || MC.screen != null) {
            return;
        }

        BlockPos cushion = getCushionUnderCrosshair();
        if (cushion == null) {
            return;
        }

        int centerX = MC.getWindow().getGuiScaledWidth() / 2;
        int centerY = MC.getWindow().getGuiScaledHeight() / 2;
        String key = MC.options.keyUse.getTranslatedKeyMessage().getString();
        int seconds = CustomProgressionConfig.getMeditationSeconds();
        String message = heldCushion != null
            ? "Hold for " + Math.max(1, seconds - heldTicks / 20)
            : "Hold " + key + " to meditate";
        event.getGuiGraphics().drawCenteredString(MC.font, Component.literal(message),
            centerX, centerY + 12, 0xFFFFFF);

        if (heldCushion != null) {
            int width = 120;
            int left = centerX - width / 2;
            int top = centerY + 26;
            event.getGuiGraphics().fill(left, top, left + width, top + 5, 0xAA222222);
            event.getGuiGraphics().fill(left, top, left + (width * heldTicks / requiredHoldTicks()),
                top + 5, 0xFFE0B15A);
        }
    }

    private static BlockPos getCushionUnderCrosshair() {
        if (!(MC.hitResult instanceof BlockHitResult blockHit)
            || MC.hitResult.getType() != HitResult.Type.BLOCK
            || MC.level == null
            || !CushionSeatHandler.isCushionBlock(MC.level.getBlockState(blockHit.getBlockPos()))) {
            return null;
        }
        return blockHit.getBlockPos();
    }

    private static void reset() {
        heldCushion = null;
        heldTicks = 0;
        completed = false;
    }
}
