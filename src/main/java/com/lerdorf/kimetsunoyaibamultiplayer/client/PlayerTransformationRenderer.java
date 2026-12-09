package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.mixin.LivingEntityRendererAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Native player appearance replacement for /transform.
 *
 * <p>The player entity and PlayerRenderer remain untouched.  During a normal
 * PlayerRenderer call only its PlayerModel field is temporarily replaced.  The
 * renderer still performs vanilla player interpolation, setupAnim, armor/item
 * layers, name tags, shadows, PlayerAnimator hooks, and third-party layers.</p>
 */
@Mod.EventBusSubscriber(
    modid = KimetsunoyaibaMultiplayer.MODID,
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerTransformationRenderer {
    private static final Map<UUID, TransformationState> TRANSFORMATIONS = new HashMap<>();
    private static final Map<PlayerRenderer, ModelSwap> ACTIVE_SWAPS = new IdentityHashMap<>();
    private static final Map<String, PlayerModel<AbstractClientPlayer>> FIRST_PERSON_MODELS =
        new HashMap<>();
    private static volatile TransformedPlayerRenderer GEO_RENDERER;

    private PlayerTransformationRenderer() {
    }

    public static void setTransformation(UUID playerUUID, ResourceLocation appearanceId,
                                         int skinIndex) {
        if (appearanceId == null) {
            TRANSFORMATIONS.remove(playerUUID);
        } else {
            TRANSFORMATIONS.put(playerUUID,
                new TransformationState(appearanceId, Math.max(0, skinIndex)));
        }

        AbstractClientPlayer localPlayer =
            net.minecraft.client.Minecraft.getInstance().player;
        if (localPlayer != null && localPlayer.getUUID().equals(playerUUID)) {
            PunchyCompat.setUseMinecraftHands(
                appearanceId != null);
        }
    }

    /**
     * Installs the transformed model before PlayerRenderer.setModelProperties
     * and before the renderer posts RenderPlayerEvent.Pre.  This ordering is
     * important: vanilla must initialize visibility and arm poses on the
     * replacement model, not on the original player model.
     */
    public static void beginRender(PlayerRenderer renderer, AbstractClientPlayer player) {
        ModelSwap existing = ACTIVE_SWAPS.get(renderer);
        if (existing != null && existing.playerUUID().equals(player.getUUID())) {
            return;
        }
        if (existing != null) {
            restore(renderer, existing);
            ACTIVE_SWAPS.remove(renderer);
        }

        TransformationState state = TRANSFORMATIONS.get(player.getUUID());
        if (state == null
            || Config.transformationRenderMode != Config.TransformationRenderMode.MESH_REPLACEMENT) {
            return;
        }
        TransformationAppearance appearance =
            TransformationAppearanceRegistry.get(state.appearanceId());
        if (appearance == null) {
            return;
        }

        try {
            EntityModel<?> current =
                ((LivingEntityRendererAccessor) (Object) renderer)
                    .kimetsunoyaibamultiplayer$getModel();
            if (!(current instanceof PlayerModel<?>)) {
                return;
            }

            boolean slim = "slim".equals(player.getModelName());
            PlayerModel<AbstractClientPlayer> replacement =
                TransformationPlayerModelFactory.create(appearance, state.skinIndex(), slim);
            ModelSwap swap = new ModelSwap(player.getUUID(), current, replacement);
            ((LivingEntityRendererAccessor) (Object) renderer)
                .kimetsunoyaibamultiplayer$setModel(replacement);
            ACTIVE_SWAPS.put(renderer, swap);
        } catch (Throwable throwable) {
            // A broken resource-pack model must not prevent a normal player
            // from rendering.
            System.err.println("[KnY-MP] Failed to replace player model: " + throwable);
        }
    }

    /**
     * Called by the PlayerRenderer mixin at method return, including the
     * cancellation-return path of another RenderPlayerEvent listener.
     */
    public static void endRender(PlayerRenderer renderer) {
        ModelSwap swap = ACTIVE_SWAPS.remove(renderer);
        if (swap != null) {
            restore(renderer, swap);
        }
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        AbstractClientPlayer player = event.getPlayer();
        TransformationState state = TRANSFORMATIONS.get(player.getUUID());
        if (state == null) {
            return;
        }
        TransformationAppearance appearance =
            TransformationAppearanceRegistry.get(state.appearanceId());
        if (appearance == null) {
            return;
        }
        ResourceLocation texture = getTransformationTexture(player, appearance, state.skinIndex());

        try {
            PlayerModel<AbstractClientPlayer> model;
            float scale = 1.0F;
            if (Config.transformationRenderMode
                != Config.TransformationRenderMode.TEXTURE_REPLACEMENT) {
                boolean slim = "slim".equals(player.getModelName());
                String key = state.appearanceId() + "|" + state.skinIndex() + "|" + slim;
                model = FIRST_PERSON_MODELS.get(key);
                if (model == null) {
                    model = TransformationPlayerModelFactory.create(
                        appearance, state.skinIndex(), slim);
                    FIRST_PERSON_MODELS.put(key, model);
                }
                scale = appearance.scale();
            } else {
                net.minecraft.client.renderer.entity.EntityRenderer<?> entityRenderer =
                    net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher()
                        .getRenderer(player);
                if (!(entityRenderer instanceof PlayerRenderer playerRenderer)) {
                    return;
                }
                model = playerRenderer.getModel();
            }
            TransformationPlayerModelFactory.renderFirstPersonArm(
                model, player, event.getArm(), event.getPoseStack(),
                event.getMultiBufferSource(), event.getPackedLight(),
                texture, scale);
            event.setCanceled(true);
        } catch (Throwable throwable) {
            System.err.println("[KnY-MP] Failed to render transformed first-person arm: "
                + throwable);
        }
    }

    public static ResourceLocation getTextureOverride(AbstractClientPlayer player) {
        if (Config.transformationRenderMode
            == Config.TransformationRenderMode.GEO_REPLACED_ENTITY_RENDERER) {
            return null;
        }
        TransformationState state = TRANSFORMATIONS.get(player.getUUID());
        if (state == null) {
            return null;
        }
        TransformationAppearance appearance =
            TransformationAppearanceRegistry.get(state.appearanceId());
        return appearance == null
            ? null
            : getTransformationTexture(player, appearance, state.skinIndex());
    }

    public static ResourceLocation getAppearanceId(AbstractClientPlayer player) {
        TransformationState state = player == null
            ? null : TRANSFORMATIONS.get(player.getUUID());
        return state == null ? null : state.appearanceId();
    }

    public static int getSkinIndex(AbstractClientPlayer player) {
        TransformationState state = player == null
            ? null : TRANSFORMATIONS.get(player.getUUID());
        return state == null ? 0 : state.skinIndex();
    }

    public static float getScale(AbstractClientPlayer player) {
        if (Config.transformationRenderMode
            != Config.TransformationRenderMode.MESH_REPLACEMENT) {
            return 1.0F;
        }
        TransformationState state = TRANSFORMATIONS.get(player.getUUID());
        if (state == null) {
            return 1.0F;
        }
        TransformationAppearance appearance =
            TransformationAppearanceRegistry.get(state.appearanceId());
        return appearance == null ? 1.0F : appearance.scale();
    }

    /**
     * Returns the selected transformation texture when it is available. A
     * missing optional/base-mod texture falls back to the player's actual skin
     * instead of binding Minecraft's purple missing-texture image.
     */
    public static ResourceLocation getTransformationTexture(
        AbstractClientPlayer player, TransformationAppearance appearance, int skinIndex) {
        ResourceLocation texture = appearance == null
            ? null : appearance.textureForSkin(skinIndex);
        if (texture != null
            && net.minecraft.client.Minecraft.getInstance().getResourceManager()
                .getResource(texture).isPresent()) {
            return texture;
        }
        return player == null
            ? ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "textures/entity/mob_slayer_1.png")
            : player.getSkinTextureLocation();
    }

    /**
     * Creates the one GeckoLib replacement renderer after the dispatcher has
     * created its renderer context.  The renderer is selected per player by
     * the dispatcher mixin, so ordinary players keep their normal renderer.
     */
    public static void initializeGeoRenderer(
        net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
        if (GEO_RENDERER == null) {
            GEO_RENDERER = new TransformedPlayerRenderer(context);
        }
    }

    public static EntityRenderer<?> getGeoRenderer(Entity entity) {
        if (!(entity instanceof AbstractClientPlayer player)
            || Config.transformationRenderMode
                != Config.TransformationRenderMode.GEO_REPLACED_ENTITY_RENDERER
            || TRANSFORMATIONS.get(player.getUUID()) == null) {
            return null;
        }
        return GEO_RENDERER;
    }

    private static void restore(PlayerRenderer renderer, ModelSwap swap) {
        LivingEntityRendererAccessor accessor =
            (LivingEntityRendererAccessor) (Object) renderer;
        if (accessor.kimetsunoyaibamultiplayer$getModel() == swap.replacement()) {
            accessor.kimetsunoyaibamultiplayer$setModel(swap.original());
        }
    }

    private record TransformationState(ResourceLocation appearanceId, int skinIndex) {
    }

    private record ModelSwap(UUID playerUUID, EntityModel<?> original,
                             PlayerModel<?> replacement) {
    }
}
