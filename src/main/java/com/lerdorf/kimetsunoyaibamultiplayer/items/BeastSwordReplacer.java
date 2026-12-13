package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.mcreator.kimetsunoyaiba.entity.InosukeEntity;

/**
 * Replaces base mod Inosuke swords with enhanced versions
 * when EnhancedBreathingConfig.enhancedBeastBreathing is enabled.
 *
 * Replacements:
 * - kimetsunoyaiba:nichirinsword_inosuke -> kimetsunoyaibamultiplayer:nichirinsword_inosuke
 */
@Mod.EventBusSubscriber(modid = "kimetsunoyaibamultiplayer")
public class BeastSwordReplacer {

    // Track per-player tick counters to avoid shared state issues
    private static final java.util.Map<java.util.UUID, Integer> playerTickCounters = new java.util.concurrent.ConcurrentHashMap<>();
    private static final ResourceLocation BASE_INOSUKE_SWORD =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "nichirinsword_inosuke");

    /**
     * Replace the swords immediately when a base-mod Inosuke joins the level.
     * The player-only ticker below cannot affect mobs.
     */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !EnhancedBreathingConfig.enhancedBeastBreathing) {
            return;
        }

        if (!(event.getEntity() instanceof InosukeEntity inosuke)) {
            return;
        }

        replaceMobSword(inosuke, EquipmentSlot.MAINHAND);
        replaceMobSword(inosuke, EquipmentSlot.OFFHAND);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Log.startupProbeOnce("BeastSwordReplacer.onPlayerTick");

        Player player = event.player;
        if (player.level().isClientSide) {
            return; // Only run on server
        }

        if (!EnhancedBreathingConfig.enhancedBeastBreathing) {
            return;
        }

        // Per-player tick counter to check every 20 ticks (1 second)
        java.util.UUID playerId = player.getUUID();
        int currentCount = playerTickCounters.getOrDefault(playerId, 0) + 1;
        if (currentCount < 20) {
            playerTickCounters.put(playerId, currentCount);
            return;
        }
        playerTickCounters.put(playerId, 0);

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (itemId == null) {
                continue;
            }

            if (!itemId.equals(BASE_INOSUKE_SWORD)) {
                continue;
            }

            ItemStack replacement = copyToEnhancedSword(stack);

            player.getInventory().setItem(i, replacement);
            Log.debug("[Beast Sword Replacer] Replaced base Inosuke sword for {} in slot {}",
                player.getName().getString(), i);
        }
    }

    private static void replaceMobSword(InosukeEntity inosuke, EquipmentSlot slot) {
        ItemStack stack = inosuke.getItemBySlot(slot);
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null || !itemId.equals(BASE_INOSUKE_SWORD)) {
            return;
        }

        inosuke.setItemSlot(slot, copyToEnhancedSword(stack));
        Log.debug("[Beast Sword Replacer] Replaced base Inosuke sword in {}", slot);
    }

    private static ItemStack copyToEnhancedSword(ItemStack source) {
        ItemStack replacement = new ItemStack(ModItems.NICHIRINSWORD_INOSUKE.get());
        replacement.setCount(source.getCount());
        if (source.hasTag()) {
            replacement.setTag(source.getTag().copy());
        }
        if (source.isDamaged()) {
            replacement.setDamageValue(source.getDamageValue());
        }
        return replacement;
    }
}
