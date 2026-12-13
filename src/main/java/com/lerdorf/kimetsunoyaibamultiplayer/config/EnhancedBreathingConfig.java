package com.lerdorf.kimetsunoyaibamultiplayer.config;

import com.lerdorf.kimetsunoyaibamultiplayer.Log;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.Locale;
import java.util.Set;

/**
 * Configuration for Enhanced Breathing Forms
 *
 * This config controls whether enhanced versions of breathing techniques should be enabled.
 * When enabled, base mod nichirin swords are automatically replaced with enhanced versions
 * that have improved/additional breathing forms.
 *
 * Config file location: config/kimetsunoyaibamultiplayer/enhanced-breathing.toml
 */
public class EnhancedBreathingConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    static {
        BUILDER.comment("Enhanced Breathing Forms Configuration",
                       "Controls which breathing styles use enhanced versions with improved forms")
               .push("enhanced_breathing");
    }

    // Mist Breathing Enhancement
    private static final ForgeConfigSpec.BooleanValue ENHANCED_MIST_BREATHING = BUILDER
            .comment("Enable enhanced Mist Breathing forms",
                    "When true, automatically replaces base mod mist swords with enhanced versions:",
                    "  - kimetsunoyaiba:nichirinsword_mist -> kimetsunoyaibamultiplayer:nichirinsword_mist",
                    "  - kimetsunoyaiba:nichirinsword_tokito -> kimetsunoyaibamultiplayer:nichirinsword_muichiro",
                    "",
                    "Enhanced features:",
                    "  - 7th Form: Obscuring Clouds (Muichiro's original technique)",
                    "  - Improved particle effects and animations",
                    "  - Custom sword slash models",
                    "",
                    "Default: true")
            .define("enhancedMistBreathing", true);
    

    // Flower Breathing Enhancement
    private static final ForgeConfigSpec.BooleanValue ENHANCED_FLOWER_BREATHING = BUILDER
            .comment("Enable enhanced Flower Breathing sword replacement",
                    "When true, automatically replaces base mod flower swords with enhanced versions:",
                    "  - kimetsunoyaiba:nichirinsword_kanawo -> kimetsunoyaibamultiplayer:nichirinsword_kanawo",
                    "  - kimetsunoyaiba:nichirinsword_kanae -> kimetsunoyaibamultiplayer:nichirinsword_kanae",
                    "",
                    "Enhanced features:",
                    "  - Hashira-exclusive forms (7th, 8th, 9th for Kanae's sword)",
                    "  - Final Form: Equinoctial Vermillion Eye",
                    "  - Improved particle effects and animations",
                    "",
                    "Default: true")
            .define("enhancedFlowerBreathing", true);

    // Beast Breathing Enhancement
    private static final ForgeConfigSpec.BooleanValue ENHANCED_BEAST_BREATHING = BUILDER
            .comment("Enable enhanced Beast Breathing forms",
                    "When true, automatically replaces base mod Inosuke swords with enhanced versions:",
                    "  - kimetsunoyaiba:nichirinsword_inosuke -> kimetsunoyaibamultiplayer:nichirinsword_inosuke",
                    "",
                    "Enhanced features:",
                    "  - Uses Enhanced Beast Breathing technique implementation",
                    "  - Integrates with dual-wield behavior when paired in offhand",
                    "",
                    "Default: true")
            .define("enhancedBeastBreathing", true);

    // Love Breathing Enhancement
    private static final ForgeConfigSpec.BooleanValue ENHANCED_LOVE_BREATHING = BUILDER
            .comment("Enable enhanced Love Breathing forms",
                    "When true, automatically replaces base mod love swords with enhanced versions:",
                    "  - kimetsunoyaiba:nichirinsword_kanroji -> kimetsunoyaibamultiplayer:nichirinsword_kanroji",
                    "",
                    "Enhanced features:",
                    "  - Flexible whip-like sword rendering",
                    "  - 6 Love Breathing forms",
                     "  - Dual-layer emissive rendering with pink and green pixie dust trails",
                    "  - Physics-based whip motion with keyframe animations",
                    "",
                    "Default: true")
            .define("enhancedLoveBreathing", true);

    private static final ForgeConfigSpec.BooleanValue ENHANCED_THUNDER_BREATHING = BUILDER
            .comment("Enable enhanced Thunder Breathing swords and forms",
                    "When true, replaces base Thunder, Zenitsu, and Kaigaku swords with this mod's versions.",
                    "Base Thunder swords have a 60% chance to become the standard Thunder sword and a 40% chance to become the blue Thunder sword.",
                    "Default: true")
            .define("enhancedThunderBreathing", true);

    private static final ForgeConfigSpec.ConfigValue<String> LOVE_PARTICLE_MODE = BUILDER
            .comment("How enhanced Love Breathing point effects are rendered",
                    "Valid values: lines, dust, energy",
                    "lines draws a thick, glowing pink-to-white curve through each point frame.",
                    "The dust and energy modes preserve the legacy particle rendering.",
                    "Default: lines")
            .define("loveParticleMode", "lines",
                    value -> value instanceof String
                            && Set.of("lines", "dust", "energy")
                                .contains(((String) value).toLowerCase(Locale.ROOT)));

    private static final ForgeConfigSpec.BooleanValue LEGACY_LOVE_USE_DUST_PARTICLES = BUILDER
            .comment("Legacy compatibility: when true and loveParticleMode is still lines, use dust particles")
            .define("loveUseDustParticles", false);

    // Black Sword Enhancement
    private static final ForgeConfigSpec.BooleanValue ENHANCED_BLACK_SWORD = BUILDER
            .comment("Enable enhanced Black Sword replacement",
                    "When true, automatically replaces base mod black sword with enhanced version:",
                    "  - kimetsunoyaiba:nichirinsword_black -> kimetsunoyaibamultiplayer:nichirinsword_black",
                    "",
                    "Enhanced features:",
                    "  - Uses enhanced Black Sword technique implementation",
                    "  - Improved particle effects and animations",
                    "",
                    "Default: true")
            .define("enhancedBlackSword", true);

    // Combustible Blood Enhancement
    private static final ForgeConfigSpec.BooleanValue ENHANCED_COMBUSTIBLE_BLOOD = BUILDER
            .comment("Enable enhanced Combustible Blood replacement",
                    "When true, automatically replaces base mod Nezuko Blood Demon Art with the enhanced version:",
                    "  - kimetsunoyaiba:blooddemonart_nezuko -> kimetsunoyaibamultiplayer:combustible_blood",
                    "",
                    "Enhanced features:",
                    "  - Uses the Combustible Blood technique implementation",
                    "  - Expanded Nezuko-inspired forms and effects",
                    "",
                    "Default: true")
            .define("enhancedCombustibleBlood", true);

    static {
        BUILDER.pop(); // enhanced_breathing

        BUILDER.comment("Beast Breathing Ninth Fang Configuration",
                        "Controls the segmented skin-textured arm used by Extending Bendy Slash")
               .push("ninth_fang_arm");

    }

    // Ninth Fang arm configuration
    private static final ForgeConfigSpec.IntValue NINTH_FANG_SEGMENT_COUNT = BUILDER
            .comment("Number of square arm segments", "Default: 4")
            .defineInRange("segmentCount", 4, 3, 8);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_WIDTH = BUILDER
            .comment("Arm tentacle width in blocks", "Default: 0.25")
            .defineInRange("width", 0.25, 0.1, 1.2);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_OFFSET_X = BUILDER
            .comment("Torso-relative right/left attachment offset", "Default: 0.2")
            .defineInRange("armOffsetX", 0.2, -2.0, 2.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_OFFSET_Y = BUILDER
            .comment("Torso-relative vertical attachment offset", "Default: -0.15")
            .defineInRange("armOffsetY", -0.15, -2.0, 2.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_OFFSET_Z = BUILDER
            .comment("Torso-relative forward attachment offset", "Default: 2.0")
            .defineInRange("armOffsetZ", 2.0, -2.0, 2.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_BEND = BUILDER
            .comment("Visual bend amount", "Default: 0.5")
            .defineInRange("bendAmount", 0.5, 0.0, 1.5);

    private static final ForgeConfigSpec.BooleanValue NINTH_FANG_RENDER_ARMOR_ARM = BUILDER
            .comment("Render the equipped chest armor's right arm on the Ninth Fang tentacle",
                    "Default: true")
            .define("renderArmorArm", true);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ARMOR_OFFSET_X = BUILDER
            .comment("Armor arm render offset on X", "Default: 0.0")
            .defineInRange("armorArmOffsetX", 0.0, -4.0, 4.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ARMOR_OFFSET_Y = BUILDER
            .comment("Armor arm render offset on Y", "Default: 0.0")
            .defineInRange("armorArmOffsetY", 0.0, -4.0, 4.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ARMOR_OFFSET_Z = BUILDER
            .comment("Armor arm render offset on Z", "Default: 0.0")
            .defineInRange("armorArmOffsetZ", 0.0, -4.0, 4.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ARMOR_SCALE = BUILDER
            .comment("Armor arm render scale", "Default: 1.0")
            .defineInRange("armorArmScale", 1.0, 0.1, 4.0);

    private static final ForgeConfigSpec.IntValue NINTH_FANG_RECOVERY_TICKS = BUILDER
            .comment("Ticks the arm remains dragging after the swing", "Default: 120")
            .defineInRange("recoveryTicks", 120, 20, 400);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_TRANSLATE_X = BUILDER
            .comment("Tip mainhand item local X translation in blocks", "Default: 0.0")
            .defineInRange("tipItemTranslateX", 0.0, -4.0, 4.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_TRANSLATE_Y = BUILDER
            .comment("Tip mainhand item local Y translation in blocks", "Default: 0.0")
            .defineInRange("tipItemTranslateY", 0.0, -4.0, 4.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_TRANSLATE_Z = BUILDER
            .comment("Tip mainhand item local Z translation in blocks", "Default: 0.0")
            .defineInRange("tipItemTranslateZ", 0.0, -4.0, 4.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_ROTATE_X = BUILDER
            .comment("Tip mainhand item local X rotation in degrees", "Default: 0.0")
            .defineInRange("tipItemRotateX", 0.0, -360.0, 360.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_ROTATE_Y = BUILDER
            .comment("Tip mainhand item local Y rotation in degrees", "Default: 180.0 flips the item")
            .defineInRange("tipItemRotateY", 180.0, -360.0, 360.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_ROTATE_Z = BUILDER
            .comment("Tip mainhand item local Z rotation in degrees", "Default: 0.0")
            .defineInRange("tipItemRotateZ", 0.0, -360.0, 360.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_SCALE_X = BUILDER
            .comment("Tip mainhand item local X scale", "Default: 1.0")
            .defineInRange("tipItemScaleX", 1.0, 0.01, 8.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_SCALE_Y = BUILDER
            .comment("Tip mainhand item local Y scale", "Default: 1.0")
            .defineInRange("tipItemScaleY", 1.0, 0.01, 8.0);

    private static final ForgeConfigSpec.DoubleValue NINTH_FANG_ITEM_SCALE_Z = BUILDER
            .comment("Tip mainhand item local Z scale", "Default: 1.0")
            .defineInRange("tipItemScaleZ", 1.0, 0.01, 8.0);

    static {
        BUILDER.pop(); // ninth_fang_arm

        // Love Breathing Whip Physics Settings
        BUILDER.comment("Love Breathing Whip Physics Configuration",
                       "Controls the visual and physics behavior of Mitsuri's whip sword")
               .push("love_whip_physics");
    }

    // Love Sword Configuration
    private static final ForgeConfigSpec.BooleanValue DISABLE_LOVE_M1_TRAIL_PARTICLES = BUILDER
            .comment("Whether or not to disable the love sword swing particles",
            "Default: false")
            .define("disableLoveM1TrailParticles", true);

    // Whip Segment Configuration
    private static final ForgeConfigSpec.IntValue WHIP_SEGMENT_COUNT = BUILDER
            .comment("Number of whip segments (higher = smoother but more expensive)",
                    "Default: 12")
            .defineInRange("segmentCount", 12, 4, 24);

    private static final ForgeConfigSpec.DoubleValue WHIP_SEGMENT_LENGTH = BUILDER
            .comment("Rest length of each whip segment in blocks",
                    "Default: 0.3")
            .defineInRange("segmentLength", 0.3, 0.1, 1.0);

    // Physics Parameters
    private static final ForgeConfigSpec.DoubleValue WHIP_STIFFNESS = BUILDER
            .comment("Spring stiffness (higher = stiffer, less floppy)",
                    "Default: 0.4")
            .defineInRange("stiffness", 0.4, 0.1, 1.0);

    private static final ForgeConfigSpec.DoubleValue WHIP_DAMPING = BUILDER
            .comment("Damping factor (higher = less bouncy)",
                    "Default: 0.85")
            .defineInRange("damping", 0.85, 0.5, 0.99);

    private static final ForgeConfigSpec.DoubleValue WHIP_GRAVITY = BUILDER
            .comment("Gravity effect on whip (blocks/tick²)",
                    "Default: 0.02")
            .defineInRange("gravity", 0.02, 0.0, 0.1);

    // Length Configuration
    private static final ForgeConfigSpec.DoubleValue WHIP_IDLE_LENGTH = BUILDER
            .comment("Whip length when idle (in blocks)",
                    "Default: 2.5")
            .defineInRange("idleLength", 2.5, 1.0, 5.0);

    private static final ForgeConfigSpec.DoubleValue WHIP_EXTENDED_LENGTH = BUILDER
            .comment("Whip length when fully extended during attacks (in blocks)",
                    "Default: 8.0")
            .defineInRange("extendedLength", 8.0, 3.0, 15.0);

    private static final ForgeConfigSpec.IntValue WHIP_EXTENSION_TICKS = BUILDER
            .comment("Ticks to transition between idle and extended length",
                    "Default: 10")
            .defineInRange("extensionTicks", 10, 1, 40);

    // Rendering Configuration
    private static final ForgeConfigSpec.IntValue WHIP_CURVE_RESOLUTION = BUILDER
            .comment("Number of interpolation samples along curve (higher = smoother)",
                    "Default: 24")
            .defineInRange("curveResolution", 24, 6, 64);

    private static final ForgeConfigSpec.DoubleValue WHIP_WIDTH = BUILDER
            .comment("Whip ribbon width",
                    "Default: 0.08")
            .defineInRange("width", 0.08, 0.02, 0.3);

    private static final ForgeConfigSpec.BooleanValue WHIP_EMISSIVE = BUILDER
            .comment("Enable emissive (glowing) rendering for whip",
                    "Default: true")
            .define("emissive", true);

    private static final ForgeConfigSpec.DoubleValue WHIP_EMISSIVE_BRIGHTNESS = BUILDER
            .comment("Emissive layer brightness (0.0 - 1.0)",
                    "Default: 0.9")
            .defineInRange("emissiveBrightness", 0.9, 0.0, 1.0);

    // Particle Configuration
    private static final ForgeConfigSpec.IntValue WHIP_PARTICLE_DENSITY = BUILDER
            .comment("Particle spawn density (particles per block of whip length per tick)",
                    "0 = disabled, higher = more particles",
                    "Default: 2")
            .defineInRange("particleDensity", 2, 0, 10);

    private static final ForgeConfigSpec.BooleanValue WHIP_PARTICLE_IDLE = BUILDER
            .comment("Spawn particles when whip is idle (not attacking)",
                    "Default: false")
            .define("particleIdle", false);

    // Animation Blending
    private static final ForgeConfigSpec.DoubleValue WHIP_KEYFRAME_BLEND = BUILDER
            .comment("Blend factor between keyframe animation and physics (0.0 = pure physics, 1.0 = pure keyframe)",
                    "Default: 0.7")
            .defineInRange("keyframeBlend", 0.7, 0.0, 1.0);

    static {
        BUILDER.pop(); // love_whip_physics
        // Note: enhanced_breathing category was already popped above before pushing love_whip_physics
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    // Public static fields for easy access
    public static boolean enhancedMistBreathing;
    public static boolean enhancedFlowerBreathing;
    public static boolean enhancedBeastBreathing = true;
    public static boolean enhancedLoveBreathing;
    public static boolean enhancedThunderBreathing;
    public static String loveParticleMode;
    public static boolean enhancedBlackSword;
    public static boolean enhancedCombustibleBlood;
    public static boolean disableLoveM1TrailParticles;

    // Ninth Fang arm settings
    public static int ninthFangSegmentCount;
    public static double ninthFangWidth;
    public static final double ninthFangAttackRange = 20.0D;
    public static double ninthFangOffsetX;
    public static double ninthFangOffsetY;
    public static double ninthFangOffsetZ;
    public static double ninthFangBend;
    public static boolean ninthFangRenderArmorArm;
    public static double ninthFangArmorOffsetX;
    public static double ninthFangArmorOffsetY;
    public static double ninthFangArmorOffsetZ;
    public static double ninthFangArmorScale;
    public static int ninthFangRecoveryTicks;
    public static double ninthFangItemTranslateX;
    public static double ninthFangItemTranslateY;
    public static double ninthFangItemTranslateZ;
    public static double ninthFangItemRotateX;
    public static double ninthFangItemRotateY;
    public static double ninthFangItemRotateZ;
    public static double ninthFangItemScaleX;
    public static double ninthFangItemScaleY;
    public static double ninthFangItemScaleZ;

    // Whip Physics Settings
    public static int whipSegmentCount;
    public static double whipSegmentLength;
    public static double whipStiffness;
    public static double whipDamping;
    public static double whipGravity;
    public static double whipIdleLength;
    public static double whipExtendedLength;
    public static int whipExtensionTicks;

    // Whip Rendering Settings
    public static int whipCurveResolution;
    public static double whipWidth;
    public static boolean whipEmissive;
    public static double whipEmissiveBrightness;

    // Whip Particle Settings
    public static int whipParticleDensity;
    public static boolean whipParticleIdle;

    // Animation Blending
    public static double whipKeyframeBlend;

    @SubscribeEvent
    public static void onLoad(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        enhancedMistBreathing = ENHANCED_MIST_BREATHING.get();
        enhancedFlowerBreathing = ENHANCED_FLOWER_BREATHING.get();
        enhancedBeastBreathing = ENHANCED_BEAST_BREATHING.get();
        enhancedLoveBreathing = ENHANCED_LOVE_BREATHING.get();
        enhancedThunderBreathing = ENHANCED_THUNDER_BREATHING.get();
        loveParticleMode = LOVE_PARTICLE_MODE.get().toLowerCase(Locale.ROOT);
        if ("lines".equals(loveParticleMode) && LEGACY_LOVE_USE_DUST_PARTICLES.get()) {
            loveParticleMode = "dust";
        }
        enhancedBlackSword = ENHANCED_BLACK_SWORD.get();
        enhancedCombustibleBlood = ENHANCED_COMBUSTIBLE_BLOOD.get();
        disableLoveM1TrailParticles = DISABLE_LOVE_M1_TRAIL_PARTICLES.get();

        ninthFangSegmentCount = NINTH_FANG_SEGMENT_COUNT.get();
        ninthFangWidth = NINTH_FANG_WIDTH.get();
        ninthFangOffsetX = NINTH_FANG_OFFSET_X.get();
        ninthFangOffsetY = NINTH_FANG_OFFSET_Y.get();
        ninthFangOffsetZ = NINTH_FANG_OFFSET_Z.get();
        ninthFangBend = NINTH_FANG_BEND.get();
        ninthFangRenderArmorArm = NINTH_FANG_RENDER_ARMOR_ARM.get();
        ninthFangArmorOffsetX = NINTH_FANG_ARMOR_OFFSET_X.get();
        ninthFangArmorOffsetY = NINTH_FANG_ARMOR_OFFSET_Y.get();
        ninthFangArmorOffsetZ = NINTH_FANG_ARMOR_OFFSET_Z.get();
        ninthFangArmorScale = NINTH_FANG_ARMOR_SCALE.get();
        ninthFangRecoveryTicks = NINTH_FANG_RECOVERY_TICKS.get();
        ninthFangItemTranslateX = NINTH_FANG_ITEM_TRANSLATE_X.get();
        ninthFangItemTranslateY = NINTH_FANG_ITEM_TRANSLATE_Y.get();
        ninthFangItemTranslateZ = NINTH_FANG_ITEM_TRANSLATE_Z.get();
        ninthFangItemRotateX = NINTH_FANG_ITEM_ROTATE_X.get();
        ninthFangItemRotateY = NINTH_FANG_ITEM_ROTATE_Y.get();
        ninthFangItemRotateZ = NINTH_FANG_ITEM_ROTATE_Z.get();
        ninthFangItemScaleX = NINTH_FANG_ITEM_SCALE_X.get();
        ninthFangItemScaleY = NINTH_FANG_ITEM_SCALE_Y.get();
        ninthFangItemScaleZ = NINTH_FANG_ITEM_SCALE_Z.get();

        // Load whip physics settings
        whipSegmentCount = WHIP_SEGMENT_COUNT.get();
        whipSegmentLength = WHIP_SEGMENT_LENGTH.get();
        whipStiffness = WHIP_STIFFNESS.get();
        whipDamping = WHIP_DAMPING.get();
        whipGravity = WHIP_GRAVITY.get();
        whipIdleLength = WHIP_IDLE_LENGTH.get();
        whipExtendedLength = WHIP_EXTENDED_LENGTH.get();
        whipExtensionTicks = WHIP_EXTENSION_TICKS.get();

        // Load whip rendering settings
        whipCurveResolution = WHIP_CURVE_RESOLUTION.get();
        whipWidth = WHIP_WIDTH.get();
        whipEmissive = WHIP_EMISSIVE.get();
        whipEmissiveBrightness = WHIP_EMISSIVE_BRIGHTNESS.get();

        // Load whip particle settings
        whipParticleDensity = WHIP_PARTICLE_DENSITY.get();
        whipParticleIdle = WHIP_PARTICLE_IDLE.get();

        // Load animation blending
        whipKeyframeBlend = WHIP_KEYFRAME_BLEND.get();

        Log.debug("[Enhanced Breathing Config] Loaded:");
        Log.debug("  - Enhanced Mist Breathing: " + enhancedMistBreathing);
        Log.debug("  - Enhanced Flower Breathing: " + enhancedFlowerBreathing);
        Log.debug("  - Enhanced Beast Breathing: " + enhancedBeastBreathing);
        Log.debug("  - Enhanced Love Breathing: " + enhancedLoveBreathing);
        Log.debug("  - Enhanced Thunder Breathing: " + enhancedThunderBreathing);
        Log.debug("  - Love Breathing point effect mode: " + loveParticleMode);
        Log.debug("  - Enhanced Black Sword: " + enhancedBlackSword);
        Log.debug("  - Enhanced Combustible Blood: " + enhancedCombustibleBlood);
        Log.debug("  - Disable Love/Kanroji M1 Trail Particles: " + disableLoveM1TrailParticles);
        Log.debug("  - Ninth Fang arm segments: " + ninthFangSegmentCount);
        Log.debug("  - Ninth Fang arm width: " + ninthFangWidth);
        Log.debug("  - Ninth Fang attack range: " + ninthFangAttackRange);
        Log.debug("  - Ninth Fang tip item rotation: "
            + ninthFangItemRotateX + ", " + ninthFangItemRotateY + ", " + ninthFangItemRotateZ);
        Log.debug("  - Whip Segments: " + whipSegmentCount);
        Log.debug("  - Whip Extended Length: " + whipExtendedLength);
    }
}
