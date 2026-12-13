package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingFormVariation;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.GuardStateHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.PlayerBreathingData;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.FearEffectHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.VermilionEyeEffect;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BreathesValueSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.util.BreathingInfoDetector;
import com.lerdorf.kimetsunoyaibamultiplayer.util.BreathingFormAnnouncementHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.util.PlayerAbilityCooldowns;
import com.lerdorf.kimetsunoyaibamultiplayer.util.BaseModEnhancedSwingState;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BaseModEnhancedSwingStateSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BaseModEnhancedAbilityStateSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.util.BaseModEnhancedAbilityState;
import com.lerdorf.kimetsunoyaibamultiplayer.util.BaseModSwordFormRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Handles execution of variations for base KimetsunoYaiba mod swords.
 * When a player right-clicks with a base mod sword that has a variation selected,
 * this handler executes the variation's effect using substring matching on form names.
 */
@Mod.EventBusSubscriber(modid = com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer.MODID)
public class BaseModVariationHandler {
    private static final String NBT_SKILL = "skill";
    private static final String NBT_CNT1 = "cnt1";
    private static final String NBT_CNT2 = "cnt2";
    private static final String NBT_CNT3 = "cnt3";
    private static final String NBT_CNT4 = "cnt4";
    private static final String NBT_CNT5 = "cnt5";
    private static final String NBT_CNT_X = "cnt_x";

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        ItemStack heldItem = player.getMainHandItem();

        if (FearEffectHandler.isParalyzed(player)) {
            blockBaseModFormUse(event, player, "");
            return;
        }

        // Only handle base mod nichirin swords (not our custom BreathingSwordItem)
        if (heldItem.getItem() instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) {
            return; // Our custom swords are handled elsewhere
        }

        if (!BreathingInfoDetector.isNichirinSword(heldItem)) {
            return; // Not a nichirin sword
        }

        if (com.lerdorf.kimetsunoyaibamultiplayer.effects.PuppetryHandler.isAbilityUseBlocked(player)) {
            blockBaseModFormUse(event, player, "§cYou cannot use breathing forms while puppeted.");
            return;
        }

        // While one of our custom forms is still active, base-mod right-click form usage must be blocked.
        if (GuardStateHelper.isCustomBreathingActive(player)) {
            blockBaseModFormUse(event, player, "§cYou cannot use base mod forms while a custom breathing form is active.");
            return;
        }

        if (player.getCooldowns().isOnCooldown(heldItem.getItem())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            if (player.level().isClientSide()) {
                player.displayClientMessage(Component.literal("§cAbility on cooldown!"), true);
            }
            return;
        }

        // Only execute on server side
        if (player.level().isClientSide()) {
            if (Config.isEnhancedFormCycleEnabled() && BaseModEnhancedAbilityState.isActive(player)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
            return;
        }

        if (Config.isEnhancedFormCycleEnabled() && BaseModEnhancedAbilityState.isActive(player)) {
            // Keep the base procedure that is already running from being started
            // again through a newly held sword.
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        // Get current form name and variation index from player data
        PlayerBreathingData.PlayerData data = PlayerBreathingData.getOrCreate(player.getUUID());
        String currentFormName = data.getBaseModFormName();
        int variationIndex = data.getCurrentVariationIndex();
        double selectedBreathes = Config.isEnhancedFormCycleEnabled()
            ? data.getBaseModBreathesValue()
            : player.getPersistentData().getDouble("breathes");
        if (selectedBreathes <= 0) {
            selectedBreathes = player.getPersistentData().getDouble("breathes");
        }

        // Fallback: If form name not cached, try to get it from breathes value
        if (currentFormName == null || currentFormName.isEmpty()) {
            if (selectedBreathes > 0) {
                int formId = (int) selectedBreathes;
                com.lerdorf.kimetsunoyaibamultiplayer.util.BaseModSwordFormRegistry.FormDefinition form =
                    com.lerdorf.kimetsunoyaibamultiplayer.util.BaseModSwordFormRegistry.getForm(heldItem, formId);
                if (form != null) {
                    currentFormName = form.name();
                    data.setBaseModFormName(currentFormName); // Cache it
                    if (Config.logDebug) {
                        Log.debug("[BaseModVariationHandler] Populated form name from breathes: " + formId + " -> " + currentFormName);
                    }
                }
            }
        }

        if (currentFormName == null || currentFormName.isEmpty()) {
            return; // No form selected
        }

        if (variationIndex == 0) {
            if (Config.isEnhancedFormCycleEnabled()) {
                if (BaseModSwordFormRegistry.isSupported(heldItem) && selectedBreathes > 0) {
                    BaseModEnhancedAbilityState.start(player, (int) selectedBreathes, heldItem);
                    if (player instanceof ServerPlayer serverPlayer) {
                        ModNetworking.sendToPlayer(
                            new BaseModEnhancedAbilityStateSyncPacket(
                                player.getUUID(), true, (int) selectedBreathes), serverPlayer);
                    }
                }
                // Selection feedback is local; announce only when the form is actually used.
                int formId = (int) selectedBreathes;
                if (player instanceof ServerPlayer serverPlayer && formId > 0) {
                    ModNetworking.sendToPlayer(new BreathesValueSyncPacket(player.getUUID(), formId), serverPlayer);
                    Component actionBar = BreathingFormAnnouncementHelper.getBaseModSwordFormDisplay(heldItem, formId);
                    serverPlayer.getServer().execute(() -> {
                        if (serverPlayer.isAlive()) {
                            serverPlayer.displayClientMessage(actionBar, true);
                        }
                    });
                }
                BreathingFormAnnouncementHelper.announceBaseModSwordForm(
                    player, heldItem, formId);
            }
            clearEnhancedSwingFallback(player);
            return; // Base form, no variation - let base mod handle it
        }

        // CRITICAL: Check if the sword item itself is on cooldown (Minecraft's built-in cooldown system)
        if (player.getCooldowns().isOnCooldown(heldItem.getItem())) {
            if (Config.logDebug) {
                Log.debug("Item " + heldItem.getItem() + " is on Minecraft cooldown, blocking variation execution");
            }
            // Cancel the event to prevent the base mod from executing as well
            event.setCanceled(true);
            return;
        }

        // Get the variation using substring matching
        BreathingFormVariation variation = VariationRegistry.getVariationBySubstring(
            currentFormName, variationIndex, null
        );

        if (variation == null) {
            // Reset bad variation
            data.setCurrentVariationIndex(0);
            if (Config.logDebug) {
                Log.debug("No variation found for form '" + currentFormName +
                         "' variation " + variationIndex + " -> resetting to base form");
            }
            return;
        }

        // Execute the variation's effect
        // Get the form ID from player's breathes value
        double breathes = selectedBreathes;
        int formId = (int) selectedBreathes;

        if (Config.logDebug) {
            Log.debug("Executing base mod variation: " + variation.getName() +
                     " (Form: " + currentFormName + ", Variation Index: " + variationIndex + ", FormID: " + formId + ")");
        }

        try {
            if (!variation.execute(player, player.level(), formId)) {
                event.setCanceled(true);
                return;
            }

            clearEnhancedSwingFallback(player);

            // CRITICAL: Restore breathes value after execution
            // The base mod or variation execution might have changed it
            player.getPersistentData().putDouble("breathes", breathes);

            if (Config.logDebug) {
                Log.debug("Restored breathes value to " + breathes + " after variation execution");
            }

            // CRITICAL: Set Minecraft item cooldown so the sword shows cooldown bar and can't be used
            int cooldownSeconds = variation.getCooldownSeconds();
            int baseCooldownTicks = cooldownSeconds * 20; // Convert seconds to ticks (20 ticks = 1 second)

            // Apply Vermilion Eye cooldown reduction if active (40% faster cooldowns)
            int cooldownTicks = VermilionEyeEffect.applyCooldownReductionTicks(player, baseCooldownTicks);

            PlayerAbilityCooldowns.addCooldown(player, heldItem.getItem(), cooldownTicks);

            if (Config.logDebug) {
                if (cooldownTicks != baseCooldownTicks) {
                    Log.debug("Set " + (cooldownTicks / 20.0f) + "s (" + cooldownTicks + " ticks) cooldown on item " +
                             heldItem.getItem() + " (reduced from " + cooldownSeconds + "s by Vermilion Eye)");
                } else {
                    Log.debug("Set " + cooldownSeconds + "s (" + cooldownTicks + " ticks) cooldown on item " + heldItem.getItem());
                }
            }

            // CRITICAL: Cancel to prevent the base mod from also executing the base form
            // Using HIGHEST priority + canceling should prevent base mod execution
            event.setCanceled(true);
        } catch (Exception e) {
            Log.error("Error executing variation " + variation.getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void clearEnhancedSwingFallback(Player player) {
        if (!BaseModEnhancedSwingState.isActive(player)) {
            return;
        }

        BaseModEnhancedSwingState.setActive(player, false);
        if (player instanceof ServerPlayer serverPlayer) {
            ModNetworking.sendToPlayer(
                new BaseModEnhancedSwingStateSyncPacket(player.getUUID(), false), serverPlayer);
        }
    }

    private static void blockBaseModFormUse(PlayerInteractEvent.RightClickItem event, Player player, String message) {
        clearPendingBaseModUseState(player);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (message != null && !message.isEmpty()) {
            player.displayClientMessage(Component.literal(message), true);
        }
    }

    /**
     * The base mod can queue a pending form via counters/skill state before the actual execution happens.
     * If we block the right click while our custom form is active, clear that queued state too.
     */
    private static void clearPendingBaseModUseState(Player player) {
        var data = player.getPersistentData();
        data.putBoolean(NBT_SKILL, false);
        data.putDouble(NBT_CNT1, 0.0);
        data.putDouble(NBT_CNT2, 0.0);
        data.putDouble(NBT_CNT3, 0.0);
        data.putDouble(NBT_CNT4, 0.0);
        data.putDouble(NBT_CNT5, 0.0);
        data.putDouble(NBT_CNT_X, 0.0);
    }

}
