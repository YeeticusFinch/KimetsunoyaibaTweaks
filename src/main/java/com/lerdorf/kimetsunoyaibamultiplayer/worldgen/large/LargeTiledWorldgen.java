package com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Registrations shared by every data-driven tiled structure. */
@Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID)
public final class LargeTiledWorldgen {
    public static final DeferredRegister<StructurePlacementType<?>> PLACEMENT_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, KimetsunoyaibaMultiplayer.MODID);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, KimetsunoyaibaMultiplayer.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, KimetsunoyaibaMultiplayer.MODID);

    public static final RegistryObject<StructurePlacementType<LargeTiledStructurePlacement>> LARGE_TILED_PLACEMENT =
        PLACEMENT_TYPES.register("large_tiled", () -> () -> LargeTiledStructurePlacement.CODEC);
    public static final RegistryObject<StructureType<LargeTiledStructure>> LARGE_TILED_STRUCTURE =
        STRUCTURE_TYPES.register("large_tiled", () -> () -> LargeTiledStructure.CODEC);
    public static final RegistryObject<StructurePieceType> LARGE_TILED_TEMPLATE_PIECE =
        PIECE_TYPES.register("large_tiled_template", () ->
            (context, tag) -> LargeTiledTemplatePiece.load(context.structureTemplateManager(), tag));
    public static final RegistryObject<StructurePieceType> LARGE_TILED_FOUNDATION_PIECE =
        PIECE_TYPES.register("large_tiled_foundation", () ->
            (context, tag) -> LargeTiledFoundationPiece.load(tag));

    private LargeTiledWorldgen() {
    }

    public static void register(IEventBus eventBus) {
        PLACEMENT_TYPES.register(eventBus);
        STRUCTURE_TYPES.register(eventBus);
        PIECE_TYPES.register(eventBus);
    }

    @SubscribeEvent
    public static void validateDatapackConfiguration(ServerAboutToStartEvent event) {
        var registry = event.getServer().registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        for (StructureSet set : registry) {
            if (!(set.placement() instanceof LargeTiledStructurePlacement placement)) {
                continue;
            }
            for (StructureSet.StructureSelectionEntry entry : set.structures()) {
                if (!(entry.structure().value() instanceof LargeTiledStructure structure)) {
                    continue;
                }
                if (structure.tileSize() != placement.tileSize()
                    || structure.tilesX() != placement.tilesX()
                    || structure.tilesZ() != placement.tilesZ()
                    || structure.tilesPerSector() != placement.tilesPerSector()
                    || structure.placementSpacing() != placement.spacing()
                    || structure.placementSalt() != placement.saltValue()
                    || structure.ringSpacing() != placement.ringSpacing()
                    || structure.firstRingRadius() != placement.firstRingRadius()
                    || structure.ringBand() != placement.ringBand()
                    || structure.rotation() != placement.rotation()) {
                    throw new IllegalStateException("Mismatched large_tiled structure and placement settings in "
                        + structure + " / " + set);
                }
            }
        }
        LargeTiledStructurePlacement.clearCache();
    }
}
