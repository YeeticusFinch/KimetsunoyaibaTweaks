package com.lerdorf.kimetsunoyaibamultiplayer.blocks;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.items.LotusBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Registry for all mod blocks
 */
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, KimetsunoyaibaMultiplayer.MODID);

    // Wisteria wood blocks
    public static final RegistryObject<Block> WISTERIA_LOG = registerBlock("wisteria_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_WISTERIA_LOG = registerBlock("stripped_wisteria_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> WISTERIA_WOOD = registerBlock("wisteria_wood",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_WOOD)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_WISTERIA_WOOD = registerBlock("stripped_wisteria_wood",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_WOOD)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> WISTERIA_PLANKS = registerBlock("wisteria_planks",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    // Asakusa shingles
    public static final RegistryObject<Block> ASAKUSA_SHINGLES = registerBlock("asakusa_shingles",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_SHINGLES_SLAB = registerBlock("asakusa_shingles_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_SHINGLES_VERTICAL_SLAB = registerBlock("asakusa_shingles_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> ASAKUSA_SHINGLES_STAIRS = registerBlock("asakusa_shingles_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_SHINGLES_SIDEWAYS_STAIRS = registerBlock("asakusa_shingles_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    // Colored shingles
    public static final RegistryObject<Block> BLACK_SHINGLES = registerBlock("black_shingles",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_BLACK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> BLACK_SHINGLES_SLAB = registerBlock("black_shingles_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.COLOR_BLACK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> BLACK_SHINGLES_VERTICAL_SLAB = registerBlock("black_shingles_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.COLOR_BLACK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BLACK_SHINGLES_STAIRS = registerBlock("black_shingles_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.COLOR_BLACK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> BLACK_SHINGLES_SIDEWAYS_STAIRS = registerBlock("black_shingles_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.COLOR_BLACK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> PURPLE_SHINGLES = registerBlock("purple_shingles",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PURPLE_SHINGLES_SLAB = registerBlock("purple_shingles_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PURPLE_SHINGLES_VERTICAL_SLAB = registerBlock("purple_shingles_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> PURPLE_SHINGLES_STAIRS = registerBlock("purple_shingles_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PURPLE_SHINGLES_SIDEWAYS_STAIRS = registerBlock("purple_shingles_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> RED_SHINGLES = registerBlock("red_shingles",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> RED_SHINGLES_SLAB = registerBlock("red_shingles_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> RED_SHINGLES_VERTICAL_SLAB = registerBlock("red_shingles_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> RED_SHINGLES_STAIRS = registerBlock("red_shingles_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> RED_SHINGLES_SIDEWAYS_STAIRS = registerBlock("red_shingles_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    // Tile and shingle roof corners. These use horizontal facing only.
    public static final RegistryObject<Block> TILE_ROOF_CORNER = registerBlock("tile_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.STONE, SoundType.STONE, true)));
    public static final RegistryObject<Block> TILE_ROOF_CORNER_TOP = registerBlock("tile_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.STONE, SoundType.STONE, true)));
    public static final RegistryObject<Block> TILE_ROOF_CORNER_BOTTOM = registerBlock("tile_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.STONE, SoundType.STONE, true)));
    public static final RegistryObject<Block> TILE_SIDE_ROOF_CORNER = registerBlock("tile_side_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.STONE, SoundType.STONE, true), true));
    public static final RegistryObject<Block> TILE_SIDE_ROOF_CORNER_TOP = registerBlock("tile_side_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.STONE, SoundType.STONE, true), true));
    public static final RegistryObject<Block> TILE_SIDE_ROOF_CORNER_BOTTOM = registerBlock("tile_side_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.STONE, SoundType.STONE, true), true));

    public static final RegistryObject<Block> ASAKUSA_SHINGLES_ROOF_CORNER = registerBlock("asakusa_shingles_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.WOOD, SoundType.WOOD, false)));
    public static final RegistryObject<Block> ASAKUSA_SHINGLES_ROOF_CORNER_TOP = registerBlock("asakusa_shingles_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.WOOD, SoundType.WOOD, false)));
    public static final RegistryObject<Block> ASAKUSA_SHINGLES_ROOF_CORNER_BOTTOM = registerBlock("asakusa_shingles_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.WOOD, SoundType.WOOD, false)));
    public static final RegistryObject<Block> ASAKUSA_SHINGLES_SIDE_ROOF_CORNER = registerBlock("asakusa_shingles_side_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.WOOD, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> ASAKUSA_SHINGLES_SIDE_ROOF_CORNER_TOP = registerBlock("asakusa_shingles_side_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.WOOD, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> ASAKUSA_SHINGLES_SIDE_ROOF_CORNER_BOTTOM = registerBlock("asakusa_shingles_side_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.WOOD, SoundType.WOOD, false), true));

    public static final RegistryObject<Block> BLACK_SHINGLES_ROOF_CORNER = registerBlock("black_shingles_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_BLACK, SoundType.WOOD, false)));
    public static final RegistryObject<Block> BLACK_SHINGLES_ROOF_CORNER_TOP = registerBlock("black_shingles_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_BLACK, SoundType.WOOD, false)));
    public static final RegistryObject<Block> BLACK_SHINGLES_ROOF_CORNER_BOTTOM = registerBlock("black_shingles_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_BLACK, SoundType.WOOD, false)));
    public static final RegistryObject<Block> BLACK_SHINGLES_SIDE_ROOF_CORNER = registerBlock("black_shingles_side_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_BLACK, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> BLACK_SHINGLES_SIDE_ROOF_CORNER_TOP = registerBlock("black_shingles_side_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_BLACK, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> BLACK_SHINGLES_SIDE_ROOF_CORNER_BOTTOM = registerBlock("black_shingles_side_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_BLACK, SoundType.WOOD, false), true));

    public static final RegistryObject<Block> PURPLE_SHINGLES_ROOF_CORNER = registerBlock("purple_shingles_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_PURPLE, SoundType.WOOD, false)));
    public static final RegistryObject<Block> PURPLE_SHINGLES_ROOF_CORNER_TOP = registerBlock("purple_shingles_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_PURPLE, SoundType.WOOD, false)));
    public static final RegistryObject<Block> PURPLE_SHINGLES_ROOF_CORNER_BOTTOM = registerBlock("purple_shingles_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_PURPLE, SoundType.WOOD, false)));
    public static final RegistryObject<Block> PURPLE_SHINGLES_SIDE_ROOF_CORNER = registerBlock("purple_shingles_side_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_PURPLE, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> PURPLE_SHINGLES_SIDE_ROOF_CORNER_TOP = registerBlock("purple_shingles_side_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_PURPLE, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> PURPLE_SHINGLES_SIDE_ROOF_CORNER_BOTTOM = registerBlock("purple_shingles_side_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_PURPLE, SoundType.WOOD, false), true));

    public static final RegistryObject<Block> RED_SHINGLES_ROOF_CORNER = registerBlock("red_shingles_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_RED, SoundType.WOOD, false)));
    public static final RegistryObject<Block> RED_SHINGLES_ROOF_CORNER_TOP = registerBlock("red_shingles_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_RED, SoundType.WOOD, false)));
    public static final RegistryObject<Block> RED_SHINGLES_ROOF_CORNER_BOTTOM = registerBlock("red_shingles_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_RED, SoundType.WOOD, false)));
    public static final RegistryObject<Block> RED_SHINGLES_SIDE_ROOF_CORNER = registerBlock("red_shingles_side_roof_corner",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_RED, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> RED_SHINGLES_SIDE_ROOF_CORNER_TOP = registerBlock("red_shingles_side_roof_corner_top",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_RED, SoundType.WOOD, false), true));
    public static final RegistryObject<Block> RED_SHINGLES_SIDE_ROOF_CORNER_BOTTOM = registerBlock("red_shingles_side_roof_corner_bottom",
        () -> new RoofCornerBlock(roofCornerProperties(MapColor.COLOR_RED, SoundType.WOOD, false), true));

    // Asakusa wood
    public static final RegistryObject<Block> ASAKUSA_LOG = registerBlock("asakusa_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.MANGROVE_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_ASAKUSA_LOG = registerBlock("stripped_asakusa_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_MANGROVE_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> ASAKUSA_WOOD = registerBlock("asakusa_wood",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.MANGROVE_WOOD)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_ASAKUSA_WOOD = registerBlock("stripped_asakusa_wood",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_MANGROVE_WOOD)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> ASAKUSA_PLANKS = registerBlock("asakusa_planks",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_FENCE = registerBlock("asakusa_fence",
        () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_SIDEWAYS_FENCE = registerBlock("asakusa_sideways_fence",
        () -> new SidewaysFenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> ASAKUSA_SLAB = registerBlock("asakusa_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_VERTICAL_SLAB = registerBlock("asakusa_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> ASAKUSA_STAIRS = registerBlock("asakusa_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> ASAKUSA_FENCE_GATE = registerBlock("asakusa_fence_gate",
        () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f), WoodType.OAK));

    public static final RegistryObject<Block> ASAKUSA_PRESSURE_PLATE = registerBlock("asakusa_pressure_plate",
        () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
            BlockBehaviour.Properties.copy(Blocks.OAK_PRESSURE_PLATE)
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(0.5f),
            BlockSetType.OAK));

    public static final RegistryObject<Block> ASAKUSA_BUTTON = registerBlock("asakusa_button",
        () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(0.5f), BlockSetType.OAK, 30, true));

    public static final RegistryObject<Block> ASAKUSA_BAMBOO_FENCE = registerBlock("asakusa_bamboo_fence",
        () -> new IronBarsBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> ASAKUSA_BAMBOO_SIDEWAYS_FENCE = registerBlock("asakusa_bamboo_sideways_fence",
        () -> new SidewaysFenceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> ASAKUSA_BAMBOO_FUSUMA = registerBlock("asakusa_bamboo_fusuma",
        () -> new DarkBambooFusumaBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> ASAKUSA_WALL = registerBlock("asakusa_wall",
        () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.MANGROVE_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_ASAKUSA_WALL = registerBlock("stripped_asakusa_wall",
        () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_MANGROVE_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    // Pale oak wood
    public static final RegistryObject<Block> PALE_OAK_LOG = registerBlock("pale_oak_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_PALE_OAK_LOG = registerBlock("stripped_pale_oak_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> PALE_OAK_PLANKS = registerBlock("pale_oak_planks",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PALE_OAK_STAIRS = registerBlock("pale_oak_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PALE_OAK_SIDEWAYS_STAIRS = registerBlock("pale_oak_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> PALE_OAK_FENCE = registerBlock("pale_oak_fence",
        () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PALE_OAK_SLAB = registerBlock("pale_oak_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> PALE_OAK_VERTICAL_SLAB = registerBlock("pale_oak_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> PALE_OAK_FENCE_GATE = registerBlock("pale_oak_fence_gate",
        () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f), WoodType.OAK));

    public static final RegistryObject<Block> PALE_OAK_PRESSURE_PLATE = registerBlock("pale_oak_pressure_plate",
        () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
            BlockBehaviour.Properties.copy(Blocks.OAK_PRESSURE_PLATE)
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(0.5f),
            BlockSetType.OAK));

    public static final RegistryObject<Block> PALE_OAK_BUTTON = registerBlock("pale_oak_button",
        () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(0.5f), BlockSetType.OAK, 30, true));

    public static final RegistryObject<Block> PALE_OAK_WALL = registerBlock("pale_oak_wall",
        () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_PALE_OAK_WALL = registerBlock("stripped_pale_oak_wall",
        () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> WISTERIA_VERTICAL_SLAB = registerBlock("wisteria_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> SPRUCE_VERTICAL_SLAB = registerBlock("spruce_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.SPRUCE_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> SPRUCE_SIDEWAYS_STAIRS = registerBlock("spruce_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.SPRUCE_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> TILE_VERTICAL_SLAB = registerBlock("tile_vertical_slab",
        () -> new VerticalSlabBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BRICKS)
            .mapColor(MapColor.STONE)
            .sound(SoundType.STONE)
            .strength(1.5f, 6.0f)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final RegistryObject<Block> TILE_SIDEWAYS_STAIRS = registerBlock("tile_sideways_stairs",
        () -> new SidewaysStairsBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BRICK_STAIRS)
            .mapColor(MapColor.STONE)
            .sound(SoundType.STONE)
            .strength(1.5f, 6.0f)
            .requiresCorrectToolForDrops()
            .noOcclusion()));

    public static final RegistryObject<Block> SPRUCE_SIDEWAYS_FENCE = registerBlock("spruce_sideways_fence",
        () -> new SidewaysFenceBlock(BlockBehaviour.Properties.copy(Blocks.SPRUCE_FENCE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BAMBOO_SIDEWAYS_FENCE = registerBlock("bamboo_sideways_fence",
        () -> new SidewaysFenceBlock(BlockBehaviour.Properties.copy(Blocks.BAMBOO_FENCE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(1.5f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> DARK_BAMBOO_SIDEWAYS_FENCE = registerBlock("dark_bamboo_sideways_fence",
        () -> new SidewaysFenceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> DARK_BAMBOO_SIDEWAYS_FENCE_DARKER = registerBlock("dark_bamboo_sideways_fence_darker",
        () -> new SidewaysFenceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> SIDEWAYS_LANTERN_1 = registerBlock("sideways_lantern_1",
        () -> new SidewaysLanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 15)
            .noOcclusion()));

    public static final RegistryObject<Block> SIDEWAYS_LANTERN_2 = registerBlock("sideways_lantern_2",
        () -> new SidewaysLanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.TERRACOTTA_WHITE)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 15)
            .noOcclusion()));

    public static final RegistryObject<Block> SIDEWAYS_LANTERN_2RED = registerBlock("sideways_lantern_2red",
        () -> new SidewaysLanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 10)
            .noOcclusion()));

    public static final RegistryObject<Block> SIDEWAYS_LANTERN_3 = registerBlock("sideways_lantern_3",
        () -> new SidewaysLanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 10)
            .noOcclusion()));

    public static final RegistryObject<Block> HANGING_LAMP = registerBlock("hanging_lamp",
        () -> new HangingLampBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 12)
            .emissiveRendering((state, level, pos) -> true)
            .noOcclusion()));

    public static final RegistryObject<Block> DIM_ORANGE_LAMP = registerBlock("dim_orange_lamp",
        () -> new HangingLampBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 6)
            .emissiveRendering((state, level, pos) -> true)
            .noOcclusion()));

    public static final RegistryObject<Block> LANTERN_TSUZUMI = registerBlock("lantern_tsuzumi",
        () -> new LanternTsuzumiBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.TERRACOTTA_ORANGE)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 13)
            .noOcclusion()));

    public static final RegistryObject<Block> RED_LANTERN = registerBlock("red_lantern",
        () -> new RedLanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.LANTERN)
            .strength(0.3f)
            .lightLevel(state -> 10)
            .emissiveRendering((state, level, pos) -> true)
            .noOcclusion()));

    public static final RegistryObject<Block> WISTERIA_STAIRS = registerBlock("wisteria_stairs",
        () -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> WISTERIA_SLAB = registerBlock("wisteria_slab",
        () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> WISTERIA_FENCE = registerBlock("wisteria_fence",
        () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> WISTERIA_FENCE_GATE = registerBlock("wisteria_fence_gate",
        () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f), WoodType.OAK));

    public static final RegistryObject<Block> WISTERIA_PRESSURE_PLATE = registerBlock("wisteria_pressure_plate",
        () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
            BlockBehaviour.Properties.copy(Blocks.OAK_PRESSURE_PLATE)
                .mapColor(MapColor.WOOD)
                .sound(SoundType.WOOD)
                .strength(0.5f),
            BlockSetType.OAK));

    public static final RegistryObject<Block> WISTERIA_BUTTON = registerBlock("wisteria_button",
        () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(0.5f), BlockSetType.OAK, 30, true));

    public static final RegistryObject<Block> DARK_BAMBOO_FENCE = registerBlock("dark_bamboo_fence",
        () -> new IronBarsBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> DARK_BAMBOO_FENCE_DARKER = registerBlock("dark_bamboo_fence_darker",
        () -> new IronBarsBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BARS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> DARK_BAMBOO_BLOCK = registerBlock("dark_bamboo_block",
        () -> new DarkBambooBlock(BlockBehaviour.Properties.copy(Blocks.BAMBOO_BLOCK)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> DARK_BAMBOO_BLOCK_DARKER = registerBlock("dark_bamboo_block_darker",
        () -> new DarkBambooBlock(BlockBehaviour.Properties.copy(Blocks.BAMBOO_BLOCK)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.BAMBOO_WOOD)
            .strength(2.0f, 3.0f)));

    public static final RegistryObject<Block> FUSUMA_BARS = registerBlock("fusuma_bars",
        () -> new FusumaBarsBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> RED_FASCIA = registerBlock("red_fascia",
        () -> new RedFasciaBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> RED_FASCIA_FULL = registerBlock("red_fascia_full",
        () -> new RedFasciaFullBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> FUSUMA_WINDOW_2 = registerBlock("fusuma_window_2",
        () -> new FusumaWindow2Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BIRDHOUSE = registerBlock("birdhouse",
        () -> new BirdhouseBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<LotusBlock> LOTUS = registerLotusBlock();

    public static final RegistryObject<Block> DARK_BAMBOO_FUSUMA = registerBlock("dark_bamboo_fusuma",
        () -> new DarkBambooFusumaBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> DARK_BAMBOO_FUSUMA_DARKER = registerBlock("dark_bamboo_fusuma_darker",
        () -> new DarkBambooFusumaBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(1.0f, 10.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> DARK_OAK_WALL = registerBlock("dark_oak_wall",
        () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.DARK_OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> STRIPPED_DARK_OAK_WALL = registerBlock("stripped_dark_oak_wall",
        () -> new WallBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_DARK_OAK_LOG)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f)));

    public static final RegistryObject<Block> CHEST_OF_DRAWERS = registerBlock("chest_of_drawers",
        () -> new ChestOfDrawersBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> CHEST_OF_DRAWERS_2 = registerBlock("chest_of_drawers_2",
        () -> new ChestOfDrawersBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion(), true));

    public static final RegistryObject<Block> LARGE_DOOR = registerBlock("large_door",
        () -> new LargeDoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> LARGE_DOOR_DARKER = registerBlock("large_door_darker",
        () -> new LargeDoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> SWORD_RACK = registerBlock("sword_rack",
        () -> new SwordRackBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    // Wisteria Leaves - 4 color variants (with moderate glow)
    public static final RegistryObject<Block> WISTERIA_LEAVES_PINK = registerBlock("wisteria_leaves_pink",
        () -> new WisteriaLeavesPinkBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.COLOR_PINK)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final RegistryObject<Block> WISTERIA_LEAVES_CYAN = registerBlock("wisteria_leaves_cyan",
        () -> new WisteriaLeavesCyanBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final RegistryObject<Block> WISTERIA_LEAVES_LAVENDER = registerBlock("wisteria_leaves_lavender",
        () -> new WisteriaLeavesLavenderBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final RegistryObject<Block> WISTERIA_LEAVES_CREAM = registerBlock("wisteria_leaves_cream",
        () -> new WisteriaLeavesCreamBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.TERRACOTTA_WHITE)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    // Glowing Wisteria Leaves - 4 color variants (dim glow)
    public static final RegistryObject<Block> GLOWING_WISTERIA_LEAVES_PINK = registerBlock("glowing_wisteria_leaves_pink",
        () -> new GlowingWisteriaLeavesPinkBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.COLOR_PINK)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .lightLevel((state) -> 4)
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final RegistryObject<Block> GLOWING_WISTERIA_LEAVES_CYAN = registerBlock("glowing_wisteria_leaves_cyan",
        () -> new GlowingWisteriaLeavesCyanBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .lightLevel((state) -> 4)
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final RegistryObject<Block> GLOWING_WISTERIA_LEAVES_LAVENDER = registerBlock("glowing_wisteria_leaves_lavender",
        () -> new GlowingWisteriaLeavesLavenderBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .lightLevel((state) -> 4)
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    public static final RegistryObject<Block> GLOWING_WISTERIA_LEAVES_CREAM = registerBlock("glowing_wisteria_leaves_cream",
        () -> new GlowingWisteriaLeavesCreamBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
            .mapColor(MapColor.TERRACOTTA_WHITE)
            .sound(SoundType.GRASS)
            .strength(0.2f)
            .randomTicks()
            .noOcclusion()
            .lightLevel((state) -> 4)
            .isValidSpawn((state, level, pos, type) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)));

    // Legacy name - points to pink variant
    public static final RegistryObject<Block> WISTERIA_LEAVES = WISTERIA_LEAVES_PINK;

    // Wisteria Petals - 4 color variants (no randomTicks - growth disabled)
    public static final RegistryObject<Block> WISTERIA_PETALS_PINK = registerBlock("wisteria_petals_pink",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.COLOR_PINK)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 2)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    public static final RegistryObject<Block> WISTERIA_PETALS_CYAN = registerBlock("wisteria_petals_cyan",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 2)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    public static final RegistryObject<Block> WISTERIA_PETALS_LAVENDER = registerBlock("wisteria_petals_lavender",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 2)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    public static final RegistryObject<Block> WISTERIA_PETALS_CREAM = registerBlock("wisteria_petals_cream",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.TERRACOTTA_WHITE)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 2)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    // Legacy name - points to pink variant
    public static final RegistryObject<Block> WISTERIA_PETALS = WISTERIA_PETALS_PINK;

    // Glowing Wisteria Petals - 4 color variants (brighter glow)
    public static final RegistryObject<Block> GLOWING_WISTERIA_PETALS_PINK = registerBlock("glowing_wisteria_petals_pink",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.COLOR_PINK)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 10)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    public static final RegistryObject<Block> GLOWING_WISTERIA_PETALS_CYAN = registerBlock("glowing_wisteria_petals_cyan",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 10)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    public static final RegistryObject<Block> GLOWING_WISTERIA_PETALS_LAVENDER = registerBlock("glowing_wisteria_petals_lavender",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 10)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    public static final RegistryObject<Block> GLOWING_WISTERIA_PETALS_CREAM = registerBlock("glowing_wisteria_petals_cream",
        () -> new WisteriaPetalsBlock(BlockBehaviour.Properties.copy(Blocks.CAVE_VINES)
            .mapColor(MapColor.TERRACOTTA_WHITE)
            .sound(SoundType.CAVE_VINES)
            .strength(0.0f)
            .noCollission()
            .noOcclusion()
            .lightLevel((state) -> 10)
            .isViewBlocking((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)));

    // Wisteria Saplings - 4 color variants
    public static final RegistryObject<Block> WISTERIA_SAPLING_PINK = registerBlock("wisteria_sapling_pink",
        () -> new WisteriaSaplingBlock(com.lerdorf.kimetsunoyaibamultiplayer.worldgen.WisteriaTreeGrowers.PINK,
            BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)
                .mapColor(MapColor.COLOR_PINK)
                .noCollission()
                .randomTicks()
                .strength(0.0f)
                .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> WISTERIA_SAPLING_CYAN = registerBlock("wisteria_sapling_cyan",
        () -> new WisteriaSaplingBlock(com.lerdorf.kimetsunoyaibamultiplayer.worldgen.WisteriaTreeGrowers.CYAN,
            BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)
                .mapColor(MapColor.COLOR_CYAN)
                .noCollission()
                .randomTicks()
                .strength(0.0f)
                .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> WISTERIA_SAPLING_LAVENDER = registerBlock("wisteria_sapling_lavender",
        () -> new WisteriaSaplingBlock(com.lerdorf.kimetsunoyaibamultiplayer.worldgen.WisteriaTreeGrowers.LAVENDER,
            BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)
                .mapColor(MapColor.COLOR_PURPLE)
                .noCollission()
                .randomTicks()
                .strength(0.0f)
                .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> WISTERIA_SAPLING_CREAM = registerBlock("wisteria_sapling_cream",
        () -> new WisteriaSaplingBlock(com.lerdorf.kimetsunoyaibamultiplayer.worldgen.WisteriaTreeGrowers.CREAM,
            BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)
                .mapColor(MapColor.TERRACOTTA_WHITE)
                .noCollission()
                .randomTicks()
                .strength(0.0f)
                .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> POTTED_WISTERIA_SAPLING_PINK = registerBlockWithoutItem("potted_wisteria_sapling_pink",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WISTERIA_SAPLING_PINK,
            BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WISTERIA_SAPLING_CYAN = registerBlockWithoutItem("potted_wisteria_sapling_cyan",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WISTERIA_SAPLING_CYAN,
            BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WISTERIA_SAPLING_LAVENDER = registerBlockWithoutItem("potted_wisteria_sapling_lavender",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WISTERIA_SAPLING_LAVENDER,
            BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WISTERIA_SAPLING_CREAM = registerBlockWithoutItem("potted_wisteria_sapling_cream",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WISTERIA_SAPLING_CREAM,
            BlockBehaviour.Properties.copy(Blocks.POTTED_DANDELION).noOcclusion()));

    // Legacy name - points to pink variant
    public static final RegistryObject<Block> WISTERIA_SAPLING = WISTERIA_SAPLING_PINK;

    public static final RegistryObject<Block> SPIDER_LILY = registerBlock("spider_lily",
        () -> new SpiderLilyBlock(true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.PLANT)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WHITE_SPIDER_LILY = registerBlock("white_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.SNOW)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> RED_SPIDER_LILY = registerBlock("red_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_RED)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> PURPLE_SPIDER_LILY = registerBlock("purple_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_PURPLE)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> YELLOW_SPIDER_LILY = registerBlock("yellow_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_YELLOW)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> BLUE_SPIDER_LILY = registerBlock("blue_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_BLUE)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> LIME_SPIDER_LILY = registerBlock("lime_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_LIGHT_GREEN)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> PINK_SPIDER_LILY = registerBlock("pink_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_PINK)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> ORANGE_SPIDER_LILY = registerBlock("orange_spider_lily",
        () -> new SpiderLilyBlock(false, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_ORANGE)
            .noCollission()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_SPIDER_LILY = registerBlock("waxed_spider_lily",
        () -> new SpiderLilyBlock(true, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.PLANT)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_WHITE_SPIDER_LILY = registerBlock("waxed_white_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.SNOW)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_RED_SPIDER_LILY = registerBlock("waxed_red_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_RED)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_PURPLE_SPIDER_LILY = registerBlock("waxed_purple_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_PURPLE)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_YELLOW_SPIDER_LILY = registerBlock("waxed_yellow_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_YELLOW)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_BLUE_SPIDER_LILY = registerBlock("waxed_blue_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_BLUE)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_LIME_SPIDER_LILY = registerBlock("waxed_lime_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_LIGHT_GREEN)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_PINK_SPIDER_LILY = registerBlock("waxed_pink_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_PINK)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> WAXED_ORANGE_SPIDER_LILY = registerBlock("waxed_orange_spider_lily",
        () -> new SpiderLilyBlock(false, true, BlockBehaviour.Properties.copy(Blocks.POPPY)
            .mapColor(MapColor.COLOR_ORANGE)
            .noCollission()
            .instabreak()
            .sound(SoundType.GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> POTTED_SPIDER_LILY = registerBlockWithoutItem("potted_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WHITE_SPIDER_LILY = registerBlockWithoutItem("potted_white_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WHITE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_RED_SPIDER_LILY = registerBlockWithoutItem("potted_red_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, RED_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_PURPLE_SPIDER_LILY = registerBlockWithoutItem("potted_purple_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PURPLE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_YELLOW_SPIDER_LILY = registerBlockWithoutItem("potted_yellow_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, YELLOW_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_BLUE_SPIDER_LILY = registerBlockWithoutItem("potted_blue_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, BLUE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_LIME_SPIDER_LILY = registerBlockWithoutItem("potted_lime_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, LIME_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_PINK_SPIDER_LILY = registerBlockWithoutItem("potted_pink_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINK_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_ORANGE_SPIDER_LILY = registerBlockWithoutItem("potted_orange_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, ORANGE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_WHITE_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_white_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_WHITE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_RED_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_red_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_RED_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_PURPLE_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_purple_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_PURPLE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_YELLOW_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_yellow_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_YELLOW_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_BLUE_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_blue_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_BLUE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_LIME_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_lime_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_LIME_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_PINK_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_pink_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_PINK_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    public static final RegistryObject<Block> POTTED_WAXED_ORANGE_SPIDER_LILY = registerBlockWithoutItem("potted_waxed_orange_spider_lily",
        () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WAXED_ORANGE_SPIDER_LILY,
            BlockBehaviour.Properties.copy(Blocks.POTTED_POPPY).noOcclusion()));

    // Toril Gate marker block - invisible, placed inside gate structures to detect players
    public static final RegistryObject<Block> TORIL_GATE_MARKER = registerBlock("toril_gate_marker",
        () -> new TorilGateMarkerBlock(BlockBehaviour.Properties.copy(Blocks.AIR)
            .noCollission()
            .noOcclusion()
            .noLootTable()
            .strength(-1.0f, 3600000.0f)
            .noParticlesOnBreak()));

    // Bench - dyeable cushion variants (default + 16 dye colors)
    public static final RegistryObject<Block> BENCH = registerBlock("bench",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_WHITE = registerBlock("bench_white",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.SNOW)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_ORANGE = registerBlock("bench_orange",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_MAGENTA = registerBlock("bench_magenta",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_MAGENTA)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_LIGHT_BLUE = registerBlock("bench_light_blue",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_LIGHT_BLUE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_YELLOW = registerBlock("bench_yellow",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_YELLOW)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_LIME = registerBlock("bench_lime",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_LIGHT_GREEN)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_PINK = registerBlock("bench_pink",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_PINK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_GRAY = registerBlock("bench_gray",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_LIGHT_GRAY = registerBlock("bench_light_gray",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_LIGHT_GRAY)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_CYAN = registerBlock("bench_cyan",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_CYAN)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_PURPLE = registerBlock("bench_purple",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_PURPLE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_BLUE = registerBlock("bench_blue",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_BLUE)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_BROWN = registerBlock("bench_brown",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_BROWN)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_GREEN = registerBlock("bench_green",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_GREEN)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_RED = registerBlock("bench_red",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_RED)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> BENCH_BLACK = registerBlock("bench_black",
        () -> new BenchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(MapColor.COLOR_BLACK)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion()));

    /** All bench variants, in creative-tab display order (default first, then dye order). */
    public static final java.util.List<RegistryObject<Block>> BENCH_VARIANTS = java.util.List.of(
        BENCH, BENCH_WHITE, BENCH_ORANGE, BENCH_MAGENTA, BENCH_LIGHT_BLUE, BENCH_YELLOW,
        BENCH_LIME, BENCH_PINK, BENCH_GRAY, BENCH_LIGHT_GRAY, BENCH_CYAN, BENCH_PURPLE,
        BENCH_BLUE, BENCH_BROWN, BENCH_GREEN, BENCH_RED, BENCH_BLACK
    );

    // Stool - the cushion is tinted to match the wool used in its recipe.
    public static final RegistryObject<Block> STOOL = registerBlock("stool",
        () -> new StoolBlock(stoolProperties(MapColor.SNOW)));

    public static final RegistryObject<Block> STOOL_ORANGE = registerBlock("stool_orange",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_ORANGE)));

    public static final RegistryObject<Block> STOOL_MAGENTA = registerBlock("stool_magenta",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_MAGENTA)));

    public static final RegistryObject<Block> STOOL_LIGHT_BLUE = registerBlock("stool_light_blue",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_LIGHT_BLUE)));

    public static final RegistryObject<Block> STOOL_YELLOW = registerBlock("stool_yellow",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_YELLOW)));

    public static final RegistryObject<Block> STOOL_LIME = registerBlock("stool_lime",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_LIGHT_GREEN)));

    public static final RegistryObject<Block> STOOL_PINK = registerBlock("stool_pink",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_PINK)));

    public static final RegistryObject<Block> STOOL_GRAY = registerBlock("stool_gray",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_GRAY)));

    public static final RegistryObject<Block> STOOL_LIGHT_GRAY = registerBlock("stool_light_gray",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_LIGHT_GRAY)));

    public static final RegistryObject<Block> STOOL_CYAN = registerBlock("stool_cyan",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_CYAN)));

    public static final RegistryObject<Block> STOOL_PURPLE = registerBlock("stool_purple",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_PURPLE)));

    public static final RegistryObject<Block> STOOL_BLUE = registerBlock("stool_blue",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_BLUE)));

    public static final RegistryObject<Block> STOOL_BROWN = registerBlock("stool_brown",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_BROWN)));

    public static final RegistryObject<Block> STOOL_GREEN = registerBlock("stool_green",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_GREEN)));

    public static final RegistryObject<Block> STOOL_RED = registerBlock("stool_red",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_RED)));

    public static final RegistryObject<Block> STOOL_BLACK = registerBlock("stool_black",
        () -> new StoolBlock(stoolProperties(MapColor.COLOR_BLACK)));

    public static final java.util.List<RegistryObject<Block>> STOOL_VARIANTS = java.util.List.of(
        STOOL, STOOL_ORANGE, STOOL_MAGENTA, STOOL_LIGHT_BLUE, STOOL_YELLOW, STOOL_LIME,
        STOOL_PINK, STOOL_GRAY, STOOL_LIGHT_GRAY, STOOL_CYAN, STOOL_PURPLE, STOOL_BLUE,
        STOOL_BROWN, STOOL_GREEN, STOOL_RED, STOOL_BLACK
    );

    public static final RegistryObject<Block> HEMOLITH_ORE = registerBlock("hemolith_ore",
        () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)
            .mapColor(MapColor.STONE)
            .sound(SoundType.STONE)
            .strength(3.0f, 3.0f)
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> SEPULCHRAL_PILLAR = registerBlock("sepulchral_pillar",
        () -> new DeepslateParticleBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .mapColor(MapColor.STONE)
            .sound(SoundType.METAL)
            .strength(3.5f, 6.0f)
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> SEPULCHRAL_PILLAR_BASE = registerBlock("sepulchral_pillar_base",
        () -> new SepulchralPillarBaseBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .mapColor(MapColor.STONE)
            .sound(SoundType.METAL)
            .strength(3.5f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> TRAIN_WHEEL = registerBlock("train_wheel",
        () -> new TrainWheelBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops(), false));

    public static final RegistryObject<Block> TRAIN_WHEEL_HOODED_RIGHT = registerBlock("train_wheel_hooded_right",
        () -> new TrainWheelBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops(), false));

    public static final RegistryObject<Block> TRAIN_WHEEL_HOODED_LEFT = registerBlock("train_wheel_hooded_left",
        () -> new TrainWheelBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops(), false));

    public static final RegistryObject<Block> LARGE_TRAIN_WHEEL = registerBlock("large_train_wheel",
        () -> new TrainWheelBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops(), true));

    public static final RegistryObject<Block> LARGE_TRAIN_WHEEL_BAR = registerBlock("large_train_wheel_bar",
        () -> new TrainWheelBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops(), true, true));

    public static final RegistryObject<Block> TRAIN_FRONT = registerBlock("train_front",
        () -> new TrainFrontBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> TRAIN_HEADLIGHT_CASE = registerBlock("train_headlight_case",
        () -> new TrainHeadlightCaseBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> TRAIN_HEADLIGHT = registerBlock("train_headlight",
        () -> new TrainHeadlightBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)
            .sound(SoundType.DEEPSLATE)
            .strength(3.0f, 6.0f)
            .lightLevel(state -> 15)
            .emissiveRendering((state, level, pos) -> true)
            .noCollission()
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> GRAVITY_FIELD_PROJECTOR = registerBlock("gravity_field_projector",
        () -> new GravityFieldProjectorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(4.0f, 6.0f)
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> GRAVITY_BLOCK = registerBlock("gravity_block",
        () -> new GravityBlock(BlockBehaviour.Properties.copy(Blocks.BARRIER)
            .noCollission()
            .noOcclusion()
            .noLootTable()
            .strength(-1.0f, 3600000.0f)
            .noParticlesOnBreak()));

    public static final RegistryObject<Block> BLOCK_DOOR = registerBlock("block_door",
        () -> new BlockDoorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(3.0f, 6.0f)));

    public static final RegistryObject<Block> BRIDGER_BLOCK = registerBlock("bridger_block",
        () -> new BridgerBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(1.5f, 6.0f)
            .noOcclusion()));

    public static final RegistryObject<Block> FAMILIAR_CAGE = registerBlockWithoutItem("familiar_cage",
        () -> new FamiliarCageBlock(BlockBehaviour.Properties.copy(Blocks.GLASS)
            // The cage is a lightweight interaction block, not a spawner.
            // Glass properties also keep it breakable by hand and avoid inheriting
            // the spawner's "requires correct tool" behavior.
            .strength(0.25f, 6.0f)
            .noOcclusion()));

    // Training gourds
    public static final RegistryObject<Block> TRAINING_GOURD_SMALL = registerBlockWithoutItem("training_gourd_small",
        () -> new TrainingGourdBlock(BlockBehaviour.Properties.copy(Blocks.CLAY)
            .sound(SoundType.MUD)
            .strength(0.8f)
            .noOcclusion(), TrainingGourdSize.SMALL));

    public static final RegistryObject<Block> TRAINING_GOURD_MEDIUM = registerBlockWithoutItem("training_gourd_medium",
        () -> new TrainingGourdBlock(BlockBehaviour.Properties.copy(Blocks.CLAY)
            .sound(SoundType.MUD)
            .strength(0.8f)
            .noOcclusion(), TrainingGourdSize.MEDIUM));

    public static final RegistryObject<Block> TRAINING_GOURD_LARGE = registerBlockWithoutItem("training_gourd_large",
        () -> new TrainingGourdBlock(BlockBehaviour.Properties.copy(Blocks.CLAY)
            .sound(SoundType.MUD)
            .strength(0.8f)
            .noOcclusion(), TrainingGourdSize.LARGE));

    public static final RegistryObject<Block> TRAINING_GOURD_HUGE = registerBlockWithoutItem("training_gourd_huge",
        () -> new TrainingGourdBlock(BlockBehaviour.Properties.copy(Blocks.CLAY)
            .sound(SoundType.MUD)
            .strength(0.8f)
            .noOcclusion(), TrainingGourdSize.HUGE));

    public static final RegistryObject<Block> TRAINING_GOURD_GARGANTUAN = registerBlockWithoutItem("training_gourd_gargantuan",
        () -> new TrainingGourdBlock(BlockBehaviour.Properties.copy(Blocks.CLAY)
            .sound(SoundType.MUD)
            .strength(0.8f)
            .noOcclusion(), TrainingGourdSize.GARGANTUAN));

    public static final RegistryObject<SixEyeDemonHeadBlock> SIX_EYE_DEMON_HEAD = registerBlockWithoutItem("six_eye_demon_head",
        () -> new SixEyeDemonHeadBlock(BlockBehaviour.Properties.copy(Blocks.PLAYER_HEAD)
            .strength(1.0f)
            .noOcclusion()));

    /**
     * Helper method to register a block and its corresponding BlockItem
     */
    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static BlockBehaviour.Properties stoolProperties(MapColor mapColor) {
        return BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
            .mapColor(mapColor)
            .sound(SoundType.WOOD)
            .strength(2.0f, 3.0f)
            .noOcclusion();
    }

    private static BlockBehaviour.Properties roofCornerProperties(MapColor mapColor, SoundType sound, boolean requiresTool) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.copy(
                mapColor == MapColor.STONE ? Blocks.STONE_BRICKS : Blocks.OAK_PLANKS)
            .mapColor(mapColor)
            .sound(sound)
            .strength(mapColor == MapColor.STONE ? 1.5f : 2.0f, mapColor == MapColor.STONE ? 6.0f : 3.0f)
            .noOcclusion();
        return requiresTool ? properties.requiresCorrectToolForDrops() : properties;
    }

    private static RegistryObject<LotusBlock> registerLotusBlock() {
        RegistryObject<LotusBlock> block = BLOCKS.register("lotus",
            () -> new LotusBlock(BlockBehaviour.Properties.copy(Blocks.LILY_PAD)
                .strength(0.0f)
                .noOcclusion()
                .lightLevel(state -> 4)));
        com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems.ITEMS.register("lotus",
            () -> new LotusBlockItem(block.get(), new Item.Properties().stacksTo(64)));
        return block;
    }

    /**
     * Register a block without a corresponding BlockItem.
     */
    private static <T extends Block> RegistryObject<T> registerBlockWithoutItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    /**
     * Register a BlockItem for the given block
     */
    private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
        com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems.ITEMS.register(name,
            () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
