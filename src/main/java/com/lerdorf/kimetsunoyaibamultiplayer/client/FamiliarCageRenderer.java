package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.FamiliarCageBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.vertex.PoseStack;

public class FamiliarCageRenderer implements BlockEntityRenderer<FamiliarCageBlockEntity> {
    private Entity cachedEntity;
    private String cachedId;
    private String cachedTag;

    public FamiliarCageRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FamiliarCageBlockEntity cage, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        CompoundTag tag = cage.getFamiliarTag();
        if (tag == null || cage.getLevel() == null) {
            return;
        }

        String id = tag.getString("id");
        String serializedTag = tag.toString();
        if (cachedEntity == null || !id.equals(cachedId) || !serializedTag.equals(cachedTag)) {
            cachedEntity = EntityType.create(tag.copy(), cage.getLevel()).orElse(null);
            cachedId = id;
            cachedTag = serializedTag;
        }
        if (cachedEntity == null) {
            return;
        }

        cachedEntity.tickCount = (int) cage.getLevel().getGameTime();
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.08D, 0.5D);
        poseStack.scale(0.45F, 0.45F, 0.45F);
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.render(cachedEntity, 0.0D, 0.0D, 0.0D, 0.0F, partialTick,
            poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    @Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(
                com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.ModBlockEntities.FAMILIAR_CAGE.get(),
                FamiliarCageRenderer::new);
        }
    }
}
