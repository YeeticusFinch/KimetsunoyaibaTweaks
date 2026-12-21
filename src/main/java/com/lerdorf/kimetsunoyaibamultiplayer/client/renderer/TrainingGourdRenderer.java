package com.lerdorf.kimetsunoyaibamultiplayer.client.renderer;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.TrainingGourdBlockEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.TrainingGourdBlock;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TrainingGourdRenderer implements BlockEntityRenderer<TrainingGourdBlockEntity> {
    public TrainingGourdRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TrainingGourdBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.0D, blockEntity.getRenderYOffset(), 0.0D);
        TrainingGourdBlock gourd = (TrainingGourdBlock) blockEntity.getBlockState().getBlock();
        ItemStack gourdItem = new ItemStack(
            ModItems.getTrainingGourdItem(gourd.getGourdSize(), gourd.getDifficulty(blockEntity.getBlockState())));
        Minecraft.getInstance().getItemRenderer().renderStatic(
            gourdItem,
            ItemDisplayContext.NONE,
            packedLight,
            packedOverlay,
            poseStack,
            buffer,
            blockEntity.getLevel(),
            0);
        poseStack.popPose();
    }
}
