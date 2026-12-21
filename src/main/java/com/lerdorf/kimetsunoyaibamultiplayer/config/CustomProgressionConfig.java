package com.lerdorf.kimetsunoyaibamultiplayer.config;

import com.lerdorf.kimetsunoyaibamultiplayer.progression.DemonSlayerRank;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration for custom progression overrides.
 *
 * Allows disabling certain base mod progression features that can be buggy
 * or that server admins want to customize.
 */
public class CustomProgressionConfig {
    public static final ForgeConfigSpec SPEC;

    // Master switch for demon slayer initiation
    public static ForgeConfigSpec.BooleanValue disableBaseModDemonSlayerInitiation;

    // Grant training sword when initiation is blocked
    public static ForgeConfigSpec.BooleanValue grantTrainingSword;

    // Hold duration for opening the meditation menu at a cushion
    public static ForgeConfigSpec.IntValue meditationSeconds;

    // Slayer experience required to advance from the previous rank
    public static ForgeConfigSpec.IntValue mizunoeExperience;
    public static ForgeConfigSpec.IntValue kanotoExperience;
    public static ForgeConfigSpec.IntValue kanoeExperience;
    public static ForgeConfigSpec.IntValue tsuchinotoExperience;
    public static ForgeConfigSpec.IntValue tsuchinoeExperience;
    public static ForgeConfigSpec.IntValue hinotoExperience;
    public static ForgeConfigSpec.IntValue hinoeExperience;
    public static ForgeConfigSpec.IntValue kinotoExperience;
    public static ForgeConfigSpec.IntValue kinoeExperience;
    public static ForgeConfigSpec.IntValue hashiraExperience;
    public static ForgeConfigSpec.IntValue strongestExperience;

    // Custom demon initiation flow
    public static ForgeConfigSpec.BooleanValue customDemonInitiation;

    // Suppress muzan blood drops from demons without the twelve kizuki tag
    public static ForgeConfigSpec.BooleanValue suppressNonKizukiMuzanBloodDrops;

    // Keep demon state through death by replaying blood consumption on respawn
    public static ForgeConfigSpec.BooleanValue persistentDemonhood;

    // Allow players to select the texture with no eye markings
    public static ForgeConfigSpec.BooleanValue allowEmptyDemonEyes;

    // Block the base mod's sun breathing shortcut to conquering sunlight
    public static ForgeConfigSpec.BooleanValue disableSunBreathingSunlightImmunity;

    // Whether the Fire Resistance potion effect grants demons sunlight immunity
    public static ForgeConfigSpec.BooleanValue fireResistanceGivesSunlightImmunity;

    // Replace the base mod's muzan blood ore with hemolith ore
    public static ForgeConfigSpec.BooleanValue replaceMuzanBloodOre;

    // Replace the base mod's scarlet ore drops with nichirin ore
    public static ForgeConfigSpec.BooleanValue replaceScarletOre;

    // Human flesh conversion for demon progression power
    public static ForgeConfigSpec.IntValue humanFleshPerEffectiveMuzanBlood;

    // Replace the base mod's color changing procedure (sword transformation)
    public static ForgeConfigSpec.BooleanValue replaceColorChangingProcedure;

    // Debug logging
    public static ForgeConfigSpec.BooleanValue enableDebugLogging;

    // Prefer the KnY-Worlds infinity castle dimension when available
    public static ForgeConfigSpec.BooleanValue enableEnhancedInfinityCastle;
    public static ForgeConfigSpec.DoubleValue infinityCastleDemonSpawnRate;
    public static ForgeConfigSpec.IntValue infinityCastleDemonSpawnCapPerPlayer;
    public static ForgeConfigSpec.IntValue infinityCastleUniqueDemonHorizontalRadius;
    
    // Toril gate worldgen guarantees
    public static ForgeConfigSpec.BooleanValue guaranteeTorilGateNearOrigin;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Custom Progression Configuration")
            .comment("Override base mod progression features")
            .push("custom_progression");

        // Main switch
        builder.comment("Demon Slayer Initiation Override").push("demon_slayer_initiation");

        disableBaseModDemonSlayerInitiation = builder
            .comment("Disable the base mod's demon slayer initiation rewards",
                    "",
                    "When enabled, this will prevent the following from happening when a player",
                    "earns the 'demon_slayer_corps' advancement:",
                    "  - Automatic granting of uniform_chestplate, uniform_leggings, uniform_boots",
                    "  - Automatic granting of nichirinsword",
                    "  - Automatic spawning and taming of kasugai_crow",
                    "  - Automatic granting of mizunoto advancement",
                     "  - Base rank advancements (mizunoto through strongest)",
                    "",
                    "This is useful if:",
                    "  - The base mod is bugging out and giving items multiple times",
                    "  - You want to create custom progression via datapacks/commands",
                    "  - You want to use your own rewards system",
                    "",
                    "NOTE: This blocks the base mod's SupplyProcedure, AdvancementRewardProcedure,",
                    "CheckAdvancementDemonProcedure, Advanvement1Procedure, and ColorChangeProcedure",
                    "from granting these rewards and progression advancements.",
                    "It also enables a managed datapack that hides related base advancement chat/toast.")
            .define("disable_base_mod_demon_slayer_initiation", true);

        grantTrainingSword = builder
            .comment("Grant a training sword when initiation is blocked",
                    "",
                    "When enabled (and disable_base_mod_demon_slayer_initiation is also enabled),",
                    "the player will receive a nichirinsword that has been converted to a training sword.",
                    "Training swords can only use the 1st Form and have reduced damage.",
                    "",
                    "This is useful for servers that want new demon slayers to start with a training sword",
                    "and earn a real sword through gameplay.")
             .define("grant_training_sword", true);

        meditationSeconds = builder
            .comment("Seconds the player must hold use while looking at a cushion to meditate",
                    "Default: 5")
            .defineInRange("meditation_seconds", 5, 1, 60);

        builder.pop();

        // Demon slayer rank progression
        builder.comment("Demon Slayer Rank Progression",
                        "Slayer experience required to advance from the previous rank.",
                        "These are incremental costs, not cumulative totals.")
            .push("rank_progression");

        mizunoeExperience = defineRankExperience(builder, "mizunoe_experience", 200, "Mizunoto -> Mizunoe");
        kanotoExperience = defineRankExperience(builder, "kanoto_experience", 400, "Mizunoe -> Kanoto");
        kanoeExperience = defineRankExperience(builder, "kanoe_experience", 600, "Kanoto -> Kanoe");
        tsuchinotoExperience = defineRankExperience(builder, "tsuchinoto_experience", 800, "Kanoe -> Tsuchinoto");
        tsuchinoeExperience = defineRankExperience(builder, "tsuchinoe_experience", 1000, "Tsuchinoto -> Tsuchinoe");
        hinotoExperience = defineRankExperience(builder, "hinoto_experience", 1200, "Tsuchinoe -> Hinoto");
        hinoeExperience = defineRankExperience(builder, "hinoe_experience", 1400, "Hinoto -> Hinoe");
        kinotoExperience = defineRankExperience(builder, "kinoto_experience", 1600, "Hinoe -> Kinoto");
        kinoeExperience = defineRankExperience(builder, "kinoe_experience", 1800, "Kinoto -> Kinoe");
        hashiraExperience = defineRankExperience(builder, "hashira_experience", 2000, "Kinoe -> Hashira");
        strongestExperience = defineRankExperience(builder, "strongest_experience", 2200, "Hashira -> Strongest");

        builder.pop();

        // Demon progression override
        builder.comment("Demon Progression Override").push("demon_progression");

        customDemonInitiation = builder
            .comment("Enable the custom demon initiation flow",
                    "",
                    "When enabled, consuming kimetsunoyaibamultiplayer:blood_of_muzan starts a",
                    "custom demon transformation phase instead of immediately turning the player",
                    "into a demon.",
                    "",
                    "During this phase:",
                    "  - The player receives the Demon Transformation effect",
                    "  - The player is tagged with oni_transform",
                    "  - Demon slayers and demons stay neutral unless provoked",
                    "  - Slowness, weakness, and hunger are continuously applied",
                    "",
                    "When the effect expires naturally, the player is converted using the base",
                    "mod's blood_of_muzan logic. If the effect is removed early or the player dies,",
                    "the transformation is cancelled.",
                    "",
                    "This also replaces base mod blood_of_muzan items in player inventories with",
                    "kimetsunoyaibamultiplayer:blood_of_muzan.")
            .define("custom_demon_initiation", true);

        suppressNonKizukiMuzanBloodDrops = builder
            .comment("Suppress Muzan blood drops from non-Twelve-Kizuki demons",
                    "",
                    "When enabled, any demon entity that does not have the twelve kizuki tag",
                    "cannot drop Muzan blood on death. This covers both the base mod's",
                    "muzan blood / blood_of_muzan items and this mod's blood_of_muzan item,",
                    "and applies to base mod demons and this mod's demons alike.",
                    "",
                    "Twelve Kizuki demons are unaffected and keep dropping Muzan blood.",
                    "",
                    "Default: true")
            .define("suppress_non_kizuki_muzan_blood_drops", true);

        persistentDemonhood = builder
            .comment("Persistent Demonhood",
                    "",
                    "When enabled, demon players keep their demon progression through death.",
                    "On respawn the mod replays the remembered Muzan blood consumption so the",
                    "base mod restores demon state, then reapplies the tracked custom demon data.",
                    "",
                    "Default: true")
            .define("persistent_demonhood", true);

        allowEmptyDemonEyes = builder
            .comment("Allow Empty Demon Eyes",
                    "",
                    "When enabled, demon players can select the demon_eyes_empty texture",
                    "from the Demon Eyes customization screen.",
                    "",
                    "Default: true")
            .define("allow_empty_demon_eyes", true);

        disableSunBreathingSunlightImmunity = builder
            .comment("Disable Sun Breathing sunlight immunity",
                    "",
                    "When enabled, the base mod's Sun Breathing and Hinokami Kagura procedures",
                    "cannot award kimetsunoyaiba:overcome_sunlight.",
                    "Because the base mod treats that advancement as sunlight immunity, this",
                    "also prevents Sun Breathing from making demon players immune to sunlight.",
                    "",
                    "Solar Ascension Cure and 100 days of Blue Spider Lily Tea still grant",
                    "sunlight immunity through the KnYMpSolarAscension NBT tag.",
                    "",
                    "Default: true")
            .define("disable_sun_breathing_sunlight_immunity", true);

        fireResistanceGivesSunlightImmunity = builder
            .comment("Fire Resistance gives Sunlight Immunity",
                    "",
                    "When enabled, demons (entities and players) with the Fire Resistance",
                    "potion effect are immune to sunlight damage, matching base mod behavior.",
                    "",
                    "When disabled (default), the base mod's Fire Resistance sunlight immunity",
                    "is suppressed: a demon without actual sunlight immunity (Solar Ascension",
                    "Cure, Blue Spider Lily progression) will still burn when exposed to",
                    "sunlight even while under the Fire Resistance effect.",
                    "",
                    "Default: false")
            .define("fire_resistance_gives_sunlight_immunity", false);

        replaceMuzanBloodOre = builder
            .comment("Replace base mod muzan blood ore with hemolith ore",
                    "",
                    "When enabled, any player who starts mining kimetsunoyaiba:muzanblood_ore",
                    "will cause that block to be replaced with",
                    "kimetsunoyaibamultiplayer:hemolith_ore.",
                    "",
                    "If a player somehow finishes breaking the original base ore before the swap",
                    "fully resolves, the break is intercepted and hemolith drops are forced so",
                    "the original muzan blood ore drop never appears.")
            .define("replace_muzan_blood_ore", true);

        replaceScarletOre = builder
            .comment("Replace base mod scarlet ore drops with nichirin ore",
                    "",
                    "When enabled, any dropped kimetsunoyaiba:scarlet_ore item is rewritten into",
                    "a nichirin ore stack for a random breathing style.",
                    "",
                    "This uses the same item-replacement flow as hemolith dust so the base item",
                    "never reaches the player inventory unchanged.")
            .define("replace_scarlet_ore", true);

        humanFleshPerEffectiveMuzanBlood = builder
            .comment("How many consumed human flesh items count as one effective Muzan blood for demon progression.",
                    "",
                    "This does not change the raw Muzan Blood Consumed display. It only affects",
                    "progression systems that scale from the demon player's blood count, such as",
                    "passive skill points and custom Blood Demon Art slot unlocks.")
            .defineInRange("human_flesh_per_effective_muzan_blood", 3, 1, 64);

        builder.pop();

        // Sword transformation override
        builder.comment("Sword Transformation Override").push("sword_transformation");

        replaceColorChangingProcedure = builder
            .comment("Replace the base mod's color changing procedure",
                    "",
                    "When enabled, this completely overrides the base mod's ColorChangeProcedure",
                    "which transforms the basic nichirinsword into a colored breathing sword",
                    "when the player holds it for a certain amount of time.",
                    "",
                    "Enable this if you want to implement custom sword transformation logic,",
                    "or to prevent the automatic sword transformation entirely.")
            .define("replace_color_changing_procedure", true);

        builder.pop();

        // Infinity Castle compatibility
        builder.comment("Infinity Castle Compatibility").push("infinity_castle");

        enableEnhancedInfinityCastle = builder
            .comment("Enable enhanced infinity castle",
                    "",
                    "When enabled, any non-command teleporter in this mod that enters the infinity castle",
                    "will use the KnY-Worlds dimension if KnY-Worlds v1.0.1 or newer is installed.",
                    "If KnY-Worlds is missing or older than v1.0.1, the mod falls back to the base",
                    "KimetsunoYaiba infinity castle dimension.",
                    "",
                    "Default: true")
            .define("enable_enhanced_infinity_castle", true);

        infinityCastleDemonSpawnRate = builder
            .comment("Demon spawn rate multiplier inside the Infinity Castle.",
                    "",
                    "0.0 prevents natural/timed demon spawning in the Infinity Castle.",
                    "0.5 is half the old timed spawn attempt rate.",
                    "1.0 matches the old timed spawn attempt rate.",
                    "Values above 1.0 increase timed spawn attempts.",
                    "Commands, spawn eggs, mugen doors, and other manual spawn paths are unaffected.",
                    "",
                    "Default: 0.5")
            .defineInRange("demon_spawn_rate", 0.5D, 0.0D, 10.0D);

        infinityCastleDemonSpawnCapPerPlayer = builder
            .comment("Maximum loaded demon entities allowed per player in the Infinity Castle.",
                    "",
                    "If the loaded demon count is at or above players * this value, natural/timed",
                    "Infinity Castle demon spawning stops until the loaded count falls below the cap.",
                    "Existing demons are not removed. Commands, spawn eggs, mugen doors, and other",
                    "manual spawn paths are unaffected.",
                    "",
                    "Default: 70")
            .defineInRange("demon_spawn_cap_per_player", 70, 0, 10000);

        infinityCastleUniqueDemonHorizontalRadius = builder
            .comment("Horizontal radius used to prevent duplicate unique demon spawns in the Infinity Castle.",
                    "",
                    "This ignores Y level. Twelve Kizuki check for another demon of the same type.",
                    "Muzan entities check for any other Muzan entity in this horizontal radius.",
                    "",
                    "Default: 800")
            .defineInRange("unique_demon_horizontal_radius", 800, 0, 10000);

        builder.pop();

        // Toril gate generation guarantees
        builder.comment("Toril Gate Guarantees").push("toril_gate");

        guaranteeTorilGateNearOrigin = builder
            .comment("Guarantee at least one toril gate exists between 800 and 1600 blocks of (0, 0) in the overworld.",
                     "",
                     "On server start, if no existing toril gate is found in that distance band,",
                     "the mod selects a native Toril Gate random-spread candidate on land",
                     "and places the structure there without rewriting terrain or biomes.")
            .define("guarantee_toril_gate_within_1000_of_origin", true);

        builder.pop();

        // Debug section
        builder.comment("Debug Settings").push("debug");

        enableDebugLogging = builder
            .comment("Enable debug logging for progression overrides",
                    "Logs when advancements are blocked, items are removed, or crows are prevented from spawning")
            .define("enable_debug_logging", true);

        builder.pop();

        builder.pop();

        SPEC = builder.build();
    }

    public static boolean isCustomProgressionEnabled() {
        return disableBaseModDemonSlayerInitiation != null && disableBaseModDemonSlayerInitiation.get();
    }

    public static int getMeditationSeconds() {
        return meditationSeconds == null ? 5 : Math.max(1, meditationSeconds.get());
    }

    public static boolean isSuppressNonKizukiMuzanBloodDropsEnabled() {
        return suppressNonKizukiMuzanBloodDrops != null && suppressNonKizukiMuzanBloodDrops.get();
    }

    public static int getHumanFleshPerEffectiveMuzanBlood() {
        return humanFleshPerEffectiveMuzanBlood == null ? 3 : Math.max(1, humanFleshPerEffectiveMuzanBlood.get());
    }

    public static int getSlayerExperienceForRank(DemonSlayerRank rank) {
        if (rank == null) {
            return 0;
        }
        return switch (rank) {
            case MIZUNOE -> getConfiguredValue(mizunoeExperience, 200);
            case KANOTO -> getConfiguredValue(kanotoExperience, 400);
            case KANOE -> getConfiguredValue(kanoeExperience, 600);
            case TSUCHINOTO -> getConfiguredValue(tsuchinotoExperience, 800);
            case TSUCHINOE -> getConfiguredValue(tsuchinoeExperience, 1000);
            case HINOTO -> getConfiguredValue(hinotoExperience, 1200);
            case HINOE -> getConfiguredValue(hinoeExperience, 1400);
            case KINOTO -> getConfiguredValue(kinotoExperience, 1600);
            case KINOE -> getConfiguredValue(kinoeExperience, 1800);
            case HASHIRA -> getConfiguredValue(hashiraExperience, 2000);
            case STRONGEST -> getConfiguredValue(strongestExperience, 2200);
            default -> 0;
        };
    }

    public static boolean isPersistentDemonhoodEnabled() {
        return persistentDemonhood != null && persistentDemonhood.get();
    }

    public static boolean isEmptyDemonEyesAllowed() {
        return allowEmptyDemonEyes == null || allowEmptyDemonEyes.get();
    }

    public static boolean isEnhancedInfinityCastleEnabled() {
        return enableEnhancedInfinityCastle != null && enableEnhancedInfinityCastle.get();
    }

    public static double getInfinityCastleDemonSpawnRate() {
        return infinityCastleDemonSpawnRate == null ? 0.5D : Math.max(0.0D, infinityCastleDemonSpawnRate.get());
    }

    public static int getInfinityCastleDemonSpawnCapPerPlayer() {
        return infinityCastleDemonSpawnCapPerPlayer == null ? 70 : Math.max(0, infinityCastleDemonSpawnCapPerPlayer.get());
    }

    public static int getInfinityCastleUniqueDemonHorizontalRadius() {
        return infinityCastleUniqueDemonHorizontalRadius == null
            ? 800
            : Math.max(0, infinityCastleUniqueDemonHorizontalRadius.get());
    }

    private static ForgeConfigSpec.IntValue defineRankExperience(
        ForgeConfigSpec.Builder builder, String name, int defaultValue, String transition) {
        return builder
            .comment("Experience required for " + transition + ". Default: " + defaultValue)
            .defineInRange(name, defaultValue, 0, Integer.MAX_VALUE);
    }

    private static int getConfiguredValue(ForgeConfigSpec.IntValue value, int fallback) {
        return value == null ? fallback : Math.max(0, value.get());
    }
}
