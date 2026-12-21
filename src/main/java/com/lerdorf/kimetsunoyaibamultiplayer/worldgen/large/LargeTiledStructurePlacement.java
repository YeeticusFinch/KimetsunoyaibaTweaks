package com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.lerdorf.kimetsunoyaibamultiplayer.mixin.ChunkGeneratorStructureStateAccessor;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.EnhancedMountBiomeSource;
import net.minecraft.core.Vec3i;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.util.RandomSource;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Places all sectors of one logical building from one deterministic candidate origin.
 * The candidate origin is selected on a radial ring, while each sector gets its own
 * nearby structure start so vanilla structure references stay local.
 */
public final class LargeTiledStructurePlacement extends StructurePlacement {
    public static final Codec<LargeTiledStructurePlacement> CODEC = ExtraCodecs.validate(RecordCodecBuilder.mapCodec(
        (RecordCodecBuilder.Instance<LargeTiledStructurePlacement> instance) -> instance.group(
            Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(LargeTiledStructurePlacement::locateOffset),
            StructurePlacement.FrequencyReductionMethod.CODEC.optionalFieldOf("frequency_reduction_method",
                StructurePlacement.FrequencyReductionMethod.DEFAULT).forGetter(LargeTiledStructurePlacement::frequencyReductionMethod),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(LargeTiledStructurePlacement::frequency),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(LargeTiledStructurePlacement::salt),
            StructurePlacement.ExclusionZone.CODEC.optionalFieldOf("exclusion_zone").forGetter(LargeTiledStructurePlacement::exclusionZone),
            Codec.intRange(1, 4096).fieldOf("spacing").forGetter(LargeTiledStructurePlacement::spacing),
            Codec.INT.fieldOf("tile_size").forGetter(LargeTiledStructurePlacement::tileSize),
            Codec.intRange(1, 4096).fieldOf("tiles_x").forGetter(LargeTiledStructurePlacement::tilesX),
            Codec.intRange(1, 4096).fieldOf("tiles_z").forGetter(LargeTiledStructurePlacement::tilesZ),
            Codec.intRange(1, 4096).fieldOf("tiles_per_sector").forGetter(LargeTiledStructurePlacement::tilesPerSector),
            Codec.intRange(1, 1_000_000).fieldOf("ring_spacing").forGetter(LargeTiledStructurePlacement::ringSpacing),
            Codec.intRange(1, 1_000_000).fieldOf("first_ring_radius").forGetter(LargeTiledStructurePlacement::firstRingRadius),
            Codec.floatRange(0.01F, 1.0F).fieldOf("ring_band").forGetter(LargeTiledStructurePlacement::ringBand),
            Rotation.CODEC.fieldOf("rotation").forGetter(LargeTiledStructurePlacement::rotation)
        ).apply(instance, LargeTiledStructurePlacement::new)
    ), LargeTiledStructurePlacement::validate).codec();

    private static final Map<RingKey, Optional<ChunkPos>> RING_CANDIDATES = new ConcurrentHashMap<>();

    public static void clearCache() {
        RING_CANDIDATES.clear();
    }

    private final int spacing;
    private final int tileSize;
    private final int tilesX;
    private final int tilesZ;
    private final int tilesPerSector;
    private final int ringSpacing;
    private final int firstRingRadius;
    private final float ringBand;
    private final Rotation rotation;

    public LargeTiledStructurePlacement(Vec3i locateOffset, FrequencyReductionMethod frequencyReductionMethod,
                                         float frequency, int saltValue, Optional<ExclusionZone> exclusionZone,
                                         int spacing, int tileSize, int tilesX, int tilesZ, int tilesPerSector,
                                         int ringSpacing, int firstRingRadius, float ringBand, Rotation rotation) {
        super(locateOffset, frequencyReductionMethod, frequency, saltValue, exclusionZone);
        this.spacing = spacing;
        this.tileSize = tileSize;
        this.tilesX = tilesX;
        this.tilesZ = tilesZ;
        this.tilesPerSector = tilesPerSector;
        this.ringSpacing = ringSpacing;
        this.firstRingRadius = firstRingRadius;
        this.ringBand = ringBand;
        this.rotation = rotation;
    }

    private static DataResult<LargeTiledStructurePlacement> validate(LargeTiledStructurePlacement placement) {
        if (placement.spacing < 1 || placement.tileSize < 1) {
            return DataResult.error(() -> "large_tiled spacing and tile_size must be positive");
        }
        if (placement.tilesPerSector > placement.tilesX * placement.tilesZ) {
            return DataResult.error(() -> "tiles_per_sector cannot exceed the horizontal tile count");
        }
        if (placement.spacing <= placement.maxSectorOffsetChunks() * 2 + 1) {
            return DataResult.error(() -> "spacing is too small for the tiled structure sectors");
        }
        return DataResult.success(placement);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
        int regionX = Math.floorDiv(chunkX, spacing);
        int regionZ = Math.floorDiv(chunkZ, spacing);
        int searchRadius = maxSectorOffsetChunks() + 1;
        for (int candidateRegionX = regionX - searchRadius; candidateRegionX <= regionX + searchRadius; candidateRegionX++) {
            for (int candidateRegionZ = regionZ - searchRadius; candidateRegionZ <= regionZ + searchRadius; candidateRegionZ++) {
                ChunkPos origin = originForRegion(state.getLevelSeed(), candidateRegionX, candidateRegionZ);
                if (!isPreferredOrigin(state, origin)) {
                    continue;
                }
                int sectorCount = sectorCount();
                for (int sector = 0; sector < sectorCount; sector++) {
                    if (sectorStart(origin, sector).x == chunkX && sectorStart(origin, sector).z == chunkZ) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int spacing() {
        return spacing;
    }

    public int saltValue() {
        return salt();
    }

    public int tileSize() {
        return tileSize;
    }

    public int tilesX() {
        return tilesX;
    }

    public int tilesZ() {
        return tilesZ;
    }

    public int tilesPerSector() {
        return tilesPerSector;
    }

    public int ringSpacing() {
        return ringSpacing;
    }

    public int firstRingRadius() {
        return firstRingRadius;
    }

    public float ringBand() {
        return ringBand;
    }

    public Rotation rotation() {
        return rotation;
    }

    public int sectorCount() {
        return (tilesX * tilesZ + tilesPerSector - 1) / tilesPerSector;
    }

    public ChunkPos originForRegion(long seed, int regionX, int regionZ) {
        WorldgenRandom random = new WorldgenRandom(RandomSource.create());
        random.setLargeFeatureWithSalt(seed, regionX, regionZ, salt());
        return new ChunkPos(regionX * spacing + random.nextInt(spacing),
            regionZ * spacing + random.nextInt(spacing));
    }

    /** Returns the nearest deterministic ring origin within the requested ring range. */
    public Optional<ChunkPos> findNearestOrigin(ChunkGeneratorStructureState state, ChunkPos current, int maxRing) {
        ChunkPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int ring = 1; ring <= maxRing; ring++) {
            Optional<ChunkPos> candidate = preferredOrigin(state, ring);
            if (candidate.isEmpty()) {
                continue;
            }
            double distance = distanceSquared(current, candidate.get());
            if (distance < nearestDistance) {
                nearest = candidate.get();
                nearestDistance = distance;
            }
        }
        return Optional.ofNullable(nearest);
    }

    public ChunkPos sectorStart(ChunkPos origin, int sector) {
        int minX = origin.getMiddleBlockX() - rotatedWidth() / 2;
        int minZ = origin.getMiddleBlockZ() - rotatedDepth() / 2;
        int firstHorizontalIndex = sector * tilesPerSector;
        int lastHorizontalIndex = Math.min(tilesX * tilesZ - 1,
            firstHorizontalIndex + tilesPerSector - 1);
        int firstX = firstHorizontalIndex % tilesX;
        int firstZ = firstHorizontalIndex / tilesX;
        int lastX = lastHorizontalIndex % tilesX;
        int lastZ = lastHorizontalIndex / tilesX;
        int centerX = minX + (rotatedOffset(firstX, firstZ)[0] + rotatedOffset(lastX, lastZ)[0]
            + tileSize - 1) / 2;
        int centerZ = minZ + (rotatedOffset(firstX, firstZ)[1] + rotatedOffset(lastX, lastZ)[1]
            + tileSize - 1) / 2;
        return new ChunkPos(Math.floorDiv(centerX, 16), Math.floorDiv(centerZ, 16));
    }

    public int rotatedWidth() {
        return isQuarterTurn() ? tilesZ * tileSize : tilesX * tileSize;
    }

    public int rotatedDepth() {
        return isQuarterTurn() ? tilesX * tileSize : tilesZ * tileSize;
    }

    public int[] rotatedOffset(int tileX, int tileZ) {
        int maxX = (tilesX - 1) * tileSize;
        int maxZ = (tilesZ - 1) * tileSize;
        return switch (rotation) {
            case CLOCKWISE_90 -> new int[] {tileZ * tileSize, maxX - tileX};
            case CLOCKWISE_180 -> new int[] {maxX - tileX, maxZ - tileZ};
            case COUNTERCLOCKWISE_90 -> new int[] {maxZ - tileZ, tileX * tileSize};
            default -> new int[] {tileX * tileSize, tileZ * tileSize};
        };
    }

    private boolean isQuarterTurn() {
        return rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
    }

    public int maxSectorOffsetChunks() {
        return Math.max(rotatedWidth(), rotatedDepth()) / 32 + 2;
    }

    private boolean isPreferredOrigin(ChunkGeneratorStructureState state, ChunkPos origin) {
        int ring = ringFor(origin);
        return preferredOrigin(state, ring).map(origin::equals).orElse(false);
    }

    private Optional<ChunkPos> preferredOrigin(ChunkGeneratorStructureState state, int ring) {
        RingKey key = new RingKey(state.getLevelSeed(), ring, this);
        return RING_CANDIDATES.computeIfAbsent(key, ignored -> findPreferredOrigin(state, ring));
    }

    private static double distanceSquared(ChunkPos first, ChunkPos second) {
        double dx = first.getMiddleBlockX() - second.getMiddleBlockX();
        double dz = first.getMiddleBlockZ() - second.getMiddleBlockZ();
        return dx * dx + dz * dz;
    }

    private Optional<ChunkPos> findPreferredOrigin(ChunkGeneratorStructureState state, int ring) {
        long seed = state.getLevelSeed();
        double targetRadius = firstRingRadius + (ring - 1L) * ringSpacing;
        int searchRadiusChunks = (int) Math.ceil((targetRadius + ringSpacing) / 16.0D) + spacing;
        int minRegion = Math.floorDiv(-searchRadiusChunks, spacing) - 1;
        int maxRegion = Math.floorDiv(searchRadiusChunks, spacing) + 1;
        ChunkPos preferred = null;
        double preferredError = Double.MAX_VALUE;
        for (int regionX = minRegion; regionX <= maxRegion; regionX++) {
            for (int regionZ = minRegion; regionZ <= maxRegion; regionZ++) {
                ChunkPos possible = originForRegion(seed, regionX, regionZ);
                if (!isLandOrigin(state, possible)) {
                    continue;
                }
                double distance = Math.hypot(possible.getMiddleBlockX(), possible.getMiddleBlockZ());
                double error = Math.abs(distance - targetRadius);
                if (error > ringSpacing * ringBand || error > preferredError) {
                    continue;
                }
                if (preferred == null || error < preferredError || possible.toLong() < preferred.toLong()) {
                    preferred = possible;
                    preferredError = error;
                }
            }
        }
        return Optional.ofNullable(preferred);
    }

    private boolean isLandOrigin(ChunkGeneratorStructureState state, ChunkPos origin) {
        BiomeSource biomeSource = ((ChunkGeneratorStructureStateAccessor) state).kimetsu$getBiomeSource();
        if (biomeSource instanceof EnhancedMountBiomeSource
            && EnhancedMountBiomeSource.isNearNatagumoRegion(
                state.getLevelSeed(), origin.getMiddleBlockX(), origin.getMiddleBlockZ(), 512.0D)) {
            // EnhancedMountStructureMixin deliberately reserves this area for
            // Natagumo, so do not select a mansion candidate that worldgen
            // will later cancel.
            return false;
        }
        int halfWidth = rotatedWidth() / 2;
        int halfDepth = rotatedDepth() / 2;
        int[] xOffsets = {-halfWidth, 0, halfWidth};
        int[] zOffsets = {-halfDepth, 0, halfDepth};
        for (int xOffset : xOffsets) {
            for (int zOffset : zOffsets) {
                int sampleX = origin.getMiddleBlockX() + xOffset;
                int sampleZ = origin.getMiddleBlockZ() + zOffset;
                boolean waterBiome;
                if (biomeSource instanceof EnhancedMountBiomeSource enhanced) {
                    // Do not use the wrapped biome result here: Natagumo can
                    // replace an ocean biome for terrain generation, but a
                    // mansion foundation must still be placed on real land.
                    waterBiome = enhanced.isBaseWaterOrBeachAt(sampleX, sampleZ,
                        state.randomState().sampler());
                } else {
                    Holder<Biome> biome = biomeSource.getNoiseBiome(
                        QuartPos.fromBlock(sampleX), 0, QuartPos.fromBlock(sampleZ),
                        state.randomState().sampler());
                    waterBiome = biome.is(BiomeTags.IS_OCEAN)
                        || biome.is(BiomeTags.IS_RIVER)
                        || biome.is(BiomeTags.IS_BEACH);
                }
                if (waterBiome) {
                    return false;
                }
            }
        }
        return true;
    }

    private int ringFor(ChunkPos origin) {
        double distance = Math.hypot(origin.getMiddleBlockX(), origin.getMiddleBlockZ());
        return Math.max(1, (int) Math.round((distance - firstRingRadius) / ringSpacing) + 1);
    }

    @Override
    public StructurePlacementType<?> type() {
        return LargeTiledWorldgen.LARGE_TILED_PLACEMENT.get();
    }

    private record RingKey(long seed, int ring, LargeTiledStructurePlacement placement) {
    }

}
