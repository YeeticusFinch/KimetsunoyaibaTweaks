package com.lerdorf.kimetsunoyaibamultiplayer.events;

import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gives every Kakushi their complete uniform when they spawn or load.
 */
@Mod.EventBusSubscriber(modid = "kimetsunoyaibamultiplayer")
public final class KakushiEquipmentHandler {
    private static final ResourceLocation KAKUSHI_ID =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "kakushi");

    private KakushiEquipmentHandler() {
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }

        Entity entity = event.getEntity();
        if (!(entity instanceof Mob kakushi)
            || !KAKUSHI_ID.equals(EntityType.getKey(kakushi.getType()))) {
            return;
        }

        equip(kakushi, EquipmentSlot.HEAD, ModItems.KAKUSHI_UNIFORM_HELMET.get());
        equip(kakushi, EquipmentSlot.CHEST, ModItems.KAKUSHI_UNIFORM_CHESTPLATE.get());
        equip(kakushi, EquipmentSlot.LEGS, ModItems.KAKUSHI_UNIFORM_LEGGINGS.get());
        equip(kakushi, EquipmentSlot.FEET, ModItems.KAKUSHI_UNIFORM_BOOTS.get());
    }

    private static void equip(Mob kakushi, EquipmentSlot slot, Item item) {
        kakushi.setItemSlot(slot, new ItemStack(item));
        kakushi.setDropChance(slot, 0.0F);
    }
}
