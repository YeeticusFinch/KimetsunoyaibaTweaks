package com.lerdorf.kimetsunoyaibamultiplayer.worldgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Rigid pool element whose reference ground level is configurable.
 *
 * Tamayo House has a five-block basement below its grass platform, so the
 * default SinglePoolElement ground delta of one block is incorrect.
 */
public class GroundedPoolElement extends SinglePoolElement {
    public static final Codec<GroundedPoolElement> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            templateCodec(),
            processorsCodec(),
            projectionCodec(),
            Codec.INT.optionalFieldOf("ground_level_delta", 1)
                .forGetter(GroundedPoolElement::getGroundLevelDelta)
        ).apply(instance, GroundedPoolElement::new)
    );

    private final int groundLevelDelta;

    public GroundedPoolElement(Either<ResourceLocation, StructureTemplate> template,
                               Holder<StructureProcessorList> processors,
                               StructureTemplatePool.Projection projection,
                               int groundLevelDelta) {
        super(template, processors, projection);
        this.groundLevelDelta = groundLevelDelta;
    }

    @Override
    public int getGroundLevelDelta() {
        return groundLevelDelta;
    }

    @Override
    public StructurePoolElementType<?> getType() {
        return ModPoolElements.GROUNDED.get();
    }

    @Override
    protected StructurePlaceSettings getSettings(Rotation rotation, BoundingBox boundingBox,
                                                 boolean keepJigsaws) {
        return super.getSettings(rotation, boundingBox, keepJigsaws)
            .setKeepLiquids(false);
    }
}
