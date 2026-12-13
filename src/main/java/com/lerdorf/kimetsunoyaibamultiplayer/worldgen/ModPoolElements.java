package com.lerdorf.kimetsunoyaibamultiplayer.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModPoolElements {
    public static final DeferredRegister<StructurePoolElementType<?>> POOL_ELEMENTS =
        DeferredRegister.create(Registries.STRUCTURE_POOL_ELEMENT,
            "kimetsunoyaibamultiplayer");

    public static final RegistryObject<StructurePoolElementType<GroundedPoolElement>> GROUNDED =
        POOL_ELEMENTS.register("grounded_pool_element",
            () -> () -> GroundedPoolElement.CODEC);

    private ModPoolElements() {
    }
}
