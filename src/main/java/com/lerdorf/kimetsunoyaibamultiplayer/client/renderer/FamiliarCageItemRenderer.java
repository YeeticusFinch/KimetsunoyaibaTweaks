package com.lerdorf.kimetsunoyaibamultiplayer.client.renderer;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks;
import com.lerdorf.kimetsunoyaibamultiplayer.client.FamiliarCageRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.model.data.ModelData;

import java.util.HashMap;
import java.util.Map;

/**
 * Renders both the cage model and the familiar snapshot stored in a cage item.
 */
public class FamiliarCageItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final Map<String, Entity> cachedEntities = new HashMap<>();
    private Level cachedLevel;

    public FamiliarCageItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
            Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource bufferSource,
                             int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();

        poseStack.pushPose();
        minecraft.getBlockRenderer().renderSingleBlock(
            ModBlocks.FAMILIAR_CAGE.get().defaultBlockState(),
            poseStack,
            bufferSource,
            packedLight,
            packedOverlay,
            ModelData.EMPTY,
            null);
        poseStack.popPose();

        if (minecraft.level == null || !stack.hasTag()
            || !stack.getTag().contains("FamiliarEntity")) {
            return;
        }

        CompoundTag familiarTag = stack.getTag().getCompound("FamiliarEntity");
        String serializedTag = familiarTag.toString();
        if (cachedLevel != minecraft.level) {
            cachedEntities.clear();
            cachedLevel = minecraft.level;
        }

        Entity entity = cachedEntities.get(serializedTag);
        if (entity == null) {
            entity = EntityType.create(familiarTag.copy(), minecraft.level).orElse(null);
            if (entity == null) {
                return;
            }
            cachedEntities.put(serializedTag, entity);
        }

        FamiliarCageRenderer.renderCapturedEntity(entity, poseStack, bufferSource, packedLight);
    }
}
