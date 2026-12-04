package com.lerdorf.kimetsunoyaibamultiplayer.items;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Armor material for cosmetic items (no protection, purely visual)
 */
public enum CosmeticArmorMaterial implements ArmorMaterial {
    COSMETIC("cosmetic", 0, new int[]{0, 0, 0, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.EMPTY),
    SLAYER_UNIFORM("slayer_uniform", 25, new int[]{5, 6, 8, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    PURPLE_SLAYER_UNIFORM("purple_slayer_uniform", 25, new int[]{4, 8, 10, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    LOW_ARMOR_SLAYER_UNIFORM_BOOTS("low_armor_slayer_uniform_boots", 25, new int[]{2, 6, 8, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    SLAYER_UNIFORM_2("slayer_uniform_2", 25, new int[]{5, 10, 8, 4}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    KAKUSHI("kakushi", 25, new int[]{2, 4, 5, 1}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 1.2F, 0.0F, () -> Ingredient.EMPTY),
    MUICHIRO_HAORI("muichiro_haori", 25, new int[]{0, 12, 0, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    MUICHIRO_HAORI_UNIFORM("muichiro_haori_uniform", 25, new int[]{0, 0, 12, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    MUICHIRO_FP_HAIR("muichiro_fp_hair", 25, new int[]{0, 0, 0, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    MUICHIRO_HAKAMA("muichiro_hakama", 25, new int[]{0, 0, 10, 0}, 0, SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    ARACHNID_MANDIBLES("arachnid_mandibles", 0, new int[]{0, 0, 0, 3}, 10,
        SoundEvents.ARMOR_EQUIP_DIAMOND, 2.0F, 0.0F, () -> Ingredient.EMPTY),
    ARACHNID_MANDIBLES_AND_EYES("arachnid_mandibles_and_eyes", 0, new int[]{0, 0, 0, 4}, 10,
        SoundEvents.ARMOR_EQUIP_DIAMOND, 5.0F, 0.0F, () -> Ingredient.EMPTY),
    ARACHNID_STRENGTH("arachnid_strength", 0, new int[]{0, 0, 8, 0}, 10,
        SoundEvents.ARMOR_EQUIP_DIAMOND, 5.0F, 0.0F, () -> Ingredient.EMPTY),
    ARACHNID_LEGS("arachnid_legs", 0, new int[]{0, 0, 6, 0}, 10,
        SoundEvents.ARMOR_EQUIP_DIAMOND, 3.0F, 0.0F, () -> Ingredient.EMPTY);

    private final String name;
    private final int durabilityMultiplier;
    private final int[] protectionAmounts;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final java.util.function.Supplier<Ingredient> repairIngredient;

    CosmeticArmorMaterial(String name, int durabilityMultiplier, int[] protectionAmounts, int enchantmentValue,
                          SoundEvent equipSound, float toughness, float knockbackResistance,
                          java.util.function.Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmounts = protectionAmounts;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return 0; // Unbreakable cosmetic item
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return this.protectionAmounts[type.getSlot().getIndex()];
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}
