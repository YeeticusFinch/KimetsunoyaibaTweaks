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
import net.minecraft.world.phys.Vec3;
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
    private static final int[] BIOKINESES_FRAGMENT_GROUP_COUNTS =
        {136, 136, 112, 112, 112, 112};
    private static final Map<UUID, TransformationState> TRANSFORMATIONS = new HashMap<>();
    private static final Map<UUID, Integer> BIOKINESES_EMERGENCY_PHASES = new HashMap<>();
    private static final Map<UUID, long[]> BIOKINESES_DESTROYED_FRAGMENTS = new HashMap<>();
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

    public static void setBiokinesesEmergency(UUID playerUUID, boolean active, int phase) {
        setBiokinesesEmergency(playerUUID, active, phase, null);
    }

    public static void setBiokinesesEmergency(UUID playerUUID, boolean active, int phase,
                                              long[] destroyedFragments) {
        if (active) {
            BIOKINESES_EMERGENCY_PHASES.put(playerUUID, Math.max(0, phase));
            BIOKINESES_DESTROYED_FRAGMENTS.put(playerUUID,
                destroyedFragments == null ? new long[0] : destroyedFragments.clone());
        } else {
            BIOKINESES_EMERGENCY_PHASES.remove(playerUUID);
            BIOKINESES_DESTROYED_FRAGMENTS.remove(playerUUID);
        }
    }

    public static boolean isBiokinesesEmergency(AbstractClientPlayer player) {
        return player != null && BIOKINESES_EMERGENCY_PHASES.containsKey(player.getUUID());
    }

    public static int getBiokinesesEmergencyPhase(AbstractClientPlayer player) {
        return player == null
            ? -1 : BIOKINESES_EMERGENCY_PHASES.getOrDefault(player.getUUID(), -1);
    }

    /**
     * Returns the exploded-phase visual offset for the shredded body.
     *
     * <p>The offset is intentionally relative to the player rather than a
     * second entity. This keeps the detached body loosely following its owner
     * while the bounded vector guarantees it never drifts more than 8.5 blocks
     * away (and therefore remains within the requested 10-block range).</p>
     */
    public static Vec3 getBiokinesesEmergencyRenderOffset(
        AbstractClientPlayer player, float partialTick) {
        if (player == null || getBiokinesesEmergencyPhase(player) != 1) {
            return Vec3.ZERO;
        }

        long uuidBits = player.getUUID().getMostSignificantBits()
            ^ player.getUUID().getLeastSignificantBits();
        double seed = (uuidBits & 0xFFFFL) * (Math.PI * 2.0D / 65536.0D);
        double time = (player.tickCount + partialTick) * 0.04D;
        Vec3 offset = new Vec3(
            Math.sin(time * 0.73D + seed) * 4.5D
                + Math.cos(time * 0.29D + seed * 1.7D) * 1.8D,
            3.0D + Math.sin(time * 0.41D + seed * 0.8D) * 1.8D
                + Math.cos(time * 0.17D + seed) * 0.7D,
            Math.cos(time * 0.57D + seed) * 4.5D
                + Math.sin(time * 0.23D + seed * 1.3D) * 1.8D);
        double distance = offset.length();
        return distance > 8.5D ? offset.scale(8.5D / distance) : offset;
    }

    public static boolean isBiokinesesFragmentDestroyed(AbstractClientPlayer player,
                                                         String boneName) {
        if (!isBiokinesesEmergency(player) || boneName == null) {
            return false;
        }

        int group;
        if (boneName.startsWith("head_bb_main_")) {
            group = 0;
        } else if (boneName.startsWith("torso_bb_main_")) {
            group = 1;
        } else if (boneName.startsWith("right_arm_bb_main_")) {
            group = 2;
        } else if (boneName.startsWith("left_arm_bb_main_")) {
            group = 3;
        } else if (boneName.startsWith("right_leg_bb_main_")) {
            group = 4;
        } else if (boneName.startsWith("left_leg_bb_main_")) {
            group = 5;
        } else {
            return false;
        }

        int separator = boneName.lastIndexOf('_');
        if (separator < 0 || separator + 1 >= boneName.length()) {
            return false;
        }
        int number;
        try {
            number = Integer.parseInt(boneName.substring(separator + 1));
        } catch (NumberFormatException exception) {
            return false;
        }
        int index = number - 1;
        for (int previousGroup = 0; previousGroup < group; previousGroup++) {
            index += BIOKINESES_FRAGMENT_GROUP_COUNTS[previousGroup];
        }
        long[] destroyed = BIOKINESES_DESTROYED_FRAGMENTS.get(player.getUUID());
        return number >= 1 && number <= BIOKINESES_FRAGMENT_GROUP_COUNTS[group] && destroyed != null
            && index / Long.SIZE < destroyed.length
            && (destroyed[index / Long.SIZE] & (1L << (index % Long.SIZE))) != 0L;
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
                scale = appearance.scaleForSkin(state.skinIndex());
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
        return appearance == null
            ? 1.0F : appearance.scaleForSkin(state.skinIndex());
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
            || (!isBiokinesesEmergency(player)
                && (Config.transformationRenderMode
                    != Config.TransformationRenderMode.GEO_REPLACED_ENTITY_RENDERER
                    || TRANSFORMATIONS.get(player.getUUID()) == null))) {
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
