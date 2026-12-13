package com.lerdorf.kimetsunoyaibamultiplayer.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Injury persistence and gameplay penalty settings.
 *
 * The config is registered separately as injuries.toml.
 */
public final class InjuryConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    static {
        BUILDER.comment("Injuries").push("injuries");
    }

    public static final ForgeConfigSpec.BooleanValue PERSISTENT_INJURIES =
        BUILDER.comment("Keep injuries after an ability's temporary injury period ends.")
            .define("persistent-injuries", false);

    public static final ForgeConfigSpec.BooleanValue ENABLE_INJURY_PENALTIES =
        BUILDER.comment("Apply movement, combat, jumping, crawling, and equipment penalties from bone injuries.")
            .define("enable-injury-penalties", true);

    public static final ForgeConfigSpec.BooleanValue ENABLE_INJURY_VISUAL_EFFECTS =
        BUILDER.comment("Show particles, sounds, screen tint, and screen shake caused by injury penalties.")
            .define("enable-injury-visual-effects", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();
    public static boolean persistentInjuries = false;
    public static boolean enableInjuryPenalties = true;
    public static boolean enableInjuryVisualEffects = true;

    private InjuryConfig() {
    }

    public static boolean isPersistentInjuriesEnabled() {
        persistentInjuries = PERSISTENT_INJURIES.get();
        return persistentInjuries;
    }

    public static boolean setPersistentInjuries(boolean enabled) {
        PERSISTENT_INJURIES.set(enabled);
        PERSISTENT_INJURIES.save();
        SPEC.save();
        return isPersistentInjuriesEnabled();
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            persistentInjuries = PERSISTENT_INJURIES.get();
            enableInjuryPenalties = ENABLE_INJURY_PENALTIES.get();
            enableInjuryVisualEffects = ENABLE_INJURY_VISUAL_EFFECTS.get();
        }
    }
}
