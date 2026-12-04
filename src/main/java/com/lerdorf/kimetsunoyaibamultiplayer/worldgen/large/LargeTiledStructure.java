package com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.util.ExtraCodecs;

import java.util.List;
import java.util.Optional;

/** A structure assembled from independently generated, data-defined template tiles. */
public final class LargeTiledStructure extends Structure {
    public static final Codec<TileDefinition> TILE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("x").forGetter(TileDefinition::x),
        Codec.INT.fieldOf("y").forGetter(TileDefinition::y),
        Codec.INT.fieldOf("z").forGetter(TileDefinition::z),
        ResourceLocation.CODEC.fieldOf("template").forGetter(TileDefinition::template)
    ).apply(instance, TileDefinition::new));

    public static final Codec<LargeTiledStructure> CODEC = ExtraCodecs.validate(RecordCodecBuilder.mapCodec(
        (RecordCodecBuilder.Instance<LargeTiledStructure> instance) -> instance.group(
            Structure.settingsCodec(instance),
            Codec.INT.fieldOf("tile_size").forGetter(LargeTiledStructure::tileSize),
            Codec.intRange(1, 4096).fieldOf("tiles_x").forGetter(LargeTiledStructure::tilesX),
            Codec.intRange(1, 4096).fieldOf("tiles_z").forGetter(LargeTiledStructure::tilesZ),
            Codec.intRange(1, 4096).fieldOf("tiles_per_sector").forGetter(LargeTiledStructure::tilesPerSector),
            Codec.INT.fieldOf("placement_spacing").forGetter(LargeTiledStructure::placementSpacing),
            Codec.INT.fieldOf("placement_salt").forGetter(LargeTiledStructure::placementSalt),
            Codec.intRange(1, 1_000_000).fieldOf("ring_spacing").forGetter(LargeTiledStructure::ringSpacing),
            Codec.intRange(1, 1_000_000).fieldOf("first_ring_radius").forGetter(LargeTiledStructure::firstRingRadius),
            Codec.floatRange(0.01F, 1.0F).fieldOf("ring_band").forGetter(LargeTiledStructure::ringBand),
            Rotation.CODEC.fieldOf("rotation").forGetter(LargeTiledStructure::rotation),
            Codec.INT.optionalFieldOf("foundation_y", 80).forGetter(LargeTiledStructure::foundationY),
            Codec.INT.optionalFieldOf("blend_distance", 16).forGetter(LargeTiledStructure::blendDistance),
            ResourceLocation.CODEC.optionalFieldOf("foundation_block",
                ResourceLocation.withDefaultNamespace("stone")).forGetter(LargeTiledStructure::foundationBlock),
            ResourceLocation.CODEC.optionalFieldOf("blend_block",
                ResourceLocation.withDefaultNamespace("grass_block")).forGetter(LargeTiledStructure::blendBlock),
            TILE_CODEC.listOf().fieldOf("tiles").forGetter(LargeTiledStructure::tiles)
        ).apply(instance, LargeTiledStructure::new)
    ), LargeTiledStructure::validate).codec();

    private final int tileSize;
    private final int tilesX;
    private final int tilesZ;
    private final int tilesPerSector;
    private final int placementSpacing;
    private final int placementSalt;
    private final int ringSpacing;
    private final int firstRingRadius;
    private final float ringBand;
    private final Rotation rotation;
    private final int foundationY;
    private final int blendDistance;
    private final ResourceLocation foundationBlock;
    private final ResourceLocation blendBlock;
    private final List<TileDefinition> tiles;

    public LargeTiledStructure(StructureSettings settings, int tileSize, int tilesX, int tilesZ,
                               int tilesPerSector, int placementSpacing, int placementSalt,
                               int ringSpacing, int firstRingRadius, float ringBand, Rotation rotation, int foundationY,
                               int blendDistance, ResourceLocation foundationBlock,
                               ResourceLocation blendBlock, List<TileDefinition> tiles) {
        super(settings);
        this.tileSize = tileSize;
        this.tilesX = tilesX;
        this.tilesZ = tilesZ;
        this.tilesPerSector = tilesPerSector;
        this.placementSpacing = placementSpacing;
        this.placementSalt = placementSalt;
        this.ringSpacing = ringSpacing;
        this.firstRingRadius = firstRingRadius;
        this.ringBand = ringBand;
        this.rotation = rotation;
        this.foundationY = foundationY;
        this.blendDistance = blendDistance;
        this.foundationBlock = foundationBlock;
        this.blendBlock = blendBlock;
        this.tiles = List.copyOf(tiles);
    }

    private static DataResult<LargeTiledStructure> validate(LargeTiledStructure structure) {
        if (structure.tileSize < 1 || structure.tilesPerSector < 1) {
            return DataResult.error(() -> "large_tiled tile_size and tiles_per_sector must be positive");
        }
        if (structure.placementSpacing < 1 || structure.placementSalt < 0) {
            return DataResult.error(() -> "large_tiled placement settings are invalid");
        }
        if (structure.tilesPerSector > structure.tilesX * structure.tilesZ) {
            return DataResult.error(() -> "tiles_per_sector cannot exceed the horizontal tile count");
        }
        if (structure.tiles.isEmpty()) {
            return DataResult.error(() -> "large_tiled structures require at least one tile");
        }
        for (TileDefinition tile : structure.tiles) {
            if (tile.x < 0 || tile.x >= structure.tilesX || tile.z < 0 || tile.z >= structure.tilesZ) {
                return DataResult.error(() -> "tile coordinates must be inside the configured rectangle");
            }
        }
        return DataResult.success(structure);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        LargeTiledStructurePlacement placement = new LargeTiledStructurePlacement(
            net.minecraft.core.Vec3i.ZERO, LargeTiledStructurePlacement.FrequencyReductionMethod.DEFAULT,
            1.0F, placementSalt, Optional.empty(), placementSpacing, tileSize, tilesX, tilesZ,
            tilesPerSector, ringSpacing, firstRingRadius, ringBand, rotation);
        Sector sector = findSector(placement, context.seed(), context.chunkPos());
        if (sector == null) {
            return Optional.empty();
        }

        ChunkPos origin = sector.origin();
        int originX = origin.getMiddleBlockX();
        int originZ = origin.getMiddleBlockZ();
        int unrotatedWidth = tilesX * tileSize;
        int unrotatedDepth = tilesZ * tileSize;
        int minX = originX - unrotatedWidth / 2;
        int minZ = originZ - unrotatedDepth / 2;
        BlockPos pivot = new BlockPos(originX, foundationY, originZ);
        BoundingBox sectorFootprint = sectorFootprint(placement, origin, sector.index());

        StructurePiecesBuilder pieces = new StructurePiecesBuilder();
        if (sectorFootprint != null) {
            pieces.addPiece(new LargeTiledFoundationPiece(
                sectorFootprint, foundationY, blendDistance, foundationBlock, blendBlock));
        }
        for (TileDefinition tile : tiles) {
            int horizontalIndex = tile.z * tilesX + tile.x;
            if (horizontalIndex / tilesPerSector != sector.index()) {
                continue;
            }
            BlockPos position = new BlockPos(minX + tile.x * tileSize,
                foundationY + tile.y, minZ + tile.z * tileSize);
            pieces.addPiece(new LargeTiledTemplatePiece(
                context.structureTemplateManager(), tile.template(), position, rotation, pivot, sectorFootprint));
        }
        if (pieces.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new GenerationStub(new BlockPos(originX, foundationY, originZ), Either.right(pieces)));
    }

    private BoundingBox sectorFootprint(LargeTiledStructurePlacement placement, ChunkPos origin, int sector) {
        int originX = origin.getMiddleBlockX();
        int originZ = origin.getMiddleBlockZ();
        int minX = originX - placement.rotatedWidth() / 2;
        int minZ = originZ - placement.rotatedDepth() / 2;
        int firstHorizontalIndex = sector * tilesPerSector;
        int lastHorizontalIndex = Math.min(tilesX * tilesZ - 1,
            firstHorizontalIndex + tilesPerSector - 1);
        int sectorMinX = Integer.MAX_VALUE;
        int sectorMinZ = Integer.MAX_VALUE;
        int sectorMaxX = Integer.MIN_VALUE;
        int sectorMaxZ = Integer.MIN_VALUE;
        for (TileDefinition tile : tiles) {
            int horizontalIndex = tile.z * tilesX + tile.x;
            if (horizontalIndex < firstHorizontalIndex || horizontalIndex > lastHorizontalIndex) {
                continue;
            }
            int[] offset = placement.rotatedOffset(tile.x, tile.z);
            int tileMinX = minX + offset[0];
            int tileMinZ = minZ + offset[1];
            sectorMinX = Math.min(sectorMinX, tileMinX);
            sectorMinZ = Math.min(sectorMinZ, tileMinZ);
            sectorMaxX = Math.max(sectorMaxX, tileMinX + tileSize - 1);
            sectorMaxZ = Math.max(sectorMaxZ, tileMinZ + tileSize - 1);
        }
        return sectorMinX == Integer.MAX_VALUE ? null : new BoundingBox(
            sectorMinX, foundationY, sectorMinZ, sectorMaxX, foundationY + 1, sectorMaxZ);
    }

    private Sector findSector(LargeTiledStructurePlacement placement, long seed, ChunkPos start) {
        int regionX = Math.floorDiv(start.x, placement.spacing());
        int regionZ = Math.floorDiv(start.z, placement.spacing());
        int searchRadius = placement.maxSectorOffsetChunks() + 1;
        for (int candidateRegionX = regionX - searchRadius; candidateRegionX <= regionX + searchRadius; candidateRegionX++) {
            for (int candidateRegionZ = regionZ - searchRadius; candidateRegionZ <= regionZ + searchRadius; candidateRegionZ++) {
                ChunkPos origin = placement.originForRegion(seed, candidateRegionX, candidateRegionZ);
                for (int sector = 0; sector < placement.sectorCount(); sector++) {
                    if (placement.sectorStart(origin, sector).equals(start)) {
                        return new Sector(origin, sector);
                    }
                }
            }
        }
        return null;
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

    public int placementSpacing() {
        return placementSpacing;
    }

    public int placementSalt() {
        return placementSalt;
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

    public int foundationY() {
        return foundationY;
    }

    public int blendDistance() {
        return blendDistance;
    }

    public ResourceLocation foundationBlock() {
        return foundationBlock;
    }

    public ResourceLocation blendBlock() {
        return blendBlock;
    }

    public List<TileDefinition> tiles() {
        return tiles;
    }

    @Override
    public StructureType<?> type() {
        return LargeTiledWorldgen.LARGE_TILED_STRUCTURE.get();
    }

    public record TileDefinition(int x, int y, int z, ResourceLocation template) {
    }

    private record Sector(ChunkPos origin, int index) {
    }
}
