package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid = "kimetsunoyaibamultiplayer")
public final class ThunderSwordReplacer {
    private static final java.util.Map<java.util.UUID, Integer> TICKS = new java.util.concurrent.ConcurrentHashMap<>();

    private ThunderSwordReplacer() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !EnhancedBreathingConfig.enhancedThunderBreathing) {
            return;
        }
        Player player = event.player;
        int ticks = TICKS.merge(player.getUUID(), 1, Integer::sum);
        if (ticks < 20) {
            return;
        }
        TICKS.put(player.getUUID(), 0);

        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id == null || !id.getNamespace().equals("kimetsunoyaiba")) continue;

            ItemStack replacement = switch (id.getPath()) {
                case "nichirinsword_thunder" -> new ItemStack(
                        ThreadLocalRandom.current().nextInt(100) < 40
                                ? ModItems.NICHIRINSWORD_THUNDER_BLUE.get()
                                : ModItems.NICHIRINSWORD_THUNDER.get());
                case "nichirinsword_zenitsu" -> new ItemStack(ModItems.NICHIRINSWORD_ZENITSU.get());
                case "nichirinsword_kaigaku" -> new ItemStack(ModItems.NICHIRINSWORD_KAIGAKU.get());
                default -> null;
            };
            if (replacement == null) continue;
            replacement.setCount(stack.getCount());
            if (stack.hasTag()) replacement.setTag(stack.getTag().copy());
            if (stack.isDamaged()) replacement.setDamageValue(stack.getDamageValue());
            player.getInventory().setItem(slot, replacement);
        }
    }
}
