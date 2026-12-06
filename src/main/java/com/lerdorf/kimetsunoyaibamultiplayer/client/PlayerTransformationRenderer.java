package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Renders a transformed player through the normal renderer for the selected
 * entity type. The replacement entity is never added to the world.
 */
@Mod.EventBusSubscriber(
    modid = KimetsunoyaibaMultiplayer.MODID,
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerTransformationRenderer {
    private static final Map<UUID, ResourceLocation> TRANSFORMATIONS = new HashMap<>();
    private static final Map<UUID, Entity> RENDER_ENTITIES = new HashMap<>();

    private PlayerTransformationRenderer() {
    }

    public static void setTransformation(UUID playerUUID, ResourceLocation entityType) {
        if (entityType == null) {
            TRANSFORMATIONS.remove(playerUUID);
            RENDER_ENTITIES.remove(playerUUID);
        } else {
            TRANSFORMATIONS.put(playerUUID, entityType);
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
        ResourceLocation transformation = TRANSFORMATIONS.get(player.getUUID());
        if (transformation == null) {
            return;
        }

        Entity renderEntity = getOrCreateRenderEntity(player, transformation);
        if (renderEntity == null) {
            return;
        }

        copyPlayerState(player, renderEntity);
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        PoseStack poseStack = event.getPoseStack();

        // The player dispatcher has already translated the pose stack to the
        // player's world position, so render directly through the replacement
        // entity's registered renderer rather than dispatching a second time.
        dispatcher.getRenderer(renderEntity).render(renderEntity, player.getYRot(),
            event.getPartialTick(), poseStack, event.getMultiBufferSource(), event.getPackedLight());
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

    private static void copyPlayerState(AbstractClientPlayer player, Entity renderEntity) {
        renderEntity.moveTo(player.getX(), player.getY(), player.getZ(),
            player.getYRot(), player.getXRot());
        renderEntity.setDeltaMovement(player.getDeltaMovement());
        renderEntity.setPose(player.getPose());
        renderEntity.setShiftKeyDown(player.isShiftKeyDown());
        renderEntity.tickCount = player.tickCount;

        if (renderEntity instanceof Mob mob) {
            mob.setNoAi(true);
        }
        if (renderEntity instanceof LivingEntity living) {
            living.setYHeadRot(player.getYHeadRot());
            living.setYRot(player.getYRot());
            living.setXRot(player.getXRot());
            living.yBodyRot = player.yBodyRot;
        }
    }
}
