package com.lerdorf.kimetsunoyaibamultiplayer.client.gui;

import com.lerdorf.kimetsunoyaibamultiplayer.alchemy.ModAlchemyItems;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The subcategories shown beside the KnY Additions creative tab.
 *
 * <p>Category membership is data-driven through item tags under
 * {@code data/kimetsunoyaibamultiplayer/tags/items/creative/}.</p>
 */
public enum CreativeSubTab {
    ALL("all", ModItems.NEZUKO_BOX.get()),
    BREATHING_STYLES("breathing_styles", ModItems.NICHIRINSWORD_MIST.get()),
    BLOOD_DEMON_ARTS("blood_demon_arts", ModItems.BIOKINESES.get()),
    EQUIPMENT("equipment", ModItems.PURPLE_DEMON_SLAYER_UNIFORM_CHESTPLATE.get()),
    BLOCKS("blocks", ModBlocks.WISTERIA_PLANKS.get().asItem()),
    ENTITIES("entities", ModItems.MUICHIRO_SPAWN_EGG.get()),
    DEMON_ALCHEMY("demon_alchemy", ModAlchemyItems.CRUDE_VIAL.get()),
    MEDICINE("medicine", ModAlchemyItems.DEMONIC_HUNGER_CURE.get()),
    MISCELLANEOUS("miscellaneous", ModItems.YEN.get());

    public static final String MOD_ID = "kimetsunoyaibamultiplayer";

    private final String name;
    private final Item icon;
    private final TagKey<Item> tag;

    CreativeSubTab(String name, Item icon) {
        this.name = name;
        this.icon = icon;
        this.tag = TagKey.create(
            Registries.ITEM,
            new ResourceLocation(MOD_ID, "creative/" + name)
        );
    }

    public ItemStack getIcon() {
        return new ItemStack(icon);
    }

    public Component getTitle() {
        return Component.translatable("creative_subtab." + MOD_ID + "." + name);
    }

    public boolean matches(ItemStack stack) {
        return this == ALL || stack.is(tag);
    }
}
