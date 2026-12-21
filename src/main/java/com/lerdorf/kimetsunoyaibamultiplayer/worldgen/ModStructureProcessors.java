package com.lerdorf.kimetsunoyaibamultiplayer.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Structure processors used by templates whose saved structure-void blocks
 * are intended to preserve the generated terrain instead of carving it away.
 */
public final class ModStructureProcessors {
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
        DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, "kimetsunoyaibamultiplayer");

    public static final RegistryObject<StructureProcessorType<PreserveTerrainProcessor>> PRESERVE_TERRAIN =
        PROCESSORS.register("preserve_terrain",
            () -> () -> PreserveTerrainProcessor.CODEC);

    private ModStructureProcessors() {
    }

    public static final class PreserveTerrainProcessor extends StructureProcessor {
        public static final Codec<PreserveTerrainProcessor> CODEC =
            Codec.unit(PreserveTerrainProcessor::new);

        @Override
        protected StructureProcessorType<?> getType() {
            return PRESERVE_TERRAIN.get();
        }

        @Override
        public StructureTemplate.StructureBlockInfo processBlock(
                net.minecraft.world.level.LevelReader level,
                net.minecraft.core.BlockPos offset,
                net.minecraft.core.BlockPos structurePos,
                StructureTemplate.StructureBlockInfo rawBlockInfo,
                StructureTemplate.StructureBlockInfo modifiedBlockInfo,
                net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings settings) {
            if (rawBlockInfo.state().is(Blocks.STRUCTURE_VOID)
                || modifiedBlockInfo.state().is(Blocks.STRUCTURE_VOID)) {
                return null;
            }
            return modifiedBlockInfo;
        }
    }
}
