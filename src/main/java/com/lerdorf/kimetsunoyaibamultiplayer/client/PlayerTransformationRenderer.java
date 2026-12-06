package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BreathingSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.DaughterEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.DemonSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.RuiFatherEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.mixin.WalkAnimationStateAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reuses the selected entity renderer's base model and texture for a player.
 * The temporary render entity is never added to the world and its renderer
 * layers are disabled, so equipment and entity-only overlays cannot appear.
 */
@Mod.EventBusSubscriber(
    modid = KimetsunoyaibaMultiplayer.MODID,
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerTransformationRenderer {
    private static final Map<UUID, TransformationState> TRANSFORMATIONS = new HashMap<>();
    private static final Map<UUID, Entity> RENDER_ENTITIES = new HashMap<>();

    private record TransformationState(ResourceLocation entityType, int skinIndex) {
    }

    private PlayerTransformationRenderer() {
    }

    public static void setTransformation(UUID playerUUID, ResourceLocation entityType, int skinIndex) {
        if (entityType == null) {
            TRANSFORMATIONS.remove(playerUUID);
            RENDER_ENTITIES.remove(playerUUID);
        } else {
            TRANSFORMATIONS.put(playerUUID, new TransformationState(entityType, skinIndex));
            Entity existing = RENDER_ENTITIES.get(playerUUID);
            if (existing != null
                && !entityType.equals(BuiltInRegistries.ENTITY_TYPE.getKey(existing.getType()))) {
                RENDER_ENTITIES.remove(playerUUID);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        TransformationState transformation = TRANSFORMATIONS.get(player.getUUID());
        if (transformation == null) {
            return;
        }

        Entity renderEntity = getOrCreateRenderEntity(player, transformation.entityType());
        if (renderEntity == null) {
            return;
        }

        copyPlayerState(player, renderEntity, transformation);
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        PoseStack poseStack = event.getPoseStack();

        // The player dispatcher has already translated the pose stack to the
        // player's world position. Render only the target's base model; entity
        // armor, held-item, sword-display, and overlay layers are deliberately
        // suppressed because this is a player-model replacement.
        renderBaseModelOnly(dispatcher.getRenderer(renderEntity), renderEntity,
            player.getYRot(), event.getPartialTick(), poseStack,
            event.getMultiBufferSource(), event.getPackedLight());
        event.setCanceled(true);
    }

    private static Entity getOrCreateRenderEntity(AbstractClientPlayer player,
                                                   ResourceLocation transformation) {
        Entity current = RENDER_ENTITIES.get(player.getUUID());
        if (current != null
            && transformation.equals(BuiltInRegistries.ENTITY_TYPE.getKey(current.getType()))
            && current.level() == player.level()) {
            return current;
        }

        return BuiltInRegistries.ENTITY_TYPE.getOptional(transformation)
            .map(type -> {
                Entity created = type.create(player.level());
                if (created != null) {
                    RENDER_ENTITIES.put(player.getUUID(), created);
                }
                return created;
            })
            .orElse(null);
    }

    private static void copyPlayerState(AbstractClientPlayer player, Entity renderEntity,
                                        TransformationState transformation) {
        renderEntity.moveTo(player.getX(), player.getY(), player.getZ(),
            player.getYRot(), player.getXRot());
        renderEntity.xOld = player.xOld;
        renderEntity.yOld = player.yOld;
        renderEntity.zOld = player.zOld;
        renderEntity.yRotO = player.yRotO;
        renderEntity.xRotO = player.xRotO;
        renderEntity.setDeltaMovement(player.getDeltaMovement());
        renderEntity.setOnGround(player.onGround());
        renderEntity.setSprinting(player.isSprinting());
        renderEntity.setPose(player.getPose());
        renderEntity.setShiftKeyDown(player.isShiftKeyDown());
        renderEntity.setInvisible(player.isInvisible());
        renderEntity.tickCount = player.tickCount;

        if (renderEntity instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setSprinting(player.isSprinting());
        }
        if (renderEntity instanceof LivingEntity living) {
            living.setYHeadRot(player.getYHeadRot());
            living.setYRot(player.getYRot());
            living.setXRot(player.getXRot());
            living.yBodyRot = player.yBodyRot;
            living.attackAnim = player.attackAnim;
            living.oAttackAnim = player.oAttackAnim;
            living.swinging = player.swinging;
            living.swingTime = player.swingTime;
            living.swingingArm = player.swingingArm;
            living.hurtTime = player.hurtTime;
            living.hurtDuration = player.hurtDuration;
            living.deathTime = player.deathTime;
            living.setSwimming(player.isSwimming());
            copyWalkAnimation(player, living);
        }

        applySkin(renderEntity, transformation.entityType(), transformation.skinIndex());
    }

    private static void copyWalkAnimation(AbstractClientPlayer player, LivingEntity renderEntity) {
        WalkAnimationStateAccessor source = (WalkAnimationStateAccessor) (Object)
            player.walkAnimation;
        WalkAnimationStateAccessor target = (WalkAnimationStateAccessor) (Object)
            renderEntity.walkAnimation;
        target.kimetsunoyaibamultiplayer$setPosition(source.kimetsunoyaibamultiplayer$getPosition());
        target.kimetsunoyaibamultiplayer$setSpeed(source.kimetsunoyaibamultiplayer$getSpeed());
        target.kimetsunoyaibamultiplayer$setSpeedOld(
            source.kimetsunoyaibamultiplayer$getSpeedOld());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void renderBaseModelOnly(EntityRenderer renderer, Entity entity,
                                            float yaw, float partialTick, PoseStack poseStack,
                                            net.minecraft.client.renderer.MultiBufferSource buffer,
                                            int packedLight) {
        List<LayerSnapshot> layers = temporarilyHideRendererLayers(renderer);
        try {
            renderer.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
        } finally {
            for (LayerSnapshot snapshot : layers) {
                snapshot.restore();
            }
        }
    }

    private static List<LayerSnapshot> temporarilyHideRendererLayers(EntityRenderer renderer) {
        List<LayerSnapshot> snapshots = new ArrayList<>();
        for (Class<?> type = renderer.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!List.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    if (!field.trySetAccessible()) {
                        continue;
                    }
                    Object value = field.get(renderer);
                    if (!(value instanceof List<?> layerList) || layerList.isEmpty()
                        || !looksLikeRenderLayer(layerList.get(0))) {
                        continue;
                    }
                    LayerSnapshot snapshot = new LayerSnapshot(layerList);
                    layerList.clear();
                    snapshots.add(snapshot);
                } catch (Exception ignored) {
                    // A renderer with inaccessible layers should still render normally.
                }
            }
        }
        return snapshots;
    }

    private static boolean looksLikeRenderLayer(Object value) {
        String className = value.getClass().getName();
        return className.endsWith("Layer") || className.contains(".layers.");
    }

    private record LayerSnapshot(List layerList, List original) {
        private LayerSnapshot(List layerList) {
            this(layerList, new ArrayList(layerList));
        }

        private void restore() {
            layerList.clear();
            layerList.addAll(original);
        }
    }

    private static void applySkin(Entity renderEntity, ResourceLocation entityType, int skinIndex) {
        int safeSkinIndex = Math.max(0, skinIndex);
        if (renderEntity instanceof DemonSlayerEntity demonSlayer) {
            int max = "demon_slayer_female".equals(entityType.getPath()) ? 9 : 6;
            demonSlayer.setTextureIndex(Math.min(safeSkinIndex, max - 1));
        } else if (renderEntity instanceof DaughterEntity daughter) {
            daughter.setHumanForm(safeSkinIndex == 1);
        } else if (renderEntity instanceof RuiFatherEntity ruiFather) {
            ruiFather.setMolted(safeSkinIndex == 1);
        } else if (renderEntity instanceof BreathingSlayerEntity slayer
            && ("kanroji".equals(entityType.getPath())
                || "kanae".equals(entityType.getPath())
                || "kanawo".equals(entityType.getPath()))) {
            slayer.setDemonized(safeSkinIndex == 1);
        }
    }
}
