package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.config.SwordDisplayConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.quest.MountNatagumoScenario;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws Tanjiro's quest box without consuming an armor or hand slot. */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QuestNezukoBoxRenderer {
    private QuestNezukoBoxRenderer() {
    }

    @SubscribeEvent
    public static void render(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        LivingEntityRenderer<?, ?> renderer = event.getRenderer();
        if (!entity.getPersistentData().getBoolean(MountNatagumoScenario.TANJIRO_NEZUKO_BOX)
            || entity.isInvisible() || !SwordDisplayConfig.renderNezukoBox
            || !(renderer.getModel() instanceof HumanoidModel<?> model)) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        ItemStack box = new ItemStack(ModItems.NEZUKO_BOX.get());
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);
        poseStack.translate(
            SwordDisplayConfig.nezukoBoxTranslateX,
            SwordDisplayConfig.nezukoBoxTranslateY,
            SwordDisplayConfig.nezukoBoxTranslateZ
        );
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) SwordDisplayConfig.nezukoBoxRotateZ));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) SwordDisplayConfig.nezukoBoxRotateY));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) SwordDisplayConfig.nezukoBoxRotateX));
        float scale = (float) SwordDisplayConfig.nezukoBoxScale;
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(
            box, ItemDisplayContext.HEAD, event.getPackedLight(), OverlayTexture.NO_OVERLAY,
            poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
    }
}
