package com.lerdorf.kimetsunoyaibamultiplayer.particles;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
        DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, KimetsunoyaibaMultiplayer.MODID);

    public static final RegistryObject<SimpleParticleType> MIST_PARTICLE = PARTICLE_TYPES.register("mist",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> SMALL_MIST_PARTICLE = PARTICLE_TYPES.register("mistsmall",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> LOVE_IMPACT = PARTICLE_TYPES.register("love_impact",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> LOVE_SLASH = PARTICLE_TYPES.register("love_slash",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> BLACKRED_IMPACT = PARTICLE_TYPES.register("blackred_impact",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> WHITERED_IMPACT = PARTICLE_TYPES.register("whitered_impact",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> BLACKRED_SLASH = PARTICLE_TYPES.register("blackred_slash",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> BLOOD = PARTICLE_TYPES.register("blood",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> BLOOD_FLAME = PARTICLE_TYPES.register("blood_flame",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> INHALE = PARTICLE_TYPES.register("inhale",
        () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> STRUCTURE_MARKER = PARTICLE_TYPES.register("structure_marker",
        () -> new SimpleParticleType(false));

    @SuppressWarnings("deprecation")
    public static final RegistryObject<ParticleType<ImpactParticleOptions>> IMPACT = PARTICLE_TYPES.register("impact",
        () -> new ParticleType<ImpactParticleOptions>(false, ImpactParticleOptions.DESERIALIZER) {
            @Override
            public Codec<ImpactParticleOptions> codec() {
                return ImpactParticleOptions.CODEC;
            }
        });

    @SuppressWarnings("deprecation")
    public static final RegistryObject<ParticleType<EnergyParticleOptions>> ENERGY = PARTICLE_TYPES.register("energy",
        () -> new ParticleType<EnergyParticleOptions>(false, EnergyParticleOptions.DESERIALIZER) {
            @Override
            public Codec<EnergyParticleOptions> codec() {
                return EnergyParticleOptions.CODEC;
            }
        });

    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}
