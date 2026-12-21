package com.lerdorf.kimetsunoyaibamultiplayer.items;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.CreepingRuin;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.Biokineses;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.BloodBewitchment;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.DemonwebPuppetry;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.RuiBloodDemonArt;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.VindicatorsBane;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.TrainingGourdDifficulty;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.TrainingGourdSize;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.FamiliarCageBlock;
import com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

// All item classes are in the same package, no imports needed

/**
 * Registry for all mod items
 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, KimetsunoyaibaMultiplayer.MODID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KimetsunoyaibaMultiplayer.MODID);

    public static final RegistryObject<Item> FAMILIAR_CAGE = ITEMS.register("familiar_cage",
        () -> new FamiliarCageItem((FamiliarCageBlock) ModBlocks.FAMILIAR_CAGE.get(),
            new Item.Properties().stacksTo(1)));

    // Nichirin swords with breathing techniques
    public static final RegistryObject<Item> NICHIRINSWORD_MIST = ITEMS.register("nichirinsword_mist",
        () -> new NichirinSwordMist(new Item.Properties().stacksTo(1).durability(2000)));

    /** Registered solely so the custom flesh-vine tip model is baked into the item atlas. */
    public static final RegistryObject<Item> FLESH_VINE_TIP = ITEMS.register("flesh_vine_tip",
        () -> new Item(new Item.Properties().stacksTo(1)));

    /** Registered solely so the custom Bone Whip tip model is baked into the item atlas. */
    public static final RegistryObject<Item> BONE_WHIP_TIP = ITEMS.register("bone_whip_tip",
        () -> new Item(new Item.Properties().stacksTo(1)));

    /** Registered solely so the Blood Lance projectile model is baked into the item atlas. */
    public static final RegistryObject<Item> BLOOD_LANCE = ITEMS.register("blood_lance",
        () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> NICHIRINSWORD_MUICHIRO = ITEMS.register("nichirinsword_muichiro",
        () -> new NichirinSwordMuichiro(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_KANROJI = ITEMS.register("nichirinsword_kanroji",
        () -> new NichirinSwordKanrojiAnimated(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_FLOWER = ITEMS.register("nichirinsword_flower",
        () -> new NichirinSwordFlower(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_KANAWO = ITEMS.register("nichirinsword_kanawo",
        () -> new NichirinSwordKanawo(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_KANAE = ITEMS.register("nichirinsword_kanae",
        () -> new NichirinSwordKanae(new Item.Properties().stacksTo(1).durability(2000)));

    // New nichirin swords
    public static final RegistryObject<Item> NICHIRINSWORD_SOUND = ITEMS.register("nichirinsword_sound",
        () -> new NichirinSwordSound(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_SNAKE = ITEMS.register("nichirinsword_snake",
        () -> new NichirinSwordSnake(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_INSECT = ITEMS.register("nichirinsword_insect",
        () -> new NichirinSwordInsect(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_STONE1 = ITEMS.register("nichirinsword_stone1",
        () -> new NichirinSwordStone1(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_STONE2 = ITEMS.register("nichirinsword_stone2",
        () -> new NichirinSwordStone2(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_BEAST = ITEMS.register("nichirinsword_beast",
        () -> new NichirinSwordBeast(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_INOSUKE = ITEMS.register("nichirinsword_inosuke",
        () -> new NichirinSwordInosuke(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_LOVE = ITEMS.register("nichirinsword_love",
        () -> new NichirinSwordLoveAnimated(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_BLACK = ITEMS.register("nichirinsword_black",
        () -> new NichirinSwordBlack(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_THUNDER = ITEMS.register("nichirinsword_thunder",
        () -> new NichirinSwordThunder(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_THUNDER_BLUE = ITEMS.register("nichirinsword_thunder_blue",
        () -> new NichirinSwordThunderBlue(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_ZENITSU = ITEMS.register("nichirinsword_zenitsu",
        () -> new NichirinSwordZenitsu(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_KAIGAKU = ITEMS.register("nichirinsword_kaigaku",
        () -> new NichirinSwordKaigaku(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_KAIGAKU_HUMAN = ITEMS.register("nichirinsword_kaigaku_human",
        () -> new NichirinSwordKaigakuHuman(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_HASHIRA_THUNDER = ITEMS.register("nichirinsword_hashira_thunder",
        () -> new NichirinSwordHashiraThunder(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_ZENITSU_FULL_POTENTIAL =
        ITEMS.register("nichirinsword_zenitsu_full_potential",
            () -> new NichirinSwordZenitsuFullPotential(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_GOLD = ITEMS.register("nichirinsword_gold",
        () -> new NichirinSwordGold(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_CHERRY = ITEMS.register("nichirinsword_cherry",
        () -> new NichirinSwordCherry(new Item.Properties().stacksTo(1).durability(2000)));

    public static final RegistryObject<Item> NICHIRINSWORD_BAMBOO = ITEMS.register("nichirinsword_bamboo",
        () -> new NichirinSwordBamboo(new Item.Properties().stacksTo(1).durability(2000)));


    public static final RegistryObject<Item> NICHIRIN_ORE = ITEMS.register("nichirin_ore",
        () -> new NichirinOreItem(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> HEMOLITH_DUST = ITEMS.register("hemolith_dust",
        () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> YEN = ITEMS.register("yen",
        () -> new Item(new Item.Properties().stacksTo(999)));

    public static final RegistryObject<Item> NEZUKO_BOX = ITEMS.register("nezuko_box",
        () -> new NezukoBoxItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SIX_EYE_DEMON_HEAD = ITEMS.register("six_eye_demon_head",
        () -> new SixEyeDemonHeadItem(
            com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SIX_EYE_DEMON_HEAD.get(),
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARACHNID_MANDIBLES = ITEMS.register("arachnid_mandibles",
        () -> new ArachnidMandiblesItem(CosmeticArmorMaterial.ARACHNID_MANDIBLES,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARACHNID_EYES = ITEMS.register("arachnid_eyes",
        () -> new ArachnidEyesItem(CosmeticArmorMaterial.ARACHNID_MANDIBLES,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARACHNID_MANDIBLES_AND_EYES = ITEMS.register("arachnid_mandibles_and_eyes",
        () -> new ArachnidMandiblesAndEyesItem(CosmeticArmorMaterial.ARACHNID_MANDIBLES_AND_EYES,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARACHNID_STRENGTH = ITEMS.register("arachnid_strength",
        () -> new ArachnidStrengthItem(CosmeticArmorMaterial.ARACHNID_STRENGTH,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARACHNID_LEGS = ITEMS.register("arachnid_legs",
        () -> new ArachnidLegsItem(CosmeticArmorMaterial.ARACHNID_LEGS,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> KYOGAI_DRUMS = ITEMS.register("kyogai_drums",
        () -> new KyogaiDrumsItem(new Item.Properties().stacksTo(1)));

    // Training gourds: each size has separate easy, hard, and extreme items.
    public static final RegistryObject<Item> TRAINING_GOURD_SMALL_EASY = registerTrainingGourd(
        "training_gourd_small_easy", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_SMALL.get(),
        TrainingGourdSize.SMALL, TrainingGourdDifficulty.EASY);
    public static final RegistryObject<Item> TRAINING_GOURD_SMALL_HARD = registerTrainingGourd(
        "training_gourd_small_hard", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_SMALL.get(),
        TrainingGourdSize.SMALL, TrainingGourdDifficulty.HARD);
    public static final RegistryObject<Item> TRAINING_GOURD_SMALL_EXTREME = registerTrainingGourd(
        "training_gourd_small_extreme", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_SMALL.get(),
        TrainingGourdSize.SMALL, TrainingGourdDifficulty.EXTREME);

    public static final RegistryObject<Item> TRAINING_GOURD_MEDIUM_EASY = registerTrainingGourd(
        "training_gourd_medium_easy", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_MEDIUM.get(),
        TrainingGourdSize.MEDIUM, TrainingGourdDifficulty.EASY);
    public static final RegistryObject<Item> TRAINING_GOURD_MEDIUM_HARD = registerTrainingGourd(
        "training_gourd_medium_hard", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_MEDIUM.get(),
        TrainingGourdSize.MEDIUM, TrainingGourdDifficulty.HARD);
    public static final RegistryObject<Item> TRAINING_GOURD_MEDIUM_EXTREME = registerTrainingGourd(
        "training_gourd_medium_extreme", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_MEDIUM.get(),
        TrainingGourdSize.MEDIUM, TrainingGourdDifficulty.EXTREME);

    public static final RegistryObject<Item> TRAINING_GOURD_LARGE_EASY = registerTrainingGourd(
        "training_gourd_large_easy", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_LARGE.get(),
        TrainingGourdSize.LARGE, TrainingGourdDifficulty.EASY);
    public static final RegistryObject<Item> TRAINING_GOURD_LARGE_HARD = registerTrainingGourd(
        "training_gourd_large_hard", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_LARGE.get(),
        TrainingGourdSize.LARGE, TrainingGourdDifficulty.HARD);
    public static final RegistryObject<Item> TRAINING_GOURD_LARGE_EXTREME = registerTrainingGourd(
        "training_gourd_large_extreme", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_LARGE.get(),
        TrainingGourdSize.LARGE, TrainingGourdDifficulty.EXTREME);

    public static final RegistryObject<Item> TRAINING_GOURD_HUGE_EASY = registerTrainingGourd(
        "training_gourd_huge_easy", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_HUGE.get(),
        TrainingGourdSize.HUGE, TrainingGourdDifficulty.EASY);
    public static final RegistryObject<Item> TRAINING_GOURD_HUGE_HARD = registerTrainingGourd(
        "training_gourd_huge_hard", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_HUGE.get(),
        TrainingGourdSize.HUGE, TrainingGourdDifficulty.HARD);
    public static final RegistryObject<Item> TRAINING_GOURD_HUGE_EXTREME = registerTrainingGourd(
        "training_gourd_huge_extreme", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_HUGE.get(),
        TrainingGourdSize.HUGE, TrainingGourdDifficulty.EXTREME);

    public static final RegistryObject<Item> TRAINING_GOURD_GARGANTUAN_EASY = registerTrainingGourd(
        "training_gourd_gargantuan_easy", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_GARGANTUAN.get(),
        TrainingGourdSize.GARGANTUAN, TrainingGourdDifficulty.EASY);
    public static final RegistryObject<Item> TRAINING_GOURD_GARGANTUAN_HARD = registerTrainingGourd(
        "training_gourd_gargantuan_hard", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_GARGANTUAN.get(),
        TrainingGourdSize.GARGANTUAN, TrainingGourdDifficulty.HARD);
    public static final RegistryObject<Item> TRAINING_GOURD_GARGANTUAN_EXTREME = registerTrainingGourd(
        "training_gourd_gargantuan_extreme", () -> com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TRAINING_GOURD_GARGANTUAN.get(),
        TrainingGourdSize.GARGANTUAN, TrainingGourdDifficulty.EXTREME);

    // Spawn eggs
    public static final RegistryObject<Item> MUICHIRO_SPAWN_EGG = ITEMS.register("muichiro_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.MUICHIRO,
            0x8ABED4, 0xFFFFFF, // Light blue-gray body (Muichiro's hair color), white spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> MUICHIRO_FP_SPAWN_EGG = ITEMS.register("muichiro_fp_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.MUICHIRO_FP,
            0x6FA2B7, 0xDAF1F8, // Deeper mist-blue body, pale cyan spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ZENITSU_SPAWN_EGG = ITEMS.register("zenitsu_spawn_egg",
        () -> new ProgressionSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.ZENITSU,
            0xF2B51D, 0xD9D3C5,
            1, "Season 1",
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ZENITSU_PRE_DEMON_SLAYER_SPAWN_EGG =
        ITEMS.register("zenitsu_pre_demon_slayer_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.ZENITSU,
                0x6F5A2B, 0xD9D3C5,
                0, "Pre Demon Slayer",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ZENITSU_SEASON_2_SPAWN_EGG =
        ITEMS.register("zenitsu_season_2_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.ZENITSU,
                0xD69D1A, 0xD9D3C5,
                2, "Season 2",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ZENITSU_INFINITY_CASTLE_SPAWN_EGG =
        ITEMS.register("zenitsu_infinity_castle_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.ZENITSU,
                0xA978D6, 0xD9D3C5,
                3, "Infinity Castle",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> ZENITSU_FULL_POTENTIAL_SPAWN_EGG =
        ITEMS.register("zenitsu_full_potential_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.ZENITSU,
                0x5D3C93, 0xF5D76E,
                4, "Full Potential",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> INOSUKE_SPAWN_EGG = ITEMS.register("inosuke_spawn_egg",
        () -> new ProgressionSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.INOSUKE,
            0x5B4636, 0xB7C6D1,
            1, "Season 1",
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> INOSUKE_PRE_DEMON_SLAYER_SPAWN_EGG =
        ITEMS.register("inosuke_pre_demon_slayer_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.INOSUKE,
                0x3F3027, 0xB7C6D1,
                0, "Pre Demon Slayer",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> INOSUKE_SEASON_2_SPAWN_EGG =
        ITEMS.register("inosuke_season_2_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.INOSUKE,
                0x765A43, 0xB7C6D1,
                2, "Season 2",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> INOSUKE_INFINITY_CASTLE_SPAWN_EGG =
        ITEMS.register("inosuke_infinity_castle_spawn_egg",
            () -> new ProgressionSpawnEggItem(
                com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.INOSUKE,
                0x304E59, 0xD1E9EE,
                3, "Infinity Castle",
                new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KYOGAI_SPAWN_EGG = ITEMS.register("kyogai_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KYOGAI,
            0x382B2F, 0xD6B17B,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KANROJI_SPAWN_EGG = ITEMS.register("kanroji_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KANROJI,
            0xFFB6D9, 0x9FE88D, // Pink body (Mitsuri's hair), light green spots (hair gradient)
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KANAE_SPAWN_EGG = ITEMS.register("kanae_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KANAE,
            0xD6C2F5, 0xFFFFFF, // Lavender body, white spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KANAWO_SPAWN_EGG = ITEMS.register("kanawo_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KANAWO,
            0xB892D6, 0x7BCFA0, // Purple body, mint spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KANATA_SPAWN_EGG = ITEMS.register("kanata_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KANATA,
            0xF2EAD8, 0xC8B9A2, // Light cream body, tan spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KIRIYA_SPAWN_EGG = ITEMS.register("kiriya_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KIRIYA,
            0xDEE4EE, 0xA7B2C2, // Cool pale body, muted blue-gray spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> SHOICHI_SPAWN_EGG = ITEMS.register("shoichi_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.SHOICHI,
            0xB58B72, 0xE7C4A8,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KIYOSHI_SPAWN_EGG = ITEMS.register("kiyoshi_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KIYOSHI,
            0x6D83A6, 0xD9E2F2,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> TERUKO_SPAWN_EGG = ITEMS.register("teruko_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.TERUKO,
            0x8E6C83, 0xF0C9D8,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> KAZUMI_SPAWN_EGG = ITEMS.register("kazumi_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.KAZUMI,
            0x4A3027, 0xD8C3AF,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> PRINCESS_SPAWN_EGG = ITEMS.register("princess_spawn_egg",
        () -> new PrincessSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.PRINCESS,
            0xE9D9D0, 0xB68563,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> OROCHI_SPAWN_EGG = ITEMS.register("orochi_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.OROCHI,
            0x1B1E18, 0xC44735,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> EYE_FAMILIAR_SPAWN_EGG = ITEMS.register("eye_familiar_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.EYE_FAMILIAR,
            0x211833, 0xD8C4FF,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DAUGHTER_SPAWN_EGG = ITEMS.register("daughter_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DAUGHTER,
            0xE8E4DC, 0x8A3B3B, // Pale silk-white body, dark red spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> MOTHER_SPAWN_EGG = ITEMS.register("mother_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.MOTHER,
            0xE8E4DC, 0x5A1F2B,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> RUI_SPAWN_EGG = ITEMS.register("rui_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.RUI,
            0xE9E8F5, 0xD7B9E8,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> RUI_FATHER_SPAWN_EGG = ITEMS.register("rui_father_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.RUI_FATHER,
            0x3B302D, 0xB9A18E,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> MANTIS_DEMON_SPAWN_EGG = ITEMS.register("mantis_demon_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.MANTIS_DEMON,
            0x4B3325, 0xD7A84B,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> SIX_EYE_DEMON_SPAWN_EGG = ITEMS.register("six_eye_demon_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.SIX_EYE_DEMON,
            0x17251A, 0x1B5E20,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DECORATIONAL_SILK_COCOON_SPAWN_EGG = ITEMS.register(
        "decorational_silk_cocoon_spawn_egg",
        () -> new DecorationalSilkCocoonSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DISSOLUTION_COCOON,
            0xFFFFFF, 0xFFFFFF,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_EFE_SPAWN_EGG = ITEMS.register("demon_efe_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_EFE,
            0x6B5A55, 0xD24A5A, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_ARI_SPAWN_EGG = ITEMS.register("demon_ari_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_ARI,
            0xB98A7D, 0xF0D4BE, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_KAI_SPAWN_EGG = ITEMS.register("demon_kai_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_KAI,
            0x242128, 0x8D6E97, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_MAKENA_SPAWN_EGG = ITEMS.register("demon_makena_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_MAKENA,
            0x4E5549, 0xE7A32A, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_NOOR_SPAWN_EGG = ITEMS.register("demon_noor_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_NOOR,
            0x243D49, 0xA82B2C, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_SUNNY_SPAWN_EGG = ITEMS.register("demon_sunny_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_SUNNY,
            0x4C6C84, 0xD8E7EA, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_ZURI_SPAWN_EGG = ITEMS.register("demon_zuri_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_ZURI,
            0x6B536A, 0xE8C6B5, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> PURPLE_DEMON_0_SPAWN_EGG = ITEMS.register("purple_demon_0_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.PURPLE_DEMON_0,
            0x4D1C67, 0xD4A5FF, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> PURPLE_DEMON_1_SPAWN_EGG = ITEMS.register("purple_demon_1_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.PURPLE_DEMON_1,
            0x4D1C67, 0xD4A5FF, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> MUGEN_DEMON_0_SPAWN_EGG = ITEMS.register("mugen_demon_0_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.MUGEN_DEMON_0,
            0x241234, 0xA66BCE, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> MUGEN_DEMON_1_SPAWN_EGG = ITEMS.register("mugen_demon_1_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.MUGEN_DEMON_1,
            0x241234, 0xA66BCE, new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_SLAYER_SPAWN_EGG = ITEMS.register("demon_slayer_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_SLAYER,
            0x2F4F5F, 0xD8D8D8, // Slate-blue body, light gray spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_SLAYER_FEMALE_SPAWN_EGG = ITEMS.register("demon_slayer_female_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_SLAYER_FEMALE,
            0xC08AA8, 0xF1E6EE, // Soft pink body, pale pink spots
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_CREEPER_SPAWN_EGG = ITEMS.register("demon_creeper_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_CREEPER,
            0x2C6B35, 0x8DE15C,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_VILLAGER_SPAWN_EGG = ITEMS.register("demon_villager_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_VILLAGER,
            0x6A5441, 0xC43D2F,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_PILLAGER_SPAWN_EGG = ITEMS.register("demon_pillager_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_PILLAGER,
            0x4E5A5F, 0xB83C2A,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DEMON_VINDICATOR_SPAWN_EGG = ITEMS.register("demon_vindicator_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.DEMON_VINDICATOR,
            0x4A565B, 0x9B2B21,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> SWAMP_DEMON_SPAWN_EGG = ITEMS.register("swamp_demon_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.SWAMP_DEMON,
            0x29443f, 0x6c847b,
            new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> NEZUKO_SPAWN_EGG = ITEMS.register("nezuko_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.NEZUKO,
            0x8b3b44, 0xf3a2b4,
            new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> TAMAYO_SPAWN_EGG = ITEMS.register("tamayo_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.TAMAYO,
            0xE8C5C8, 0x6B2940,
            new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> YUSHIRO_SPAWN_EGG = ITEMS.register("yushiro_spawn_egg",
        () -> new net.minecraftforge.common.ForgeSpawnEggItem(
            com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities.YUSHIRO,
            0xB9D8E8, 0x38506B,
            new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> CREEPER_DEMON_ART = ITEMS.register("creeper_demon_art",
        () -> new BloodDemonArtItem(CreepingRuin.ART_ID, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> VINDICATOR_DEMON_ART = ITEMS.register("vindicator_demon_art",
        () -> new BloodDemonArtAxeItem(VindicatorsBane.ART_ID, Tiers.IRON, 9.0F, 0.9F,
            new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SWAMP_DEMON_ART = ITEMS.register("swamp_demon_art",
        () -> new BloodDemonArtItem(com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.SwampDemonArt.ART_ID,
            4.0F, 1.6F, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> COMBUSTIBLE_BLOOD = ITEMS.register("combustible_blood",
        () -> new BloodDemonArtItem(com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.CombustibleBlood.ART_ID,
            7.0F, 1.6F, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BLOOD_BEWITCHMENT = ITEMS.register("blood_bewitchment",
        () -> new BloodDemonArtItem(BloodBewitchment.ART_ID, 0.0F, 1.6F,
            new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DAUGHTER_DEMON_ART = ITEMS.register("daughter_demon_art",
        () -> new DaughterDemonArtItem(com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.SilkManipulation.ART_ID,
            4.0F, 1.6F, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MOTHER_DEMON_ART = ITEMS.register("mother_demon_art",
        () -> new BloodDemonArtItem(DemonwebPuppetry.ART_ID, 4.0F, 1.6F,
            new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> RUI_DEMON_ART = ITEMS.register("rui_demon_art",
        () -> new BloodDemonArtItem(RuiBloodDemonArt.ART_ID, 4.0F, 1.6F,
            new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BIOKINESES = ITEMS.register("biokineses",
        () -> new BloodDemonArtItem(Biokineses.ART_ID, 14.0F, 1.6F,
            new Item.Properties().stacksTo(1)));
    public static final RegistryObject<BiokinesesArmorRenderItem> BIOKINESES_ARMOR_RENDER_ITEM = ITEMS.register(
        "biokineses_armor_render_item", BiokinesesArmorRenderItem::new);
    public static final RegistryObject<Item> CUSTOM_DEMON_ART = ITEMS.register("custom_demon_art",
        () -> new CustomDemonArtItem(new Item.Properties()));
    public static final RegistryObject<Item> PUDDLE = ITEMS.register("puddle",
        () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> TIPPED_KUNAI = ITEMS.register("tipped_kunai",
        () -> new TippedKunaiItem(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> HUMAN_FLESH_3 = ITEMS.register("human_flesh_3",
        () -> new HumanFleshItem(
            new Item.Properties().stacksTo(64).food(
                new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(3)
                    .saturationMod(0.2F)
                    .meat()
                    .alwaysEat()
                    .build()),
            KimetsunoyaibaMultiplayer.MODID + ":geo/human_flesh_3.geo.json",
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "textures/entity/kazumi.png")));
    public static final RegistryObject<Item> HUMAN_FLESH_4 = ITEMS.register("human_flesh_4",
        () -> new HumanFleshItem(
            new Item.Properties().stacksTo(64).food(
                new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(3)
                    .saturationMod(0.2F)
                    .meat()
                    .alwaysEat()
                    .build()),
            KimetsunoyaibaMultiplayer.MODID + ":geo/human_flesh_4.geo.json",
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, "textures/entity/slayer_female_1.png")));
    public static final RegistryObject<Item> HUMAN_FLESH_5 = ITEMS.register("human_flesh_5",
        () -> new HumanFleshItem(
            new Item.Properties().stacksTo(64).food(
                new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(3)
                    .saturationMod(0.2F)
                    .meat()
                    .alwaysEat()
                    .build()),
            KimetsunoyaibaMultiplayer.MODID + ":geo/human_flesh_5.geo.json",
            net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/entity/steve.png")));

    // Armor pieces
    public static final RegistryObject<Item> ANDON_BAKAMA = ITEMS.register("andon_bakama",
        () -> new AndonBakamaItem(CosmeticArmorMaterial.SLAYER_UNIFORM,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> PURPLE_ANDON_BAKAMA = ITEMS.register("purple_andon_bakama",
        () -> new AndonBakamaItem(CosmeticArmorMaterial.SLAYER_UNIFORM,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1),
            "textures/armor/purple_andon_bakama.png"));

    public static final RegistryObject<Item> PURPLE_DEMON_SLAYER_UNIFORM_CHESTPLATE = ITEMS.register("purple_demon_slayer_uniform_chestplate",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.PURPLE_SLAYER_UNIFORM,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1),
            "textures/armor/purple_demonslayer_uniform_chestplate.png",
            "textures/armor/purple_uniform_pants.png",
            "textures/armor/purple_uniform_boots.png"));

    public static final RegistryObject<Item> PURPLE_DEMON_SLAYER_UNIFORM_LEGGINGS = ITEMS.register("purple_demon_slayer_uniform_leggings",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.PURPLE_SLAYER_UNIFORM,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1),
            "textures/armor/purple_demonslayer_uniform_chestplate.png",
            "textures/armor/purple_uniform_pants.png",
            "textures/armor/purple_uniform_boots.png"));

    public static final RegistryObject<Item> PURPLE_DEMON_SLAYER_UNIFORM_BOOTS = ITEMS.register("purple_demon_slayer_uniform_boots",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.PURPLE_SLAYER_UNIFORM,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1),
            "textures/armor/purple_demonslayer_uniform_chestplate.png",
            "textures/armor/purple_uniform_pants.png",
            "textures/armor/purple_uniform_boots.png"));

    public static final RegistryObject<Item> UNIFORM_BOOTS_CHERRY = ITEMS.register("uniform_boots_cherry",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.LOW_ARMOR_SLAYER_UNIFORM_BOOTS,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1),
            "geo/boots.geo.json",
            "textures/armor/uniform_boots_cherry.png",
            "textures/armor/uniform_boots_cherry.png",
            "textures/armor/uniform_boots_cherry.png"));

    public static final RegistryObject<Item> UNIFORM_BOOTS_GOLD = ITEMS.register("uniform_boots_gold",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.LOW_ARMOR_SLAYER_UNIFORM_BOOTS,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1),
            "geo/boots.geo.json",
            "textures/armor/uniform_boots_gold.png",
            "textures/armor/uniform_boots_gold.png",
            "textures/armor/uniform_boots_gold.png"));

    public static final RegistryObject<Item> SLAYER_UNIFORM_2_CHESTPLATE = ITEMS.register("slayer_uniform_2_chestplate",
        () -> new SlayerUniform2ArmorItem(CosmeticArmorMaterial.SLAYER_UNIFORM_2,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SLAYER_UNIFORM_2_LEGGINGS = ITEMS.register("slayer_uniform_2_leggings",
        () -> new SlayerUniform2ArmorItem(CosmeticArmorMaterial.SLAYER_UNIFORM_2,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SLAYER_UNIFORM_2_BOOTS = ITEMS.register("slayer_uniform_2_boots",
        () -> new SlayerUniform2ArmorItem(CosmeticArmorMaterial.SLAYER_UNIFORM_2,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SLAYER_UNIFORM_2_CHESTPLATE_PURPLE = ITEMS.register("slayer_uniform_2_chestplate_purple",
        () -> new SlayerUniform2ArmorItem(CosmeticArmorMaterial.SLAYER_UNIFORM_2,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1),
            "textures/armor/slayer_uniform_2_purple.png",
            "textures/armor/slayer_uniform_2_purple.png",
            "textures/armor/slayer_uniform_2_purple.png"));

    public static final RegistryObject<Item> SLAYER_UNIFORM_2_LEGGINGS_PURPLE = ITEMS.register("slayer_uniform_2_leggings_purple",
        () -> new SlayerUniform2ArmorItem(CosmeticArmorMaterial.SLAYER_UNIFORM_2,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1),
            "textures/armor/slayer_uniform_2_purple.png",
            "textures/armor/slayer_uniform_2_purple.png",
            "textures/armor/slayer_uniform_2_purple.png"));

    public static final RegistryObject<Item> SLAYER_UNIFORM_2_BOOTS_PURPLE = ITEMS.register("slayer_uniform_2_boots_purple",
        () -> new SlayerUniform2ArmorItem(CosmeticArmorMaterial.SLAYER_UNIFORM_2,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1),
            "textures/armor/slayer_uniform_2_purple.png",
            "textures/armor/slayer_uniform_2_purple.png",
            "textures/armor/slayer_uniform_2_purple.png"));

    public static final RegistryObject<Item> KAKUSHI_UNIFORM_HELMET = ITEMS.register("kakushi_uniform_helmet",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.KAKUSHI,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1),
            "geo/kakushi_uniform.geo.json",
            "textures/armor/kakushi_uniform_helmet.png",
            "textures/armor/kakushi_uniform_leggings.png",
            "textures/armor/kakushi_uniform_boots.png"));

    public static final RegistryObject<Item> KAKUSHI_UNIFORM_CHESTPLATE = ITEMS.register("kakushi_uniform_chestplate",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.KAKUSHI,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1),
            "geo/kakushi_uniform.geo.json",
            "textures/armor/kakushi_uniform_chestplate.png",
            "textures/armor/kakushi_uniform_leggings.png",
            "textures/armor/kakushi_uniform_boots.png"));

    public static final RegistryObject<Item> KAKUSHI_UNIFORM_LEGGINGS = ITEMS.register("kakushi_uniform_leggings",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.KAKUSHI,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1),
            "geo/kakushi_uniform.geo.json",
            "textures/armor/kakushi_uniform_chestplate.png",
            "textures/armor/kakushi_uniform_leggings.png",
            "textures/armor/kakushi_uniform_boots.png"));

    public static final RegistryObject<Item> KAKUSHI_UNIFORM_BOOTS = ITEMS.register("kakushi_uniform_boots",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.KAKUSHI,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1),
            "geo/kakushi_uniform.geo.json",
            "textures/armor/kakushi_uniform_chestplate.png",
            "textures/armor/kakushi_uniform_leggings.png",
            "textures/armor/kakushi_uniform_boots.png"));

    public static final RegistryObject<Item> CLOTHES_MUICHIRO_FP_CHESTPLATE = ITEMS.register("clothes_muichiro_fp_chestplate",
        () -> new MuichiroHaoriItem(CosmeticArmorMaterial.MUICHIRO_HAORI,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> UNIFORM_MUICHIRO_FP_CHESTPLATE = ITEMS.register("uniform_muichiro_fp_chestplate",
        () -> new MuichiroUniformHaoriItem(CosmeticArmorMaterial.MUICHIRO_HAORI_UNIFORM,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> HAORI_UROKODAKI = ITEMS.register("haori_urokodaki",
        () -> new UrokodakiHaoriItem(CosmeticArmorMaterial.MUICHIRO_HAORI,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> HAIR_MUICHIRO_FP = ITEMS.register("hair_muichiro_fp",
        () -> new HairMuichiroFpItem(CosmeticArmorMaterial.MUICHIRO_FP_HAIR,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> HAORI_GOLD = ITEMS.register("haori_gold",
        () -> new GoldenHaoriItem(CosmeticArmorMaterial.MUICHIRO_HAORI,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> HAIR_TANJURO = ITEMS.register("hair_tanjuro",
        () -> new TanjuroHairItem(CosmeticArmorMaterial.MUICHIRO_FP_HAIR,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BLINDFOLD = ITEMS.register("blindfold",
        () -> new BlindfoldItem(CosmeticArmorMaterial.COSMETIC,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SATOKOS_BOW = ITEMS.register("satokos_bow",
        () -> new SatokosBowItem(CosmeticArmorMaterial.COSMETIC,
            net.minecraft.world.item.ArmorItem.Type.HELMET,
            new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BUTTERFLY_PAJAMA_CHESTPLATE = ITEMS.register("butterfly_pajama_chestplate",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.COSMETIC,
            net.minecraft.world.item.ArmorItem.Type.CHESTPLATE,
            new Item.Properties().stacksTo(1),
            "geo/slayer_uniform.geo.json",
            "textures/armor/butterfly_pajama_layer_1.png",
            "textures/armor/butterfly_pajama_layer_2.png",
            "textures/armor/butterfly_pajama_layer_1.png"));

    public static final RegistryObject<Item> BUTTERFLY_PAJAMA_LEGGINGS = ITEMS.register("butterfly_pajama_leggings",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.COSMETIC,
            net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
            new Item.Properties().stacksTo(1),
            "geo/slayer_uniform.geo.json",
            "textures/armor/butterfly_pajama_layer_1.png",
            "textures/armor/butterfly_pajama_layer_2.png",
            "textures/armor/butterfly_pajama_layer_1.png"));

    public static final RegistryObject<Item> BUTTERFLY_PAJAMA_BOOTS = ITEMS.register("butterfly_pajama_boots",
        () -> new SlayerUniformArmorItem(CosmeticArmorMaterial.COSMETIC,
            net.minecraft.world.item.ArmorItem.Type.BOOTS,
            new Item.Properties().stacksTo(1),
            "geo/slayer_uniform.geo.json",
            "textures/armor/butterfly_pajama_layer_1.png",
            "textures/armor/butterfly_pajama_layer_2.png",
            "textures/armor/butterfly_pajama_layer_1.png"));

    public static final RegistryObject<Item> HAHNAFUDA_SIMPLE = ITEMS.register("hahnafuda_simple",
        () -> new HanafudaClassicItem(new Item.Properties().stacksTo(1)));

    // Demon Slayer Marks - decorative items that render on entity models
    public static final RegistryObject<Item> DEMONSLAYERMARK_LOVE = ITEMS.register("demonslayermark_love",
        () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> QUEST_SCROLL = ITEMS.register("quest_scroll",
        () -> new QuestScrollItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> NAV_PIN_WAYPOINT = ITEMS.register("nav_pin_waypoint",
        () -> new NavPinItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BLOOD_OF_MUZAN = ITEMS.register("blood_of_muzan",
        () -> new BloodOfMuzanItem(new Item.Properties().stacksTo(16)));

    // Omen Potion Items - Muzan (for demon slayer players)
    public static final RegistryObject<Item> OMEN_OF_MUZAN_POTION_1 = ITEMS.register("omen_of_muzan_potion_1",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.MUZAN, 1));
    public static final RegistryObject<Item> OMEN_OF_MUZAN_POTION_2 = ITEMS.register("omen_of_muzan_potion_2",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.MUZAN, 2));
    public static final RegistryObject<Item> OMEN_OF_MUZAN_POTION_3 = ITEMS.register("omen_of_muzan_potion_3",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.MUZAN, 3));
    public static final RegistryObject<Item> OMEN_OF_MUZAN_POTION_4 = ITEMS.register("omen_of_muzan_potion_4",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.MUZAN, 4));
    public static final RegistryObject<Item> OMEN_OF_MUZAN_POTION_5 = ITEMS.register("omen_of_muzan_potion_5",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.MUZAN, 5));

    // Omen Potion Items - Ubuyashiki (for demon players)
    public static final RegistryObject<Item> OMEN_OF_UBUYASHIKI_POTION_1 = ITEMS.register("omen_of_ubuyashiki_potion_1",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.UBUYASHIKI, 1));
    public static final RegistryObject<Item> OMEN_OF_UBUYASHIKI_POTION_2 = ITEMS.register("omen_of_ubuyashiki_potion_2",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.UBUYASHIKI, 2));
    public static final RegistryObject<Item> OMEN_OF_UBUYASHIKI_POTION_3 = ITEMS.register("omen_of_ubuyashiki_potion_3",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.UBUYASHIKI, 3));
    public static final RegistryObject<Item> OMEN_OF_UBUYASHIKI_POTION_4 = ITEMS.register("omen_of_ubuyashiki_potion_4",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.UBUYASHIKI, 4));
    public static final RegistryObject<Item> OMEN_OF_UBUYASHIKI_POTION_5 = ITEMS.register("omen_of_ubuyashiki_potion_5",
        () -> new OmenPotionItem(new Item.Properties().stacksTo(16), OmenPotionItem.OmenType.UBUYASHIKI, 5));

    // Favor Potion Items - Muzan (demon protection - spawns demons when attacked by non-demons)
    public static final RegistryObject<Item> FAVOR_OF_MUZAN_POTION_1 = ITEMS.register("favor_of_muzan_potion_1",
        () -> new FavorPotionItem(new Item.Properties().stacksTo(16), FavorPotionItem.FavorType.MUZAN, 1));
    public static final RegistryObject<Item> FAVOR_OF_MUZAN_POTION_2 = ITEMS.register("favor_of_muzan_potion_2",
        () -> new FavorPotionItem(new Item.Properties().stacksTo(16), FavorPotionItem.FavorType.MUZAN, 2));
    public static final RegistryObject<Item> FAVOR_OF_MUZAN_POTION_3 = ITEMS.register("favor_of_muzan_potion_3",
        () -> new FavorPotionItem(new Item.Properties().stacksTo(16), FavorPotionItem.FavorType.MUZAN, 3));

    // Ubuyashiki's Invitation - locates nearest toril gate
    public static final RegistryObject<Item> UBUYASHIKI_INVITATION = ITEMS.register("ubuyashiki_invitation",
        () -> new UbuyashikiInvitationItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BLOOM_CALENDAR = ITEMS.register("bloom_calendar",
        () -> new BloomCalendarItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SAKE = ITEMS.register("sake",
        () -> new SakeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> STRUCTURE_MARKER = ITEMS.register("structure_marker",
        () -> new StructureMarkerItem(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> DISC_TANJIRO_VS_ENMU = ITEMS.register("disc_tanjiro_vs_enmu",
        () -> new RecordItem(13, ModSounds.DISC_TANJIRO_VS_ENMU.get(),
            new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE), 347));

    // Favor Potion Items - Ubuyashiki (slayer protection - spawns slayers when attacked by demons/players)
    public static final RegistryObject<Item> FAVOR_OF_UBUYASHIKI_POTION_1 = ITEMS.register("favor_of_ubuyashiki_potion_1",
        () -> new FavorPotionItem(new Item.Properties().stacksTo(16), FavorPotionItem.FavorType.UBUYASHIKI, 1));
    public static final RegistryObject<Item> FAVOR_OF_UBUYASHIKI_POTION_2 = ITEMS.register("favor_of_ubuyashiki_potion_2",
        () -> new FavorPotionItem(new Item.Properties().stacksTo(16), FavorPotionItem.FavorType.UBUYASHIKI, 2));
    public static final RegistryObject<Item> FAVOR_OF_UBUYASHIKI_POTION_3 = ITEMS.register("favor_of_ubuyashiki_potion_3",
        () -> new FavorPotionItem(new Item.Properties().stacksTo(16), FavorPotionItem.FavorType.UBUYASHIKI, 3));

    // Creative tab
    public static final RegistryObject<CreativeModeTab> KNY_ADDITIONS_TAB = CREATIVE_MODE_TABS.register("kny_additions",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("KnY Additions"))
            .icon(() -> new ItemStack(NICHIRINSWORD_MIST.get()))
            .displayItems((parameters, output) -> {
                addSortedSwords(output);

                addItems(output,
                    FAMILIAR_CAGE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.HEMOLITH_ORE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_LOG.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_WISTERIA_LOG.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_WOOD.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_WISTERIA_WOOD.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_PLANKS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_SIDEWAYS_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_SIDE_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_SIDE_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_SIDE_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_SIDE_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_SIDE_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SHINGLES_SIDE_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_SIDEWAYS_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_SIDE_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_SIDE_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLACK_SHINGLES_SIDE_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_SIDEWAYS_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_SIDE_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_SIDE_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SHINGLES_SIDE_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_SIDEWAYS_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_SIDE_ROOF_CORNER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_SIDE_ROOF_CORNER_TOP.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SHINGLES_SIDE_ROOF_CORNER_BOTTOM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_LOG.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_ASAKUSA_LOG.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_WOOD.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_ASAKUSA_WOOD.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_PLANKS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_FENCE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SIDEWAYS_FENCE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_FENCE_GATE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_PRESSURE_PLATE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_BUTTON.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_BAMBOO_FENCE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_BAMBOO_SIDEWAYS_FENCE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_BAMBOO_FUSUMA.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ASAKUSA_WALL.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_ASAKUSA_WALL.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_PLANKS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_LOG.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_PALE_OAK_LOG.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_SIDEWAYS_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_FENCE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_FENCE_GATE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_PRESSURE_PLATE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_BUTTON.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PALE_OAK_WALL.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_PALE_OAK_WALL.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SPRUCE_VERTICAL_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SPRUCE_SIDEWAYS_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_VERTICAL_SLAB.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.TILE_SIDEWAYS_STAIRS.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SPRUCE_SIDEWAYS_FENCE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BAMBOO_SIDEWAYS_FENCE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_SIDEWAYS_FENCE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_SIDEWAYS_FENCE_DARKER.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SIDEWAYS_LANTERN_1.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SIDEWAYS_LANTERN_2.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SIDEWAYS_LANTERN_2RED.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SIDEWAYS_LANTERN_3.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.HANGING_LAMP.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DIM_ORANGE_LAMP.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.LANTERN_TSUZUMI.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_LANTERN.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SEPULCHRAL_PILLAR.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SEPULCHRAL_PILLAR_BASE.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_STAIRS.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_SLAB.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_FENCE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_FENCE_GATE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_PRESSURE_PLATE.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_BUTTON.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_FENCE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_FENCE_DARKER.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_BLOCK.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_BLOCK_DARKER.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.FUSUMA_BARS.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_FASCIA.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_FASCIA_FULL.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.FUSUMA_WINDOW_2.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BIRDHOUSE.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.LOTUS.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_FUSUMA.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_BAMBOO_FUSUMA_DARKER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.DARK_OAK_WALL.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STRIPPED_DARK_OAK_WALL.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.CHEST_OF_DRAWERS.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.CHEST_OF_DRAWERS_2.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.LARGE_DOOR.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.LARGE_DOOR_DARKER.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SWORD_RACK.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_WHITE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_ORANGE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_MAGENTA.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_LIGHT_BLUE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_YELLOW.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_LIME.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_PINK.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_GRAY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_LIGHT_GRAY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_CYAN.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_PURPLE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_BLUE.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_BROWN.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_GREEN.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_RED.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BENCH_BLACK.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_ORANGE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_MAGENTA.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_LIGHT_BLUE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_YELLOW.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_LIME.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_PINK.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_GRAY.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_LIGHT_GRAY.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_CYAN.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_PURPLE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_BLUE.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_BROWN.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_GREEN.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_RED.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.STOOL_BLACK.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.GRAVITY_BLOCK.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLOCK_DOOR.get(),
                      com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BRIDGER_BLOCK.get(),
                      TRAINING_GOURD_SMALL_EASY.get(), TRAINING_GOURD_SMALL_HARD.get(), TRAINING_GOURD_SMALL_EXTREME.get(),
                      TRAINING_GOURD_MEDIUM_EASY.get(), TRAINING_GOURD_MEDIUM_HARD.get(), TRAINING_GOURD_MEDIUM_EXTREME.get(),
                      TRAINING_GOURD_LARGE_EASY.get(), TRAINING_GOURD_LARGE_HARD.get(), TRAINING_GOURD_LARGE_EXTREME.get(),
                      TRAINING_GOURD_HUGE_EASY.get(), TRAINING_GOURD_HUGE_HARD.get(), TRAINING_GOURD_HUGE_EXTREME.get(),
                      TRAINING_GOURD_GARGANTUAN_EASY.get(), TRAINING_GOURD_GARGANTUAN_HARD.get(), TRAINING_GOURD_GARGANTUAN_EXTREME.get(),
                     SIX_EYE_DEMON_HEAD.get(),
                     ARACHNID_MANDIBLES.get(),
                     ARACHNID_EYES.get(),
                      ARACHNID_MANDIBLES_AND_EYES.get(),
                      ARACHNID_STRENGTH.get(),
                      ARACHNID_LEGS.get(),
                     com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_LEAVES_PINK.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_LEAVES_CYAN.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_LEAVES_LAVENDER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_LEAVES_CREAM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.GLOWING_WISTERIA_LEAVES_PINK.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.GLOWING_WISTERIA_LEAVES_CYAN.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.GLOWING_WISTERIA_LEAVES_LAVENDER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.GLOWING_WISTERIA_LEAVES_CREAM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_SAPLING_PINK.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_SAPLING_CYAN.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_SAPLING_LAVENDER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_SAPLING_CREAM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_PETALS_PINK.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_PETALS_CYAN.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_PETALS_LAVENDER.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WISTERIA_PETALS_CREAM.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WHITE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.RED_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PURPLE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.YELLOW_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.BLUE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.LIME_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.PINK_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.ORANGE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_WHITE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_RED_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_PURPLE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_YELLOW_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_BLUE_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_LIME_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_PINK_SPIDER_LILY.get(),
                    com.lerdorf.kimetsunoyaibamultiplayer.blocks.ModBlocks.WAXED_ORANGE_SPIDER_LILY.get()
                );

                addItems(output,
                    ANDON_BAKAMA.get(),
                    PURPLE_ANDON_BAKAMA.get(),
                    PURPLE_DEMON_SLAYER_UNIFORM_CHESTPLATE.get(),
                    PURPLE_DEMON_SLAYER_UNIFORM_LEGGINGS.get(),
                    PURPLE_DEMON_SLAYER_UNIFORM_BOOTS.get(),
                    UNIFORM_BOOTS_CHERRY.get(),
                    UNIFORM_BOOTS_GOLD.get(),
                    SLAYER_UNIFORM_2_CHESTPLATE.get(),
                    SLAYER_UNIFORM_2_LEGGINGS.get(),
                    SLAYER_UNIFORM_2_BOOTS.get(),
                    SLAYER_UNIFORM_2_CHESTPLATE_PURPLE.get(),
                    SLAYER_UNIFORM_2_LEGGINGS_PURPLE.get(),
                    SLAYER_UNIFORM_2_BOOTS_PURPLE.get(),
                    KAKUSHI_UNIFORM_HELMET.get(),
                    KAKUSHI_UNIFORM_CHESTPLATE.get(),
                    KAKUSHI_UNIFORM_LEGGINGS.get(),
                    KAKUSHI_UNIFORM_BOOTS.get(),
                    CLOTHES_MUICHIRO_FP_CHESTPLATE.get(),
                    UNIFORM_MUICHIRO_FP_CHESTPLATE.get(),
                    HAORI_UROKODAKI.get(),
                    HAORI_GOLD.get(),
                    HAIR_MUICHIRO_FP.get(),
                     HAIR_TANJURO.get(),
                     BLINDFOLD.get(),
                     SATOKOS_BOW.get(),
                     BUTTERFLY_PAJAMA_CHESTPLATE.get(),
                     BUTTERFLY_PAJAMA_LEGGINGS.get(),
                     BUTTERFLY_PAJAMA_BOOTS.get(),
                     HAHNAFUDA_SIMPLE.get(),
                     KYOGAI_DRUMS.get()
                 );

                addItems(output,
                    MUICHIRO_SPAWN_EGG.get(),
                     MUICHIRO_FP_SPAWN_EGG.get(),
                     ZENITSU_SPAWN_EGG.get(),
                     ZENITSU_PRE_DEMON_SLAYER_SPAWN_EGG.get(),
                     ZENITSU_SEASON_2_SPAWN_EGG.get(),
                     ZENITSU_INFINITY_CASTLE_SPAWN_EGG.get(),
                     ZENITSU_FULL_POTENTIAL_SPAWN_EGG.get(),
                     INOSUKE_SPAWN_EGG.get(),
                     INOSUKE_PRE_DEMON_SLAYER_SPAWN_EGG.get(),
                     INOSUKE_SEASON_2_SPAWN_EGG.get(),
                     INOSUKE_INFINITY_CASTLE_SPAWN_EGG.get(),
                     KYOGAI_SPAWN_EGG.get(),
                     KANROJI_SPAWN_EGG.get(),
                    KANAE_SPAWN_EGG.get(),
                    KANAWO_SPAWN_EGG.get(),
                    KANATA_SPAWN_EGG.get(),
                    KIRIYA_SPAWN_EGG.get(),
                    SHOICHI_SPAWN_EGG.get(),
                    KIYOSHI_SPAWN_EGG.get(),
                    TERUKO_SPAWN_EGG.get(),
                    KAZUMI_SPAWN_EGG.get(),
                    PRINCESS_SPAWN_EGG.get(),
                    OROCHI_SPAWN_EGG.get(),
                    EYE_FAMILIAR_SPAWN_EGG.get(),
                    DEMON_SLAYER_SPAWN_EGG.get(),
                    DEMON_SLAYER_FEMALE_SPAWN_EGG.get(),
                    DEMON_CREEPER_SPAWN_EGG.get(),
                    DEMON_VILLAGER_SPAWN_EGG.get(),
                    DEMON_PILLAGER_SPAWN_EGG.get(),
                    DEMON_VINDICATOR_SPAWN_EGG.get(),
                      SWAMP_DEMON_SPAWN_EGG.get(),
                      NEZUKO_SPAWN_EGG.get(),
                      TAMAYO_SPAWN_EGG.get(),
                      YUSHIRO_SPAWN_EGG.get(),
                      DAUGHTER_SPAWN_EGG.get(),
                      MOTHER_SPAWN_EGG.get(),
                      RUI_SPAWN_EGG.get(),
                       RUI_FATHER_SPAWN_EGG.get(),
                      MANTIS_DEMON_SPAWN_EGG.get(),
                      SIX_EYE_DEMON_SPAWN_EGG.get(),
                      DECORATIONAL_SILK_COCOON_SPAWN_EGG.get(),
                      DEMON_EFE_SPAWN_EGG.get(),
                     DEMON_ARI_SPAWN_EGG.get(),
                     DEMON_KAI_SPAWN_EGG.get(),
                     DEMON_MAKENA_SPAWN_EGG.get(),
                      DEMON_NOOR_SPAWN_EGG.get(),
                      DEMON_SUNNY_SPAWN_EGG.get(),
                      DEMON_ZURI_SPAWN_EGG.get(),
                      PURPLE_DEMON_0_SPAWN_EGG.get(),
                      PURPLE_DEMON_1_SPAWN_EGG.get(),
                      MUGEN_DEMON_0_SPAWN_EGG.get(),
                      MUGEN_DEMON_1_SPAWN_EGG.get(),
                      CREEPER_DEMON_ART.get(),
                    VINDICATOR_DEMON_ART.get(),
                      SWAMP_DEMON_ART.get(),
                      COMBUSTIBLE_BLOOD.get(),
                      BLOOD_BEWITCHMENT.get(),
                       DAUGHTER_DEMON_ART.get(),
                       MOTHER_DEMON_ART.get(),
                       RUI_DEMON_ART.get(),
                       BIOKINESES.get(),
                       CUSTOM_DEMON_ART.get()
                  );
                 addOptionalSpawnEggs(output);

                 com.lerdorf.kimetsunoyaibamultiplayer.alchemy.ModAlchemyItems
                     .addItemsToCreativeTab(output);

                 addItems(output,
                     BLOOD_OF_MUZAN.get(),
                    OMEN_OF_MUZAN_POTION_1.get(),
                    OMEN_OF_MUZAN_POTION_2.get(),
                    OMEN_OF_MUZAN_POTION_3.get(),
                    OMEN_OF_MUZAN_POTION_4.get(),
                    OMEN_OF_MUZAN_POTION_5.get(),
                    OMEN_OF_UBUYASHIKI_POTION_1.get(),
                    OMEN_OF_UBUYASHIKI_POTION_2.get(),
                    OMEN_OF_UBUYASHIKI_POTION_3.get(),
                    OMEN_OF_UBUYASHIKI_POTION_4.get(),
                    OMEN_OF_UBUYASHIKI_POTION_5.get(),
                    FAVOR_OF_MUZAN_POTION_1.get(),
                    FAVOR_OF_MUZAN_POTION_2.get(),
                    FAVOR_OF_MUZAN_POTION_3.get(),
                    FAVOR_OF_UBUYASHIKI_POTION_1.get(),
                    FAVOR_OF_UBUYASHIKI_POTION_2.get(),
                    FAVOR_OF_UBUYASHIKI_POTION_3.get()
                );

                addItems(output, UBUYASHIKI_INVITATION.get(), BLOOM_CALENDAR.get(), SAKE.get(), STRUCTURE_MARKER.get(), DISC_TANJIRO_VS_ENMU.get(), TIPPED_KUNAI.get(), NEZUKO_BOX.get(), NICHIRIN_ORE.get(), HEMOLITH_DUST.get(), YEN.get(),
                    HUMAN_FLESH_3.get(), HUMAN_FLESH_4.get(), HUMAN_FLESH_5.get());
            })
            .build());

    private static RegistryObject<Item> registerTrainingGourd(String name,
                                                               java.util.function.Supplier<? extends Block> block,
                                                               TrainingGourdSize size,
                                                               TrainingGourdDifficulty difficulty) {
        return ITEMS.register(name, () -> new TrainingGourdItem(block.get(), new Item.Properties(), size, difficulty));
    }

    public static Item getTrainingGourdItem(TrainingGourdSize size, TrainingGourdDifficulty difficulty) {
        return switch (size) {
            case SMALL -> switch (difficulty) {
                case EASY -> TRAINING_GOURD_SMALL_EASY.get();
                case HARD -> TRAINING_GOURD_SMALL_HARD.get();
                case EXTREME -> TRAINING_GOURD_SMALL_EXTREME.get();
            };
            case MEDIUM -> switch (difficulty) {
                case EASY -> TRAINING_GOURD_MEDIUM_EASY.get();
                case HARD -> TRAINING_GOURD_MEDIUM_HARD.get();
                case EXTREME -> TRAINING_GOURD_MEDIUM_EXTREME.get();
            };
            case LARGE -> switch (difficulty) {
                case EASY -> TRAINING_GOURD_LARGE_EASY.get();
                case HARD -> TRAINING_GOURD_LARGE_HARD.get();
                case EXTREME -> TRAINING_GOURD_LARGE_EXTREME.get();
            };
            case HUGE -> switch (difficulty) {
                case EASY -> TRAINING_GOURD_HUGE_EASY.get();
                case HARD -> TRAINING_GOURD_HUGE_HARD.get();
                case EXTREME -> TRAINING_GOURD_HUGE_EXTREME.get();
            };
            case GARGANTUAN -> switch (difficulty) {
                case EASY -> TRAINING_GOURD_GARGANTUAN_EASY.get();
                case HARD -> TRAINING_GOURD_GARGANTUAN_HARD.get();
                case EXTREME -> TRAINING_GOURD_GARGANTUAN_EXTREME.get();
            };
        };
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        CREATIVE_MODE_TABS.register(eventBus);
    }

    private static void addSortedSwords(CreativeModeTab.Output output) {
        List<Item> swords = new ArrayList<>();

        for (com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.RegisteredSword sword :
                com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.getAllSwords()) {
            if (sword.shouldRegisterToCreativeTab()) {
                swords.add(sword.getSwordItem());
            }
        }

        // Gold nichirin sword now uses the golden/senior style via SwordRegistry,
        // but keep it in the tab explicitly if not registry-managed.
        addIfNotRegistryManaged(swords, NICHIRINSWORD_GOLD.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_CHERRY.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_BAMBOO.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_BEAST.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_INOSUKE.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_STONE1.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_STONE2.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_INSECT.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_SNAKE.get());
        addIfNotRegistryManaged(swords, NICHIRINSWORD_LOVE.get());
         addIfNotRegistryManaged(swords, NICHIRINSWORD_SOUND.get());
         addIfNotRegistryManaged(swords, NICHIRINSWORD_BLACK.get());
         addIfNotRegistryManaged(swords, NICHIRINSWORD_THUNDER.get());
         addIfNotRegistryManaged(swords, NICHIRINSWORD_THUNDER_BLUE.get());
          addIfNotRegistryManaged(swords, NICHIRINSWORD_ZENITSU.get());
          addIfNotRegistryManaged(swords, NICHIRINSWORD_KAIGAKU.get());
          addIfNotRegistryManaged(swords, NICHIRINSWORD_KAIGAKU_HUMAN.get());
          addIfNotRegistryManaged(swords, NICHIRINSWORD_HASHIRA_THUNDER.get());
          addIfNotRegistryManaged(swords, NICHIRINSWORD_ZENITSU_FULL_POTENTIAL.get());

        swords.sort(Comparator.comparing(ModItems::getCreativeSortName));
        swords.forEach(output::accept);
    }

    private static String getCreativeSortName(Item item) {
        return item.getDescription().getString().toLowerCase(java.util.Locale.ROOT);
    }

    private static void addItems(CreativeModeTab.Output output, ItemLike... items) {
        for (ItemLike item : items) {
            output.accept(item);
        }
    }

    private static void addOptionalSpawnEggs(CreativeModeTab.Output output) {
        try {
            addIfPresent(output, "knyextraadditions", "ice_slayer_spawn_egg");
            addIfPresent(output, "knyextraadditions", "frost_slayer_spawn_egg");
            addIfPresent(output, "knyextraadditions", "komorebi_spawn_egg");
            addIfPresent(output, "knyextraadditions", "shimizu_spawn_egg");
        } catch (Exception e) {
            // Silently ignore if KnY Extra Additions is not loaded
        }
    }

    private static void addIfPresent(CreativeModeTab.Output output, String namespace, String path) {
        Item item = ForgeRegistries.ITEMS.getValue(net.minecraft.resources.ResourceLocation.tryBuild(namespace, path));
        if (item != null) {
            output.accept(item);
        }
    }

    private static void addIfNotRegistryManaged(CreativeModeTab.Output output, Item item) {
        if (!com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.isRegistered(item)) {
            output.accept(item);
        }
    }

    private static void addIfNotRegistryManaged(List<Item> items, Item item) {
        if (!com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.isRegistered(item)) {
            items.add(item);
        }
    }

    /**
     * Register swords with the SwordRegistry after items are created
     */
    public static void registerSwords() {
        // Register Kanroji sword with animation replacements
        // Sword level 2 = Hashira level (not eligible for color change transformation)
        java.util.Map<String, String> kanrojiAnimReplacements = new java.util.HashMap<>();
        kanrojiAnimReplacements.put("sword_overhead", "kanroji_sword_overhead");

        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_kanroji",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_KANROJI.get(),
            "love_breathing", // Love breathing style
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
             new DustParticleOptions(new Vector3f(1.0F, 0.2F, 0.7F), 0.5F),
            null, // No custom sound
            kanrojiAnimReplacements,
            true, // Show in creative tab
            2 // Sword level 2 = Hashira level
        );

        // Sound Breathing sword
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_sound",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_SOUND.get(),
            "sound_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Serpent Breathing sword
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_snake",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_SNAKE.get(),
            "serpent_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Insect Breathing sword
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_insect",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_INSECT.get(),
            "insect_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Stone Breathing sword (variant 1)
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_stone1",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_STONE1.get(),
            "stone_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Stone Breathing sword (variant 2)
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_stone2",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_STONE2.get(),
            "stone_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Beast Breathing sword (enhanced)
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_beast",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_BEAST.get(),
            "beast_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Beast Breathing named sword (Inosuke, level 1)
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_inosuke",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_INOSUKE.get(),
            "beast_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 1
        );

        // Love Breathing animated sword
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_love",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_LOVE.get(),
            "love_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
             new DustParticleOptions(new Vector3f(1.0F, 0.2F, 0.7F), 0.5F),
            null, null, true, 0
        );

        // Sakura (Cherry Blossom) Breathing sword
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_cherry",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_CHERRY.get(),
            "sakura_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Bamboo Breathing sword
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_bamboo",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_BAMBOO.get(),
            "bamboo_breathing",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );

        // Black nichirin sword (style assigned per-item stack at use time)
        com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.register(
            "nichirinsword_black",
            (com.lerdorf.kimetsunoyaibamultiplayer.items.BreathingSwordItem) NICHIRINSWORD_BLACK.get(),
            "black",
            com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry.SwordCategory.NICHIRIN,
            null, null, null, true, 0
        );
    }
}
