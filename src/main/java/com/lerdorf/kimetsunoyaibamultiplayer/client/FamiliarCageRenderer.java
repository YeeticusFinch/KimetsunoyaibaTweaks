package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.FamiliarCageBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.HashMap;
import java.util.Map;

public class FamiliarCageRenderer implements BlockEntityRenderer<FamiliarCageBlockEntity> {
    private final Map<BlockPos, CachedEntity> cachedEntities = new HashMap<>();

    public FamiliarCageRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FamiliarCageBlockEntity cage, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        CompoundTag tag = cage.getFamiliarTag();
        if (tag == null || cage.getLevel() == null) {
            cachedEntities.remove(cage.getBlockPos());
            return;
        }

        String id = tag.getString("id");
        String serializedTag = tag.toString();
        CachedEntity cached = cachedEntities.get(cage.getBlockPos());
        if (cached == null || !id.equals(cached.id) || !serializedTag.equals(cached.serializedTag)) {
            Entity entity = EntityType.create(tag.copy(), cage.getLevel()).orElse(null);
            if (entity == null) {
                cachedEntities.remove(cage.getBlockPos());
                return;
            }
            cached = new CachedEntity(entity, id, serializedTag);
            cachedEntities.put(cage.getBlockPos(), cached);
        }

        Entity cachedEntity = cached.entity;
        renderCapturedEntity(cachedEntity, poseStack, buffer, packedLight);
    }

    /**
     * Renders the captured snapshot in either a placed cage or the cage item.
     */
    public static void renderCapturedEntity(Entity entity, PoseStack poseStack,
                                            MultiBufferSource buffer, int packedLight) {
        // A kasugai crow can have the invisibility effect used by the mirror
        // system saved in its NBT. That effect is for the live world entity,
        // not for the captured display snapshot.
        entity.setInvisible(false);
        entity.tickCount = 0;
        entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
        entity.setYRot(0.0F);
        entity.yRotO = 0.0F;
        entity.setXRot(0.0F);
        entity.xRotO = 0.0F;
        if (entity instanceof LivingEntity living) {
            living.setYBodyRot(0.0F);
            living.yBodyRotO = 0.0F;
            living.setYHeadRot(0.0F);
            living.yHeadRotO = 0.0F;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.08D, 0.5D);
        poseStack.scale(renderScale(entity), renderScale(entity), renderScale(entity));
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        LivingEntity previousRenderEntity = EntityRenderContext.getCurrentEntity();
        try {
            dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F,
                poseStack, buffer, packedLight);
        } finally {
            // Rendering the captured entity fires nested living-entity render
            // events. Those events update/clear EntityRenderContext, which
            // would otherwise make the surrounding player's GeckoLib sheath
            // sword render as if it had no owning entity.
            if (previousRenderEntity != null) {
                EntityRenderContext.setCurrentEntity(previousRenderEntity);
            } else {
                EntityRenderContext.clearCurrentEntity();
            }
            poseStack.popPose();
        }
    }

    private static float renderScale(Entity entity) {
        String id = EntityType.getKey(entity.getType()).getPath();
        if ("kasugai_crow".equals(id)) {
            // Familiar cages store the base mod's kasugai_crow, not the
            // geckolib_crow mirror. The old special case only matched the
            // mirror ID, so it never affected the crow shown in the cage.
            return 0.90F;
        }
        if ("geckolib_crow".equals(id)) {
            return 1.80F;
        }
        if ("eye_familiar".equals(id)) {
            return 1.50F;
        }
        if ("princess".equals(id)) {
            return 0.675F;
        }
        return 0.45F;
    }

    private record CachedEntity(Entity entity, String id, String serializedTag) {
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
