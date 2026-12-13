package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.client.particles.SwordParticleHandler;
import com.mojang.logging.LogUtils;
import dev.kosmx.playerAnim.api.layered.AnimationStack;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Pair;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AnimationSyncHandler {
    private static final int PLAYER_ANIMATION_PRIORITY = 1000;
    private static final Map<UUID, ActiveAnimation> syncedAnimations = new HashMap<>();
    private static final Map<UUID, LocalAnimation> localAnimations = new HashMap<>();

    private static final class LocalAnimation {
        final String name;
        final ModifierLayer<IAnimation> layer;
        final int priority;

        LocalAnimation(String name, ModifierLayer<IAnimation> layer, int priority) {
            this.name = name;
            this.layer = layer;
            this.priority = priority;
        }
    }

    private static class ActiveAnimation {
        ModifierLayer<IAnimation> modifierLayer;
        ResourceLocation animationId;
        int layerPriority;
        int lastUpdateTick;

        ActiveAnimation(ModifierLayer<IAnimation> layer, ResourceLocation id, int layerPriority) {
            this.modifierLayer = layer;
            this.animationId = id;
            this.layerPriority = layerPriority;
            this.lastUpdateTick = 0;
        }
    }

    public static void handleAnimationSync(UUID playerUUID, ResourceLocation animationId, int currentTick,
                                          int animationLength, boolean isLooping, boolean stopAnimation, KeyframeAnimation animationData) {
        handleAnimationSync(playerUUID, animationId, currentTick, animationLength, isLooping, stopAnimation, animationData, ItemStack.EMPTY, null);
    }

    public static void handleAnimationSync(UUID playerUUID, ResourceLocation animationId, int currentTick,
                                          int animationLength, boolean isLooping, boolean stopAnimation, KeyframeAnimation animationData,
                                          ItemStack swordItem, ResourceLocation particleType) {
        handleAnimationSync(playerUUID, animationId, currentTick, animationLength, isLooping, stopAnimation, animationData, swordItem, particleType, 1.0f, 3000);
    }

    public static void handleAnimationSync(UUID playerUUID, ResourceLocation animationId, int currentTick,
                                          int animationLength, boolean isLooping, boolean stopAnimation, KeyframeAnimation animationData,
                                          ItemStack swordItem, ResourceLocation particleType, float speed, int layerPriority) {
        if (Config.logDebug) {
            Log.info("handleAnimationSync called: player={}, animation={}, tick={}, stop={}",
                playerUUID, animationId, currentTick, stopAnimation);
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (Config.logDebug) {
                Log.warn("Cannot handle animation sync - no level or player available");
            }
            return;
        }

        // Don't skip local player - they need to receive animations from breathing forms
        Player targetPlayer = mc.level.getPlayerByUUID(playerUUID);
        if (targetPlayer == null) {
            Log.warn("Could not find player with UUID {} in level", playerUUID);
            return;
        }
        if (!(targetPlayer instanceof AbstractClientPlayer)) {
            Log.warn("Player {} is not an AbstractClientPlayer, type: {}",
                targetPlayer.getName().getString(), targetPlayer.getClass().getSimpleName());
            return;
        }

        if (Config.logDebug) {
            Log.info("Found target player: {}", targetPlayer.getName().getString());
        }

        AbstractClientPlayer clientPlayer = (AbstractClientPlayer) targetPlayer;

        // Send debug chat message about receiving animation
        if (Config.onScreenDebug && mc.player != null) {
            if (stopAnimation || animationId == null) {
                mc.player.displayClientMessage(
                    Component.literal("§e[AnimSync] " + targetPlayer.getName().getString() + " stopped animation"),
                    true
                );
            } else {
                mc.player.displayClientMessage(
                    Component.literal("§b[AnimSync] " + targetPlayer.getName().getString() + " playing: " + animationId.getPath()),
                    true
                );
            }
        }

        if (stopAnimation || animationId == null) {
            stopPlayerAnimation(playerUUID, clientPlayer, animationId, layerPriority);
        } else {
            playAnimation(playerUUID, clientPlayer, animationId, currentTick, animationLength, isLooping, animationData, speed, layerPriority);

            // Trigger GeckoLib sword animation (for Kanroji sword)
            String animationName = animationId.getPath();
            KanrojiSwordAnimationTrigger.triggerAnimation(clientPlayer, animationName);

            // Notify the animation handler so it doesn't override with movement animations
            KanrojiSwordAnimationHandler.notifyActionAnimation(playerUUID, animationName);

            // Trigger sword particles for synchronized animations if sword data is available
            if (!swordItem.isEmpty()) {
                SwordParticleHandler.spawnSwordParticles(clientPlayer, swordItem, animationName);

                if (Config.logDebug) {
                    Log.debug("Triggered synchronized sword particles for player {} with animation {}",
                        clientPlayer.getName().getString(), animationName);
                }
            }
        }
    }

    private static void playAnimation(UUID playerUUID, AbstractClientPlayer player, ResourceLocation animationId,
                                     int currentTick, int animationLength, boolean isLooping, KeyframeAnimation animationData, float speed, int layerPriority) {
        try {
            if (Config.logDebug) {
                Log.info("Attempting to play animation {} for player {} at tick {} (data present: {})",
                    animationId, player.getName().getString(), currentTick, animationData != null);
            }

            // Show a chat message to confirm sync is working
            if (Config.onScreenDebug) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.player.displayClientMessage(
                        Component.literal("§a[AnimSync] ✓ Received: " + player.getName().getString() + " -> " + animationId.getPath()),
                        true
                    );
                }
            }

            // With Mob Player Animator, we can now apply animations to other players!
            if (animationData != null) {
                if (Config.logDebug) {
                    Log.info("Using transmitted animation data for {}", animationId);
                }
                applyAnimationToPlayer(player, animationData, currentTick, playerUUID, animationId, speed, layerPriority);
            } else {
                // Try to find the animation from the registry
                KeyframeAnimation foundAnimation = findAnimationAlternative(animationId);
                if (foundAnimation != null) {
                    if (Config.logDebug) {
                        Log.info("Found animation {} via registry lookup", animationId);
                    }
                    applyAnimationToPlayer(player, foundAnimation, currentTick, playerUUID, animationId, speed, layerPriority);
                } else {
                    // Create a fallback animation using kimetsunoyaiba animations
                    if (Config.logDebug) {
                        Log.info("Creating fallback animation for {} on player {}", animationId, player.getName().getString());
                    }
                    createFallbackAnimation(player, animationId, playerUUID, speed, layerPriority);
                }
            }

        } catch (Exception e) {
            Log.error("Failed to process animation for player {}", player.getName().getString(), e);
        }
    }

    private static void stopPlayerAnimation(UUID playerUUID, AbstractClientPlayer player,
                                            ResourceLocation animationId, int layerPriority) {
        try {
            ActiveAnimation activeAnim = syncedAnimations.remove(playerUUID);
            AnimationStack animationStack = PlayerAnimationAccess.getPlayerAnimLayer(player);
            int requestedLayer = layerPriority > 0 ? layerPriority : 3000;

            if (activeAnim != null && activeAnim.modifierLayer != null) {
                // Clear the modifier before removing its layer. This also handles a
                // cancellation thread that has already detached the animation.
                try {
                    activeAnim.modifierLayer.setAnimation(null);
                } catch (Exception ignored) {
                    // Removing the layer below is still sufficient to clear the pose.
                }
            }

            if (animationStack != null) {
                // Do not rely solely on syncedAnimations: local playback and packet
                // delivery can race, leaving the action layer untracked.
                removeAllLayersAtPriority(animationStack, requestedLayer);

                // Also remove a stale tracked layer if an older animation was recorded
                // under a different priority (for example, a legacy fallback layer).
                if (activeAnim != null && activeAnim.layerPriority != requestedLayer) {
                    removeAllLayersAtPriority(animationStack, activeAnim.layerPriority);
                }

                if (Config.logDebug) {
                    Log.info("Successfully stopped animation for player {}", player.getName().getString());
                }
            }
        } catch (Exception e) {
            Log.error("Failed to stop animation for player {}", player.getName().getString(), e);
        }
    }

    /**
     * Removes a layer by API priority and purges duplicate entries left by
     * interrupted local playback. PlayerAnimator normally keeps one entry per
     * priority, but a cancellation thread can race layer replacement.
     */
    private static void removeAllLayersAtPriority(AnimationStack animationStack, int priority) {
        try {
            animationStack.removeLayer(priority);
        } catch (Exception ignored) {
            // Reflection below may still be able to purge a stale entry.
        }
        try {
            Field layersField = AnimationStack.class.getDeclaredField("layers");
            layersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Pair<Integer, IAnimation>> layers =
                (List<Pair<Integer, IAnimation>>) layersField.get(animationStack);
            layers.removeIf(layer -> layer.getLeft() == priority);
        } catch (Exception ignored) {
            // The public removal above is sufficient for normal stacks.
        }
    }

    private static void applyAnimationToPlayer(AbstractClientPlayer player, KeyframeAnimation animation, int currentTick, UUID playerUUID, ResourceLocation animationId, float speed, int layerPriority) {
        try {
            AnimationStack animationStack = PlayerAnimationAccess.getPlayerAnimLayer(player);
            if (animationStack == null) {
                if (Config.logDebug) {
                    Log.warn("Animation stack is null for player {}", player.getName().getString());
                }
                return;
            }

            // Remove any existing animation for this player on the same layer
            ActiveAnimation activeAnim = syncedAnimations.get(playerUUID);
            if (activeAnim != null && activeAnim.modifierLayer != null) {
                activeAnim.modifierLayer.setAnimation(null);
            }

            // Remove old layer
            removeAllLayersAtPriority(animationStack, layerPriority);

            // Create new animation player with the received animation and speed
            KeyframeAnimationPlayer newAnimation = Math.abs(speed - 1.0f) > 0.01
                ? new com.lerdorf.kimetsunoyaibamultiplayer.SpeedControlledAnimation(animation, speed)
                : new KeyframeAnimationPlayer(animation);

            // Create modifier layer and set the animation
            ModifierLayer<IAnimation> modifierLayer = new ModifierLayer<>();
            modifierLayer.setAnimation(newAnimation);
            if (PlayerHeadFacingArmModifier.supports(animationId.getPath())) {
                modifierLayer.addModifierLast(new PlayerHeadFacingArmModifier(player, animationId.getPath()));
            }

            // Add to animation stack with specified layer priority
            animationStack.addAnimLayer(layerPriority, modifierLayer);

            // Track the animation
            syncedAnimations.put(playerUUID, new ActiveAnimation(modifierLayer, animationId, layerPriority));

            if (Config.logDebug) {
                Log.info("Successfully applied animation {} to player {} (speed={}, layer={})", animationId, player.getName().getString(), speed, layerPriority);
            }

        } catch (Exception e) {
            Log.error("Failed to apply animation to player {}", player.getName().getString(), e);
        }
    }

    private static KeyframeAnimation findAnimationAlternative(ResourceLocation animationId) {
        try {
            String animationName = animationId.getPath();

            if (Config.logDebug) {
                Log.info("Searching for animation with name: '{}'", animationName);
            }

            // Try multiple namespace combinations
            ResourceLocation[] possibleLocations = {
                // Original ID
                animationId,
                // Custom player_animation assets from this mod
                ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", animationName),
                // Common namespaces for kimetsunoyaiba animations
                ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", animationName),
                ResourceLocation.fromNamespaceAndPath("playeranimator", animationName),
                ResourceLocation.fromNamespaceAndPath("minecraft", animationName),
                ResourceLocation.fromNamespaceAndPath("forge", animationName),
                // Try with animations/ prefix (common in some mods)
                ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "animations/" + animationName),
                ResourceLocation.fromNamespaceAndPath("playeranimator", "animations/" + animationName),
                // Try with biped/ prefix (since the JSON is biped.animation.json)
                ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "biped/" + animationName),
                ResourceLocation.fromNamespaceAndPath("playeranimator", "biped/" + animationName),
                // Try without namespace (bare name)
                ResourceLocation.fromNamespaceAndPath("", animationName)
            };

            for (ResourceLocation loc : possibleLocations) {
                try {
                    KeyframeAnimation anim = PlayerAnimationRegistry.getAnimation(loc);
                    if (anim != null) {
                        if (Config.logDebug) {
                            Log.info("Found animation '{}' at ResourceLocation: {}", animationName, loc);
                        }
                        return anim;
                    }
                } catch (Exception e) {
                    // Ignore individual lookup failures, try next one
                }
            }

            if (Config.logDebug) {
                Log.warn("Could not find animation '{}' in registry with any namespace combination", animationName);
                logAvailableAnimations();
            }

        } catch (Exception e) {
            if (Config.logDebug) {
                Log.error("Error searching for animation", e);
            }
        }
        return null;
    }

    private static void logAvailableAnimations() {
        try {
            // Try to introspect the PlayerAnimationRegistry to see what's available
            if (Config.logDebug) {
                Log.info("Attempting to log available animations in registry...");
                // This might require additional reflection to access registry contents
                // For now, just log that we tried
                Log.info("Registry introspection not implemented yet");
            }
        } catch (Exception e) {
            Log.debug("Failed to log available animations: {}", e.getMessage());
        }
    }

    private static void createFallbackAnimation(AbstractClientPlayer player, ResourceLocation animationId, UUID playerUUID, float speed, int layerPriority) {
        try {
            // Try multiple fallback animations
            String[] fallbackNames = {"sword_to_left", "punch_right", "walk", "idle"};

            for (String fallbackName : fallbackNames) {
                KeyframeAnimation fallbackAnim = findAnimationAlternative(
                    ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", fallbackName)
                );

                if (fallbackAnim != null) {
                    if (Config.logDebug) {
                        Log.info("Using fallback animation '{}' for {}", fallbackName, animationId);
                    }
                    applyAnimationToPlayer(player, fallbackAnim, 0, playerUUID,
                        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", fallbackName), speed, layerPriority);
                    return;
                }
            }

            // Last resort: create a simple test animation to show system is working
            AnimationStack animationStack = PlayerAnimationAccess.getPlayerAnimLayer(player);
            if (animationStack != null) {
                ModifierLayer<IAnimation> modifierLayer = new ModifierLayer<>();

                // Track this as an active animation
                 syncedAnimations.put(playerUUID, new ActiveAnimation(modifierLayer, animationId, 1000));

                // Add the empty modifier layer (Mob Player Animator should allow this to work on other players)
                animationStack.addAnimLayer(1000, modifierLayer);

                if (Config.logDebug) {
                    Log.info("Applied fallback empty animation layer for {} to {} (testing Mob Player Animator)", animationId, player.getName().getString());
                }

                // Show success message
                if (Config.onScreenDebug) {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null) {
                        mc.player.displayClientMessage(
                            Component.literal("§e[AnimSync] Applied fallback animation to " + player.getName().getString()),
                            true
                        );
                    }
                }

                // Remove it after a short time
                java.util.Timer timer = new java.util.Timer();
                timer.schedule(new java.util.TimerTask() {
                    @Override
                    public void run() {
                        try {
                            modifierLayer.setAnimation(null);
                            syncedAnimations.remove(playerUUID);
                            if (Config.logDebug) {
                                Log.info("Removed fallback animation for {}", player.getName().getString());
                            }
                        } catch (Exception e) {
                            // Ignore
                        }
                    }
                }, 3000); // Remove after 3 seconds
            }

        } catch (Exception e) {
            if (Config.logDebug) {
                Log.error("Failed to create fallback animation", e);
            }
        }
    }

    /**
     * Check if a synchronized animation is currently active for a player.
     */
    public static boolean isAnimationActive(UUID playerUUID, String animationName) {
        if (playerUUID == null || animationName == null || animationName.isEmpty()) {
            return false;
        }

        ActiveAnimation activeAnimation = syncedAnimations.get(playerUUID);
        if (activeAnimation == null || activeAnimation.animationId == null) {
            return false;
        }

        IAnimation animation = activeAnimation.modifierLayer == null
            ? null : activeAnimation.modifierLayer.getAnimation();
        if (animation == null || !animation.isActive()) {
            syncedAnimations.remove(playerUUID);
            return false;
        }

        return animationName.equals(activeAnimation.animationId.getPath());
    }

    /**
     * Returns the synchronized GeckoLib-compatible animation currently
     * controlling this player, or {@code null} when the player is clear.
     */
    public static String getActiveAnimationName(UUID playerUUID) {
        if (playerUUID == null) {
            return null;
        }

        ActiveAnimation activeAnimation = syncedAnimations.get(playerUUID);
        if (activeAnimation == null || activeAnimation.animationId == null
            || activeAnimation.modifierLayer == null
            || activeAnimation.modifierLayer.getAnimation() == null
            || !activeAnimation.modifierLayer.getAnimation().isActive()) {
            if (activeAnimation != null) {
                syncedAnimations.remove(playerUUID, activeAnimation);
            }
            return null;
        }

        return activeAnimation.animationId.getPath();
    }

    /**
     * Returns the active named PlayerAnimator animation when it was played
     * locally and has not yet gone through the sync packet path.
     */
    public static String getActiveAnimationName(AbstractClientPlayer player) {
        if (player == null) {
            return null;
        }

        String synced = getActiveAnimationName(player.getUUID());
        if (synced != null) {
            return synced;
        }

        LocalAnimation local = localAnimations.get(player.getUUID());
        if (local != null) {
            IAnimation animation = local.layer.getAnimation();
            if (animation != null && animation.isActive()) {
                return local.name;
            }
            localAnimations.remove(player.getUUID(), local);
        }

        try {
            AnimationStack stack = PlayerAnimationAccess.getPlayerAnimLayer(player);
            if (stack == null) {
                return null;
            }

            Field layersField = AnimationStack.class.getDeclaredField("layers");
            layersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Pair<Integer, IAnimation>> layers =
                (List<Pair<Integer, IAnimation>>) layersField.get(stack);
            String bestName = null;
            int bestPriority = Integer.MIN_VALUE;
            for (Pair<Integer, IAnimation> layer : layers) {
                if (layer.getLeft() < PLAYER_ANIMATION_PRIORITY) {
                    continue;
                }
                IAnimation animation = layer.getRight();
                if (animation == null || !animation.isActive()) {
                    continue;
                }
                if (animation instanceof ModifierLayer<?> modifier) {
                    animation = modifier.getAnimation();
                }
                if (animation instanceof KeyframeAnimationPlayer playerAnimation) {
                    KeyframeAnimation data = playerAnimation.getData();
                    String name = getAnimationDataName(data);
                    if (name != null && layer.getLeft() >= bestPriority) {
                        bestName = name;
                        bestPriority = layer.getLeft();
                    }
                }
            }
            return bestName;
        } catch (Throwable ignored) {
            // PlayerAnimator is optional and its layer internals may vary.
        }
        return null;
    }

    public static void recordLocalAnimation(
        UUID playerUUID, String animationName,
        ModifierLayer<IAnimation> layer, int priority) {
        if (playerUUID == null || animationName == null || layer == null || priority < 3000) {
            return;
        }
        localAnimations.put(playerUUID, new LocalAnimation(animationName, layer, priority));
    }

    public static void clearLocalAnimation(ModifierLayer<IAnimation> layer) {
        if (layer == null) {
            return;
        }
        localAnimations.entrySet().removeIf(entry -> entry.getValue().layer == layer);
    }

    private static String getAnimationDataName(KeyframeAnimation data) {
        if (data == null) {
            return null;
        }
        try {
            Field extraDataField = KeyframeAnimation.class.getDeclaredField("extraData");
            extraDataField.setAccessible(true);
            Object extraData = extraDataField.get(data);
            if (extraData instanceof Map<?, ?> map) {
                Object name = map.get("name");
                if (name instanceof String string && !string.isBlank()) {
                    int separator = string.lastIndexOf(':');
                    return separator >= 0 ? string.substring(separator + 1) : string;
                }
            }
        } catch (Throwable ignored) {
            // Fall through; the animation can still be detected as active.
        }
        return null;
    }

    /**
     * Detects locally played PlayerAnimator ability layers as well as
     * network-tracked layers. The base mod uses priority 1000, while lower
     * layers are reserved for locomotion and procedural overlays.
     */
    public static boolean hasActiveAbilityAnimation(AbstractClientPlayer player) {
        if (player == null) {
            return false;
        }

        String activeName = getActiveAnimationName(player);
        if (activeName != null) {
            return !isLocomotionAnimation(activeName);
        }

        try {
            AnimationStack stack = PlayerAnimationAccess.getPlayerAnimLayer(player);
            if (stack == null) {
                return false;
            }

            Field layersField = AnimationStack.class.getDeclaredField("layers");
            layersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Pair<Integer, IAnimation>> layers =
                (List<Pair<Integer, IAnimation>>) layersField.get(stack);
            for (Pair<Integer, IAnimation> layer : layers) {
                IAnimation animation = layer.getRight();
                if (layer.getLeft() >= PLAYER_ANIMATION_PRIORITY
                    && animation != null && animation.isActive()) {
                    if (animation instanceof ModifierLayer<?> modifier) {
                        animation = modifier.getAnimation();
                    }
                    if (animation instanceof KeyframeAnimationPlayer playerAnimation
                        && isLocomotionAnimation(
                            getAnimationDataName(playerAnimation.getData()))) {
                        continue;
                    }
                    return true;
                }
            }
        } catch (Throwable ignored) {
            // PlayerAnimator is optional at runtime; GeckoLib rendering must
            // continue normally when its internals differ.
        }
        return false;
    }

    private static boolean isLocomotionAnimation(String animationName) {
        if (animationName == null || animationName.isBlank()) {
            return false;
        }
        return "idle".equals(animationName)
            || "walk".equals(animationName)
            || "sprint".equals(animationName)
            || "swim".equals(animationName)
            || "sit".equals(animationName)
            || "kneel".equals(animationName)
            || animationName.startsWith("idle_")
            || animationName.startsWith("walk_")
            || animationName.startsWith("sprint_")
            || animationName.startsWith("swim_");
    }

    public static void clearAllAnimations() {
        for (Map.Entry<UUID, ActiveAnimation> entry : syncedAnimations.entrySet()) {
            ActiveAnimation activeAnim = entry.getValue();
            if (activeAnim != null && activeAnim.modifierLayer != null) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    Player player = mc.level.getPlayerByUUID(entry.getKey());
                    if (player instanceof AbstractClientPlayer) {
                        AnimationStack stack = PlayerAnimationAccess.getPlayerAnimLayer((AbstractClientPlayer) player);
                        if (stack != null) {
                            activeAnim.modifierLayer.setAnimation(null);
                        }
                    }
                }
            }
        }
        syncedAnimations.clear();
        localAnimations.clear();
    }
}
