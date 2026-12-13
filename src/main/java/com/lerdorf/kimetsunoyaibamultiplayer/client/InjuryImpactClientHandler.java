package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import com.lerdorf.kimetsunoyaibamultiplayer.config.InjuryConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * Local visual feedback for damage caused by using an injured bone.
 */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, value = Dist.CLIENT)
public final class InjuryImpactClientHandler {
    private static final Minecraft MINECRAFT = Minecraft.getInstance();

    private static int ticksRemaining;
    private static int duration;
    private static float shakeStrength;
    private static float tintStrength;
    private static int tintRed;
    private static int tintGreen;
    private static int tintBlue;
    private static long impactSequence;

    private InjuryImpactClientHandler() {
    }

    public static void trigger(BoneStatus status) {
        if (status == null || !InjuryConfig.enableInjuryVisualEffects) {
            return;
        }

        int newDuration;
        float newShake;
        float newTint;
        int red;
        int green;
        int blue;
        switch (status) {
            case INJURED -> {
                newDuration = 2;
                newShake = 0.65F;
                newTint = 0.16F;
                red = 0xB8;
                green = 0x18;
                blue = 0x18;
            }
            case DISLOCATED -> {
                newDuration = 4;
                newShake = 1.8F;
                newTint = 0.38F;
                red = 0xD0;
                green = 0x10;
                blue = 0x10;
            }
            case BROKEN -> {
                newDuration = 6;
                newShake = 3.8F;
                newTint = 0.92F;
                red = 0xFF;
                green = 0xFF;
                blue = 0xFF;
            }
            default -> {
                return;
            }
        }

        ticksRemaining = Math.max(ticksRemaining, newDuration);
        duration = Math.max(duration, newDuration);
        shakeStrength = Math.max(shakeStrength, newShake);
        tintStrength = Math.max(tintStrength, newTint);
        tintRed = red;
        tintGreen = green;
        tintBlue = blue;
        impactSequence++;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!InjuryConfig.enableInjuryVisualEffects) {
            ticksRemaining = 0;
            duration = 0;
            shakeStrength = 0.0F;
            tintStrength = 0.0F;
            return;
        }
        if (event.phase != TickEvent.Phase.END || ticksRemaining <= 0) {
            return;
        }

        ticksRemaining--;
        if (ticksRemaining <= 0) {
            duration = 0;
            shakeStrength = 0.0F;
            tintStrength = 0.0F;
        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!InjuryConfig.enableInjuryVisualEffects
            || ticksRemaining <= 0 || MINECRAFT.player == null) {
            return;
        }

        float progress = ticksRemaining - (float) event.getPartialTick();
        float time = MINECRAFT.player.tickCount + (float) event.getPartialTick()
            + impactSequence * 13.0F;
        float envelope = Mth.clamp(progress / Math.max(1.0F, duration), 0.0F, 1.0F);
        float strength = shakeStrength * envelope;

        event.setYaw(event.getYaw() + Mth.sin(time * 5.7F) * strength);
        event.setPitch(event.getPitch() + Mth.cos(time * 7.3F) * strength * 0.85F);
        event.setRoll(event.getRoll() + Mth.sin(time * 9.1F + 1.2F) * strength * 0.65F);
    }

    @SubscribeEvent
    public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
        if (!InjuryConfig.enableInjuryVisualEffects
            || ticksRemaining <= 0
            || !event.getOverlay().id().toString().equals("minecraft:hotbar")) {
            return;
        }

        LocalPlayer player = MINECRAFT.player;
        if (player == null) {
            return;
        }

        float progress = ticksRemaining / (float) Math.max(1, duration);
        float alpha = tintStrength * Mth.clamp(progress, 0.0F, 1.0F);
        renderTint(event.getGuiGraphics(), alpha);
    }

    private static void renderTint(GuiGraphics guiGraphics, float alpha) {
        int width = MINECRAFT.getWindow().getGuiScaledWidth();
        int height = MINECRAFT.getWindow().getGuiScaledHeight();
        int color = (Mth.clamp((int) (alpha * 255.0F), 0, 255) << 24)
            | (tintRed << 16) | (tintGreen << 8) | tintBlue;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        Matrix4f matrix = poseStack.last().pose();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix, 0, height, 0).color(tintRed / 255.0F,
            tintGreen / 255.0F, tintBlue / 255.0F, alpha).endVertex();
        bufferBuilder.vertex(matrix, width, height, 0).color(tintRed / 255.0F,
            tintGreen / 255.0F, tintBlue / 255.0F, alpha).endVertex();
        bufferBuilder.vertex(matrix, width, 0, 0).color(tintRed / 255.0F,
            tintGreen / 255.0F, tintBlue / 255.0F, alpha).endVertex();
        bufferBuilder.vertex(matrix, 0, 0, 0).color(tintRed / 255.0F,
            tintGreen / 255.0F, tintBlue / 255.0F, alpha).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());
        poseStack.popPose();

        RenderSystem.disableBlend();
    }
}
