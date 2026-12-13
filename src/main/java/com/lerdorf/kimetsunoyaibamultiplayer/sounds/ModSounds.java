package com.lerdorf.kimetsunoyaibamultiplayer.sounds;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, KimetsunoyaibaMultiplayer.MODID);

    // Crow sounds
    public static final RegistryObject<SoundEvent> CROW1 = registerSoundEvent("crow1");
    public static final RegistryObject<SoundEvent> CROW2 = registerSoundEvent("crow2");
    public static final RegistryObject<SoundEvent> CROW3 = registerSoundEvent("crow3");

    // Mugen door sound
    public static final RegistryObject<SoundEvent> DEMON_SLAYER_DOOR_OPEN = registerSoundEvent("demon_slayer_door_open");

    // Music discs
    public static final RegistryObject<SoundEvent> DISC_TANJIRO_VS_ENMU = registerSoundEvent("disc_tanjiro_vs_enmu");

    // Kyogai's drum abilities
    public static final RegistryObject<SoundEvent> DRUM_LEFT_SHOULDER = registerSoundEvent("drum_left_shoulder");
    public static final RegistryObject<SoundEvent> DRUM_RIGHT_SHOULDER = registerSoundEvent("drum_right_shoulder");
    public static final RegistryObject<SoundEvent> DRUM_LEFT_LEG = registerSoundEvent("drum_left_leg");
    public static final RegistryObject<SoundEvent> DRUM_RIGHT_LEG = registerSoundEvent("drum_right_leg");
    public static final RegistryObject<SoundEvent> DRUM_NAVEL = registerSoundEvent("drum_navel");
    public static final RegistryObject<SoundEvent> DRUM_BACK = registerSoundEvent("drum_back");

    // Love Breathing form effects
    public static final RegistryObject<SoundEvent> LOVE_LAUNCH = registerSoundEvent("love_launch");
    public static final RegistryObject<SoundEvent> LOVE_TORNADO_WIND = registerSoundEvent("love_tornado_wind");
    public static final RegistryObject<SoundEvent> LOVE_TORNADO_ZOOM = registerSoundEvent("love_tornado_zoom");
    public static final RegistryObject<SoundEvent> LOVE_LANDS = registerSoundEvent("love_lands");
    public static final RegistryObject<SoundEvent> LOVE_HIT_SPARKLES = registerSoundEvent("love_hit_sparkles");
    public static final RegistryObject<SoundEvent> LOVE_CATS_AND_CUTS = registerSoundEvent("love_cats_and_cuts");
    public static final RegistryObject<SoundEvent> LOVE_BIG_SLASH_MEOW = registerSoundEvent("love_big_slash_meow");

    // Thunder Breathing form effects. Audio files can be supplied separately.
    public static final RegistryObject<SoundEvent> THUNDER_CHARGEUP = registerSoundEvent("thunder_chargeup");
    public static final RegistryObject<SoundEvent> THUNDER_CHARGEUP_SIXFOLD =
        registerSoundEvent("thunder_chargeup_sixfold");
    public static final RegistryObject<SoundEvent> THUNDER_CHARGEUP_EIGHTFOLD =
        registerSoundEvent("thunder_chargeup_eightfold");
    public static final RegistryObject<SoundEvent> THUNDER_CHARGEUP_GODSPEED =
        registerSoundEvent("thunder_chargeup_godspeed");
    public static final RegistryObject<SoundEvent> THUNDERCLAP = registerSoundEvent("thunderclap");
    public static final RegistryObject<SoundEvent> THUNDER_GODSPEED = registerSoundEvent("thunder_godspeed");
    public static final RegistryObject<SoundEvent> KAIGAKU_EFFECT = registerSoundEvent("kaigaku_effect");
    public static final RegistryObject<SoundEvent> RICE_SPIRIT_DASH = registerSoundEvent("rice_spirit_dash");
    public static final RegistryObject<SoundEvent> RICE_SPIRIT_SLASH = registerSoundEvent("rice_spirit_slash");
    public static final RegistryObject<SoundEvent> RICE_SPIRIT_ELECTRIC_DAMAGE =
        registerSoundEvent("rice_spirit_electric_damage");
    public static final RegistryObject<SoundEvent> RICE_SPIRIT_KNOCKBACK =
        registerSoundEvent("rice_spirit_knockback");
    public static final RegistryObject<SoundEvent> THUNDER_SWARM_DASH =
        registerSoundEvent("thunder_swarm_dash");
    public static final RegistryObject<SoundEvent> THUNDER_SWARM_AFTER_IMAGE_SWARM =
        registerSoundEvent("thunder_swarm_after_image_swarm");
    public static final RegistryObject<SoundEvent> DISTANT_THUNDER_BLINDING_SLASHES =
        registerSoundEvent("distant_thunder_blinding_slashes");
    public static final RegistryObject<SoundEvent> DISTANT_THUNDER_DASH =
        registerSoundEvent("distant_thunder_dash");
    public static final RegistryObject<SoundEvent> DISTANT_THUNDER_SLASH =
        registerSoundEvent("distant_thunder_slash");
    public static final RegistryObject<SoundEvent> DISTANT_THUNDER_SLASH_MISS =
        registerSoundEvent("distant_thunder_slash_miss");
    public static final RegistryObject<SoundEvent> DISTANT_THUNDER_SLASH_HIT =
        registerSoundEvent("distant_thunder_slash_hit");
    public static final RegistryObject<SoundEvent> HEAT_LIGHTNING_CHARGING =
        registerSoundEvent("heat_lightning_charging");
    public static final RegistryObject<SoundEvent> HEAT_LIGHTNING_TAKEOFF =
        registerSoundEvent("heat_lightning_takeoff");
    public static final RegistryObject<SoundEvent> HEAT_LIGHTNING_HEAT_SLASH =
        registerSoundEvent("heat_lightning_heat_slash");
    public static final RegistryObject<SoundEvent> HEAT_LIGHTNING_BURNING_PAIN =
        registerSoundEvent("heat_lightning_burning_pain");
    public static final RegistryObject<SoundEvent> HEAT_LIGHTNING_PARALYZING_DAMAGE =
        registerSoundEvent("heat_lightning_paralyzing_damage");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_CHARGING =
        registerSoundEvent("rumble_and_flash_charging");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_TAKEOFF =
        registerSoundEvent("rumble_and_flash_takeoff");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_DARK_CLOUD =
        registerSoundEvent("rumble_and_flash_dark_cloud");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_DASH =
        registerSoundEvent("rumble_and_flash_dash");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_STRONG_SLASH =
        registerSoundEvent("rumble_and_flash_strong_slash");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_SLASH_MISS =
        registerSoundEvent("rumble_and_flash_slash_miss");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_SLASH_HIT =
        registerSoundEvent("rumble_and_flash_slash_hit");
    public static final RegistryObject<SoundEvent> RUMBLE_AND_FLASH_LEFTOVER_LIGHTNING =
        registerSoundEvent("rumble_and_flash_leftover_lightning");
    public static final RegistryObject<SoundEvent> THUNDER_GOD_CHARGING =
        registerSoundEvent("thunder_god_charging");
    public static final RegistryObject<SoundEvent> THUNDER_GOD_ULTIMATE_SLASH =
        registerSoundEvent("thunder_god_ultimate_slash");
    public static final RegistryObject<SoundEvent> FLAMING_THUNDER_GOD_CHARGEUP =
        registerSoundEvent("flaming_thunder_god_chargeup");
    public static final RegistryObject<SoundEvent> FLAMING_THUNDER_GOD_DRAGON_SLASH =
        registerSoundEvent("flaming_thunder_god_dragon_slash");

    // Spider family Blood Demon Art effects
    public static final RegistryObject<SoundEvent> CONTORTING_THREADS = registerSoundEvent("contorting_threads");
    public static final RegistryObject<SoundEvent> SILK_BARRAGE = registerSoundEvent("silk_barrage");
    public static final RegistryObject<SoundEvent> WEB_SNATCH = registerSoundEvent("web_snatch");
    public static final RegistryObject<SoundEvent> WEB_SNATCH_HIT = registerSoundEvent("web_snatch_hit");
    public static final RegistryObject<SoundEvent> CUTTING_THREAD_CAGE = registerSoundEvent("cutting_thread_cage");
    public static final RegistryObject<SoundEvent> CUTTING_THREAD_ROTATION = registerSoundEvent("cutting_thread_rotation");
    public static final RegistryObject<SoundEvent> DICING_WEB_WALL = registerSoundEvent("dicing_web_wall");
    public static final RegistryObject<SoundEvent> THWIP = registerSoundEvent("thwip");
    public static final RegistryObject<SoundEvent> THREAD_HIT = registerSoundEvent("thread_hit");
    public static final RegistryObject<SoundEvent> HEAVY_THREAD_HIT = registerSoundEvent("heavy_thread_hit");
    public static final RegistryObject<SoundEvent> MURDEROUS_EYE_BASKET = registerSoundEvent("murderous_eye_basket");
    public static final RegistryObject<SoundEvent> RUI_DECAPITATE_SELF = registerSoundEvent("rui_decapitate_self");
    public static final RegistryObject<SoundEvent> HEAD_LAND = registerSoundEvent("head_land");
    public static final RegistryObject<SoundEvent> SILK_SPRAY = registerSoundEvent("silk_spray");
    public static final RegistryObject<SoundEvent> DISSOLUTION_COCOON_LAUNCH =
        registerSoundEvent("dissolution_cocoon_launch");
    public static final RegistryObject<SoundEvent> DISSOLUTION_COCOON_WRAP =
        registerSoundEvent("dissolution_cocoon_wrap");
    public static final RegistryObject<SoundEvent> DISSOLUTION_COCOON_BREAK =
        registerSoundEvent("dissolution_cocoon_break");
    public static final RegistryObject<SoundEvent> SILK_ACID_SPRAY = registerSoundEvent("silk_acid_spray");
    public static final RegistryObject<SoundEvent> SPIDER_PUPPET = registerSoundEvent("spider_puppet");
    public static final RegistryObject<SoundEvent> WEB_TRAVERSAL = registerSoundEvent("web_traversal");

    // Enhanced Beast Breathing form effects
    public static final RegistryObject<SoundEvent> BEAST_PIERCE_MISS =
        registerSoundEvent("beast_pierce_miss");
    public static final RegistryObject<SoundEvent> BEAST_PIERCE_DUAL_MISS =
        registerSoundEvent("beast_pierce_dual_miss");
    public static final RegistryObject<SoundEvent> BEAST_PIERCE_HIT =
        registerSoundEvent("beast_pierce_hit");
    public static final RegistryObject<SoundEvent> BEAST_PIERCE_DUAL_HIT =
        registerSoundEvent("beast_pierce_dual_hit");
    public static final RegistryObject<SoundEvent> BEAST_DASH =
        registerSoundEvent("beast_dash");
    public static final RegistryObject<SoundEvent> BEAST_SLICE_MISS =
        registerSoundEvent("beast_slice_miss");
    public static final RegistryObject<SoundEvent> BEAST_SLICE_DUAL_MISS =
        registerSoundEvent("beast_slice_dual_miss");
    public static final RegistryObject<SoundEvent> BEAST_SLICE_HIT =
        registerSoundEvent("beast_slice_hit");
    public static final RegistryObject<SoundEvent> BEAST_SLICE_DUAL_HIT =
        registerSoundEvent("beast_slice_dual_hit");
    public static final RegistryObject<SoundEvent> BEAST_DEVOUR_MISS =
        registerSoundEvent("beast_devour_miss");
    public static final RegistryObject<SoundEvent> BEAST_DEVOUR_DUAL_MISS =
        registerSoundEvent("beast_devour_dual_miss");
    public static final RegistryObject<SoundEvent> BEAST_DEVOUR_HIT =
        registerSoundEvent("beast_devour_hit");
    public static final RegistryObject<SoundEvent> BEAST_DEVOUR_DUAL_HIT =
        registerSoundEvent("beast_devour_dual_hit");
    public static final RegistryObject<SoundEvent> BEAST_DICE_MISS =
        registerSoundEvent("beast_dice_miss");
    public static final RegistryObject<SoundEvent> BEAST_DICE_DUAL_MISS =
        registerSoundEvent("beast_dice_dual_miss");
    public static final RegistryObject<SoundEvent> BEAST_DICE_HIT =
        registerSoundEvent("beast_dice_hit");
    public static final RegistryObject<SoundEvent> BEAST_DICE_DUAL_HIT =
        registerSoundEvent("beast_dice_dual_hit");
    public static final RegistryObject<SoundEvent> BEAST_CRAZY_CUTTING =
        registerSoundEvent("beast_crazy_cutting");
    public static final RegistryObject<SoundEvent> BEAST_CUT_HIT =
        registerSoundEvent("beast_cut_hit");
    public static final RegistryObject<SoundEvent> PALISADE_STRIKE =
        registerSoundEvent("palisade_strike");
    public static final RegistryObject<SoundEvent> PALISADE_STRIKE_HIT =
        registerSoundEvent("palisade_strike_hit");
    public static final RegistryObject<SoundEvent> PALISADE_SAWING =
        registerSoundEvent("palisade_sawing");
    public static final RegistryObject<SoundEvent> PALISADE_FINAL_SLASH =
        registerSoundEvent("palisade_final_slash");
    public static final RegistryObject<SoundEvent> SPATIAL_AWARENESS =
        registerSoundEvent("spatial_awareness");
    public static final RegistryObject<SoundEvent> BEAST_TAKE_OFF =
        registerSoundEvent("beast_take_off");
    public static final RegistryObject<SoundEvent> BEAST_DISLOCATING =
        registerSoundEvent("beast_dislocating");
    public static final RegistryObject<SoundEvent> BEAST_NINE_HIT =
        registerSoundEvent("beast_nine_hit");
    public static final RegistryObject<SoundEvent> BEAST_NINE_MISS =
        registerSoundEvent("beast_nine_miss");
    public static final RegistryObject<SoundEvent> BEAST_WHIRLING_BLADE_SINGLE =
        registerSoundEvent("beast_whirling_blade_single");
    public static final RegistryObject<SoundEvent> BEAST_WHIRLING_BLADE_DOUBLE =
        registerSoundEvent("beast_whirling_blade_double");
    public static final RegistryObject<SoundEvent> BEAST_WHIRLING_HIT =
        registerSoundEvent("beast_whirling_hit");
    public static final RegistryObject<SoundEvent> BEAST_BLADE_CATCH =
        registerSoundEvent("beast_blade_catch");
    public static final RegistryObject<SoundEvent> BLADE_FLYING =
        registerSoundEvent("blade_flying");

    private static RegistryObject<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
