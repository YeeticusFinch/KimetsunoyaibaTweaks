package com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.common.world.PieceBeardifierModifier;

/** Shared full-footprint terrain adapter, foundation filler, and perimeter blender. */
public final class LargeTiledFoundationPiece extends StructurePiece implements PieceBeardifierModifier {
    private final BoundingBox footprint;
    private final int foundationY;
    private final int blendDistance;
    private final ResourceLocation foundationBlock;
    private final ResourceLocation blendBlock;

    public LargeTiledFoundationPiece(BoundingBox footprint, int foundationY, int blendDistance,
                                     ResourceLocation foundationBlock, ResourceLocation blendBlock) {
        super(LargeTiledWorldgen.LARGE_TILED_FOUNDATION_PIECE.get(), 0,
            expandedBox(footprint, blendDistance));
        this.footprint = footprint;
        this.foundationY = foundationY;
        this.blendDistance = blendDistance;
        this.foundationBlock = foundationBlock;
        this.blendBlock = blendBlock;
    }

    private LargeTiledFoundationPiece(CompoundTag tag) {
        super(LargeTiledWorldgen.LARGE_TILED_FOUNDATION_PIECE.get(), tag);
        this.footprint = new BoundingBox(
            tag.getInt("FootMinX"), tag.getInt("FootMinY"), tag.getInt("FootMinZ"),
            tag.getInt("FootMaxX"), tag.getInt("FootMaxY"), tag.getInt("FootMaxZ"));
        this.foundationY = tag.getInt("FoundationY");
        this.blendDistance = tag.getInt("BlendDistance");
        this.foundationBlock = ResourceLocation.parse(tag.getString("FoundationBlock"));
        this.blendBlock = ResourceLocation.parse(tag.getString("BlendBlock"));
    }

    public static LargeTiledFoundationPiece load(CompoundTag tag) {
        return new LargeTiledFoundationPiece(tag);
    }

    private static BoundingBox expandedBox(BoundingBox box, int distance) {
        return new BoundingBox(box.minX() - distance, box.minY(), box.minZ() - distance,
            box.maxX() + distance, box.maxY(), box.maxZ() + distance);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("FootMinX", footprint.minX());
        tag.putInt("FootMinY", footprint.minY());
        tag.putInt("FootMinZ", footprint.minZ());
        tag.putInt("FootMaxX", footprint.maxX());
        tag.putInt("FootMaxY", footprint.maxY());
        tag.putInt("FootMaxZ", footprint.maxZ());
        tag.putInt("FoundationY", foundationY);
        tag.putInt("BlendDistance", blendDistance);
        tag.putString("FoundationBlock", foundationBlock.toString());
        tag.putString("BlendBlock", blendBlock.toString());
    }

    @Override
    public void postProcess(WorldGenLevel level, net.minecraft.world.level.StructureManager structureManager,
                             ChunkGenerator generator, RandomSource random, BoundingBox bounds,
                             ChunkPos chunkPos, BlockPos pivot) {
        BlockState foundation = BuiltInRegistries.BLOCK.getOptional(foundationBlock)
            .orElse(Blocks.STONE).defaultBlockState();
        BlockState blend = BuiltInRegistries.BLOCK.getOptional(blendBlock)
            .orElse(Blocks.GRASS_BLOCK).defaultBlockState();
        int minX = Math.max(bounds.minX(), getBoundingBox().minX());
        int maxX = Math.min(bounds.maxX(), getBoundingBox().maxX());
        int minZ = Math.max(bounds.minZ(), getBoundingBox().minZ());
        int maxZ = Math.min(bounds.maxZ(), getBoundingBox().maxZ());
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                double distance = distanceFromFootprint(x, z);
                if (distance > blendDistance) {
                    continue;
                }
                int target = foundationY - 1;
                boolean inside = distance == 0.0D;
                if (!inside && blendDistance > 0) {
                    double t = distance / blendDistance;
                    double smoothT = t * t * (3.0D - 2.0D * t);
                    int original = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                    target = (int) Math.round(target + (original - target) * smoothT);
                }
                adjustColumn(level, x, z, target, inside ? foundation : blend, foundation);
            }
        }
    }

    private double distanceFromFootprint(int x, int z) {
        int dx = Math.max(0, Math.max(footprint.minX() - x, x - footprint.maxX()));
        int dz = Math.max(0, Math.max(footprint.minZ() - z, z - footprint.maxZ()));
        return Math.sqrt((double) dx * dx + (double) dz * dz);
    }

    private void adjustColumn(WorldGenLevel level, int x, int z, int target,
                              BlockState top, BlockState support) {
        int original = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        target = Math.max(minY, Math.min(maxY, target));
        original = Math.max(minY, Math.min(maxY, original));
        if (original < target) {
            for (int y = original + 1; y <= target; y++) {
                level.setBlock(new BlockPos(x, y, z), y == target ? top : support, 3);
            }
        } else if (original > target) {
            for (int y = target + 1; y <= original; y++) {
                level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
            }
            level.setBlock(new BlockPos(x, target, z), top, 3);
        } else {
            level.setBlock(new BlockPos(x, target, z), top, 3);
        }
    }

    @Override
    public BoundingBox getBeardifierBox() {
        return footprint;
    }

    @Override
    public TerrainAdjustment getTerrainAdjustment() {
        return TerrainAdjustment.BEARD_BOX;
    }

    @Override
    public int getGroundLevelDelta() {
        return 0;
    }
}
