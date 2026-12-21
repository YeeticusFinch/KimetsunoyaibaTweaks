package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.biome.EnhancedMountBiomeSource;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.NatagumoTerrainContext;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import org.apache.commons.lang3.mutable.MutableObject;
import java.util.OptionalInt;
import java.util.function.Predicate;
import org.spongepowered.asm.mixin.Mixin;

/** Makes the active Natagumo source available while NoiseChunk builds vanilla density functions. */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NatagumoTerrainMixin {
    private static final int SURFACE_REPAIR_MAX_SLOPE = 2;
    private static final int SURFACE_REPAIR_DEPTH = 3;
    private static final int RIVER_HEADROOM = 5;

    @WrapMethod(method = "createNoiseChunk")
    private NoiseChunk kimetsu$withNatagumoDensity(ChunkAccess chunk, StructureManager structureManager,
                                                  Blender blender, RandomState state,
                                                  Operation<NoiseChunk> original) {
        NatagumoTerrainContext.Context previous = NatagumoTerrainContext.get();
        NatagumoTerrainContext.clear();
        try {
            NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) (Object) this;
            if (generator.getBiomeSource() instanceof EnhancedMountBiomeSource source
                    && source.mayAffectChunk(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ(), 16)) {
                NatagumoTerrainContext.set(source, state,
                        generator.generatorSettings().value().noiseSettings().clampToHeightAccessor(chunk), blender);
            }
            return original.call(chunk, structureManager, blender, state);
        } finally {
            NatagumoTerrainContext.restore(previous);
        }
    }

    @WrapMethod(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;"
            + "Lnet/minecraft/world/level/StructureManager;"
            + "Lnet/minecraft/world/level/levelgen/RandomState;"
            + "Lnet/minecraft/world/level/chunk/ChunkAccess;)V")
    private void kimetsu$surface(WorldGenRegion region, StructureManager structureManager,
                                 RandomState state, ChunkAccess chunk, Operation<Void> original) {
        if (!(((NoiseBasedChunkGenerator) (Object) this).getBiomeSource() instanceof EnhancedMountBiomeSource source)
                || !source.mayAffectChunk(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ(), 16)) {
            original.call(region, structureManager, state, chunk);
            return;
        }
        EnhancedMountBiomeSource.SurfaceColumn[] columns = new EnhancedMountBiomeSource.SurfaceColumn[256];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                columns[x * 16 + z] = source.surfaceColumn(chunk.getPos().getMinBlockX() + x,
                        chunk.getPos().getMinBlockZ() + z, state.sampler());
            }
        }
        repairEmptyNatagumoChunk(chunk, columns, source.seed());
        protectNatagumoSurface(chunk, columns);
        original.call(region, structureManager, state, chunk);
        applySurfaceRepair(region, chunk, columns);
        applyRiverColumns(region, chunk, columns);
    }

    /**
     * A failed shifted-density sample can produce a completely empty
     * chunk-sized hole. Only repair the unmistakable failure case: a Natagumo
     * chunk where nearly every affected column has no generated surface at
     * all. Ordinary caves and ravines do not meet this threshold.
     */
    private static void repairEmptyNatagumoChunk(ChunkAccess chunk,
                                                  EnhancedMountBiomeSource.SurfaceColumn[] columns,
                                                  long seed) {
        int minBuildY = chunk.getMinBuildHeight();
        int emptyColumns = 0;
        int affectedColumns = 0;
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                EnhancedMountBiomeSource.SurfaceColumn column = columns[localX * 16 + localZ];
                if (column.profile() <= 0.0) {
                    continue;
                }
                affectedColumns++;
                if (chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ)
                        <= minBuildY + 1) {
                    emptyColumns++;
                }
            }
        }
        if (affectedColumns < 192 || emptyColumns < 192) {
            return;
        }

        BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos(0, 0, 0);
        int minBlockX = chunk.getPos().getMinBlockX();
        int minBlockZ = chunk.getPos().getMinBlockZ();
        int maxBuildY = chunk.getMinBuildHeight() + chunk.getHeight() - 1;
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                EnhancedMountBiomeSource.SurfaceColumn column = columns[localX * 16 + localZ];
                if (column.profile() <= 0.0
                        || chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ)
                            > minBuildY + 1) {
                    continue;
                }
                int blockX = minBlockX + localX;
                int blockZ = minBlockZ + localZ;
                int surfaceY = EnhancedMountBiomeSource.estimateNatagumoSurfaceY(seed, blockX, blockZ);
                surfaceY = Math.max(minBuildY, Math.min(maxBuildY, surfaceY));
                for (int y = minBuildY; y <= surfaceY; y++) {
                    position.set(blockX, y, blockZ);
                    BlockState state = y == surfaceY
                        ? Blocks.GRASS_BLOCK.defaultBlockState()
                        : y >= surfaceY - SURFACE_REPAIR_DEPTH
                            ? Blocks.DIRT.defaultBlockState()
                            : Blocks.STONE.defaultBlockState();
                    chunk.setBlockState(position, state, false);
                }
            }
        }
    }

    /** Structure height queries construct NoiseChunk directly, bypassing createNoiseChunk. */
    @WrapMethod(method = "iterateNoiseColumn")
    private OptionalInt kimetsu$heightQuery(LevelHeightAccessor height, RandomState state, int x, int z,
            MutableObject<NoiseColumn> column, Predicate<BlockState> predicate, Operation<OptionalInt> original) {
        NatagumoTerrainContext.Context previous = NatagumoTerrainContext.get();
        NatagumoTerrainContext.clear();
        try {
            NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) (Object) this;
            if (generator.getBiomeSource() instanceof EnhancedMountBiomeSource source
                    && source.mayAffectChunk(x, z, 1)) {
                NatagumoTerrainContext.set(source, state,
                        generator.generatorSettings().value().noiseSettings().clampToHeightAccessor(height), Blender.empty());
            }
            return original.call(height, state, x, z, column, predicate);
        } finally {
            NatagumoTerrainContext.restore(previous);
        }
    }

    private static void protectNatagumoSurface(ChunkAccess chunk, EnhancedMountBiomeSource.SurfaceColumn[] columns) {
        BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos(0, 0, 0);
        int minBlockX = chunk.getPos().getMinBlockX();
        int minBlockZ = chunk.getPos().getMinBlockZ();
        int maxBuildY = chunk.getMinBuildHeight() + chunk.getHeight() - 1;
        int maxSurfaceY = EnhancedMountBiomeSource.natagumoMaxSurfaceY();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int blockX = minBlockX + localX;
                int blockZ = minBlockZ + localZ;
                double profile = columns[localX * 16 + localZ].profile();
                if (profile <= 0.0) {
                    continue;
                }

                // Keep an inaccurate vanilla-height estimate from producing Y=320 plateaus.
                int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ) - 1;
                if (surfaceY <= maxSurfaceY) {
                    continue;
                }
                for (int y = Math.min(maxBuildY, surfaceY); y > maxSurfaceY; y--) {
                    position.set(blockX, y, blockZ);
                    if (!chunk.getBlockState(position).isAir()) {
                        chunk.setBlockState(position, Blocks.AIR.defaultBlockState(), false);
                    }
                }
            }
        }
    }

    private static void applySurfaceRepair(WorldGenRegion region, ChunkAccess chunk,
                                           EnhancedMountBiomeSource.SurfaceColumn[] columns) {
        BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos(0, 0, 0);
        int minBlockX = chunk.getPos().getMinBlockX();
        int minBlockZ = chunk.getPos().getMinBlockZ();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int blockX = minBlockX + localX;
                int blockZ = minBlockZ + localZ;
                double profile = columns[localX * 16 + localZ].profile();
                if (profile <= 0.0) {
                    continue;
                }

                int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ) - 1;
                if (surfaceY < region.getMinBuildHeight()) {
                    continue;
                }

                position.set(blockX, surfaceY, blockZ);
                BlockState top = chunk.getBlockState(position);
                if (top.getFluidState().is(Fluids.WATER)) {
                    repairOceanColumn(region, chunk, position, blockX, blockZ, surfaceY, profile);
                    continue;
                }
                if (isSteepColumn(chunk, localX, localZ)) {
                    continue;
                }
                if (!top.is(Blocks.STONE) && !top.is(Blocks.DIRT) && !top.is(Blocks.GRASS_BLOCK)) {
                    continue;
                }
                chunk.setBlockState(position, Blocks.GRASS_BLOCK.defaultBlockState(), false);
                for (int depth = 1; depth <= SURFACE_REPAIR_DEPTH; depth++) {
                    position.set(blockX, surfaceY - depth, blockZ);
                    if (position.getY() < region.getMinBuildHeight()) {
                        break;
                    }
                    BlockState below = chunk.getBlockState(position);
                    if (!below.is(Blocks.STONE) && !below.is(Blocks.DIRT) && !below.is(Blocks.GRASS_BLOCK)) {
                        break;
                    }
                    chunk.setBlockState(position, Blocks.DIRT.defaultBlockState(), false);
                }
            }
        }
    }

    /**
     * Ocean biomes can still leave their water surface behind after the
     * Natagumo density shift. Replace that water with a solid land column
     * rather than allowing an ocean around the mountain base.
     */
    private static void repairOceanColumn(WorldGenRegion region, ChunkAccess chunk,
                                          BlockPos.MutableBlockPos position,
                                          int blockX, int blockZ, int waterSurfaceY,
                                          double profile) {
        int floorY = waterSurfaceY;
        while (floorY >= region.getMinBuildHeight()) {
            position.set(blockX, floorY, blockZ);
            BlockState state = chunk.getBlockState(position);
            if (!state.getFluidState().is(Fluids.WATER) && !state.isAir()) {
                break;
            }
            floorY--;
        }
        if (floorY < region.getMinBuildHeight()) {
            floorY = region.getMinBuildHeight();
        }

        /*
         * Do not raise every affected ocean column to the mountain base.  The
         * Natagumo profile is non-zero all the way to the outer radius, so a
         * hard 75Y floor here created a vertical wall where the mountain met
         * the sea.  Blend from the surrounding water surface to the land base
         * using the same smooth falloff as the terrain profile.
         */
        double clampedProfile = Math.max(0.0D, Math.min(1.0D, profile));
        double blend = clampedProfile * clampedProfile
            * (3.0D - 2.0D * clampedProfile);
        int landBaseY = EnhancedMountBiomeSource.natagumoLandBaseY();
        int targetY = (int) Math.round(waterSurfaceY
            + (landBaseY - waterSurfaceY) * blend);
        targetY = Math.min(targetY, EnhancedMountBiomeSource.natagumoMaxSurfaceY());
        int maxBuildY = chunk.getMinBuildHeight() + chunk.getHeight() - 1;
        targetY = Math.min(targetY, maxBuildY);

        for (int y = floorY + 1; y <= targetY; y++) {
            position.set(blockX, y, blockZ);
            chunk.setBlockState(position,
                y == targetY ? Blocks.GRASS_BLOCK.defaultBlockState()
                    : (y >= targetY - SURFACE_REPAIR_DEPTH
                        ? Blocks.DIRT.defaultBlockState()
                        : Blocks.STONE.defaultBlockState()),
                false);
        }
    }

    private static void applyRiverColumns(WorldGenRegion region, ChunkAccess chunk,
                                           EnhancedMountBiomeSource.SurfaceColumn[] columns) {
        BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos(0, 0, 0);
        int minBlockX = chunk.getPos().getMinBlockX();
        int minBlockZ = chunk.getPos().getMinBlockZ();
        int maxBuildY = chunk.getMinBuildHeight() + chunk.getHeight() - 1;
        int depth = EnhancedMountBiomeSource.riverDepth();
        if (depth == 0) return;
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int blockX = minBlockX + localX;
                int blockZ = minBlockZ + localZ;
                if (!columns[localX * 16 + localZ].river()) {
                    continue;
                }

                int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ) - 1;
                int waterY = surfaceY - depth + 1;
                int bedY = surfaceY - depth;
                if (bedY < region.getMinBuildHeight()) {
                    continue;
                }

                for (int y = Math.max(region.getMinBuildHeight(), waterY + 1);
                     y <= Math.min(maxBuildY, waterY + RIVER_HEADROOM); y++) {
                    position.set(blockX, y, blockZ);
                    chunk.setBlockState(position, Blocks.AIR.defaultBlockState(), false);
                }
                position.set(blockX, bedY, blockZ);
                chunk.setBlockState(position, Blocks.GRAVEL.defaultBlockState(), false);
                position.set(blockX, waterY, blockZ);
                chunk.setBlockState(position, Blocks.WATER.defaultBlockState(), false);
                region.scheduleTick(position, Fluids.WATER, 1);
            }
        }
    }

    private static boolean isSteepColumn(ChunkAccess chunk, int localX, int localZ) {
        int westX = Math.max(0, localX - 1), eastX = Math.min(15, localX + 1);
        int northZ = Math.max(0, localZ - 1), southZ = Math.min(15, localZ + 1);
        int west = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, westX, localZ) - 1;
        int east = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, eastX, localZ) - 1;
        int north = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, northZ) - 1;
        int south = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, southZ) - 1;
        int slopeX = Math.abs(east - west) / (eastX - westX);
        int slopeZ = Math.abs(south - north) / (southZ - northZ);
        return Math.max(slopeX, slopeZ) > SURFACE_REPAIR_MAX_SLOPE;
    }

}
