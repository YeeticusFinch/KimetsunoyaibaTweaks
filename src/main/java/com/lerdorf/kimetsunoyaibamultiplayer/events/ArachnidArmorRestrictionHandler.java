package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidEyesItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidLegsItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidMandiblesItem;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ArachnidStrengthItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Prevents non-demon players from wearing arachnid armor.
 *
 * <p>The check runs on the server so it also covers armor equipped through
 * commands, containers, login data, or other mods. Creative players are
 * intentionally exempt.</p>
 */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArachnidArmorRestrictionHandler {
    private static final String RESTRICTION_MESSAGE = "you must be a demon to equip this item";

    private ArachnidArmorRestrictionHandler() {
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)
            || event.getSlot().getType() != EquipmentSlot.Type.ARMOR
            || !isArachnidArmor(event.getTo())
            || !shouldReject(player)) {
            return;
        }

        try {
            removeIllegalArmor(player, event.getSlot());
        } catch (Exception exception) {
            System.err.println("Failed to remove illegal arachnid armor: " + exception.getMessage());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !shouldReject(event.player)) {
            return;
        }

        try {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() != EquipmentSlot.Type.ARMOR) {
                    continue;
                }

                removeIllegalArmor(event.player, slot);
            }
        } catch (Exception exception) {
            System.err.println("Failed to enforce arachnid armor restriction: " + exception.getMessage());
        }
    }

    private static boolean shouldReject(Player player) {
        return !player.level().isClientSide()
            && !player.isCreative()
            && !Damager.isDemon(player);
    }

    private static void removeIllegalArmor(Player player, EquipmentSlot slot) {
        ItemStack stack = player.getItemBySlot(slot);
        if (!isArachnidArmor(stack)) {
            return;
        }

        player.setItemSlot(slot, ItemStack.EMPTY);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        player.sendSystemMessage(Component.literal(RESTRICTION_MESSAGE));
    }

    private static boolean isArachnidArmor(ItemStack stack) {
        return stack.getItem() instanceof ArachnidEyesItem
            || stack.getItem() instanceof ArachnidLegsItem
            || stack.getItem() instanceof ArachnidMandiblesItem
            || stack.getItem() instanceof ArachnidStrengthItem;
    }
}
