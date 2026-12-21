package com.lerdorf.kimetsunoyaibamultiplayer.mixin;

import com.lerdorf.kimetsunoyaibamultiplayer.biome.EnhancedMountBiomeSource;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.NatagumoStructureCandidates;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.TsuzumiMansionCandidates;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedMountBiomeConfig;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Limits each base Natagumo structure to one deterministic candidate per region. */
@Mixin(ChunkGenerator.class)
public class EnhancedMountStructureMixin {
    private static final RandomSpreadStructurePlacement RUI_PLACEMENT =
            new RandomSpreadStructurePlacement(8, 4, RandomSpreadType.LINEAR, 182736451);
    private static final RandomSpreadStructurePlacement BROTHER_PLACEMENT =
            new RandomSpreadStructurePlacement(8, 4, RandomSpreadType.LINEAR, 918273645);
    private static final RandomSpreadStructurePlacement TSUZUMI_PLACEMENT =
            new RandomSpreadStructurePlacement(8, 4, RandomSpreadType.LINEAR, 733184921);
    private static final ResourceKey<Structure> RUI = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "house_rui"));
    private static final ResourceKey<Structure> RUI_BROTHER = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "house_rui_brother"));
    private static final ResourceKey<Structure> TSUZUMI_MANSION = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "tsuzumi_mansion"));
    private static final ResourceKey<Structure> WISTERIA_HOUSE = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "wisteria_house"));
    private static final ResourceKey<Structure> HEADQUARTERS = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "headquarters"));
    private static final ResourceKey<Structure> TAMAYO_HOUSE = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "tamayo_house"));
    private static final ResourceKey<Structure> BASE_TAMAYO_HOUSE = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "house_tamayo"));
    private static final ResourceKey<Structure> BASE_BUTTERFLY_MANSION = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "house_kocho"));
    private static final ResourceKey<Structure> BUTTERFLY_MANSION = ResourceKey.create(
            net.minecraft.core.registries.Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "butterfly_mansion"));

    @Inject(method = "tryGenerateStructure", at = @At("HEAD"), cancellable = true)
    private void kimetsu$limitNatagumoStructures(StructureSet.StructureSelectionEntry entry,
            StructureManager structureManager, RegistryAccess registryAccess, RandomState randomState,
            StructureTemplateManager structureTemplateManager, long seed, ChunkAccess chunk,
            ChunkPos chunkPos, SectionPos sectionPos, CallbackInfoReturnable<Boolean> cir) {
        ResourceKey<Structure> key = entry.structure().unwrapKey().orElse(null);
        // The custom 4x4 Butterfly Mansion replaces the base mod's single
        // house_kocho structure everywhere.
        if (BASE_BUTTERFLY_MANSION.equals(key)) {
            cir.setReturnValue(false);
            return;
        }
        if (isProtectedCivilianStructure(key)
                && EnhancedMountBiomeConfig.enhancedMountNatagumoEnabled) {
            if (EnhancedMountBiomeSource.isNearNatagumoRegion(
                    seed, chunkPos.getMiddleBlockX(), chunkPos.getMiddleBlockZ(), 512.0D)) {
                cir.setReturnValue(false);
            }
            return;
        }
        if (TSUZUMI_MANSION.equals(key)) {
            if (hasExternalWorldgenIntegration()) {
                return;
            }
            /*
             * The ring selector is only part of the enhanced Mount Natagumo
             * integration. On TerraForged/UltraTerraForged generators, or on
             * a TerraBlender biome source that could not be wrapped, leave
             * vanilla structure placement alone. Running the expensive
             * candidate search for every custom generator interferes with
             * their terrain pipeline and can stall world creation.
             */
            if (!(((ChunkGenerator) (Object) this).getBiomeSource()
                    instanceof EnhancedMountBiomeSource)) {
                return;
            }
            if (!TsuzumiMansionCandidates.isPreferred(
                    (ChunkGenerator) (Object) this,
                    randomState,
                    TSUZUMI_PLACEMENT,
                    seed,
                    chunkPos)) {
                cir.setReturnValue(false);
            }
            return;
        }
        if (!EnhancedMountBiomeConfig.enhancedMountNatagumoEnabled
                || !(((ChunkGenerator) (Object) this).getBiomeSource() instanceof EnhancedMountBiomeSource)) return;
        if (!RUI.equals(key) && !RUI_BROTHER.equals(key)) return;
        boolean rui = RUI.equals(key);
        if (!NatagumoStructureCandidates.isPreferred(rui ? RUI_PLACEMENT : BROTHER_PLACEMENT,
                seed, chunkPos, rui ? "Boss Ring" : "Boss Minions Ring - Brother Region")) {
            cir.setReturnValue(false);
        }
    }

    private static boolean isProtectedCivilianStructure(ResourceKey<Structure> key) {
        return WISTERIA_HOUSE.equals(key)
                || HEADQUARTERS.equals(key)
                || TAMAYO_HOUSE.equals(key)
                || BUTTERFLY_MANSION.equals(key)
                || BASE_TAMAYO_HOUSE.equals(key);
    }

    private static boolean hasExternalWorldgenIntegration() {
        return ModList.get().isLoaded("biomesoplenty")
            || ModList.get().isLoaded("terrablender")
            || ModList.get().isLoaded("ultraterraforged");
    }
}
