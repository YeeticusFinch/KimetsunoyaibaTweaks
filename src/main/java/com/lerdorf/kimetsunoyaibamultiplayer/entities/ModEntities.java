package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registry for custom entities in this mod
 */
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, KimetsunoyaibaMultiplayer.MODID);

    /**
     * GeckoLib crow entity that mirrors kasugai_crow from the kimetsunoyaiba mod
     */
    public static final RegistryObject<EntityType<GeckolibCrowEntity>> GECKOLIB_CROW =
        ENTITY_TYPES.register("geckolib_crow",
            () -> EntityType.Builder.of(GeckolibCrowEntity::new, MobCategory.CREATURE)
                .sized(0.4F, 0.5F) // Same size as typical crow
                .clientTrackingRange(64) // FIXED: Increased from 8 to track clones at 5-15 blocks
                .updateInterval(3)
                .build("geckolib_crow"));

    /**
     * Ghostly Clone - Visual effect for Mist Breathing 7th Form: Obscuring Clouds
     * Cannot be attacked or damaged, purely decorative
     */
    public static final RegistryObject<EntityType<GhostlyCloneEntity>> GHOSTLY_CLONE =
        ENTITY_TYPES.register("ghostly_clone",
            () -> EntityType.Builder.<GhostlyCloneEntity>of(GhostlyCloneEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F) // Player-sized
                .clientTrackingRange(64) // FIXED: Increased from 8 to track clones at 5-15 blocks
                .updateInterval(1) // FIXED: Update every tick for smooth fade/movement
                .noSave() // Don't save to world (temporary entity)
                .fireImmune()
                .build("ghostly_clone"));

    /**
     * Muichiro Tokito - Mist Hashira
     * Wields nichirinsword_muichiro, uses Enhanced Mist Breathing (all 7 forms)
     * Neutral entity that targets hostile mobs
     */
    public static final RegistryObject<EntityType<MuichiroEntity>> MUICHIRO =
        ENTITY_TYPES.register("muichiro",
            () -> EntityType.Builder.of(MuichiroEntity::new, MobCategory.MISC)
                .sized(0.48F, 1.44F) // 80% of player size (young appearance)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("muichiro"));

    /**
     * Muichiro Tokito (Full Potential) - starts in demon slayer mark state.
     */
    public static final RegistryObject<EntityType<MuichiroFullPotentialEntity>> MUICHIRO_FP =
        ENTITY_TYPES.register("muichiro_fp",
            () -> EntityType.Builder.of(MuichiroFullPotentialEntity::new, MobCategory.MISC)
                .sized(0.54F, 1.62F) // Slightly larger than base Muichiro
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("muichiro_fp"));

    /**
     * Mitsuri Kanroji - Love Hashira
     * Wields nichirinsword_kanroji (animated whip sword), uses Enhanced Love Breathing (all 6 forms)
     * Long-range whip attacks with multi-target damage
     */
    public static final RegistryObject<EntityType<KanrojiEntity>> KANROJI =
        ENTITY_TYPES.register("kanroji",
            () -> EntityType.Builder.of(KanrojiEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F) // Player-sized (adult appearance)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kanroji"));

    /** Kyogai, rendered with the custom biped model and his drum equipment. */
    public static final RegistryObject<EntityType<KyogaiEntity>> KYOGAI =
        ENTITY_TYPES.register("kyogai",
            () -> EntityType.Builder.of(KyogaiEntity::new, MobCategory.MONSTER)
                // Match the vanilla iron golem hitbox.
                .sized(1.4F, 2.7F)
                .clientTrackingRange(32)
                .updateInterval(3)
                .build("kyogai"));

    /** Animated projectile created by Kyogai's navel drum. */
    public static final RegistryObject<EntityType<KyogaiClawEntity>> KYOGAI_CLAW =
        ENTITY_TYPES.register("kyogai_claw",
            () -> EntityType.Builder.of(KyogaiClawEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("kyogai_claw"));

    /** Temporary directional indicator used by client-only blood demon art effects. */
    public static final RegistryObject<EntityType<DirectionArrowEntity>> DIRECTION_ARROW =
        ENTITY_TYPES.register("direction_arrow",
            () -> EntityType.Builder.of(DirectionArrowEntity::new, MobCategory.MISC)
                .sized(0.15F, 0.15F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("direction_arrow"));

    /**
     * Kanae Kocho - Flower Hashira
     * Wields nichirinsword_kanae and uses Hashira-tier Flower Breathing.
     */
    public static final RegistryObject<EntityType<KanaeEntity>> KANAE =
        ENTITY_TYPES.register("kanae",
            () -> EntityType.Builder.of(KanaeEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kanae"));

    /**
     * Kanao Tsuyuri (Kanawo) - Kamaboko Flower Breathing user
     * Wields nichirinsword_kanawo and uses Kamaboko-tier Flower Breathing.
     */
    public static final RegistryObject<EntityType<KanawoEntity>> KANAWO =
        ENTITY_TYPES.register("kanawo",
            () -> EntityType.Builder.of(KanawoEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kanawo"));

    /**
     * Kanata Ubuyashiki - passive child civilian.
     */
    public static final RegistryObject<EntityType<KanataEntity>> KANATA =
        ENTITY_TYPES.register("kanata",
            () -> EntityType.Builder.of(KanataEntity::new, MobCategory.MISC)
                .sized(0.42F, 1.26F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kanata"));

    /**
     * Kiriya Ubuyashiki - passive child civilian.
     */
    public static final RegistryObject<EntityType<KiriyaEntity>> KIRIYA =
        ENTITY_TYPES.register("kiriya",
            () -> EntityType.Builder.of(KiriyaEntity::new, MobCategory.MISC)
                .sized(0.42F, 1.26F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kiriya"));

    /** Shoichi - passive civilian child. */
    public static final RegistryObject<EntityType<ShoichiEntity>> SHOICHI =
        ENTITY_TYPES.register("shoichi",
            () -> EntityType.Builder.of(ShoichiEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.6F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("shoichi"));

    /** Kiyoshi - passive civilian child. */
    public static final RegistryObject<EntityType<KiyoshiEntity>> KIYOSHI =
        ENTITY_TYPES.register("kiyoshi",
            () -> EntityType.Builder.of(KiyoshiEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.52F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kiyoshi"));

    /** Teruko - passive civilian child. */
    public static final RegistryObject<EntityType<TerukoEntity>> TERUKO =
        ENTITY_TYPES.register("teruko",
            () -> EntityType.Builder.of(TerukoEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.45F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("teruko"));

    public static final RegistryObject<EntityType<KazumiEntity>> KAZUMI =
        ENTITY_TYPES.register("kazumi",
            () -> EntityType.Builder.of(KazumiEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("kazumi"));

    /**
     * Princess - Tanzanite's poodle companion.
     * Egg-spawned, self-taming GeckoLib dog that follows and defends its owner.
     */
    public static final RegistryObject<EntityType<PrincessEntity>> PRINCESS =
        ENTITY_TYPES.register("princess",
            () -> EntityType.Builder.of(PrincessEntity::new, MobCategory.CREATURE)
                .sized(0.8F, 1.0F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("princess"));

    /**
     * Orochi - demon quest companion for the Permanence storyline.
     */
    public static final RegistryObject<EntityType<OrochiEntity>> OROCHI =
        ENTITY_TYPES.register("orochi",
            () -> EntityType.Builder.of(OrochiEntity::new, MobCategory.CREATURE)
                .sized(0.45F, 0.35F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("orochi"));

    /**
     * Eye Familiar - demon quest companion.
     */
    public static final RegistryObject<EntityType<EyeFamiliarEntity>> EYE_FAMILIAR =
        ENTITY_TYPES.register("eye_familiar",
            () -> EntityType.Builder.of(EyeFamiliarEntity::new, MobCategory.CREATURE)
                .sized(0.45F, 0.45F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("eye_familiar"));

    /**
     * Mugen Door - Decorative entity for kizuki demon spawns
     * Plays an opening animation and sound, then disappears
     */
    public static final RegistryObject<EntityType<MugenDoorEntity>> MUGEN_DOOR =
        ENTITY_TYPES.register("mugen_door",
            () -> EntityType.Builder.of(MugenDoorEntity::new, MobCategory.MISC)
                .sized(3.0F, 3.0F)
                .clientTrackingRange(64) // Visible from distance
                .updateInterval(1) // Update every tick for smooth animation
                .fireImmune()
                .build("mugen_door"));

    /**
     * Love Sword Slashes - Visual effect entity for Love Breathing forms
     * Spawns, plays specified animation, and despawns after lifetime
     */
    public static final RegistryObject<EntityType<LoveSwordSlashesEntity>> LOVE_SWORD_SLASHES =
        ENTITY_TYPES.register("love_sword_slashes",
            () -> EntityType.Builder.of(LoveSwordSlashesEntity::new, MobCategory.MISC)
                .sized(2.0F, 2.0F) // Slash effect size
                .clientTrackingRange(64) // Visible from distance
                .updateInterval(1) // Update every tick for smooth animation
                .noSave() // Don't save to world (temporary entity)
                .fireImmune()
                .build("love_sword_slashes"));

    public static final RegistryObject<EntityType<WhiteSlashesEntity>> WHITE_SLASHES =
        ENTITY_TYPES.register("white_slashes",
            () -> EntityType.Builder.of(WhiteSlashesEntity::new, MobCategory.MISC)
                .sized(2.0F, 2.0F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("white_slashes"));

    public static final RegistryObject<EntityType<BeastSlashesEntity>> BEAST_SLASHES =
        ENTITY_TYPES.register("beast_slashes",
            () -> EntityType.Builder.of(BeastSlashesEntity::new, MobCategory.MISC)
                .sized(2.0F, 2.0F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("beast_slashes"));
    

    /**
     * Love Sword Slashes - Visual effect entity for Love Breathing forms
     * Spawns, plays specified animation, and despawns after lifetime
     */
    public static final RegistryObject<EntityType<LoveTornadoEntity>> LOVE_TORNADO =
        ENTITY_TYPES.register("love_tornado",
            () -> EntityType.Builder.of(LoveTornadoEntity::new, MobCategory.MISC)
                .sized(20.0F, 20.0F) // Tornado effect size (doubled for bigger visual impact)
                .clientTrackingRange(64) // Visible from distance
                .updateInterval(1) // Update every tick for smooth animation
                .noSave() // Don't save to world (temporary entity)
                .fireImmune()
                .build("love_tornado"));

    public static final RegistryObject<EntityType<BloodTornadoEntity>> BLOOD_TORNADO =
        ENTITY_TYPES.register("blood_tornado",
            () -> EntityType.Builder.of(BloodTornadoEntity::new, MobCategory.MISC)
                .sized(3.0F, 4.0F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("blood_tornado"));

    /** Large owner-following rolling globe used by Biokineses' Titanic Globe. */
    public static final RegistryObject<EntityType<BallOfGenocideEntity>> BALL_OF_GENOCIDE =
        ENTITY_TYPES.register("ball_of_genocide",
            () -> EntityType.Builder.of(BallOfGenocideEntity::new, MobCategory.MISC)
                .sized((float) BallOfGenocideEntity.DIAMETER, (float) BallOfGenocideEntity.DIAMETER)
                .clientTrackingRange(128)
                .updateInterval(1)
                .fireImmune()
                .build("ball_of_genocide"));

    /** Fast, glowing projectile used by Muzan's Blood Demon Arts. */
    public static final RegistryObject<EntityType<BloodLanceEntity>> BLOOD_LANCE =
        ENTITY_TYPES.register("blood_lance",
            () -> EntityType.Builder.<BloodLanceEntity>of(BloodLanceEntity::new, MobCategory.MISC)
                .sized(0.7F, 0.7F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("blood_lance"));

    /** Temporary GeckoLib visual for Thunder Breathing's Flaming Thunder God. */
    public static final RegistryObject<EntityType<ThunderDragonEntity>> THUNDER_DRAGON =
        ENTITY_TYPES.register("thunder_dragon",
            () -> EntityType.Builder.of(ThunderDragonEntity::new, MobCategory.MISC)
                .sized(8.0F, 8.0F)
                .clientTrackingRange(128)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("thunder_dragon"));

    /** Server-tracked, procedural flesh vine used by Ultimate Authority. */
    public static final RegistryObject<EntityType<FleshVineEntity>> FLESH_VINE =
        ENTITY_TYPES.register("flesh_vine",
            () -> EntityType.Builder.of(FleshVineEntity::new, MobCategory.MISC)
                .sized(0.75F, 0.75F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("flesh_vine"));

    /** Narrower bone-whip variant used by Biokineses attacks. */
    public static final RegistryObject<EntityType<BoneWhipEntity>> BONE_WHIP =
        ENTITY_TYPES.register("bone_whip",
            () -> EntityType.Builder.of(BoneWhipEntity::new, MobCategory.MISC)
                .sized(0.375F, 0.375F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("bone_whip"));

    /** Skin-textured segmented arm used by Beast Breathing's Ninth Fang. */
    public static final RegistryObject<EntityType<NinthFangArmEntity>> NINTH_FANG_ARM =
        ENTITY_TYPES.register("ninth_fang_arm",
            () -> EntityType.Builder.of(NinthFangArmEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("ninth_fang_arm"));

    /**
     * After Image - Visual effect for Flower Breathing 7th Form and other speed techniques
     * Creates ghostly afterimages that fade out, giving the illusion of blinding speed
     * Cannot be attacked or damaged, purely decorative
     */
    public static final RegistryObject<EntityType<AfterImageEntity>> AFTER_IMAGE =
        ENTITY_TYPES.register("after_image",
            () -> EntityType.Builder.<AfterImageEntity>of(AfterImageEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F) // Player-sized
                .clientTrackingRange(64) // Visible from distance
                .updateInterval(1) // Update every tick for smooth fade
                .noSave() // Don't save to world (temporary entity)
                .fireImmune()
                .build("after_image"));

    /**
     * Dark Star - Temporary visual entity for the Dark Star blood demon art.
     * The server spawns it and the client renderer draws the dark_star item model.
     */
    public static final RegistryObject<EntityType<DarkStarVisualEntity>> DARK_STAR_VISUAL =
        ENTITY_TYPES.register("dark_star_visual",
            () -> EntityType.Builder.<DarkStarVisualEntity>of(DarkStarVisualEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("dark_star_visual"));

    /** Four smooth, target-tracking ribbons used by Visual Dream. */
    public static final RegistryObject<EntityType<VisualDreamRibbonEntity>> VISUAL_DREAM_RIBBON =
        ENTITY_TYPES.register("visual_dream_ribbon",
            () -> EntityType.Builder.<VisualDreamRibbonEntity>of(VisualDreamRibbonEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("visual_dream_ribbon"));

    /**
     * Generic Demon Slayer (male) - Spawns with random nichirin sword and power level.
     * Can use any registered breathing style (base mod, this mod, or addons).
     */
    public static final RegistryObject<EntityType<DemonSlayerEntity>> DEMON_SLAYER =
        ENTITY_TYPES.register("demon_slayer",
            () -> EntityType.Builder.of(DemonSlayerEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("demon_slayer"));

    /**
     * Generic Demon Slayer (female) - Same behavior as demon_slayer but uses
     * biped_female model and slayer_female textures. Tagged with forge:woman.
     */
    public static final RegistryObject<EntityType<DemonSlayerEntity>> DEMON_SLAYER_FEMALE =
        ENTITY_TYPES.register("demon_slayer_female",
            () -> EntityType.Builder.of(DemonSlayerEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("demon_slayer_female"));

    /** Zenitsu: a named breathing slayer with his Nichirin sword and Zenitsu-only Thunder forms. */
    public static final RegistryObject<EntityType<ZenitsuEntity>> ZENITSU =
        ENTITY_TYPES.register("zenitsu",
            () -> EntityType.Builder.of(ZenitsuEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("zenitsu"));

    /** Inosuke: a dual-wielding named slayer using the enhanced Beast forms. */
    public static final RegistryObject<EntityType<InosukeEntity>> INOSUKE =
        ENTITY_TYPES.register("inosuke",
            () -> EntityType.Builder.of(InosukeEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .build("inosuke"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_EFE =
        ENTITY_TYPES.register("demon_efe",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_efe"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_ARI =
        ENTITY_TYPES.register("demon_ari",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_ari"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_KAI =
        ENTITY_TYPES.register("demon_kai",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_kai"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_MAKENA =
        ENTITY_TYPES.register("demon_makena",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_makena"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_NOOR =
        ENTITY_TYPES.register("demon_noor",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_noor"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_SUNNY =
        ENTITY_TYPES.register("demon_sunny",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_sunny"));

    public static final RegistryObject<EntityType<NamedDemonEntity>> DEMON_ZURI =
        ENTITY_TYPES.register("demon_zuri",
            () -> EntityType.Builder.of(NamedDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("demon_zuri"));

    public static final RegistryObject<EntityType<PurpleDemonEntity>> PURPLE_DEMON_0 =
        ENTITY_TYPES.register("purple_demon_0",
            () -> EntityType.Builder.of(PurpleDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("purple_demon_0"));

    public static final RegistryObject<EntityType<PurpleDemon1Entity>> PURPLE_DEMON_1 =
        ENTITY_TYPES.register("purple_demon_1",
            () -> EntityType.Builder.of(PurpleDemon1Entity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("purple_demon_1"));

    public static final RegistryObject<EntityType<MugenDemonEntity>> MUGEN_DEMON_0 =
        ENTITY_TYPES.register("mugen_demon_0",
            () -> EntityType.Builder.of(MugenDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("mugen_demon_0"));

    public static final RegistryObject<EntityType<MugenDemon1Entity>> MUGEN_DEMON_1 =
        ENTITY_TYPES.register("mugen_demon_1",
            () -> EntityType.Builder.of(MugenDemon1Entity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(3)
                .build("mugen_demon_1"));

    public static final RegistryObject<EntityType<DemonCreeperEntity>> DEMON_CREEPER =
        ENTITY_TYPES.register("demon_creeper",
            () -> EntityType.Builder.of(DemonCreeperEntity::new, MobCategory.MONSTER)
                .sized(0.8F, 1.7F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("demon_creeper"));

    public static final RegistryObject<EntityType<DemonVillagerEntity>> DEMON_VILLAGER =
        ENTITY_TYPES.register("demon_villager",
            () -> EntityType.Builder.of(DemonVillagerEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("demon_villager"));

    public static final RegistryObject<EntityType<DemonPillagerEntity>> DEMON_PILLAGER =
        ENTITY_TYPES.register("demon_pillager",
            () -> EntityType.Builder.of(DemonPillagerEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("demon_pillager"));

    public static final RegistryObject<EntityType<DemonVindicatorEntity>> DEMON_VINDICATOR =
        ENTITY_TYPES.register("demon_vindicator",
            () -> EntityType.Builder.of(DemonVindicatorEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("demon_vindicator"));

    public static final RegistryObject<EntityType<SwampDemonEntity>> SWAMP_DEMON =
        ENTITY_TYPES.register("swamp_demon",
            () -> EntityType.Builder.of(SwampDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("swamp_demon"));

    public static final RegistryObject<EntityType<NezukoEntity>> NEZUKO =
        ENTITY_TYPES.register("nezuko",
            () -> EntityType.Builder.of(NezukoEntity::new, MobCategory.MISC)
                .sized(0.6F, 2.0F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("nezuko"));

    /** Tamayo, a sunlight-sensitive allied demon with Blood Bewitchment. */
    public static final RegistryObject<EntityType<TamayoEntity>> TAMAYO =
        ENTITY_TYPES.register("tamayo",
            () -> EntityType.Builder.of(TamayoEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(32)
                .updateInterval(2)
                .build("tamayo"));

    /** Yushiro, a sunlight-sensitive allied demon. */
    public static final RegistryObject<EntityType<YushiroEntity>> YUSHIRO =
        ENTITY_TYPES.register("yushiro",
            () -> EntityType.Builder.of(YushiroEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(32)
                .updateInterval(2)
                .build("yushiro"));

    public static final RegistryObject<EntityType<DaughterEntity>> DAUGHTER =
        ENTITY_TYPES.register("daughter",
            () -> EntityType.Builder.of(DaughterEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(10)
                .updateInterval(2)
                .build("daughter"));

    public static final RegistryObject<EntityType<MotherEntity>> MOTHER =
        ENTITY_TYPES.register("mother",
            () -> EntityType.Builder.of(MotherEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(64)
                .updateInterval(2)
                .build("mother"));

    public static final RegistryObject<EntityType<RuiEntity>> RUI =
        ENTITY_TYPES.register("rui",
            () -> EntityType.Builder.of(RuiEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(64)
                .updateInterval(2)
                .build("rui"));

    public static final RegistryObject<EntityType<RuiFatherEntity>> RUI_FATHER =
        ENTITY_TYPES.register("rui_father",
            () -> EntityType.Builder.of(RuiFatherEntity::new, MobCategory.MONSTER)
                .sized(1.1F, 3.0F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .build("rui_father"));

    public static final RegistryObject<EntityType<MantisDemonEntity>> MANTIS_DEMON =
        ENTITY_TYPES.register("mantis_demon",
            () -> EntityType.Builder.of(MantisDemonEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 1.95F)
                .clientTrackingRange(32)
                .updateInterval(1)
                .build("mantis_demon"));

    public static final RegistryObject<EntityType<SixEyeDemonEntity>> SIX_EYE_DEMON =
        ENTITY_TYPES.register("six_eye_demon",
            () -> EntityType.Builder.of(SixEyeDemonEntity::new, MobCategory.MONSTER)
                .sized(0.84F, 2.73F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .build("six_eye_demon"));

    public static final RegistryObject<EntityType<SilkRibbonEntity>> SILK_RIBBON =
        ENTITY_TYPES.register("silk_ribbon",
            () -> EntityType.Builder.<SilkRibbonEntity>of(SilkRibbonEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(48)
                .updateInterval(1)
                .build("silk_ribbon"));

    /** Temporary synchronized curve used by Beast Breathing's tenth form. */
    public static final RegistryObject<EntityType<BeastBezierCurveEntity>> BEAST_BEZIER_CURVE =
        ENTITY_TYPES.register("beast_bezier_curve",
            () -> EntityType.Builder.<BeastBezierCurveEntity>of(BeastBezierCurveEntity::new, MobCategory.MISC)
                .sized(0.1F, 0.1F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("beast_bezier_curve"));

    /** Thrown, returning sword used by Beast Breathing's eleventh form. */
    public static final RegistryObject<EntityType<BeastSwordProjectileEntity>> BEAST_SWORD_PROJECTILE =
        ENTITY_TYPES.register("beast_sword_projectile",
            () -> EntityType.Builder.<BeastSwordProjectileEntity>of(BeastSwordProjectileEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("beast_sword_projectile"));

    public static final RegistryObject<EntityType<RuiWebEntity>> RUI_WEB =
        ENTITY_TYPES.register("rui_web",
            () -> EntityType.Builder.<RuiWebEntity>of(RuiWebEntity::new, MobCategory.MISC)
                .sized(8.0F, 8.0F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("rui_web"));

    public static final RegistryObject<EntityType<RuiDecapitatedHeadEntity>> RUI_DECAPITATED_HEAD =
        ENTITY_TYPES.register("rui_decapitated_head",
            () -> EntityType.Builder.<RuiDecapitatedHeadEntity>of(RuiDecapitatedHeadEntity::new, MobCategory.MISC)
                .sized(0.5F, 0.5F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("rui_decapitated_head"));

    public static final RegistryObject<EntityType<DissolutionCocoonEntity>> DISSOLUTION_COCOON =
        ENTITY_TYPES.register("dissolution_cocoon",
            () -> EntityType.Builder.<DissolutionCocoonEntity>of(DissolutionCocoonEntity::new, MobCategory.MISC)
                .sized(1.1F, 2.1F)
                .clientTrackingRange(32)
                .updateInterval(2)
                .build("dissolution_cocoon"));

    public static final RegistryObject<EntityType<SwampPuddleEntity>> SWAMP_PUDDLE =
        ENTITY_TYPES.register("swamp_puddle",
            () -> EntityType.Builder.<SwampPuddleEntity>of(SwampPuddleEntity::new, MobCategory.MISC)
                .sized(1.0F, 0.1F)
                .clientTrackingRange(32)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("swamp_puddle"));

    /**
     * Swamp Hand - Temporary attack effect for Swamp Demon Art
     * Spawns, plays attack animation, deals damage at tick 10, despawns at tick 20
     */
    public static final RegistryObject<EntityType<SwampHandEntity>> SWAMP_HAND =
        ENTITY_TYPES.register("swamp_hand",
            () -> EntityType.Builder.<SwampHandEntity>of(SwampHandEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F) // Hand effect size
                .clientTrackingRange(64) // Visible from distance
                .updateInterval(1) // Update every tick for smooth animation
                .noSave() // Don't save to world (temporary entity)
                .fireImmune()
                .build("swamp_hand"));

    /**
     * Flower Petal Slash - Visual effect for Flower Breathing slash attacks
     * Animated texture cycling through 18 frames (sword_loop_flower0-17.png)
     * Despawns after one full animation loop (18 ticks)
     */
    public static final RegistryObject<EntityType<FlowerPetalSlashEntity>> FLOWER_PETAL_SLASH =
        ENTITY_TYPES.register("flower_petal_slash",
            () -> EntityType.Builder.<FlowerPetalSlashEntity>of(FlowerPetalSlashEntity::new, MobCategory.MISC)
                .sized(2.0F, 2.0F) // Slash effect size
                .clientTrackingRange(64) // Visible from distance
                .updateInterval(1) // Update every tick for smooth animation
                .noSave() // Don't save to world (temporary entity)
                .fireImmune()
                .build("flower_petal_slash"));

    public static final RegistryObject<EntityType<SpineEntity>> SPINE =
        ENTITY_TYPES.register("spine",
            () -> EntityType.Builder.<SpineEntity>of(SpineEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("spine"));

    /** Destructible sphere used by Tamayo's Flesh Seeds blood demon art. */
    public static final RegistryObject<EntityType<FleshSeedEntity>> FLESH_SEED =
        ENTITY_TYPES.register("flesh_seed",
            () -> EntityType.Builder.<FleshSeedEntity>of(FleshSeedEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .fireImmune()
                .build("flesh_seed"));

    public static final RegistryObject<EntityType<KunaiEntity>> KUNAI =
        ENTITY_TYPES.register("kunai",
            () -> EntityType.Builder.<KunaiEntity>of(KunaiEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .noSave()
                .build("kunai"));

    /**
     * Invisible temporary mount used so players can sit on cushion blocks from the base mod.
     */
    public static final RegistryObject<EntityType<CushionSeatEntity>> CUSHION_SEAT =
        ENTITY_TYPES.register("cushion_seat",
            () -> EntityType.Builder.of(CushionSeatEntity::new, MobCategory.MISC)
                .sized(0.01F, 0.01F)
                .clientTrackingRange(16)
                .updateInterval(1)
                .noSave()
                .build("cushion_seat"));

    /**
     * Invisible mount used so players and mobs can sit on bench blocks.
     */
    public static final RegistryObject<EntityType<BenchSeatEntity>> BENCH_SEAT =
        ENTITY_TYPES.register("bench_seat",
            () -> EntityType.Builder.of(BenchSeatEntity::new, MobCategory.MISC)
                .sized(0.01F, 0.01F)
                .clientTrackingRange(16)
                .updateInterval(1)
                .build("bench_seat"));

    /** Persistent, non-physical entity used as a named structure location marker. */
    public static final RegistryObject<EntityType<StructureMarkerEntity>> STRUCTURE_MARKER =
        ENTITY_TYPES.register("structure_marker",
            () -> EntityType.Builder.of(StructureMarkerEntity::new, MobCategory.MISC)
                .sized(0.01F, 0.01F)
                .clientTrackingRange(64)
                .updateInterval(1)
                .fireImmune()
                .build("structure_marker"));

    /**
     * Register entity types to the mod event bus
     */
    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

    /**
     * Event handler for registering entity attributes
     */
    @Mod.EventBusSubscriber(modid = KimetsunoyaibaMultiplayer.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class EntityAttributeRegistry {
        @SubscribeEvent
        public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        	if (Config.logDebug)
            Log.info("Registering entity attributes");

            // Register attributes for our GeckoLib crow entity
            event.put(GECKOLIB_CROW.get(), GeckolibCrowEntity.createAttributes().build());

            // Register attributes for ghostly clone (visual-only entity)
            event.put(GHOSTLY_CLONE.get(), GhostlyCloneEntity.createAttributes().build());

            // Register attributes for Muichiro Tokito
            event.put(MUICHIRO.get(), MuichiroEntity.createAttributes().build());
            event.put(MUICHIRO_FP.get(), MuichiroFullPotentialEntity.createAttributes().build());

            // Register attributes for Mitsuri Kanroji
            event.put(KANROJI.get(), KanrojiEntity.createAttributes().build());
            event.put(KYOGAI.get(), KyogaiEntity.createAttributes().build());
            event.put(KYOGAI_CLAW.get(), KyogaiClawEntity.createAttributes().build());

            event.put(DEMON_CREEPER.get(), DemonCreeperEntity.createAttributes().build());
            event.put(DEMON_VILLAGER.get(), DemonVillagerEntity.createAttributes().build());
            event.put(DEMON_PILLAGER.get(), DemonPillagerEntity.createAttributes().build());
            event.put(DEMON_VINDICATOR.get(), DemonVindicatorEntity.createAttributes().build());
            event.put(SWAMP_DEMON.get(), SwampDemonEntity.createAttributes().build());
            event.put(DAUGHTER.get(), DaughterEntity.createAttributes().build());
            event.put(MOTHER.get(), MotherEntity.createAttributes().build());
            event.put(RUI.get(), RuiEntity.createAttributes().build());
            event.put(RUI_FATHER.get(), RuiFatherEntity.createAttributes().build());
            event.put(MANTIS_DEMON.get(), MantisDemonEntity.createAttributes().build());
            event.put(SIX_EYE_DEMON.get(), SixEyeDemonEntity.createAttributes().build());
            event.put(SILK_RIBBON.get(), SilkRibbonEntity.createAttributes().build());
            event.put(RUI_DECAPITATED_HEAD.get(), RuiDecapitatedHeadEntity.createAttributes().build());
            event.put(DISSOLUTION_COCOON.get(), DissolutionCocoonEntity.createAttributes().build());
            event.put(NEZUKO.get(), NezukoEntity.createAttributes().build());
            event.put(TAMAYO.get(), TamayoEntity.createAttributes().build());
            event.put(YUSHIRO.get(), YushiroEntity.createAttributes().build());
            event.put(FLESH_SEED.get(), FleshSeedEntity.createAttributes().build());

            // Register attributes for Kanae and Kanawo
            event.put(KANAE.get(), KanaeEntity.createAttributes().build());
            event.put(KANAWO.get(), KanawoEntity.createAttributes().build());
            event.put(KANATA.get(), KanataEntity.createAttributes().build());
            event.put(KIRIYA.get(), KiriyaEntity.createAttributes().build());
            event.put(SHOICHI.get(), ShoichiEntity.createAttributes().build());
            event.put(KIYOSHI.get(), KiyoshiEntity.createAttributes().build());
            event.put(TERUKO.get(), TerukoEntity.createAttributes().build());
            event.put(KAZUMI.get(), KazumiEntity.createAttributes().build());
            event.put(PRINCESS.get(), PrincessEntity.createAttributes().build());
            event.put(OROCHI.get(), OrochiEntity.createAttributes().build());
            event.put(EYE_FAMILIAR.get(), EyeFamiliarEntity.createAttributes().build());

            // Register attributes for Mugen Door (visual-only entity)
            event.put(MUGEN_DOOR.get(), MugenDoorEntity.createAttributes().build());

            // Register attributes for Love Sword Slashes (visual-only entity)
            event.put(LOVE_SWORD_SLASHES.get(), LoveSwordSlashesEntity.createAttributes().build());
            event.put(WHITE_SLASHES.get(), WhiteSlashesEntity.createAttributes().build());
            event.put(BEAST_SLASHES.get(), BeastSlashesEntity.createAttributes().build());

            // Register attributes for Love Tornado (visual-only entity)
            event.put(LOVE_TORNADO.get(), LoveTornadoEntity.createAttributes().build());
            event.put(BLOOD_TORNADO.get(), BloodTornadoEntity.createAttributes().build());
            event.put(BALL_OF_GENOCIDE.get(), BallOfGenocideEntity.createAttributes().build());
            event.put(THUNDER_DRAGON.get(), ThunderDragonEntity.createAttributes().build());

            // Register attributes for After Image (visual-only entity)
            event.put(AFTER_IMAGE.get(), AfterImageEntity.createAttributes().build());

            // Register attributes for Flower Petal Slash (visual-only entity)
            event.put(FLOWER_PETAL_SLASH.get(), FlowerPetalSlashEntity.createAttributes().build());

            // Register attributes for Swamp Hand (temporary attack effect)
            event.put(SWAMP_HAND.get(), SwampHandEntity.createAttributes().build());

            // Register attributes for invisible bench seat mount
            event.put(BENCH_SEAT.get(), BenchSeatEntity.createAttributes().build());

            // Register attributes for invisible cushion seat mount
            event.put(CUSHION_SEAT.get(), CushionSeatEntity.createAttributes().build());

            // Register attributes for generic demon slayers (male and female)
            event.put(DEMON_SLAYER.get(), DemonSlayerEntity.createAttributes().build());
            event.put(DEMON_SLAYER_FEMALE.get(), DemonSlayerEntity.createAttributes().build());
            event.put(ZENITSU.get(), ZenitsuEntity.createAttributes().build());
            event.put(INOSUKE.get(), InosukeEntity.createAttributes().build());

            event.put(DEMON_EFE.get(), NamedDemonEntity.createAttributes().build());
            event.put(DEMON_ARI.get(), NamedDemonEntity.createAttributes().build());
            event.put(DEMON_KAI.get(), NamedDemonEntity.createAttributes().build());
            event.put(DEMON_MAKENA.get(), NamedDemonEntity.createMakenaAttributes().build());
            event.put(DEMON_NOOR.get(), NamedDemonEntity.createAttributes().build());
            event.put(DEMON_SUNNY.get(), NamedDemonEntity.createAttributes().build());
            event.put(DEMON_ZURI.get(), NamedDemonEntity.createAttributes().build());
            event.put(PURPLE_DEMON_0.get(), PurpleDemonEntity.createAttributes().build());
            event.put(PURPLE_DEMON_1.get(), PurpleDemonEntity.createAttributes().build());
            event.put(MUGEN_DEMON_0.get(), MugenDemonEntity.createAttributes().build());
            event.put(MUGEN_DEMON_1.get(), MugenDemonEntity.createAttributes().build());

            if (Config.logDebug)
            Log.info("Entity attributes registered successfully");
        }
    }
}
