package com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts;

import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtForm;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtTechnique;
import com.lerdorf.kimetsunoyaibamultiplayer.api.KnYAPI;
import com.lerdorf.kimetsunoyaibamultiplayer.api.SwordRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.AbilityScheduler;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.AnimationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.GuardStateHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.KnYEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.MovementHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.capability.IBiokinesesArmData;
import com.lerdorf.kimetsunoyaibamultiplayer.compat.MinecraftComesAliveCompat;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BloodTornadoEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BloodTornadoSpawner;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BloodLanceEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BallOfGenocideEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BoneWhipEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BreathingSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.AbstractDemonEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.FleshVineEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities;
import com.lerdorf.kimetsunoyaibamultiplayer.events.DemonEyesSyncHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.events.DemonTransformationHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.events.BleedingHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.GravityDirectionHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.KNYGravity;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.AnimationSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BrambleSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BiokinesesAuraSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BiokinesesEmergencySyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.MobSwordSlashPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.ThunderLightningSparkSyncPacket;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.EnhancedLoveForms;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.ModParticles;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Muzan's Biokineses blood demon art. */
public final class Biokineses {
    public static final String ART_ID = "biokineses";
    public static final int FORM_BLACK_BLOOD_BRAMBLES = 3900;
    public static final int FORM_MERCILESS_PUNISHMENT = 3904;
    public static final int FORM_ULTIMATE_AUTHORITY = 3905;
    public static final int FORM_BLACK_BLOOD_DESCENDENCE = 3906;
    public static final int FORM_FORCED_TRANSITION = 3907;
    public static final int FORM_SHOCKWAVE_ENERGY_BLAST = 3908;
    public static final int FORM_BLADES_OF_DISASTER = 3909;
    public static final int FORM_VENGEFUL_ABYSS_FISSURE = 3910;
    public static final int FORM_BLOOD_KINGS_MASSACRE = 3911;
    public static final int FORM_DEMON_KINGS_WRATH = 3912;
    public static final int FORM_DEMON_KINGS_BLOOD_DANCE = 3913;
    public static final int FORM_ABHORRENT_GALAXY = 3914;
    public static final int FORM_TITANIC_GLOBE = 3915;

    private static final int CHARGE_TICKS = 18;
    private static final int ARM_TOGGLE_COOLDOWN_TICKS = 20;
    private static final String ARM_TOGGLE_COOLDOWN_UNTIL_TAG = "BiokinesesArmToggleCooldownUntil";
    private static final int BRAMBLE_END_TICK = 60;
    private static final int SEQUENCE_END_TICK = 61;
    private static final int BRAMBLE_COUNT = 5;
    private static final double BRAMBLE_RANGE_STEP = 6.0D;
    private static final double BRAMBLE_MAX_RANGE = 60.0D;
    private static final double BRAMBLE_CONE_RADIUS_RATIO = 1.0D / 3.0D;
    private static final double BRAMBLE_RAYCAST_RANGE = 60.0D;
    private static final double BRAMBLE_START_FORWARD_OFFSET = 0.45D;
    private static final double BRAMBLE_START_LEFT_OFFSET = 0.3D;
    private static final double BRAMBLE_START_DOWN_OFFSET = 0.25D;
    private static final double BRAMBLE_START_OFFSET = 0.1D;
    private static final float BRAMBLE_MIN_WIDTH = 0.05F;
    private static final float BRAMBLE_MAX_WIDTH = 0.1F;
    private static final float BRAMBLE_DAMAGE = 4.0F;
    private static final int BRAMBLE_LIFETIME = BRAMBLE_END_TICK - CHARGE_TICKS + 2;
    private static final int CHARGE_RING_COUNT = 5;
    private static final int CHARGE_RING_PARTICLES = 8;
    private static final double CHARGE_RING_RADIUS = 0.3D;
    private static final double CHARGE_COLUMN_HEIGHT = 0.8D;
    private static final float CLAW_DAMAGE = 14.0F;
    private static final int CLAW_GUARD_TICKS = 10;
    private static final double CLAW_AOE_SIZE = 5.0D;
    private static final int MERCILESS_END_TICK = 21;
    private static final int MERCILESS_EXPLOSION_TICKS = 20;
    private static final int MERCILESS_EXPLOSION_VINE_COUNT = 6;
    private static final int MERCILESS_EXPLOSION_VINE_POINTS = 32;
    private static final int MERCILESS_EXPLOSION_VINE_HEIGHT_TICKS = 15;
    private static final double MERCILESS_EXPLOSION_VINE_ROTATIONS_MIN = 2.25D;
    private static final double MERCILESS_EXPLOSION_VINE_ROTATIONS_MAX = 3.0D;
    private static final double MERCILESS_EXPLOSION_RADIUS = 20.0D;
    private static final double MERCILESS_EXPLOSION_CONE_HEIGHT = 16.0D;
    private static final double MERCILESS_EXPLOSION_CONE_TOP_RADIUS = 12.0D;
    private static final double MERCILESS_EXPLOSION_VINE_DIAMETER = 0.32D;
    private static final float MERCILESS_EXPLOSION_VINE_DAMAGE = 8.0F;
    private static final double MERCILESS_EXPLOSION_LAUNCH_UPWARD = 1.15D;
    private static final double MERCILESS_EXPLOSION_LAUNCH_TANGENTIAL = 1.0D;
    private static final int ULTIMATE_CHARGE_END_TICK = 15;
    private static final int ULTIMATE_SLAM_TICK = 17;
    private static final int ULTIMATE_CANCEL_TICK = 57;
    private static final int ULTIMATE_SEQUENCE_END_TICK = 62;
    private static final int ULTIMATE_CHARGE_VINE_END_TICK = 19;
    private static final int ULTIMATE_CHARGE_VINE_LIFETIME = ULTIMATE_CHARGE_VINE_END_TICK + 1;
    private static final int ULTIMATE_SURGE_COUNT = 5;
    private static final double ULTIMATE_HOVER_HEIGHT = 3.0D;
    private static final double ULTIMATE_CHARGE_START_BELOW = 1.0D;
    private static final double ULTIMATE_CHARGE_END_ABOVE = 2.0D;
    private static final double ULTIMATE_SURGE_SPACING = 3.0D;
    private static final double ULTIMATE_SURGE_HALF_WIDTH = 6.0D;
    private static final double ULTIMATE_SURGE_START_BELOW_GROUND = 1.0D;
    private static final int DESCENDENCE_CHARGE_END_TICK = 20;
    private static final int DESCENDENCE_IMPACT_TICK = 25;
    private static final int DESCENDENCE_CLEANUP_TICK = 56;
    private static final int DESCENDENCE_BRAMBLE_LIFETIME = 30;
    private static final int DESCENDENCE_BRAMBLE_COUNT = 10;
    private static final double DESCENDENCE_HOVER_HEIGHT = 20.0D;
    private static final double DESCENDENCE_BACKWARD_DISTANCE = 10.0D;
    private static final double DESCENDENCE_TARGET_RANGE = 40.0D;
    private static final double DESCENDENCE_FALLBACK_RAYCAST = 80.0D;
    private static final double DESCENDENCE_IMPACT_RADIUS = 6.0D;
    private static final float DESCENDENCE_IMPACT_DAMAGE = 14.0F;
    private static final float DESCENDENCE_BRAMBLE_DAMAGE = 6.0F;
    private static final double DESCENDENCE_KNOCKBACK = 1.35D;
    private static final double DESCENDENCE_BRAMBLE_HEIGHT = 30.0D;
    private static final double DESCENDENCE_BRAMBLE_HORIZONTAL_OFFSET = 6.0D;
    private static final double DESCENDENCE_BRAMBLE_ARC = 3.0D;
    private static final float DESCENDENCE_BRAMBLE_WIDTH = 0.12F;
    private static final double DESCENDENCE_BRAMBLE_START_SPREAD = 6.0D;
    private static final int FORCED_TRANSITION_END_TICK = 50;
    private static final int FORCED_TRANSITION_RESET_TICKS = 3;
    private static final int FORCED_TRANSITION_LATCH_TICKS = 20;
    private static final int FORCED_TRANSITION_DAMAGE_INTERVAL = 10;
    private static final float FORCED_TRANSITION_DAMAGE = 30.0F;
    private static final int FORCED_TRANSITION_DEBUFF_TICKS = 200;
    private static final double FORCED_TRANSITION_RANGE = 80.0D;
    private static final double FORCED_TRANSITION_VINE_SPEED = 3.0D;
    private static final double FORCED_TRANSITION_VINE_WIDTH = 0.75D;
    private static final double FORCED_TRANSITION_SLITHER_AMPLITUDE = 0.9D;
    private static final double FORCED_TRANSITION_ARM_STEM_LENGTH = 0.9D;
    private static final int FORCED_TRANSITION_PATH_SEGMENTS = 14;
    private static final int FISSURE_EXTENSION_END_TICK = 10;
    private static final int FISSURE_SUCTION_END_TICK = 40;
    private static final int FISSURE_STRIKE_TICK = 41;
    private static final int FISSURE_SURGE_END_TICK = 61;
    private static final int FISSURE_RETRACTION_END_TICK = 72;
    private static final int FISSURE_CLEANUP_TICK = 72;
    private static final int FISSURE_SEQUENCE_END_TICK = 73;
    private static final int FISSURE_MOUTH_COUNT = 20;
    private static final int FISSURE_SURGE_MOUTH_SOUND_INTERVAL = 4;
    private static final int FISSURE_INHALE_PARTICLE_LIFETIME = 10;
    private static final int FISSURE_INHALE_RANDOM_DELAY = 5;
    private static final int FISSURE_SPARK_COUNT = 10;
    private static final double FISSURE_RANGE = 60.0D;
    private static final double FISSURE_MOUTH_RADIUS = 20.0D;
    private static final double FISSURE_PATH_RADIUS = 5.0D;
    private static final float FISSURE_DAMAGE = 12.0F;
    private static final int FISSURE_EFFECT_TICKS = 100;
    private static final double FISSURE_TENTACLE_SWING = 4.0D;
    private static final double FISSURE_TENTACLE_PHASE_STEP = Math.PI / 3.0D;
    private static final double FISSURE_TENTACLE_DELAY = 0.45D;
    private static final int ACTION_ANIMATION_LAYER = 3000;
    private static final int SHOCKWAVE_CHARGE_END_TICK = 12;
    private static final int SHOCKWAVE_BLAST_END_TICK = 26;
    private static final int SHOCKWAVE_CLEANUP_TICK = 30;
    private static final int SHOCKWAVE_TARGET_EFFECT_TICKS = 100;
    private static final int SHOCKWAVE_TARGET_SPARK_TICKS = 10;
    private static final int SHOCKWAVE_CHARGE_VINE_COUNT = 3;
    private static final int SHOCKWAVE_CHARGE_VINE_ARC_POINTS = 24;
    private static final int SHOCKWAVE_BLAST_SPARK_COUNT = 10;
    private static final int SHOCKWAVE_FLASH_PARTICLE_COUNT = 48;
    private static final double SHOCKWAVE_CHARGE_START_RADIUS = 4.0D;
    private static final double SHOCKWAVE_CHARGE_VINE_ARC = Math.PI * 1.5D;
    private static final double SHOCKWAVE_MAX_RADIUS = 50.0D;
    private static final float SHOCKWAVE_SPARK_WIDTH = 0.8F;
    private static final float SHOCKWAVE_DAMAGE = 24.0F;
    private static final int BLADES_CLEANUP_TICK = 30;
    private static final int BLADES_WHIP_END_TICK = 8;
    private static final double BLADES_WHIP_START_ANGLE = Math.toRadians(45.0D);
    private static final double BLADES_WHIP_SWEEP_ANGLE = Math.toRadians(90.0D);
    private static final double BLADES_WHIP_ARC = 8.0D;
    private static final double BLADES_MAX_HORIZONTAL_SPEED = 0.08D;
    private static final int BLADES_ROTATION_RELEASE_TICK = 15;
    private static final float BLADES_DAMAGE = 10.0F;
    private static final int MASSACRE_CLEANUP_TICK = 88;
    private static final int MASSACRE_RETRACTION_TICK = 72;
    private static final int MASSACRE_STOMP_TICK = 41;
    private static final int MASSACRE_AURA_START_TICK = 13;
    private static final int MASSACRE_AURA_GROW_TICKS = 10;
    private static final int MASSACRE_AURA_POST_CLEANUP_TICKS = 30;
    private static final int MASSACRE_AURA_FADE_TICKS = 20;
    private static final int MASSACRE_AURA_END_TICK = MASSACRE_CLEANUP_TICK
        + MASSACRE_AURA_POST_CLEANUP_TICKS + MASSACRE_AURA_FADE_TICKS;
    private static final float MASSACRE_DAMAGE = 12.0F;
    private static final double MASSACRE_AURA_RADIUS = 25.0D;
    private static final double MASSACRE_CRACKED_AURA_RADIUS = 30.0D;
    private static final float MASSACRE_AURA_OPACITY = 1.0F;
    private static final double MASSACRE_AURA_MAX_DEPTH = 10.0D;
    private static final double MASSACRE_AURA_UP_OFFSET = 2.0D;
    private static final double MASSACRE_TENTACLE_DELAY = 0.6D;
    private static final double MASSACRE_TENTACLE_SPEED = 0.31D;
    private static final double MASSACRE_WHIP_SPEED_MULTIPLIER = 2.0D;
    private static final double MASSACRE_BONE_WHIP_DIAMETER =
        BoneWhipEntity.DEFAULT_DIAMETER * 0.7D;
    private static final String[] MASSACRE_REPEAT_ANIMATIONS = {
        "heel_drop",
        "sword_to_upper",
        "sword_to_left",
        "sword_to_right",
        "summon",
        "left_sword_to_left",
        "left_sword_to_right"
    };
    private static final int WRATH_CLEANUP_TICK = 83;
    private static final int WRATH_CHARGE_END_TICK = 15;
    private static final int WRATH_WHIP_START_TICK = 16;
    private static final int WRATH_WHIP_END_TICK = 66;
    private static final int WRATH_RETRACTION_START_TICK = 67;
    private static final int WRATH_RETRACTION_END_TICK = 82;
    private static final int WRATH_SHOCKWAVE_TICK = 56;
    private static final double WRATH_RADIUS = 25.0D;
    private static final float WRATH_DAMAGE = 16.0F;
    private static final double WRATH_RED_AURA_RADIUS = 10.0D;
    private static final double WRATH_DARK_AURA_RADIUS = 12.0D;
    private static final float WRATH_EXPLOSION_POWER = 3.0F;
    private static final String[] WRATH_REPEAT_ANIMATIONS = {
        "sword_to_left",
        "left_sword_to_left",
        "sword_to_right",
        "left_sword_to_right"
    };
    private static final int BLOOD_DANCE_TARGET_TICK = 15;
    private static final int BLOOD_DANCE_DANCE_END_TICK = 76;
    private static final int BLOOD_DANCE_RETRACTION_END_TICK = 87;
    private static final int BLOOD_DANCE_CLEANUP_TICK = 88;
    private static final int BLOOD_DANCE_END_ANIMATION_TICKS = 10;
    private static final float BLOOD_DANCE_DAMAGE = 14.0F;
    private static final double BLOOD_DANCE_FORMATION_RADIUS = 25.0D;
    private static final double BLOOD_DANCE_STAGE_RADIUS = 8.0D;
    private static final int BLOOD_DANCE_MAX_APPENDAGES =
        IBiokinesesArmData.ARM_COUNT + 9;
    private static final int ABHORRENT_CHARGE_END_TICK = 15;
    private static final int ABHORRENT_DANCE_END_TICK = 85;
    private static final int ABHORRENT_RETRACTION_END_TICK = 96;
    private static final int ABHORRENT_CLEANUP_TICK = 97;
    private static final int ABHORRENT_TORNADO_LIFETIME =
        ABHORRENT_CLEANUP_TICK - ABHORRENT_CHARGE_END_TICK + 4;
    private static final float ABHORRENT_DAMAGE = 12.0F;
    private static final int ABHORRENT_MOUTH_COUNT = 8;
    private static final double ABHORRENT_CORE_RADIUS = 2.0D;
    private static final double ABHORRENT_VINE_RADIUS = 25.0D;
    private static final double ABHORRENT_VINE_ROTATION_SPEED = 0.12D;
    private static final double ABHORRENT_VINE_DIAMETER = FleshVineEntity.DEFAULT_DIAMETER * 2.0D;
    private static final double ABHORRENT_LEVITATION_MAX_HEIGHT = 10.0D;
    private static final int BIOKINESES_EMERGENCY_EXPLODE_TICKS = 30;
    private static final int BIOKINESES_EMERGENCY_EXPLODED_TICKS = 160;
    private static final int BIOKINESES_EMERGENCY_REFORM_TICKS = 30;
    private static final int BIOKINESES_EMERGENCY_REFORM_START =
        BIOKINESES_EMERGENCY_EXPLODE_TICKS + BIOKINESES_EMERGENCY_EXPLODED_TICKS;
    private static final int BIOKINESES_EMERGENCY_END_TICK =
        BIOKINESES_EMERGENCY_REFORM_START + BIOKINESES_EMERGENCY_REFORM_TICKS - 1;
    private static final String BIOKINESES_EMERGENCY_ACTIVE_TAG =
        "BiokinesesEmergencyActive";
    private static final String BIOKINESES_EMERGENCY_START_TAG =
        "BiokinesesEmergencyStartTick";
    private static final String BIOKINESES_EMERGENCY_PREVIOUS_NO_GRAVITY_TAG =
        "BiokinesesEmergencyPreviousNoGravity";
    private static final String BIOKINESES_EMERGENCY_PREVIOUS_RESISTANCE_TAG =
        "BiokinesesEmergencyPreviousResistance";
    private static final String BIOKINESES_EMERGENCY_FLIGHT_FORWARD_TAG =
        "BiokinesesEmergencyFlightForward";
    private static final String BIOKINESES_EMERGENCY_FLIGHT_STRAFE_TAG =
        "BiokinesesEmergencyFlightStrafe";
    private static final String BIOKINESES_EMERGENCY_FLIGHT_JUMPING_TAG =
        "BiokinesesEmergencyFlightJumping";
    private static final String BIOKINESES_EMERGENCY_FLIGHT_DESCENDING_TAG =
        "BiokinesesEmergencyFlightDescending";
    private static final String BIOKINESES_EMERGENCY_FLIGHT_INPUT_TICK_TAG =
        "BiokinesesEmergencyFlightInputTick";
    private static final double BIOKINESES_EMERGENCY_FLIGHT_SPEED = 0.9D;
    private static final long BIOKINESES_EMERGENCY_FLIGHT_INPUT_TIMEOUT = 4L;
    private static final int BIOKINESES_EMERGENCY_RESISTANCE_AMPLIFIER = 9;
    /*
     * These counts mirror the currently shipped biped_shredded.geo.json:
     * head/torso have 136 fragments and each limb has 112.
     */
    private static final int BIOKINESES_EMERGENCY_FRAGMENT_COUNT =
        136 + 136 + 112 + 112 + 112 + 112;
    private static final int BIOKINESES_EMERGENCY_FRAGMENT_LONG_COUNT =
        (BIOKINESES_EMERGENCY_FRAGMENT_COUNT + Long.SIZE - 1) / Long.SIZE;
    private static final String BIOKINESES_EMERGENCY_DESTROYED_FRAGMENTS_TAG =
        "BiokinesesEmergencyDestroyedFragments";
    private static final int GENOCIDE_CHARGE_END_TICK = 10;
    private static final int GENOCIDE_TENTACLE_RELEASE_TICK = 11;
    // Titanic Globe remains active for twice the original rolling duration.
    private static final int GENOCIDE_END_TICK = 440;
    private static final double GENOCIDE_CHARGE_RADIUS = 2.8D;
    private static final double GENOCIDE_CHARGE_VINE_DIAMETER = 0.42D;
    private static final double GENOCIDE_AURA_RADIUS = 4.5D;
    private static final String GENOCIDE_LAST_TETHER_TICK_TAG = "BiokinesesGenocideLastTetherTick";
    private static final String GENOCIDE_AURA_ID_TAG = "BiokinesesGenocideAuraId";
    public static final String MODEL_VARIANT_TAG = "BiokinesesModelVariant";
    private static final Vec3 WHITE = new Vec3(1.0D, 1.0D, 1.0D);
    private static final ResourceLocation KNY_LIGHTNING_PARTICLE =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "particle_lightning");
    private static final String LAST_CLAW_TICK_TAG = "BiokinesesLastClawTick";
    private static final String CLAW_ANIMATION_INDEX_TAG = "BiokinesesClawAnimationIndex";
    private static final String[] CLAW_ANIMATIONS = {
        "sword_to_left",
        "sword_to_right",
        "left_sword_to_left",
        "left_sword_to_right",
        "left_sword_overhead"
    };
    private static final Vec3 RED = new Vec3(0.72D, 0.02D, 0.02D);
    private static final Vec3 BLACK = new Vec3(0.01D, 0.005D, 0.005D);
    private static final DustParticleOptions RED_DUST =
        new DustParticleOptions(new Vector3f(0.72F, 0.02F, 0.02F), 0.08F);
    private static final DustParticleOptions BLACK_DUST =
        new DustParticleOptions(new Vector3f(0.01F, 0.005F, 0.005F), 0.08F);
    private static final DustParticleOptions CHARGE_RED_DUST =
        new DustParticleOptions(new Vector3f(0.72F, 0.02F, 0.02F), 0.1F);
    private static final DustParticleOptions CHARGE_BLACK_DUST =
        new DustParticleOptions(new Vector3f(0.01F, 0.005F, 0.005F), 0.1F);
    private static final DustParticleOptions GENOCIDE_RED_DUST =
        new DustParticleOptions(new Vector3f(0.36F, 0.005F, 0.005F), 4.0F);
    private static final DustParticleOptions GENOCIDE_BLACK_DUST =
        new DustParticleOptions(new Vector3f(0.005F, 0.002F, 0.002F), 4.0F);

    private Biokineses() {
    }

    public static void register() {
        if (!BloodDemonArtRegistry.isRegistered(ART_ID)) {
            KnYAPI.registerBloodDemonArt(ART_ID, "Blood Demon Art: Biokineses", createTechnique());
        }
    }

    public static BloodDemonArtTechnique createTechnique() {
        return new BloodDemonArtTechnique(
            "Biokineses",
            List.of(new BloodDemonArtForm(
                FORM_BLACK_BLOOD_BRAMBLES,
             "Black Blood, Brambles",
                 "Charge red-and-black blood brambles that slash through a long cone.",
                 3,
                 Biokineses::executeBlackBloodBrambles
             ),
              new BloodDemonArtForm(
                   FORM_MERCILESS_PUNISHMENT,
                   "Merciless Punishment",
                  "Swipe with a red claw storm and launch a blood tornado along the ground.",
                   3,
                   Biokineses::executeMercilessPunishment
               ),
                new BloodDemonArtForm(
                    FORM_ULTIMATE_AUTHORITY,
                    "Ultimate Authority",
                     "Stomp and send five sinusoidal flesh vines surging forward.",
                     4,
                     Biokineses::executeUltimateAuthority
                ),
                new BloodDemonArtForm(
                    FORM_BLACK_BLOOD_DESCENDENCE,
                    "Black Blood, Descendence",
                    "Leap into the air and crash down in a storm of red-and-black brambles.",
                    4,
                    Biokineses::executeBlackBloodDescendence
                ),
                new BloodDemonArtForm(
                    FORM_FORCED_TRANSITION,
                    "Forced Transition",
                    "Latch onto a living target with a flesh vine and force a demonic transformation.",
                    4,
                    Biokineses::executeForcedTransition
                ),
                new BloodDemonArtForm(
                    FORM_SHOCKWAVE_ENERGY_BLAST,
                    "Shockwave Energy Blast",
                    "Release a radial shockwave that stuns, damages, and suffocates nearby enemies.",
                    6,
                    Biokineses::executeShockwaveEnergyBlast
                ),
                new BloodDemonArtForm(
                    FORM_BLADES_OF_DISASTER,
                    "Blades of Disaster",
                    "Cross two bone whips into a devastating slash followed by blood projectiles.",
                    6,
                    Biokineses::executeBladesOfDisaster
                ),
                new BloodDemonArtForm(
                    FORM_VENGEFUL_ABYSS_FISSURE,
                    "Vengeful Abyss, Fissure",
                    "Extend a flesh arm that pulls enemies inward before unleashing paralyzing energy and tentacles.",
                    8,
                    Biokineses::executeVengefulAbyssFissure
                ),
                new BloodDemonArtForm(
                    FORM_BLOOD_KINGS_MASSACRE,
                    "Blood King's Massacre",
                    "Thrash two bone whips through a wide area and drag nearby victims inward.",
                    8,
                    Biokineses::executeBloodKingsMassacre
                ),
                new BloodDemonArtForm(
                    FORM_DEMON_KINGS_WRATH,
                    "Demon King's Wrath",
                    "Unleash four bone whips, explosions, and a final expanding shockwave.",
                    10,
                    Biokineses::executeDemonKingsWrath
                ),
                new BloodDemonArtForm(
                    FORM_DEMON_KINGS_BLOOD_DANCE,
                    "Demon King's Blood Dance",
                    "Assign tentacles and bone whips to nearby enemies before tearing through them in a deadly dance.",
                    12,
                    Biokineses::executeDemonKingsBloodDance
                ),
                new BloodDemonArtForm(
                    FORM_ABHORRENT_GALAXY,
                    "Abhorrent Galaxy",
                    "Spiral flesh vines and tentacles around the user while lances and blood tornadoes tear through the disk.",
                    14,
                    Biokineses::executeAbhorrentGalaxy
                ),
                new BloodDemonArtForm(
                    FORM_TITANIC_GLOBE,
                    "Titanic Globe, Ball of Genocide",
                    "Become a rolling globe of flesh that crushes, grabs, and chews everything in its path.",
                    14,
                    Biokineses::executeTitanicGlobe
                )
             ),
            0x8B1018
        );
    }

    private static void setModelVariant(LivingEntity entity, int variant) {
        ItemStack stack = entity.getMainHandItem();
        if (!isBiokinesesItem(stack)) {
            return;
        }
        stack.getOrCreateTag().putInt(MODEL_VARIANT_TAG, variant);
    }

    private static BoneWhipEntity createBoneWhip(ServerLevel level, LivingEntity owner,
                                                   Vec3 start, Vec3 end, List<Vec3> path,
                                                   int lifetime) {
        return createBoneWhip(level, owner, start, end, path, lifetime,
            BoneWhipEntity.DEFAULT_DIAMETER);
    }

    private static BoneWhipEntity createBoneWhip(ServerLevel level, LivingEntity owner,
                                                  Vec3 start, Vec3 end, List<Vec3> path,
                                                  int lifetime, double diameter) {
        BoneWhipEntity whip = ModEntities.BONE_WHIP.get().create(level);
        if (whip == null) {
            return null;
        }
        CombatGravityFrame.inheritVisual(whip, owner);
        whip.initializeCharge(start, end, owner, owner.getRandom().nextInt(),
            diameter, lifetime);
        whip.updateChargePath(start, end, path);
        level.addFreshEntity(whip);
        return whip;
    }

    private static FleshVineEntity createFleshVine(ServerLevel level) {
        FleshVineEntity vine = ModEntities.FLESH_VINE.get().create(level);
        if (vine != null) {
            CombatGravityFrame.inheritVisual(vine);
        }
        return vine;
    }

    private static FleshVineEntity createFleshVine(ServerLevel level, LivingEntity owner) {
        FleshVineEntity vine = ModEntities.FLESH_VINE.get().create(level);
        if (vine != null) {
            CombatGravityFrame.inheritVisual(vine, owner);
        }
        return vine;
    }

    private static void updateBoneWhip(BoneWhipEntity whip, Vec3 start, Vec3 end,
                                       Vec3 up, List<Vec3> path) {
        if (whip == null || !whip.isAlive() || whip.getMode() != FleshVineEntity.MODE_CHARGE) {
            return;
        }
        whip.setUp(up);
        whip.updateChargePath(start, end, path);
    }

    private static List<Vec3> buildWhipPath(Vec3 start, Vec3 end, Vec3 arc,
                                             double wobble, int seed) {
        int points = 16;
        List<Vec3> path = new ArrayList<>(points + 1);
        Vec3 tangent = end.subtract(start);
        Vec3 reference = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D));
        if (Math.abs(tangent.dot(reference)) >= 0.9D) {
            reference = CombatGravityFrame.world(new Vec3(1.0D, 0.0D, 0.0D));
            if (Math.abs(tangent.dot(reference)) >= 0.9D) {
                reference = CombatGravityFrame.world(new Vec3(0.0D, 0.0D, 1.0D));
            }
        }
        Vec3 side = tangent.cross(reference);
        if (side.lengthSqr() < 1.0E-8D) {
            side = tangent.cross(new Vec3(0.0D, 0.0D, 1.0D));
        }
        side = side.lengthSqr() < 1.0E-8D ? new Vec3(1.0D, 0.0D, 0.0D) : side.normalize();
        Vec3 otherSide = tangent.cross(side).normalize();
        for (int index = 0; index <= points; index++) {
            double progress = index / (double) points;
            double envelope = Math.sin(progress * Math.PI);
            double wave = seed * 0.17D + index * 1.31D;
            Vec3 point = start.lerp(end, progress).add(arc.scale(envelope));
            point = point.add(side.scale(Math.sin(wave) * wobble * envelope))
                .add(otherSide.scale(Math.cos(wave * 0.73D) * wobble * envelope));
            path.add(point);
        }
        return path;
    }

    private static List<Vec3> buildMassacreHorizontalSpiral(Vec3 start, Vec3 center,
                                                             Vec3 forward, Vec3 up,
                                                             double angle, double radius,
                                                             int seed) {
        int points = 24;
        List<Vec3> path = new ArrayList<>(points + 1);
        for (int index = 0; index <= points; index++) {
            double progress = index / (double) points;
            if (index == 0) {
                path.add(start);
                continue;
            }
            double spiralAngle = angle + progress * Math.PI * 2.5D;
            double spiralRadius = Math.max(0.5D, radius * progress);
            Vec3 spiralPoint = center.add(horizontalDirection(forward, up, spiralAngle)
                .scale(spiralRadius)).add(up.scale(Math.sin(progress * Math.PI) * 1.2D));
            Vec3 wobble = horizontalDirection(forward, up,
                seed * 0.071D + progress * Math.PI * 5.0D)
                .scale(Math.sin(seed * 0.13D + progress * Math.PI * 9.0D)
                    * 0.35D * Math.sin(progress * Math.PI));
            path.add(start.lerp(spiralPoint, progress).add(wobble));
        }
        return path;
    }

    private static List<Vec3> buildMassacreVerticalSpiral(Vec3 start, Vec3 center,
                                                           Vec3 forward, Vec3 up,
                                                           double angle, double radius,
                                                           int seed) {
        int points = 24;
        List<Vec3> path = new ArrayList<>(points + 1);
        for (int index = 0; index <= points; index++) {
            double progress = index / (double) points;
            if (index == 0) {
                path.add(start);
                continue;
            }
            double spiralAngle = angle + progress * Math.PI * 3.0D;
            Vec3 horizontal = horizontalDirection(forward, up, spiralAngle)
                .scale(radius * progress * Math.cos(progress * Math.PI * 3.0D));
            Vec3 spiralPoint = center.add(horizontal)
                .add(up.scale(radius * progress * Math.sin(progress * Math.PI * 3.0D)));
            Vec3 wobble = horizontalDirection(forward, up,
                seed * 0.097D - progress * Math.PI * 7.0D)
                .scale(Math.cos(seed * 0.11D + progress * Math.PI * 8.0D)
                    * 0.45D * Math.sin(progress * Math.PI));
            path.add(start.lerp(spiralPoint, progress).add(wobble));
        }
        return path;
    }

    private static List<Vec3> buildMassacreThrashPath(Vec3 start, Vec3 end,
                                                       RandomSource random, int seed) {
        int points = 36;
        List<Vec3> path = new ArrayList<>(points + 1);
        Vec3 delta = end.subtract(start);
        Vec3 tangent = delta.lengthSqr() < 1.0E-8D
            ? new Vec3(0.0D, 0.0D, 1.0D) : delta.normalize();
        Vec3 reference = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D));
        if (Math.abs(tangent.dot(reference)) >= 0.9D) {
            reference = CombatGravityFrame.world(new Vec3(1.0D, 0.0D, 0.0D));
            if (Math.abs(tangent.dot(reference)) >= 0.9D) {
                reference = CombatGravityFrame.world(new Vec3(0.0D, 0.0D, 1.0D));
            }
        }
        Vec3 side = tangent.cross(reference).normalize();
        Vec3 otherSide = tangent.cross(side).normalize();
        Vec3 arc = randomUnitVector(random).scale(6.5D);
        Vec3 secondArc = randomUnitVector(random).scale(3.5D);
        Vec3 firstControl = start.lerp(end, 0.26D)
            .add(arc.scale(0.7D)).add(side.scale(random.nextDouble() * 2.0D - 1.0D));
        Vec3 secondControl = start.lerp(end, 0.74D)
            .subtract(arc.scale(0.45D)).add(secondArc);
        for (int index = 0; index <= points; index++) {
            double progress = index / (double) points;
            double envelope = Math.sin(progress * Math.PI);
            double phase = seed * 0.17D + progress * Math.PI * 6.0D;
            Vec3 point = bezierPoint(start, firstControl, secondControl, end, progress)
                .add(arc.scale(Math.sin(progress * Math.PI * 2.0D) * envelope))
                .add(side.scale(Math.sin(phase) * 0.9D * envelope))
                .add(otherSide.scale(Math.cos(phase * 0.73D) * 1.2D * envelope))
                .add(secondArc.scale(Math.sin(progress * Math.PI * 4.0D + seed) * 0.35D * envelope));
            path.add(point);
        }
        return path;
    }

    private static Vec3 massacreBoneWhipTarget(LivingEntity owner, Vec3 center, Vec3 forward,
                                                Vec3 up, int whipIndex, int tick, double radius) {
        int trajectoryIndex = IBiokinesesArmData.ARM_COUNT + whipIndex;
        return massacreWhipTarget(owner, center, forward, up, trajectoryIndex, tick, radius);
    }

    private static List<Vec3> buildMassacreBoneWhipPath(LivingEntity owner, Vec3 center,
                                                        Vec3 forward, Vec3 up, int whipIndex,
                                                        int tick, double radius) {
        Vec3 start = armAnchor(owner, whipIndex == 0);
        Vec3 previous = massacreBoneWhipTarget(owner, center, forward, up, whipIndex, tick - 1, radius);
        Vec3 target = massacreBoneWhipTarget(owner, center, forward, up, whipIndex, tick, radius);
        Vec3 next = massacreBoneWhipTarget(owner, center, forward, up, whipIndex, tick + 1, radius);
        Vec3 tangent = next.subtract(previous);
        if (tangent.lengthSqr() < 1.0E-8D) {
            tangent = target.subtract(start);
        }
        tangent = tangent.lengthSqr() < 1.0E-8D ? forward : tangent.normalize();
        Vec3 side = tangent.cross(up);
        if (side.lengthSqr() < 1.0E-8D) {
            side = tangent.cross(forward);
        }
        side = side.lengthSqr() < 1.0E-8D ? new Vec3(1.0D, 0.0D, 0.0D) : side.normalize();
        Vec3 arc = side.scale(Math.sin(tick * 0.91D + whipIndex * 2.3D) * 4.0D)
            .add(up.scale(Math.cos(tick * 0.67D + whipIndex) * 2.5D));
        Vec3 firstControl = start.lerp(target, 0.25D).add(arc);
        Vec3 secondControl = target.subtract(tangent.scale(Math.min(8.0D, start.distanceTo(target) * 0.3D)))
            .subtract(arc.scale(0.55D));
        List<Vec3> path = new ArrayList<>(29);
        for (int index = 0; index <= 28; index++) {
            double progress = index / 28.0D;
            double envelope = Math.sin(progress * Math.PI);
            Vec3 point = bezierPoint(start, firstControl, secondControl, target, progress)
                .add(side.scale(Math.sin(progress * Math.PI * 7.0D + tick * 0.8D) * 1.1D * envelope))
                .add(up.scale(Math.cos(progress * Math.PI * 5.0D + whipIndex) * 0.8D * envelope));
            path.add(point);
        }
        return path;
    }

    private static void spawnMassacreWhipParticles(ServerLevel level, List<Vec3> path) {
        if (path.size() < 2) {
            return;
        }
        for (int index = 1; index < path.size(); index += 3) {
            Vec3 point = path.get(index);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z,
                2, 0.08D, 0.08D, 0.08D, 0.08D);
        }
        Vec3 tip = path.get(path.size() - 1);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, tip.x, tip.y, tip.z,
            2, 0.12D, 0.12D, 0.12D, 0.0D);
        level.sendParticles(ParticleTypes.CRIT, tip.x, tip.y, tip.z,
            4, 0.12D, 0.12D, 0.12D, 0.12D);
        level.sendParticles(ModParticles.BLACKRED_SLASH.get(), tip.x, tip.y, tip.z,
            1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static void spawnMassacreFlash(ServerLevel level, LivingEntity owner, Vec3 center) {
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z,
            1, 0.0D, 0.0D, 0.0D, 0.0D);
        for (int index = 0; index < 24; index++) {
            Vec3 point = center.add(randomUnitVector(owner.getRandom())
                .scale(Math.cbrt(owner.getRandom().nextDouble()) * 2.5D));
            level.sendParticles(ParticleTypes.FLASH, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void spawnMassacreSlashField(ServerLevel level, LivingEntity owner, Vec3 center) {
        for (int index = 0; index < 14; index++) {
            Vec3 point = center.add(randomUnitVector(owner.getRandom())
                .scale(Math.cbrt(owner.getRandom().nextDouble()) * MASSACRE_AURA_RADIUS));
            level.sendParticles(ModParticles.BLACKRED_SLASH.get(), point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static Vec3 randomMassacreWhipTarget(LivingEntity owner, Vec3 center, Vec3 avoid) {
        return randomMassacreWhipTarget(owner, center, avoid, MASSACRE_AURA_RADIUS);
    }

    private static Vec3 randomMassacreWhipTarget(LivingEntity owner, Vec3 center, Vec3 avoid,
                                                  double radius) {
        Vec3 target = randomSpherePoint(center, radius, owner);
        for (int attempt = 0; attempt < 6 && avoid != null && target.distanceToSqr(avoid) < 36.0D; attempt++) {
            target = randomSpherePoint(center, radius, owner);
        }
        return target;
    }

    private static Vec3 armAnchor(LivingEntity entity, boolean left) {
        Vec3 up = GravityDirectionHelper.localToWorld(entity,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(entity).normalize();
        return armAnchor(entity, left, up, forward);
    }

    private static Vec3 armAnchor(LivingEntity entity, boolean left, Vec3 up, Vec3 forward) {
        Vec3 center = CombatGravityFrame.world(CombatGravityFrame.position(entity));
        Vec3 side = up.cross(forward);
        if (side.lengthSqr() < 1.0E-8D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            side = side.normalize();
        }
        return center.add(up.scale(entity.getBbHeight() * 0.62D))
            .add(side.scale(left ? -0.42D : 0.42D)).add(forward.scale(0.25D));
    }

    private static Vec3 bladesArmAnchor(LivingEntity entity, boolean left) {
        Vec3 center = CombatGravityFrame.world(CombatGravityFrame.position(entity));
        Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(entity).normalize();
        Vec3 side = up.cross(forward);
        if (side.lengthSqr() < 1.0E-8D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            side = side.normalize();
        }
        return center.add(up.scale(entity.getBbHeight() * 0.62D))
            .add(side.scale(left ? 0.42D : -0.42D)).add(forward.scale(0.25D));
    }

    private static Vec3 horizontalDirection(Vec3 forward, Vec3 up, double angle) {
        Vec3 horizontal = forward.subtract(up.scale(forward.dot(up)));
        if (horizontal.lengthSqr() < 1.0E-8D) {
            Vec3 reference = Math.abs(up.y) < 0.9D
                ? new Vec3(0.0D, 1.0D, 0.0D)
                : new Vec3(1.0D, 0.0D, 0.0D);
            horizontal = reference.subtract(up.scale(reference.dot(up)));
        }
        horizontal = horizontal.normalize();
        Vec3 side = up.cross(horizontal).normalize();
        return horizontal.scale(Math.cos(angle)).add(side.scale(Math.sin(angle))).normalize();
    }

    /**
     * Returns the user's look yaw projected onto the plane perpendicular to
     * gravity. Abhorrent Galaxy is a horizontal disc, so its geometry must not
     * inherit the player's pitch.
     */
    private static Vec3 gravityHorizontalForward(LivingEntity entity) {
        Vec3 up = GravityDirectionHelper.localToWorld(entity,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 look = GravityDirectionHelper.getLookDirection(entity).normalize();
        Vec3 horizontal = look.subtract(up.scale(look.dot(up)));
        if (horizontal.lengthSqr() >= 1.0E-8D) {
            return horizontal.normalize();
        }

        Vec3 reference = Math.abs(up.y) < 0.9D
            ? new Vec3(0.0D, 1.0D, 0.0D)
            : new Vec3(1.0D, 0.0D, 0.0D);
        return reference.cross(up).normalize();
    }

    private static void discardBoneWhips(List<BoneWhipEntity> whips) {
        discardBoneWhips(whips, false);
    }

    private static void discardBoneWhips(List<BoneWhipEntity> whips, boolean retract) {
        for (BoneWhipEntity whip : whips) {
            if (whip.isAlive()) {
                if (retract) {
                    whip.beginRetract();
                } else {
                    whip.beginFade();
                }
            }
        }
        whips.clear();
    }

    private static void retractBladesWhips(List<BoneWhipEntity> whips, LivingEntity owner) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        for (int index = 0; index < whips.size(); index++) {
            BoneWhipEntity whip = whips.get(index);
            if (whip.isAlive()) {
                whip.beginRetract(bladesArmAnchor(owner, index == 0), center, forward, up);
            }
        }
        whips.clear();
    }

    private static void maintainBladesMovement(LivingEntity entity, float lockedYaw, float lockedPitch) {
        MovementHelper.setRotation(entity, lockedYaw, lockedPitch);
        maintainBladesMovementSpeed(entity);
    }

    private static void maintainBladesMovementSpeed(LivingEntity entity) {
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 velocity = CombatGravityFrame.velocity(entity);
        double verticalSpeed = velocity.dot(up);
        Vec3 horizontalVelocity = velocity.subtract(up.scale(verticalSpeed));
        if (horizontalVelocity.lengthSqr() > BLADES_MAX_HORIZONTAL_SPEED * BLADES_MAX_HORIZONTAL_SPEED) {
            velocity = up.scale(verticalSpeed)
                .add(horizontalVelocity.normalize().scale(BLADES_MAX_HORIZONTAL_SPEED));
            MovementHelper.setVelocity(entity, velocity);
        }
    }

    private static void damageBoneWhipPath(ServerLevel level, LivingEntity owner, List<Vec3> path,
                                            float damage, double radius) {
        if (path.size() < 2) {
            return;
        }
        Vec3 min = path.get(0);
        Vec3 max = min;
        for (Vec3 point : path) {
            min = new Vec3(Math.min(min.x, point.x), Math.min(min.y, point.y), Math.min(min.z, point.z));
            max = new Vec3(Math.max(max.x, point.x), Math.max(max.y, point.y), Math.max(max.z, point.z));
        }
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(min, max).inflate(radius), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 targetPoint = bodyPoint(target, target.getBbHeight() * 0.5D);
            boolean hit = false;
            for (int index = 1; index < path.size(); index++) {
                if (distanceToSegmentSqr(targetPoint, path.get(index - 1), path.get(index))
                    <= (radius + target.getBbWidth() * 0.5D) * (radius + target.getBbWidth() * 0.5D)) {
                    hit = true;
                    break;
                }
            }
            if (hit && Damager.hurt(owner, target, damage, true, false, false, true)) {
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), impact.x, impact.y, impact.z,
                    2, 0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static void spawnBloodLanceFan(ServerLevel level, LivingEntity owner, Vec3 center,
                                           Vec3 forward, Vec3 up, int count, double spacing,
                                           double angleSpacing, float damage) {
        Vec3 side = up.cross(forward);
        if (side.lengthSqr() < 1.0E-8D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            side = side.normalize();
        }
        for (int index = 0; index < count; index++) {
            double centered = index - (count - 1) * 0.5D;
            Vec3 position = center.add(side.scale(centered * spacing));
            Vec3 direction = horizontalDirection(forward, up, centered * angleSpacing);
            BloodLanceEntity lance = BloodLanceEntity.create(level, owner, position,
                direction.scale(1.4D), damage);
        }
    }

    private static void spawnBloodLanceRing(ServerLevel level, LivingEntity owner, Vec3 center,
                                            Vec3 forward, Vec3 up, int count, double radius,
                                            boolean tangential, boolean orbit, double orbitRadius,
                                            float damage) {
        for (int index = 0; index < count; index++) {
            double angle = index * Math.PI * 2.0D / count;
            Vec3 radial = horizontalDirection(forward, up, angle);
            Vec3 direction;
            if (tangential) {
                direction = up.cross(radial).normalize();
            } else {
                direction = radial;
            }
            Vec3 position = center.add(radial.scale(radius));
            BloodLanceEntity lance = BloodLanceEntity.create(level, owner, position,
                direction.scale(1.4D), damage);
            if (orbit) {
                lance.initializeOrbit(center, up, orbitRadius, 0.16D);
            }
        }
    }

    private static void applyMassacreDamage(ServerLevel level, LivingEntity owner, Vec3 center,
                                             double radius, float damage) {
        AABB area = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
            candidate -> candidate != owner && candidate.isAlive() && !candidate.isSpectator())) {
            if (target.getRandom().nextBoolean()
                && Damager.hurt(owner, target, damage, true, false, false, true)) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 4, false, true, true));
                Vec3 pull = center.subtract(bodyPoint(target, target.getBbHeight() * 0.5D));
                if (pull.lengthSqr() > 1.0E-8D) {
                    MovementHelper.addVelocity(target,
                        CombatGravityFrame.local(pull.normalize().scale(0.3D)));
                }
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), impact.x, impact.y, impact.z,
                    2, 0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static void applyWrathDamage(ServerLevel level, LivingEntity owner, Vec3 center,
                                         double radius, float damage) {
        double radiusSquared = radius * radius;
        AABB area = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
            candidate -> candidate != owner && candidate.isAlive() && !candidate.isSpectator())) {
            if (bodyPoint(target, target.getBbHeight() * 0.5D).distanceToSqr(center)
                > radiusSquared
                || !target.getRandom().nextBoolean()) {
                continue;
            }
            if (Damager.hurt(owner, target, damage, true, false, false, true)) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 4, false, true, true));
                MovementHelper.addVelocity(target,
                    randomUnitVector(owner.getRandom())
                        .scale(0.45D + owner.getRandom().nextDouble() * 0.4D));
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), impact.x, impact.y, impact.z,
                    2, 0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static void updateMassacreTethers(ServerLevel level, LivingEntity owner,
                                               Map<UUID, FleshVineEntity> tethers) {
        Set<UUID> activeTargets = new HashSet<>();
        Vec3 center = bodyPoint(owner, owner.getBbHeight() * 0.5D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(center, center).inflate(10.0D), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            activeTargets.add(target.getUUID());
            Vec3 end = bodyPoint(target, target.getBbHeight() * 0.5D);
            Vec3 start = center;
            List<Vec3> path = buildWhipPath(start, end,
                GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)), 0.3D,
                owner.getId() + target.getId());
            FleshVineEntity vine = tethers.get(target.getUUID());
            if (vine == null || !vine.isAlive()) {
                vine = createFleshVine(level, owner);
                if (vine == null) {
                    continue;
                }
                vine.initializeTransition(start, owner, owner.getRandom().nextInt(),
                    FleshVineEntity.DEFAULT_DIAMETER, 30);
                vine.updateTransition(start, end, path);
                level.addFreshEntity(vine);
                tethers.put(target.getUUID(), vine);
            }
            vine.updateTransition(start, end, path);
        }
        tethers.entrySet().removeIf(entry -> {
            if (activeTargets.contains(entry.getKey())) {
                return false;
            }
            if (entry.getValue().isAlive()) {
                entry.getValue().beginFade();
            }
            return true;
        });
    }

    private static void discardTethers(Map<UUID, FleshVineEntity> tethers) {
        discardTethers(tethers, false);
    }

    private static void discardTethers(Map<UUID, FleshVineEntity> tethers, boolean retract) {
        for (FleshVineEntity vine : tethers.values()) {
            if (vine.isAlive()) {
                if (retract) {
                    vine.beginRetract();
                } else {
                    vine.beginFade();
                }
            }
        }
        tethers.clear();
    }

    private static void executeBladesOfDisaster(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        CombatGravityFrame.run(entity, () -> {
            List<BoneWhipEntity> whips = new ArrayList<>();
            final float lockedYaw = entity.getYRot();
            final float lockedPitch = entity.getXRot();
            setModelVariant(entity, 2);
            GuardStateHelper.setGuardState(entity, BLADES_DAMAGE, formId, true);
            AnimationHelper.playAnimation(entity, "beast2", BLADES_CLEANUP_TICK);
            Vec3 center = shockwaveCenter(entity);
            Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
            Vec3 forward = GravityDirectionHelper.getLookDirection(entity).normalize();
            for (boolean left : new boolean[] {true, false}) {
                Vec3 start = bladesArmAnchor(entity, left);
                double rotationSign = left ? -1.0D : 1.0D;
                double angle = -rotationSign * BLADES_WHIP_START_ANGLE;
                Vec3 direction = horizontalDirection(forward, up, angle);
                Vec3 tangent = horizontalDirection(forward, up, angle + rotationSign * Math.PI * 0.5D);
                    BoneWhipEntity whip = createBoneWhip(serverLevel, entity, start,
                        start.add(direction.scale(30.0D)),
                        buildWhipPath(start, start.add(direction.scale(30.0D)), tangent.scale(BLADES_WHIP_ARC), 0.25D,
                            entity.getRandom().nextInt()),
                        BLADES_CLEANUP_TICK + FleshVineEntity.FADE_DURATION + 2);
                if (whip != null) {
                    whips.add(whip);
                }
            }

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardBoneWhips(whips, true);
                        cleanupForm(entity);
                        setModelVariant(entity, 2);
                        return;
                    }
                    if (tick < BLADES_ROTATION_RELEASE_TICK) {
                        maintainBladesMovement(entity, lockedYaw, lockedPitch);
                    } else {
                        maintainBladesMovementSpeed(entity);
                    }
                    Vec3 currentCenter = shockwaveCenter(entity);
                    Vec3 currentUp = GravityDirectionHelper.localToWorld(entity,
                        new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                    Vec3 currentForward = GravityDirectionHelper.getLookDirection(entity).normalize();
                    if (tick <= BLADES_WHIP_END_TICK) {
                        playBladesWhipSound(serverLevel, entity, entity.position(), currentForward,
                            "block.nether_wart_block.break", 1.0F,
                            0.6F + tick * 0.05F);
                    }
                    if (tick == 0) {
                        playBladesWhipSound(serverLevel, entity, entity.position(), currentForward,
                            "block.honey_block.slide", 1.0F, 0.6F);
                    } else if (tick == 1) {
                        playBladesWhipSound(serverLevel, entity, entity.position(), currentForward,
                            "block.honey_block.slide", 1.0F, 0.7F);
                    }
                    if (tick == 6) {
                        playBladesWhipSound(serverLevel, entity, entity.position(), currentForward,
                            "entity.evoker_fangs.attack", 1.0F, 0.6F);
                    } else if (tick == 7) {
                        playBladesWhipSound(serverLevel, entity, entity.position(), currentForward,
                            "entity.evoker_fangs.attack", 1.0F, 0.7F);
                    }
                    Vec3 armSwingOrigin = currentCenter.add(currentForward.scale(15.0D));
                    if (tick == BLADES_WHIP_END_TICK) {
                        playBladesWhipSound(serverLevel, entity, armSwingOrigin, currentForward,
                            "entity.player.attack.sweep", 1.0F, 0.65F);
                    } else if (tick == BLADES_WHIP_END_TICK + 1) {
                        playBladesWhipSound(serverLevel, entity, armSwingOrigin, currentForward,
                            "entity.player.attack.sweep", 1.0F, 0.75F);
                    } else if (tick == BLADES_WHIP_END_TICK + 2) {
                        playBladesWhipSound(serverLevel, entity, armSwingOrigin, currentForward,
                            "entity.player.attack.crit", 1.0F, 0.7F);
                    } else if (tick == BLADES_WHIP_END_TICK + 3) {
                        playBladesWhipSound(serverLevel, entity, armSwingOrigin, currentForward,
                            "entity.player.attack.crit", 1.0F, 0.8F);
                    } else if (tick == BLADES_WHIP_END_TICK + 6) {
                        playBladesWhipSound(serverLevel, entity, armSwingOrigin, currentForward,
                            "item.trident.riptide_3", 1.0F, 0.9F);
                    }
                    if (tick < BLADES_CLEANUP_TICK) {
                        for (int index = 0; index < whips.size(); index++) {
                            boolean left = index == 0;
                            Vec3 start = bladesArmAnchor(entity, left);
                            double rotationSign = left ? -1.0D : 1.0D;
                            int sweepTick = Math.min(tick, BLADES_WHIP_END_TICK);
                            double angle = -rotationSign * BLADES_WHIP_START_ANGLE
                                + rotationSign * BLADES_WHIP_SWEEP_ANGLE * sweepTick / BLADES_WHIP_END_TICK;
                            Vec3 direction = horizontalDirection(currentForward, currentUp, angle);
                            Vec3 tangent = horizontalDirection(currentForward, currentUp,
                                angle + rotationSign * Math.PI * 0.5D);
                            Vec3 end = currentCenter.add(direction.scale(30.0D));
                            List<Vec3> path = buildWhipPath(start, end,
                                tangent.scale(BLADES_WHIP_ARC), 0.3D, entity.getId() + index);
                            updateBoneWhip(whips.get(index), start, end, currentUp, path);
                            if (tick <= BLADES_WHIP_END_TICK) {
                                damageBoneWhipPath(serverLevel, entity, path, BLADES_DAMAGE, 0.75D);
                                for (int pathIndex = 1; pathIndex < path.size(); pathIndex += 2) {
                                    Vec3 particle = path.get(pathIndex);
                                    serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                                        particle.x, particle.y, particle.z, 1,
                                        0.0D, 0.0D, 0.0D, 0.0D);
                                    serverLevel.sendParticles(ParticleTypes.CRIT,
                                        particle.x, particle.y, particle.z, 1,
                                        0.08D, 0.08D, 0.08D, 0.12D);
                                }
                                Vec3 slash = path.get(path.size() - 1);
                                serverLevel.sendParticles(ModParticles.BLACKRED_SLASH.get(), slash.x, slash.y, slash.z,
                                    1, 0.0D, 0.0D, 0.0D, 0.0D);
                            }
                        }
                    }
                    if (tick == BLADES_ROTATION_RELEASE_TICK) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.ender_dragon.shoot", 1.0F, 0.85F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.generic.explode", 1.0F, 1.35F);
                        spawnBloodLanceFan(serverLevel, entity, currentCenter, currentForward, currentUp,
                            10, 0.5D, Math.toRadians(2.0D), BLADES_DAMAGE);
                        for (int index = -2; index <= 3; index++) {
                            Vec3 direction = horizontalDirection(currentForward, currentUp, Math.toRadians(index * 7.0D));
                            BloodTornadoSpawner.spawn(serverLevel, currentCenter, direction, entity, 40);
                        }
                    }
                    // The scheduler expires at the end tick before invoking the callback,
                    // so the last callback for a 30-tick duration is tick 29.
                    if (tick == BLADES_CLEANUP_TICK - 1) {
                        retractBladesWhips(whips, entity);
                        cleanupForm(entity);
                        setModelVariant(entity, 2);
                    }
                    tick++;
                }
            }, 1, BLADES_CLEANUP_TICK + FleshVineEntity.FADE_DURATION + 1);
        });
    }

    private static void executeVengefulAbyssFissure(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            List<FleshVineEntity> vines = new ArrayList<>();
            List<UUID> sparks = new ArrayList<>();
            Vec3 targetLocation = fissureTargetLocation(entity);
            setModelVariant(entity, 1);
            GuardStateHelper.setGuardState(entity, FISSURE_DAMAGE, formId, true);
            playBiokinesesAnimation(entity, "right_arm_forward", FISSURE_CLEANUP_TICK);

            FleshVineEntity vine = createFleshVine(serverLevel, entity);
            if (vine != null) {
                vine.initializeTransition(fissureArmAnchor(entity), entity, entity.getRandom().nextInt(),
                    FleshVineEntity.DEFAULT_DIAMETER, FISSURE_RETRACTION_END_TICK + 2);
                vine.setMouthCount(FISSURE_MOUTH_COUNT);
                serverLevel.addFreshEntity(vine);
                vines.add(vine);
            }

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private boolean tentaclesClaimed;
                private boolean tentaclesRetracting;
                private boolean cleanedUp;
                private final int[] inhaleCooldowns = new int[FISSURE_MOUTH_COUNT];
                private int nextSniffTick = 10;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardVines(vines);
                        clearFissureSparks(serverLevel, sparks, entity);
                        if (tentaclesClaimed && !tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                        }
                        cleanupForm(entity);
                        return;
                    }

                    Vec3 start = fissureArmAnchor(entity);
                    Vec3 forward = GravityDirectionHelper.getLookDirection(entity).normalize();
                    Vec3 up = GravityDirectionHelper.localToWorld(entity,
                        new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                    List<Vec3> path = buildFissurePath(start, targetLocation, forward, up, tick);
                    if (tick >= 1 && tick <= FISSURE_EXTENSION_END_TICK) {
                        playFissureExtensionSounds(serverLevel, entity, path, tick);
                    }
                    if (!vines.isEmpty() && vines.get(0).isAlive() && tick <= FISSURE_RETRACTION_END_TICK) {
                        vines.get(0).updateTransition(start, path.get(path.size() - 1), path);
                    }

                    if (tick <= FISSURE_SUCTION_END_TICK) {
                        limitMovement(entity, 0.5D);
                        if (tick >= FISSURE_EXTENSION_END_TICK) {
                            List<Vec3> mouths = fissureMouthPoints(path);
                            spawnFissureInhaleParticles(serverLevel, mouths, inhaleCooldowns, entity.getRandom());
                            if (tick >= nextSniffTick) {
                                playFissureMouthSniffSounds(serverLevel, mouths);
                                nextSniffTick = tick + 8 + entity.getRandom().nextInt(5);
                            }
                            if (tick >= 10 && (tick - 10) % 10 == 0) {
                                playFissureMouthAmbientSounds(serverLevel, mouths);
                            }
                            if (tick >= 10 && (tick - 10) % 9 == 0) {
                                playFissureMouthGuardianSounds(serverLevel, mouths);
                            }
                            pullFissureTargets(serverLevel, entity, mouths);
                            if (tick % 10 == 0) {
                                pullFissureBlocks(serverLevel, entity, mouths);
                            }
                        }
                    }

                    if (tick == FISSURE_STRIKE_TICK) {
                        playBiokinesesAnimation(entity, "heel_drop", FISSURE_CLEANUP_TICK - tick);
                        spawnFissureStrike(serverLevel, entity, path, sparks);
                        paralyzeFissureTargets(serverLevel, entity, path);
                        BiokinesesArmController.claimAllForAbility(entity);
                        tentaclesClaimed = true;
                    }

                    if (tick == FISSURE_STRIKE_TICK + 2) {
                        playFissureLightningMouthSounds(serverLevel, fissureMouthPoints(path));
                    }

                    if (!cleanedUp && tick >= FISSURE_STRIKE_TICK && tick <= FISSURE_SURGE_END_TICK) {
                        limitMovement(entity, 0.1D);
                        playFissureSurgeSounds(serverLevel, entity, path, tick);
                        updateFissureTentacles(serverLevel, entity, targetLocation, forward, up, tick);
                    } else if (!cleanedUp && tick >= FISSURE_STRIKE_TICK + 1
                        && tick <= FISSURE_RETRACTION_END_TICK) {
                        limitMovement(entity, 0.1D);
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                            tentaclesRetracting = true;
                        }
                        if (tick == FISSURE_SURGE_END_TICK + 1) {
                            playFissureRetractionSounds(serverLevel, entity, fissureMouthPoints(path));
                        }
                    }

                    if (tick == FISSURE_CLEANUP_TICK) {
                        discardVines(vines);
                        clearFissureSparks(serverLevel, sparks, entity);
                        if (tentaclesClaimed && !tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                        }
                        // Retract() is allowed to run during the strike, but the
                        // completed form must return to the normal follow offsets
                        // instead of retaining its retraction position.
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                        cleanedUp = true;
                    }
                    if (tick == FISSURE_SEQUENCE_END_TICK) {
                        clearFissureSparks(serverLevel, sparks, entity);
                    }
                    tick++;
                }
            }, 1, FISSURE_SEQUENCE_END_TICK + 1);
        });
    }

    private static Vec3 fissureTargetLocation(LivingEntity entity) {
        return CombatGravityFrame.world(CombatGravityFrame.eye(entity).add(
            CombatGravityFrame.lookDirection(entity).normalize().scale(FISSURE_RANGE)));
    }

    private static Vec3 fissureArmAnchor(LivingEntity entity) {
        // armAnchor's side basis points toward the user's physical left. The
        // Fissure arm is the user's right arm, so use the right-side branch.
        return armAnchor(entity, true);
    }

    private static List<Vec3> buildFissurePath(Vec3 start, Vec3 target, Vec3 forward, Vec3 up, int tick) {
        double endpointProgress = tick <= FISSURE_SURGE_END_TICK
            ? 1.0D : Math.max(0.0D, 1.0D - (tick - FISSURE_SURGE_END_TICK)
                / (double) (FISSURE_RETRACTION_END_TICK - FISSURE_SURGE_END_TICK));
        Vec3 end = start.lerp(target, endpointProgress);
        double controlDistance = Math.min(20.0D, Math.max(1.0D, tick));
        Vec3 control = start.add(forward.scale(controlDistance));
        List<Vec3> path = new ArrayList<>(21);
        for (int index = 0; index <= 20; index++) {
            double progress = index / 20.0D;
            double inverse = 1.0D - progress;
            Vec3 point = start.scale(inverse * inverse)
                .add(control.scale(2.0D * inverse * progress))
                .add(end.scale(progress * progress));
            path.add(point.add(up.scale(Math.sin(progress * Math.PI) * 0.15D)));
        }
        return path;
    }

    private static List<Vec3> fissureMouthPoints(List<Vec3> path) {
        List<Vec3> mouths = new ArrayList<>(FISSURE_MOUTH_COUNT);
        for (int index = 0; index < FISSURE_MOUTH_COUNT; index++) {
            double progress = index / (double) (FISSURE_MOUTH_COUNT - 1);
            double pathIndex = progress * (path.size() - 1);
            int lower = Math.min(path.size() - 1, (int) pathIndex);
            int upper = Math.min(path.size() - 1, lower + 1);
            mouths.add(path.get(lower).lerp(path.get(upper), pathIndex - lower));
        }
        return mouths;
    }

    private static void playFissureExtensionSounds(ServerLevel level, LivingEntity owner,
                                                   List<Vec3> path, int tick) {
        Vec3 tip = path.get(path.size() - 1);
        if (tick == 1) {
            playFissureTipAndFrontSound(level, owner, tip,
                "block.honey_block.slide", 1.0F, 0.5F);
            playFissureTipAndFrontSound(level, owner, tip,
                "entity.warden.emerge", 1.0F, 1.35F);
        }
        if (tick >= 2 && tick % 2 == 0) {
            float pitch = 0.55F + (tick - 2) * 0.3F / 8.0F;
            playFissureTipAndFrontSound(level, owner, tip,
                "block.nether_wart_block.break", 1.0F, pitch);
        }
        if (tick >= 3 && tick % 3 == 0) {
            playFissureTipAndFrontSound(level, owner, tip,
                "block.sculk.spread", 1.0F,
                0.6F + level.random.nextFloat() * 0.2F);
        }
        if (tick == 8) {
            playFissureTipAndFrontSound(level, owner, tip,
                "item.trident.riptide_1", 1.0F, 0.65F);
        }
    }

    private static void playFissureTipAndFrontSound(ServerLevel level, LivingEntity owner,
                                                    Vec3 tip, String soundId, float volume,
                                                    float pitch) {
        playBiokinesesSound(level, tip, soundId, volume, pitch);
        if (tip.distanceToSqr(owner.position()) >= 225.0D) {
            Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
            playBiokinesesSound(level, owner.position().add(forward.scale(10.0D)),
                soundId, volume, pitch);
        }
    }

    private static void playFissureMouthSniffSounds(ServerLevel level, List<Vec3> mouths) {
        for (int index = 0; index < mouths.size(); index += 2) {
            playBiokinesesSound(level, mouths.get(index), "entity.warden.sniff", 1.0F,
                0.65F + level.random.nextFloat() * 0.3F);
        }
    }

    private static void playFissureMouthAmbientSounds(ServerLevel level, List<Vec3> mouths) {
        for (int index = 0; index < mouths.size(); index += 2) {
            playBiokinesesSound(level, mouths.get(index), "block.conduit.ambient",
                1.0F, 0.65F);
        }
    }

    private static void playFissureMouthGuardianSounds(ServerLevel level, List<Vec3> mouths) {
        for (int index = 0; index < mouths.size(); index += 2) {
            playBiokinesesSound(level, mouths.get(index), "entity.guardian.ambient",
                0.8F, 0.75F);
        }
    }

    private static void playFissureLightningMouthSounds(ServerLevel level, List<Vec3> mouths) {
        for (int index = 0; index < mouths.size(); index += 2) {
            playBiokinesesSound(level, mouths.get(index),
                "entity.lightning_bolt.impact", 1.0F, 1.25F);
        }
    }

    private static void playFissureSurgeSounds(ServerLevel level, LivingEntity owner,
                                               List<Vec3> path, int tick) {
        if (tick >= FISSURE_STRIKE_TICK + 1 && tick <= FISSURE_STRIKE_TICK + 3) {
            int distance = (tick - FISSURE_STRIKE_TICK) * 5;
            Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
            playBiokinesesSound(level, owner.position().add(forward.scale(distance)),
                "item.trident.riptide_3", 1.0F,
                0.85F + level.random.nextFloat() * 0.4F);
        }
        if (tick >= FISSURE_STRIKE_TICK + 6
            && (tick - (FISSURE_STRIKE_TICK + 6)) % 2 == 0) {
            playBiokinesesSound(level, owner.position(), "entity.player.attack.sweep",
                1.0F, 1.0F + level.random.nextFloat() * 0.5F);
        }
        if (tick >= FISSURE_STRIKE_TICK + 7
            && (tick - (FISSURE_STRIKE_TICK + 7)) % FISSURE_SURGE_MOUTH_SOUND_INTERVAL == 0) {
            List<Vec3> mouths = fissureMouthPoints(path);
            Set<Integer> selected = new HashSet<>();
            int mouthCount = mouths.size() / 2;
            while (selected.size() < Math.min(2, mouthCount)) {
                selected.add(level.random.nextInt(mouthCount) * 2);
            }
            for (int index : selected) {
                playBiokinesesSound(level, mouths.get(index),
                    "entity.evoker_fangs.attack", 1.0F,
                    1.0F + level.random.nextFloat() * 0.4F);
            }
        }
    }

    private static void playFissureRetractionSounds(ServerLevel level, LivingEntity owner,
                                                    List<Vec3> mouths) {
        for (int index = 0; index < mouths.size(); index += 2) {
            playBiokinesesSound(level, mouths.get(index),
                "block.honey_block.slide", 1.0F, 0.7F);
        }
        playBiokinesesSound(level, owner.position(),
            "block.conduit.deactivate", 1.0F, 0.85F);
    }

    private static void spawnFissureInhaleParticles(ServerLevel level, List<Vec3> mouths,
                                                    int[] cooldowns, RandomSource random) {
        for (int index = 0; index < mouths.size() && index < cooldowns.length; index++) {
            if (cooldowns[index] > 0) {
                cooldowns[index]--;
                continue;
            }

            Vec3 mouth = mouths.get(index);
            level.sendParticles(ModParticles.INHALE.get(), mouth.x, mouth.y, mouth.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
            cooldowns[index] = FISSURE_INHALE_PARTICLE_LIFETIME
                + random.nextInt(FISSURE_INHALE_RANDOM_DELAY + 1);
        }
    }

    private static void pullFissureTargets(ServerLevel level, LivingEntity owner, List<Vec3> mouths) {
        if (mouths.isEmpty()) {
            return;
        }
        Vec3 min = mouths.get(0);
        Vec3 max = min;
        for (Vec3 mouth : mouths) {
            min = new Vec3(Math.min(min.x, mouth.x), Math.min(min.y, mouth.y), Math.min(min.z, mouth.z));
            max = new Vec3(Math.max(max.x, mouth.x), Math.max(max.y, mouth.y), Math.max(max.z, mouth.z));
        }
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(min, max).inflate(FISSURE_MOUTH_RADIUS), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 targetPoint = bodyPoint(target, target.getBbHeight() * 0.5D);
            Vec3 nearest = nearestPoint(mouths, targetPoint);
            Vec3 pull = nearest.subtract(targetPoint);
            double distanceSqr = pull.lengthSqr();
            if (distanceSqr > FISSURE_MOUTH_RADIUS * FISSURE_MOUTH_RADIUS
                || distanceSqr < 1.0E-8D) {
                continue;
            }
            double distance = Math.sqrt(distanceSqr);
            MovementHelper.addVelocity(target, CombatGravityFrame.local(pull.scale(
                (0.025D + (1.0D - distance / FISSURE_MOUTH_RADIUS) * 0.16D) / distance)));
        }
    }

    private static void pullFissureBlocks(ServerLevel level, LivingEntity owner, List<Vec3> mouths) {
        if (!level.getGameRules().getBoolean(net.mcreator.kimetsunoyaiba.init.KimetsunoyaibaModGameRules.KIMETSUBLOCKBREAK)) {
            return;
        }
        for (Vec3 mouth : mouths) {
            BlockPos pos = BlockPos.containing(mouth.add(
                owner.getRandom().nextDouble() * 20.0D - 10.0D,
                owner.getRandom().nextDouble() * 20.0D - 10.0D,
                owner.getRandom().nextDouble() * 20.0D - 10.0D));
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(level, pos) < 0.0F) {
                continue;
            }
            FallingBlockEntity fallingBlock = FallingBlockEntity.fall(level, pos, state);
            Vec3 pull = mouth.subtract(Vec3.atCenterOf(pos));
            if (pull.lengthSqr() > 1.0E-8D) {
                fallingBlock.setDeltaMovement(pull.normalize().scale(0.35D));
            }
            playBiokinesesSound(level, Vec3.atCenterOf(pos),
                owner.getRandom().nextBoolean()
                    ? "block.grass.break" : "block.gravel.break",
                1.0F, 1.0F);
        }
    }

    private static Vec3 nearestPoint(List<Vec3> points, Vec3 position) {
        Vec3 nearest = points.get(0);
        double nearestDistance = nearest.distanceToSqr(position);
        for (int index = 1; index < points.size(); index++) {
            Vec3 point = points.get(index);
            double distance = point.distanceToSqr(position);
            if (distance < nearestDistance) {
                nearest = point;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private static void spawnFissureStrike(ServerLevel level, LivingEntity owner, List<Vec3> path,
                                            List<UUID> sparks) {
        for (Vec3 point : path) {
            level.sendParticles(ParticleTypes.FLASH, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        for (int index = 0; index < FISSURE_SPARK_COUNT; index++) {
            UUID sparkId = UUID.randomUUID();
            sparks.add(sparkId);
            Vec3 start = path.get((index * (path.size() - 1)) / (FISSURE_SPARK_COUNT - 1));
            Vec3 end = start.add(randomUnitVector(owner.getRandom()).scale(5.0D));
            sendFissureSpark(level, sparkId, start, end, true, 10);
        }
        playBiokinesesSound(level, owner.position(),
            "entity.warden.sonic_boom", 1.0F, 1.0F);
        playBiokinesesSound(level, owner.position(),
            "entity.lightning_bolt.thunder", 1.0F, 1.0F);
        playBiokinesesSound(level, owner.position(),
            "entity.warden.attack_impact", 1.0F, 0.75F);
    }

    private static void paralyzeFissureTargets(ServerLevel level, LivingEntity owner, List<Vec3> path) {
        Vec3 min = path.get(0);
        Vec3 max = min;
        for (Vec3 point : path) {
            min = new Vec3(Math.min(min.x, point.x), Math.min(min.y, point.y), Math.min(min.z, point.z));
            max = new Vec3(Math.max(max.x, point.x), Math.max(max.y, point.y), Math.max(max.z, point.z));
        }
        List<Vec3> mouths = fissureMouthPoints(path);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(min, max).inflate(FISSURE_PATH_RADIUS + 1.0D), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 targetPoint = bodyPoint(target, target.getBbHeight() * 0.5D);
            boolean nearPath = false;
            for (int index = 1; index < path.size(); index++) {
                if (distanceToSegmentSqr(targetPoint, path.get(index - 1), path.get(index))
                    <= (FISSURE_PATH_RADIUS + target.getBbWidth() * 0.5D)
                        * (FISSURE_PATH_RADIUS + target.getBbWidth() * 0.5D)) {
                    nearPath = true;
                    break;
                }
            }
            if (!nearPath && nearestPoint(mouths, targetPoint).distanceToSqr(targetPoint)
                > 36.0D) {
                continue;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                FISSURE_EFFECT_TICKS, 19, false, false, true));
            MobEffect suffocation = KnYEffects.getSuffocationEffect();
            if (suffocation != null) {
                target.addEffect(new MobEffectInstance(suffocation,
                    FISSURE_EFFECT_TICKS, 0, false, false, true));
            }
            MovementHelper.setVelocity(target, Vec3.ZERO);
            cancelShockwaveTargetActions(target);
            scheduleShockwaveLightningParticles(owner, target);
        }
    }

    private static void updateFissureTentacles(ServerLevel level, LivingEntity owner, Vec3 target,
                                               Vec3 forward, Vec3 up, int tick) {
        double surgeProgress = Math.min(1.0D, (tick - FISSURE_STRIKE_TICK)
            / (double) (FISSURE_SURGE_END_TICK - FISSURE_STRIKE_TICK));
        double surgeDuration = FISSURE_SURGE_END_TICK - FISSURE_STRIKE_TICK;
        Vec3 side = up.cross(forward);
        if (side.lengthSqr() < 1.0E-8D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            side = side.normalize();
        }
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            double phase = arm * FISSURE_TENTACLE_PHASE_STEP;
            double armDelay = arm * FISSURE_TENTACLE_DELAY;
            double delayedProgress = Math.max(0.0D, Math.min(1.0D,
                (surgeProgress * surgeDuration - armDelay) / (surgeDuration - armDelay)));
            double easedProgress = delayedProgress * delayedProgress
                * (3.0D - 2.0D * delayedProgress);
            double swingPhase = tick * 0.55D - phase;
            double swingEnvelope = Math.sin(delayedProgress * Math.PI);
            Vec3 radialOffset = side.scale(Math.cos(phase) * 3.0D)
                .add(up.scale(Math.sin(phase) * 3.0D));
            Vec3 swingOffset = side.scale(Math.sin(swingPhase) * FISSURE_TENTACLE_SWING * swingEnvelope)
                .add(up.scale(Math.cos(swingPhase * 0.83D) * FISSURE_TENTACLE_SWING
                    * 0.55D * swingEnvelope));
            Vec3 endpoint = target.add(radialOffset).add(swingOffset);
            Vec3 armStart = fissureArmAnchor(owner);
            Vec3 current = bezierPoint(armStart,
                armStart.add(forward.scale(14.0D)).add(swingOffset.scale(0.35D)),
                target.subtract(forward.scale(12.0D)).add(radialOffset.scale(0.6D)), endpoint,
                easedProgress);
            BiokinesesArmController.setAbilityTarget(owner, arm, current);
            List<Vec3> tentaclePath = buildWhipPath(
                armAnchor(owner, arm % 2 == 0), current, swingOffset, 0.35D,
                owner.getId() + arm * 31 + tick);
            damageBoneWhipPath(level, owner, tentaclePath, FISSURE_DAMAGE, 0.9D);
            Vec3 slash = tentaclePath.get(tentaclePath.size() - 1);
            level.sendParticles(ModParticles.BLACKRED_SLASH.get(), slash.x, slash.y, slash.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static Vec3 bezierPoint(Vec3 start, Vec3 firstControl, Vec3 secondControl, Vec3 end,
                                     double progress) {
        double inverse = 1.0D - progress;
        return start.scale(inverse * inverse * inverse)
            .add(firstControl.scale(3.0D * inverse * inverse * progress))
            .add(secondControl.scale(3.0D * inverse * progress * progress))
            .add(end.scale(progress * progress * progress));
    }

    private static void sendFissureSpark(ServerLevel level, UUID sparkId, Vec3 start, Vec3 end,
                                         boolean spawn, int lifetime) {
        ModNetworking.sendToNearby(new ThunderLightningSparkSyncPacket(
            sparkId, true, spawn, start, end, Vec3.ZERO, randomUnitVector(level.getRandom()).scale(2.0D),
            WHITE, WHITE, 0.1F, lifetime, true), level, start.x, start.y, start.z, 128.0D);
    }

    private static void clearFissureSparks(ServerLevel level, List<UUID> sparks, LivingEntity owner) {
        Vec3 position = owner.position();
        for (UUID sparkId : sparks) {
            ModNetworking.sendToNearby(new ThunderLightningSparkSyncPacket(
                sparkId, false, false, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO,
                WHITE, WHITE, 0.1F, 1, true), level,
                position.x, position.y, position.z, 128.0D);
        }
        sparks.clear();
    }

    private static void executeDemonKingsBloodDance(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        CombatGravityFrame.run(entity, () -> {
            List<LivingEntity> targets = selectBloodDanceTargets(serverLevel, entity);
            List<BoneWhipEntity> whips = new ArrayList<>();
            List<LivingEntity> whipTargets = new ArrayList<>();
            List<Integer> whipTargetIndices = new ArrayList<>();
            List<Boolean> whipAttached = new ArrayList<>();
            boolean[] tentacleAttached = new boolean[IBiokinesesArmData.ARM_COUNT];
            UUID stageAuraId = UUID.randomUUID();
            UUID innerStageAuraId = UUID.randomUUID();
            setModelVariant(entity, 2);
            BiokinesesArmController.claimAllForAbility(entity);
            GuardStateHelper.setGuardState(entity, BLOOD_DANCE_DAMAGE, formId, true);
            playBiokinesesAnimation(entity, "kneel", BLOOD_DANCE_TARGET_TICK + 1);

            for (int index = IBiokinesesArmData.ARM_COUNT; index < targets.size(); index++) {
                LivingEntity target = targets.get(index);
                Vec3 start = shockwaveCenter(entity);
                Vec3 end = bloodDanceAcquisitionPoint(entity, target, index, 0);
                BoneWhipEntity whip = createBoneWhip(serverLevel, entity, start, end,
                    buildWhipPath(start, end, GravityDirectionHelper.localToWorld(entity,
                        new Vec3(0.0D, 1.5D, 0.0D)), 0.35D, entity.getId() + index),
                    BLOOD_DANCE_CLEANUP_TICK + 2);
                if (whip != null) {
                    whips.add(whip);
                    whipTargets.add(target);
                    whipTargetIndices.add(index);
                    whipAttached.add(false);
                } else {
                    targets.set(index, null);
                }
            }

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private final Map<Integer, Vec3> previousTips = new HashMap<>();
                private final Vec3 movementLockOrigin = entity.position();

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardBoneWhips(whips, true);
                        clearAura(serverLevel, entity, stageAuraId);
                        clearAura(serverLevel, entity, innerStageAuraId);
                        BiokinesesArmController.retract(entity);
                        clearAbilityTargets(entity);
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        cleanupForm(entity);
                        return;
                    }

                    Vec3 movementUp = GravityDirectionHelper.localToWorld(entity,
                        new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                    lockFormMovementAllowGravity(entity, movementLockOrigin, movementUp);
                    updateBloodDanceAuras(serverLevel, entity, stageAuraId, innerStageAuraId, tick);
                    playBloodDanceAudio(serverLevel, entity, tick);
                    playBloodDanceAnimation(entity, tick);

                    if (tick <= BLOOD_DANCE_TARGET_TICK) {
                        limitMovement(entity, 0.0D);
                        updateBloodDanceAcquisition(entity, targets, tentacleAttached, tick);
                        for (int index = 0; index < whipTargets.size(); index++) {
                            LivingEntity target = whipTargets.get(index);
                            if (target == null || !target.isAlive()) {
                                continue;
                            }
                            Vec3 start = shockwaveCenter(entity);
                            Vec3 targetPoint = bloodDanceAcquisitionPoint(entity, target,
                                index + IBiokinesesArmData.ARM_COUNT, tick);
                            List<Vec3> path = buildWhipPath(start, targetPoint,
                                GravityDirectionHelper.localToWorld(entity,
                                    new Vec3(0.0D, 1.5D, 0.0D)),
                                0.35D, entity.getId() + index * 13 + tick);
                            updateBoneWhip(whips.get(index), start, targetPoint,
                                GravityDirectionHelper.localToWorld(entity,
                                    new Vec3(0.0D, 1.0D, 0.0D)), path);
                            if (targetPoint.distanceTo(bodyPoint(target, target.getBbHeight() * 0.5D))
                                <= 1.75D) {
                                whipAttached.set(index, true);
                            } else if (tick == BLOOD_DANCE_TARGET_TICK) {
                                whipTargets.set(index, null);
                                targets.set(whipTargetIndices.get(index), null);
                            }
                        }
                    } else if (tick <= BLOOD_DANCE_DANCE_END_TICK) {
                        if (tick == BLOOD_DANCE_TARGET_TICK + 1) {
                            attachAbilityTargets(entity, targets);
                        }
                        updateBloodDanceArms(entity, targets, tentacleAttached, tick,
                            serverLevel, previousTips);

                        for (int index = 0; index < whipTargets.size(); index++) {
                            LivingEntity target = whipTargets.get(index);
                            BoneWhipEntity whip = whips.get(index);
                            if (!whip.isAlive()) {
                                continue;
                            }
                            Vec3 start = shockwaveCenter(entity);
                            boolean attached = whipAttached.get(index)
                                && target != null && target.isAlive();
                            Vec3 targetPoint = attached
                                ? bloodDanceTargetPoint(entity,
                                    index + IBiokinesesArmData.ARM_COUNT, tick)
                                : bloodDanceFormationPoint(entity,
                                    index + IBiokinesesArmData.ARM_COUNT, tick);
                            List<Vec3> path = buildWhipPath(start, targetPoint,
                                bloodDancePathBend(entity, index + IBiokinesesArmData.ARM_COUNT,
                                    tick, targetPoint),
                                0.65D, entity.getId() + index * 13 + tick);
                            updateBoneWhip(whip, start, targetPoint,
                                GravityDirectionHelper.localToWorld(entity,
                                    new Vec3(0.0D, 1.0D, 0.0D)), path);
                            if (attached) {
                                moveDanceTarget(target, targetPoint);
                                spinDanceTarget(target, tick,
                                    index + IBiokinesesArmData.ARM_COUNT);
                            }
                            spawnBloodDanceTipTrail(serverLevel, previousTips,
                                index + IBiokinesesArmData.ARM_COUNT,
                                path.get(path.size() - 1), tick);
                        }

                        if (tick % 10 == 0) {
                            damageBloodDanceTargets(serverLevel, entity, targets);
                            spawnBloodDanceBeat(serverLevel, entity, targets, tick);
                        }
                    } else if (tick <= BLOOD_DANCE_RETRACTION_END_TICK
                        && tick == BLOOD_DANCE_DANCE_END_TICK + 1) {
                        clearAbilityTargets(entity);
                        BiokinesesArmController.retract(entity);
                        retractBloodDanceWhips(whips, entity);
                    }

                    if (tick == BLOOD_DANCE_CLEANUP_TICK) {
                        discardBoneWhips(whips, true);
                        clearAbilityTargets(entity);
                        clearAura(serverLevel, entity, stageAuraId);
                        clearAura(serverLevel, entity, innerStageAuraId);
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        playBiokinesesAnimation(entity, "end_anim",
                            BLOOD_DANCE_END_ANIMATION_TICKS);
                        AbilityScheduler.scheduleOnce(entity,
                            () -> stopBiokinesesAnimation(entity),
                            BLOOD_DANCE_END_ANIMATION_TICKS);
                    }
                    tick++;
                }
            }, 1, BLOOD_DANCE_CLEANUP_TICK + 1);
        });
    }

    private static void updateBloodDanceAcquisition(LivingEntity owner,
                                                    List<LivingEntity> targets,
                                                    boolean[] attached, int tick) {
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            if (arm >= targets.size()) {
                BiokinesesArmController.setAbilityTarget(owner, arm,
                    bloodDanceFlailPoint(owner, arm, tick));
                continue;
            }
            LivingEntity target = targets.get(arm);
            if (target == null || !target.isAlive()) {
                BiokinesesArmController.setAbilityTarget(owner, arm,
                    bloodDanceFlailPoint(owner, arm, tick));
                continue;
            }
            Vec3 endpoint = bloodDanceAcquisitionPoint(owner, target, arm, tick);
            BiokinesesArmController.setAbilityTarget(owner, arm, endpoint);
            if (endpoint.distanceTo(bodyPoint(target, target.getBbHeight() * 0.5D))
                <= 1.75D) {
                attached[arm] = true;
            } else if (tick == BLOOD_DANCE_TARGET_TICK && !attached[arm]) {
                targets.set(arm, null);
            }
        }
    }

    private static void updateBloodDanceArms(LivingEntity owner, List<LivingEntity> targets,
                                             boolean[] attached, int tick, ServerLevel level,
                                             Map<Integer, Vec3> previousTips) {
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            LivingEntity target = arm < targets.size() ? targets.get(arm) : null;
            Vec3 endpoint;
            if (attached[arm] && target != null && target.isAlive()) {
                endpoint = bloodDanceTargetPoint(owner, arm, tick);
                moveDanceTarget(target, endpoint);
                spinDanceTarget(target, tick, arm);
            } else {
                endpoint = bloodDanceFormationPoint(owner, arm, tick);
            }
            BiokinesesArmController.setAbilityTarget(owner, arm, endpoint);
            spawnBloodDanceTipTrail(level, previousTips, arm, endpoint, tick);
        }
    }

    private static Vec3 bloodDanceAcquisitionPoint(LivingEntity owner, LivingEntity target,
                                                   int index, int tick) {
        Vec3 start = shockwaveCenter(owner);
        Vec3 targetPoint = bodyPoint(target, target.getBbHeight() * 0.5D);
        Vec3 delta = targetPoint.subtract(start);
        double distance = delta.length();
        if (distance < 1.0E-6D) {
            return targetPoint;
        }
        double progress = Math.min(1.0D, tick * 2.0D / distance);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        double arcHeight = Math.min(4.0D, distance * 0.3D)
            * Math.sin(progress * Math.PI);
        double phase = index * 0.7D + owner.getId() * 0.11D;
        Vec3 lateral = randomPerpendicular(delta.normalize())
            .scale(Math.sin(progress * Math.PI + phase) * 0.45D
                * Math.sin(progress * Math.PI));
        return start.lerp(targetPoint, progress).add(up.scale(arcHeight)).add(lateral);
    }

    private static Vec3 bloodDanceFlailPoint(LivingEntity owner, int index, int tick) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        return massacreWhipTarget(owner, center, forward, up, index, tick, 25.0D);
    }

    private static void spinDanceTarget(LivingEntity target, int tick, int index) {
        float yawDelta = 24.0F + (float) Math.sin(tick * 0.73D + index * 1.9D) * 28.0F;
        Vec2 current = CombatGravityFrame.rotation(target);
        float pitch = (float) Math.sin(tick * 0.91D + index * 1.37D) * 65.0F;
        Vec2 nativeRotation = CombatGravityFrame.nativeRotation(target,
            current.y + yawDelta, pitch);
        target.setYRot(nativeRotation.y);
        target.setYHeadRot(nativeRotation.y);
        target.setXRot(nativeRotation.x);
    }

    private static void retractBloodDanceWhips(List<BoneWhipEntity> whips, LivingEntity owner) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        for (BoneWhipEntity whip : whips) {
            if (whip.isAlive()) {
                whip.beginRetract(center, center, forward, up);
            }
        }
        whips.clear();
    }

    private static void executeAbhorrentGalaxy(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        CombatGravityFrame.run(entity, () -> {
            List<FleshVineEntity> vines = new ArrayList<>();
            List<BloodTornadoEntity> tornados = new ArrayList<>();
            UUID darkAuraId = UUID.randomUUID();
            UUID redAuraClockwiseId = UUID.randomUUID();
            UUID redAuraCounterClockwiseId = UUID.randomUUID();
            UUID coreAuraId = UUID.randomUUID();
            Vec3 startPosition = entity.position();
            Vec3 up = GravityDirectionHelper.localToWorld(entity,
                new Vec3(0.0D, 1.0D, 0.0D)).normalize();
            Vec3 levitationGround = findAbhorrentLevitationGround(serverLevel, entity,
                startPosition, up);
            double initialHeight = Math.max(0.0D,
                startPosition.subtract(levitationGround).dot(up));
            double levitationRise = Math.max(0.0D,
                ABHORRENT_LEVITATION_MAX_HEIGHT - Math.min(
                    ABHORRENT_LEVITATION_MAX_HEIGHT, initialHeight));
            setModelVariant(entity, 1);
            BiokinesesArmController.claimAllForAbility(entity);
            GuardStateHelper.setGuardState(entity, ABHORRENT_DAMAGE, formId, true);
            AnimationHelper.playAnimation(entity, "right_arm_chargeup", ABHORRENT_CHARGE_END_TICK);

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private boolean tentaclesRetracting;
                private boolean vinesRetracting;
                private final int[][] inhaleCooldowns =
                    new int[4][ABHORRENT_MOUTH_COUNT];
                private int nextMouthSniffTick = ABHORRENT_CHARGE_END_TICK;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        retractAbhorrentVines(vines, entity);
                        discardBloodTornados(tornados);
                        clearAura(serverLevel, entity, darkAuraId);
                        clearAura(serverLevel, entity, redAuraClockwiseId);
                        clearAura(serverLevel, entity, redAuraCounterClockwiseId);
                        clearAura(serverLevel, entity, coreAuraId);
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                            tentaclesRetracting = true;
                        }
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        cleanupForm(entity);
                        return;
                    }

                    applyAbhorrentLevitation(entity, levitationGround, initialHeight,
                        levitationRise, up, tick);
                    Vec3 center = shockwaveCenter(entity);
                    Vec3 forward = gravityHorizontalForward(entity);
                    updateAbhorrentCore(serverLevel, entity, coreAuraId, tick, tick == 0,
                        ABHORRENT_CLEANUP_TICK + 2);
                    if (tick <= ABHORRENT_CHARGE_END_TICK) {
                        limitMovement(entity, 0.25D);
                        updateAbhorrentAuras(serverLevel, entity, darkAuraId, redAuraClockwiseId,
                            redAuraCounterClockwiseId, tick);
                        if (tick == 0) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "entity.elder_guardian.curse", 1.0F, 0.6F);
                        }
                        spawnAbhorrentChargeSpiralParticles(serverLevel, center, forward, up, tick);
                        setAbhorrentArmTargets(entity, tick, 3.0D);
                    } else if (tick == ABHORRENT_CHARGE_END_TICK + 1) {
                        clearAura(serverLevel, entity, darkAuraId);
                        clearAura(serverLevel, entity, redAuraClockwiseId);
                        clearAura(serverLevel, entity, redAuraCounterClockwiseId);
                    }
                    if (tick == ABHORRENT_CHARGE_END_TICK) {
                        spawnAbhorrentVines(serverLevel, entity, vines);
                        spawnAbhorrentTornados(serverLevel, entity, tornados, center, forward, up);
                        AnimationHelper.playAnimation(entity, "summon", ABHORRENT_DANCE_END_TICK - tick + 1);
                    }
                    if (tick >= ABHORRENT_CHARGE_END_TICK && tick <= ABHORRENT_DANCE_END_TICK) {
                        setAbhorrentArmTargets(entity, tick, 25.0D);
                        List<List<Vec3>> vinePaths =
                            updateAbhorrentVines(entity, vines, tick, center, forward, up);
                        nextMouthSniffTick = spawnAbhorrentInhaleEffects(serverLevel,
                            vinePaths, inhaleCooldowns, tick, nextMouthSniffTick,
                            entity.getRandom());
                        updateAbhorrentTornados(entity, tornados, center, forward, up, tick);
                        pullAbhorrentTargets(serverLevel, entity, center, up);
                        if (tick % 4 == 0) {
                            spawnAbhorrentLances(serverLevel, entity, center, forward, up, tick);
                        }
                        if (tick % 10 == 0) {
                            damageAbhorrentDisk(serverLevel, entity, center, up);
                            Vec3 explosion = randomDiskPoint(center, up, entity.getRandom());
                            serverLevel.explode(entity, explosion.x, explosion.y, explosion.z,
                                1.0F, Level.ExplosionInteraction.MOB);
                        }
                    } else if (tick > ABHORRENT_DANCE_END_TICK
                        && tick <= ABHORRENT_RETRACTION_END_TICK) {
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                            tentaclesRetracting = true;
                        }
                        if (!vinesRetracting) {
                            retractAbhorrentVines(vines, entity);
                            vinesRetracting = true;
                        }
                    }
                    if (tick == ABHORRENT_CLEANUP_TICK) {
                        retractAbhorrentVines(vines, entity);
                        discardBloodTornados(tornados);
                        clearAura(serverLevel, entity, darkAuraId);
                        clearAura(serverLevel, entity, redAuraClockwiseId);
                        clearAura(serverLevel, entity, redAuraCounterClockwiseId);
                        clearAura(serverLevel, entity, coreAuraId);
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                            tentaclesRetracting = true;
                        }
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                    }
                    tick++;
                }
            }, 1, ABHORRENT_CLEANUP_TICK + 1);
        });
    }

    private static List<LivingEntity> selectBloodDanceTargets(ServerLevel level, LivingEntity owner) {
        List<LivingEntity> targets = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class,
            owner.getBoundingBox().inflate(25.0D), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator()
                && EnhancedLoveForms.isTargetable(owner, candidate)));
        Collections.shuffle(targets, new java.util.Random(owner.getRandom().nextLong()));
        return targets.size() > 15 ? new ArrayList<>(targets.subList(0, 15)) : targets;
    }

    private static Vec3 bloodDanceTargetPoint(LivingEntity owner, int index, int tick) {
        return bloodDanceFormationPoint(owner, index, tick);
    }

    private static Vec3 bloodDanceFormationPoint(LivingEntity owner, int index, int tick) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        Vec3 point;
        if (tick < 28) {
            point = bloodDanceOpeningPoint(center, forward, up, index, tick);
        } else if (tick < 34) {
            double progress = smoothStep((tick - 28) / 6.0D);
            point = bloodDanceOpeningPoint(center, forward, up, index, tick).lerp(
                bloodDanceSpiralPoint(center, forward, up, index, tick), progress);
        } else if (tick < 42) {
            point = bloodDanceSpiralPoint(center, forward, up, index, tick);
        } else if (tick < 48) {
            double progress = smoothStep((tick - 42) / 6.0D);
            point = bloodDanceSpiralPoint(center, forward, up, index, tick).lerp(
                bloodDanceFlowerPoint(center, forward, up, index, tick), progress);
        } else if (tick < 57) {
            point = bloodDanceFlowerPoint(center, forward, up, index, tick);
        } else if (tick < 63) {
            double progress = smoothStep((tick - 57) / 6.0D);
            point = bloodDanceFlowerPoint(center, forward, up, index, tick).lerp(
                bloodDanceCrescendoPoint(center, forward, up, index, tick), progress);
        } else {
            point = bloodDanceCrescendoPoint(center, forward, up, index, tick);
        }
        double driftPhase = owner.getId() * 0.17D + index * 1.41D;
        point = point.add(horizontalDirection(forward, up,
            tick * 0.09D + driftPhase).scale(Math.sin(tick * 0.11D + driftPhase) * 0.4D))
            .add(up.scale(Math.cos(tick * 0.13D + driftPhase) * 0.3D));
        if (tick >= 20 && tick <= 70 && tick % 10 == 0) {
            point = center.lerp(point, 0.76D);
        }
        return clampBloodDancePoint(center, point, BLOOD_DANCE_FORMATION_RADIUS);
    }

    private static Vec3 bloodDanceOpeningPoint(Vec3 center, Vec3 forward, Vec3 up,
                                               int index, int tick) {
        double progress = Math.max(0.0D, Math.min(1.0D, (tick - 16) / 14.0D));
        double direction = (index & 1) == 0 ? 1.0D : -1.0D;
        double phase = index * Math.PI * 2.0D / BLOOD_DANCE_MAX_APPENDAGES;
        double angle = phase + direction * progress * Math.PI * 1.7D
            + Math.sin(progress * Math.PI + index) * 0.12D;
        double radius = BLOOD_DANCE_STAGE_RADIUS
            + 14.0D * Math.sin(progress * Math.PI);
        Vec3 radial = horizontalDirection(forward, up, angle);
        return center.add(radial.scale(radius)).add(up.scale(
            Math.sin(angle * 2.0D + progress * Math.PI) * 1.8D
                + ((index % 3) - 1) * 0.35D));
    }

    private static Vec3 bloodDanceSpiralPoint(Vec3 center, Vec3 forward, Vec3 up,
                                              int index, int tick) {
        double progress = Math.max(0.0D, Math.min(1.0D, (tick - 31) / 14.0D));
        int order = index / 2;
        double direction = (index & 1) == 0 ? 1.0D : -1.0D;
        double angle = index * Math.PI * 2.0D / BLOOD_DANCE_MAX_APPENDAGES
            + direction * (progress * Math.PI * 2.4D + order * 0.32D)
            + Math.sin(progress * Math.PI * 2.0D + index) * 0.1D;
        double radius = 9.0D + order * 1.35D + Math.sin(progress * Math.PI) * 2.0D;
        Vec3 radial = horizontalDirection(forward, up, angle);
        return center.add(radial.scale(radius)).add(up.scale(
            Math.sin(progress * Math.PI * 2.0D + order * 0.7D) * 3.5D));
    }

    private static Vec3 bloodDanceFlowerPoint(Vec3 center, Vec3 forward, Vec3 up,
                                              int index, int tick) {
        double progress = Math.max(0.0D, Math.min(1.0D, (tick - 46) / 14.0D));
        double bloom = Math.sin(progress * Math.PI);
        int petal = index % 5;
        int loop = index / 5;
        double angle = petal * Math.PI * 2.0D / 5.0D
            + loop * 0.18D + progress * 0.55D;
        double radius = 5.0D + bloom * (10.0D + loop * 1.8D);
        Vec3 radial = horizontalDirection(forward, up, angle);
        Vec3 tangent = horizontalDirection(forward, up, angle + Math.PI * 0.5D);
        return center.add(radial.scale(radius))
            .add(tangent.scale(Math.sin(angle * 2.5D + progress * Math.PI) * 2.0D))
            .add(up.scale(Math.sin(angle * 5.0D + progress * Math.PI) * 2.8D
                + bloom * (loop - 1) * 0.8D));
    }

    private static Vec3 bloodDanceCrescendoPoint(Vec3 center, Vec3 forward, Vec3 up,
                                                 int index, int tick) {
        double rise = Math.max(0.0D, Math.min(1.0D, (tick - 61) / 11.0D));
        double fling = Math.max(0.0D, Math.min(1.0D, (tick - 72) / 4.0D));
        double radius = 15.0D - rise * 11.0D;
        double height = 2.0D + rise * 10.0D;
        if (fling > 0.0D) {
            radius = 4.0D + fling * 20.0D;
            height = 12.0D - fling * 7.0D;
        }
        double direction = (index & 1) == 0 ? 1.0D : -1.0D;
        double angle = index * Math.PI * 2.0D / BLOOD_DANCE_MAX_APPENDAGES
            + direction * (tick - 61) * 0.22D;
        Vec3 radial = horizontalDirection(forward, up, angle);
        return center.add(radial.scale(radius)).add(up.scale(height
            + Math.sin(angle * 2.0D + tick * 0.18D) * 1.2D));
    }

    private static Vec3 bloodDancePathBend(LivingEntity owner, int index, int tick,
                                            Vec3 endpoint) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        double angle = tick * 0.16D + index * 0.73D;
        Vec3 bend = horizontalDirection(forward, up, angle).scale(
            2.0D + Math.sin(tick * 0.2D + index) * 0.7D);
        return bend.add(up.scale(Math.sin(tick * 0.17D + index * 0.9D) * 2.0D))
            .add(endpoint.subtract(center).normalize().scale(0.8D));
    }

    private static Vec3 clampBloodDancePoint(Vec3 center, Vec3 point, double radius) {
        Vec3 offset = point.subtract(center);
        if (offset.lengthSqr() > radius * radius) {
            return center.add(offset.normalize().scale(radius));
        }
        return point;
    }

    private static double smoothStep(double progress) {
        double clamped = Math.max(0.0D, Math.min(1.0D, progress));
        return clamped * clamped * (3.0D - 2.0D * clamped);
    }

    private static void updateBloodDanceAuras(ServerLevel level, LivingEntity owner,
                                              UUID stageAuraId, UUID innerStageAuraId,
                                              int tick) {
        updateAura(level, owner, stageAuraId, BiokinesesAuraTexture.RED_CIRCLES,
            0.72F, 8.0D, 0.5D, -0.15D, tick * 0.035F, 0.035F,
            tick == 0, BLOOD_DANCE_CLEANUP_TICK + 2);
        updateAura(level, owner, innerStageAuraId, BiokinesesAuraTexture.RED_CIRCLES,
            0.46F, 5.2D, 0.5D, -0.12D, -tick * 0.052F, -0.052F,
            tick == 0, BLOOD_DANCE_CLEANUP_TICK + 2);

        if (tick % 3 == 0) {
            Vec3 center = shockwaveCenter(owner);
            Vec3 up = GravityDirectionHelper.localToWorld(owner,
                new Vec3(0.0D, 1.0D, 0.0D)).normalize();
            Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
            for (int index = 0; index < 3; index++) {
                double angle = tick * 0.08D + index * Math.PI * 2.0D / 3.0D;
                Vec3 point = center.add(horizontalDirection(forward, up, angle)
                    .scale(7.3D + Math.sin(tick * 0.17D + index) * 0.4D))
                    .add(up.scale(-0.05D));
                level.sendParticles(ModParticles.BLOOD.get(), point.x, point.y, point.z,
                    1, 0.0D, 0.015D, 0.0D, 0.01D);
            }
        }
    }

    private static void playBloodDanceAnimation(LivingEntity entity, int tick) {
        if (tick == BLOOD_DANCE_TARGET_TICK) {
            playBiokinesesAnimation(entity, "summon", 16);
        } else if (tick == 30 || tick == 35 || tick == 40 || tick == 44) {
            playBiokinesesAnimation(entity, "sword_rotate", tick == 44 ? 3 : 6);
        } else if (tick == 46) {
            playBiokinesesAnimation(entity, "summon", 15);
        } else if (tick == 66) {
            playBiokinesesAnimation(entity, "sword_to_upper", 11);
        } else if (tick == 77) {
            playBiokinesesAnimation(entity, "kneel", 12);
        }
    }

    private static void playBloodDanceAudio(ServerLevel level, LivingEntity owner, int tick) {
        Vec3 center = shockwaveCenter(owner);
        if (tick <= BLOOD_DANCE_TARGET_TICK) {
            if (tick % 3 == 0) {
                float pitch = 0.65F + tick * 0.0067F;
                playBloodDanceSound(level, owner, center, "block.amethyst_block.chime", 0.8F, pitch);
            }
            if (tick == 0) {
                playBloodDanceSound(level, owner, center, "block.sculk_catalyst.bloom", 1.0F, 0.75F);
            } else if (tick == 5) {
                playBloodDanceSound(level, owner, center, "item.trident.riptide_1", 1.0F, 1.15F);
            } else if (tick == 10) {
                playBloodDanceSound(level, owner, center, "entity.evoker_fangs.attack", 1.0F, 1.25F);
            }
            return;
        }

        Vec3 soundPoint = bloodDanceAudioPoint(owner, tick);
        if (tick <= 30) {
            if (tick % 4 == 0) {
                playBloodDanceSound(level, owner, soundPoint, "item.trident.riptide_2", 0.9F, 0.9F);
                playBloodDanceSound(level, owner, center, "entity.player.attack.sweep", 0.8F, 1.35F);
            }
            if (tick % 10 == 0) {
                playBloodDanceSound(level, owner, center, "block.amethyst_block.chime", 0.7F,
                    0.8F + (tick - 20) * 0.01F);
            }
        } else if (tick <= 45) {
            if (tick % 3 == 1) {
                playBloodDanceSound(level, owner, soundPoint, "item.trident.riptide_3", 1.0F, 0.85F);
            }
            if (tick % 4 == 0) {
                playBloodDanceSound(level, owner, soundPoint, "entity.ender_dragon.flap", 0.75F, 1.25F);
            }
            if (tick % 2 == 0) {
                playBloodDanceSound(level, owner, center, "entity.player.attack.crit", 0.8F, 1.1F);
            }
        } else if (tick <= 60) {
            float progress = (tick - 46) / 14.0F;
            float pitch = 0.9F - progress * 0.2F;
            if (tick % 3 == 1) {
                playBloodDanceSound(level, owner, soundPoint, "entity.evoker_fangs.attack", 1.0F, pitch);
            }
            if (tick % 4 == 0) {
                playBloodDanceSound(level, owner, center, "block.honey_block.slide", 0.85F,
                    0.75F - progress * 0.12F);
            }
            if (tick % 5 == 0) {
                playBloodDanceSound(level, owner, soundPoint, "entity.player.attack.sweep", 0.9F,
                    1.5F - progress * 0.35F);
            }
        } else if (tick <= 76) {
            if (tick % 3 == 1) {
                playBloodDanceSound(level, owner, soundPoint, "item.trident.riptide_3", 1.0F, 0.7F);
                playBloodDanceSound(level, owner, center, "entity.evoker_fangs.attack", 0.9F, 1.4F);
            }
            if (tick % 4 == 0) {
                playBloodDanceSound(level, owner, soundPoint, "entity.ender_dragon.flap", 0.8F, 0.85F);
            }
            if (tick == 76) {
                playBloodDanceSound(level, owner, center, "entity.warden.attack_impact", 1.2F, 0.75F);
            }
        } else if (tick <= BLOOD_DANCE_CLEANUP_TICK) {
            if (tick % 3 == 1) {
                playBloodDanceSound(level, owner, soundPoint, "block.honey_block.slide", 0.9F, 0.7F);
            }
            if (tick % 4 == 0) {
                playBloodDanceSound(level, owner, center, "item.trident.riptide_1", 0.8F, 1.2F);
            }
            if (tick == 80) {
                playBloodDanceSound(level, owner, center, "block.conduit.deactivate", 1.0F, 0.8F);
            }
            if (tick == BLOOD_DANCE_CLEANUP_TICK) {
                playBloodDanceSound(level, owner, center, "block.amethyst_block.chime", 0.8F, 0.55F);
            }
        }
    }

    private static Vec3 bloodDanceAudioPoint(LivingEntity owner, int tick) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        double side = (tick & 1) == 0 ? 1.0D : -1.0D;
        return center.add(horizontalDirection(forward, up,
            side * Math.PI * 0.5D).scale(4.0D + (tick % 5)))
            .add(up.scale(1.5D));
    }

    private static void spawnBloodDanceTipTrail(ServerLevel level, Map<Integer, Vec3> previousTips,
                                                int index, Vec3 tip, int tick) {
        Vec3 previous = previousTips.put(index, tip);
        if (previous == null || previous.distanceToSqr(tip) < 0.01D) {
            return;
        }
        int count = tick % 2 == 0 ? 3 : 2;
        for (int point = 1; point <= count; point++) {
            Vec3 trailPoint = previous.lerp(tip, point / (double) (count + 1));
            level.sendParticles(ModParticles.BLACKRED_SLASH.get(), trailPoint.x, trailPoint.y,
                trailPoint.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        level.sendParticles(ModParticles.BLACKRED_SLASH.get(), tip.x, tip.y, tip.z,
            1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private static void spawnBloodDanceBeat(ServerLevel level, LivingEntity owner,
                                            List<LivingEntity> targets, int tick) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        for (int index = 0; index < targets.size(); index++) {
            LivingEntity target = targets.get(index);
            if (target == null || !target.isAlive()) {
                continue;
            }
            Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
            level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), impact.x, impact.y,
                impact.z, 4, 0.22D, 0.22D, 0.22D, 0.03D);
            Vec3 appendagePoint = bloodDanceFormationPoint(owner, index, tick);
            for (int trail = 1; trail <= 3; trail++) {
                Vec3 point = impact.lerp(appendagePoint, trail / 4.0D);
                level.sendParticles(ModParticles.BLACKRED_SLASH.get(), point.x, point.y,
                    point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        for (int index = 0; index < 8; index++) {
            double angle = tick * 0.15D + index * Math.PI * 0.25D;
            Vec3 point = center.add(horizontalDirection(
                GravityDirectionHelper.getLookDirection(owner), up, angle).scale(3.0D))
                .add(up.scale(1.0D + Math.sin(angle) * 0.8D));
            level.sendParticles((index & 1) == 0
                    ? ParticleTypes.CRIMSON_SPORE : ModParticles.BLOOD.get(),
                point.x, point.y, point.z, 1, 0.0D, 0.03D, 0.0D, 0.01D);
        }
    }

    private static void attachAbilityTargets(LivingEntity owner, List<LivingEntity> targets) {
        IBiokinesesArmData data = BiokinesesArmController.data(owner);
        if (data == null) {
            return;
        }
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            LivingEntity target = arm < targets.size() ? targets.get(arm) : null;
            if (target != null && target.isAlive()) {
                data.setHeldEntityId(arm, target.getId());
                data.setTargetEntityId(arm, target.getId());
            }
        }
    }

    private static void clearAbilityTargets(LivingEntity owner) {
        IBiokinesesArmData data = BiokinesesArmController.data(owner);
        if (data == null) {
            return;
        }
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            data.setHeldEntityId(arm, -1);
            data.setTargetEntityId(arm, -1);
        }
    }

    private static void moveDanceTarget(LivingEntity target, Vec3 center) {
        Vec3 feet = center.add(GravityDirectionHelper.localToWorld(target,
            new Vec3(0.0D, -target.getBbHeight() * 0.5D, 0.0D)));
        target.teleportTo(feet.x, feet.y, feet.z);
        MovementHelper.setVelocity(target, Vec3.ZERO);
        target.fallDistance = 0.0F;
    }

    private static void damageBloodDanceTargets(ServerLevel level, LivingEntity owner,
                                                List<LivingEntity> targets) {
        for (LivingEntity target : targets) {
            if (target == null || !target.isAlive()) {
                continue;
            }
            if (Damager.hurt(owner, target, BLOOD_DANCE_DAMAGE, true, false, false, true)) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 9, false, false, false));
                BleedingHandler.applyOrRefreshBleeding(target, 300, 4);
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), impact.x, impact.y, impact.z,
                    2, 0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static void setAbhorrentArmTargets(LivingEntity owner, int tick, double radius) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = gravityHorizontalForward(owner);
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            double angle = tick * 0.16D + arm * Math.PI * 2.0D / IBiokinesesArmData.ARM_COUNT;
            Vec3 radial = horizontalDirection(forward, up, angle);
            Vec3 target = center.add(radial.scale(radius)).add(up.scale(Math.sin(angle * 2.0D) * 2.5D));
            BiokinesesArmController.setAbilityTarget(owner, arm, target);
        }
    }

    private static void setMassacreArmTargets(LivingEntity owner, int tick) {
        setMassacreArmTargets(owner, tick, MASSACRE_AURA_RADIUS);
    }

    private static void setMassacreArmTargets(LivingEntity owner, int tick, double radius) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        int armCount = IBiokinesesArmData.ARM_COUNT;
        for (int arm = 0; arm < armCount; arm++) {
            BiokinesesArmController.setAbilityTarget(owner, arm,
                massacreWhipTarget(owner, center, forward, up, arm, tick, radius));
        }
    }

    private static void setWrathArmTargets(LivingEntity owner, int tick, double radius,
                                           boolean chargeup) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
            Vec3 target;
            if (chargeup) {
                double progress = Math.max(0.0D, Math.min(1.0D,
                    tick / (double) WRATH_CHARGE_END_TICK));
                double angle = arm * Math.PI * 2.0D / IBiokinesesArmData.ARM_COUNT
                    + progress * Math.PI * 3.0D;
                Vec3 radial = horizontalDirection(forward, up, angle)
                    .scale(3.0D - progress * 1.5D);
                double height = 1.5D + progress * 5.0D;
                target = center.add(radial).add(up.scale(height))
                    .add(forward.scale(Math.sin(angle * 1.7D) * 0.75D));
            } else {
                target = massacreWhipTarget(owner, center, forward, up, arm, tick, radius);
            }
            BiokinesesArmController.setAbilityTarget(owner, arm, target);
        }
    }

    private static Vec3 massacreWhipTarget(LivingEntity owner, Vec3 center, Vec3 forward, Vec3 up,
                                           int arm, int tick, double radius) {
        Vec3 current = massacreWhipWaypoint(owner, center, forward, up, arm, tick, radius);
        Vec3 previous = massacreWhipWaypoint(owner, center, forward, up, arm, tick - 1, radius);
        Vec3 next = massacreWhipWaypoint(owner, center, forward, up, arm, tick + 1, radius);
        Vec3 nextNext = massacreWhipWaypoint(owner, center, forward, up, arm, tick + 2, radius);
        Vec3 firstControl = current.add(next.subtract(previous).scale(1.0D / 6.0D));
        Vec3 secondControl = next.subtract(nextNext.subtract(current).scale(1.0D / 6.0D));
        Vec3 target = bezierPoint(current, firstControl, secondControl, next, 0.5D);
        Vec3 offset = target.subtract(center);
        double maxRadius = Math.max(0.5D, radius);
        if (offset.lengthSqr() > maxRadius * maxRadius) {
            target = center.add(offset.normalize().scale(maxRadius));
        }
        return target;
    }

    private static Vec3 massacreWhipWaypoint(LivingEntity owner, Vec3 center, Vec3 forward, Vec3 up,
                                             int arm, int tick, double radius) {
        double phase = owner.getId() * 0.137D + arm * 2.17D;
        double time = tick * MASSACRE_TENTACLE_SPEED - arm * MASSACRE_TENTACLE_DELAY;
        double angle = time * (0.72D + arm * 0.035D)
            + Math.sin(time * 0.83D + phase) * 1.15D
            + Math.cos(time * 1.37D - phase * 0.7D) * 0.45D
            + arm * Math.PI * 2.0D / IBiokinesesArmData.ARM_COUNT;
        double elevation = Math.max(-0.9D, Math.min(0.9D,
            Math.sin(time * 0.67D + phase * 1.3D) * 0.72D
                + Math.cos(time * 0.41D - phase) * 0.22D));
        double radiusFactor = 0.78D + 0.22D
            * (0.5D + 0.5D * Math.sin(time * 0.53D + phase * 0.8D));
        Vec3 horizontal = horizontalDirection(forward, up, angle);
        Vec3 direction = horizontal.scale(Math.cos(elevation))
            .add(up.scale(Math.sin(elevation))).normalize();
        return center.add(direction.scale(Math.max(0.5D, radius) * radiusFactor));
    }

    private static void updateAbhorrentAuras(ServerLevel level, LivingEntity owner, UUID darkAuraId,
                                             UUID redClockwiseId, UUID redCounterClockwiseId, int tick) {
        double darkRadius = 0.5D + tick * 0.12D;
        double redRadius = 3.5D - tick * 0.12D;
        float spin = 0.12F + tick * 0.025F;
        updateAura(level, owner, darkAuraId, BiokinesesAuraTexture.DARK, 0.9F, darkRadius,
            10.0D, 1.0D, tick * 0.05F, 0.0F, tick == 0, ABHORRENT_CLEANUP_TICK + 2);
        updateAura(level, owner, redClockwiseId, BiokinesesAuraTexture.RED_CIRCLES, 0.82F,
            redRadius, 10.0D, 1.0D, tick * spin, spin, tick == 0, ABHORRENT_CLEANUP_TICK + 2);
        updateAura(level, owner, redCounterClockwiseId, BiokinesesAuraTexture.RED_CIRCLES, 0.82F,
            redRadius, 10.0D, 1.0D, -tick * spin, -spin, tick == 0, ABHORRENT_CLEANUP_TICK + 2);
    }

    private static void updateWrathAuras(ServerLevel level, LivingEntity owner, UUID darkAuraId,
                                         UUID redAuraId, int tick) {
        updateAura(level, owner, darkAuraId, BiokinesesAuraTexture.DARK, 0.9F,
            WRATH_DARK_AURA_RADIUS, 10.0D, 1.0D, tick * 0.02F, 0.02F,
            tick == 0, WRATH_CLEANUP_TICK + 2);
        updateAura(level, owner, redAuraId, BiokinesesAuraTexture.RED_CIRCLES, 0.82F,
            WRATH_RED_AURA_RADIUS, 10.0D, 1.0D, tick * 0.04F, 0.04F,
            tick == 0, WRATH_CLEANUP_TICK + 2);
    }

    private static void playWrathChargeSounds(ServerLevel level, LivingEntity owner, int tick) {
        float heartbeatPitch = switch (tick) {
            case 0 -> 0.6F;
            case 4 -> 0.7F;
            case 8 -> 0.8F;
            case 11 -> 0.9F;
            case 13 -> 0.95F;
            case 15 -> 1.0F;
            default -> -1.0F;
        };
        if (heartbeatPitch > 0.0F) {
            playBiokinesesSound(level, owner.position(), "entity.warden.heartbeat",
                1.0F, heartbeatPitch);
        }
        if (tick == 0) {
            playBiokinesesSound(level, owner.position(), "block.sculk_catalyst.bloom",
                1.0F, 0.7F);
        } else if (tick == 6 || tick == 12) {
            playBiokinesesSound(level, owner.position(), "block.sculk.spread",
                1.0F, 0.7F + tick * 0.01F);
        }
        if (tick == WRATH_WHIP_START_TICK) {
            playBiokinesesSound(level, owner.position(), "entity.warden.sonic_charge",
                1.0F, 0.75F);
            playBiokinesesSound(level, owner.position(), "entity.guardian.attack",
                1.0F, 0.75F);
            playBiokinesesSound(level, owner.position(), "item.trident.throw",
                1.0F, 0.85F);
        }
    }

    private static void playWrathMassacreSounds(ServerLevel level, LivingEntity owner, int tick) {
        if (tick >= WRATH_WHIP_START_TICK && tick <= WRATH_WHIP_END_TICK) {
            if (tick % 3 == 1) {
                playBiokinesesSound(level, owner.position(), "entity.player.attack.sweep",
                    1.0F, 0.9F + owner.getRandom().nextFloat() * 0.5F);
            }
            if (tick % 5 == 0) {
                playBiokinesesSound(level, owner.position(), "entity.evoker_fangs.attack",
                    1.0F, 0.9F + owner.getRandom().nextFloat() * 0.4F);
            }
            if (tick % 7 == 0) {
                playBiokinesesSound(level, owner.position(), "item.trident.riptide_2",
                    1.0F, 0.85F + owner.getRandom().nextFloat() * 0.35F);
            }
        }
        if (tick == WRATH_SHOCKWAVE_TICK) {
            playBiokinesesSound(level, owner.position(), "entity.warden.sonic_boom",
                1.0F, 1.0F);
            playBiokinesesSound(level, owner.position(), "entity.lightning_bolt.thunder",
                1.0F, 1.0F);
            playBiokinesesSound(level, owner.position(), "entity.warden.attack_impact",
                1.0F, 0.75F);
        }
    }

    private static void spawnWrathImpactSpiral(ServerLevel level, LivingEntity owner, int tick) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        int particleCount = 12;
        for (int index = 0; index < particleCount; index++) {
            double progress = index / (double) particleCount;
            double angle = tick * 0.35D + progress * Math.PI * 4.0D;
            double radius = 0.8D + progress * 3.0D;
            Vec3 point = center.add(horizontalDirection(forward, up, angle).scale(radius))
                .add(up.scale((progress - 0.5D) * 4.0D
                    + Math.sin(angle * 1.5D) * 0.45D));
            level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void updateAura(ServerLevel level, LivingEntity owner, UUID auraId,
                                   BiokinesesAuraTexture texture, float opacity, double radius,
                                   double maxDepth, double upOffset, float rotation,
                                   float rotationSpeed, boolean resetLifetime, int lifetime) {
        Vec3 origin = CombatGravityFrame.world(CombatGravityFrame.position(owner));
        Direction gravity = KNYGravity.getGravityDirection(owner);
        ModNetworking.sendToNearby(new BiokinesesAuraSyncPacket(auraId, true, resetLifetime, texture,
            origin, owner.getId(), gravity, opacity, (float) radius, maxDepth, upOffset,
            rotation, rotationSpeed, lifetime), level, origin.x, origin.y, origin.z, 128.0D);
    }

    public static void updateExplosiveBloodTornadoAura(ServerLevel level,
                                                       LivingEntity tornado, UUID auraId,
                                                       int tick) {
        updateAura(level, tornado, auraId, BiokinesesAuraTexture.DARK, 0.82F,
            5.0D, 4.0D, 0.0D, tick * 0.06F, 0.06F, tick == 0, 8);
    }

    public static void clearExplosiveBloodTornadoAura(ServerLevel level,
                                                      LivingEntity tornado, UUID auraId) {
        clearAura(level, tornado, auraId);
    }

    /**
     * Sends a sound directly to every player within the Massacre audio radius.
     * Using packets instead of ServerLevel.playSound keeps the audible range
     * at exactly 30 blocks without changing the requested volume.
     */
    public static void playBiokinesesSound(ServerLevel level, Vec3 origin, String soundId,
                                           float volume, float pitch) {
        playBiokinesesSound(level, origin, soundId, volume, pitch, 30.0D);
    }

    private static void playBiokinesesSound(ServerLevel level, Vec3 origin, String soundId,
                                            float volume, float pitch, double radius) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(
            ResourceLocation.fromNamespaceAndPath("minecraft", soundId));
        if (sound == null) {
            return;
        }
        var holder = ForgeRegistries.SOUND_EVENTS.getHolder(sound).orElse(null);
        if (holder == null) {
            return;
        }
        double radiusSquared = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(origin) <= radiusSquared) {
                player.connection.send(new ClientboundSoundPacket(holder, SoundSource.HOSTILE,
                    origin.x, origin.y, origin.z, volume, pitch, level.random.nextLong()));
            }
        }
    }

    /**
     * Sends shockwave audio to the complete blast radius. The higher packet
     * volume compensates for vanilla client-side positional attenuation, so a
     * player at the outer edge of the 50-block blast can still hear it.
     */
    private static void playShockwaveSound(ServerLevel level, Vec3 origin, String soundId,
                                           float volume, float pitch) {
        playBiokinesesSound(level, origin, soundId, Math.max(volume, 3.2F), pitch,
            SHOCKWAVE_MAX_RADIUS);
    }

    private static void playBloodDanceSound(ServerLevel level, LivingEntity owner, Vec3 origin,
                                            String soundId, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(
            ResourceLocation.fromNamespaceAndPath("minecraft", soundId));
        if (sound == null) {
            return;
        }
        var holder = ForgeRegistries.SOUND_EVENTS.getHolder(sound).orElse(null);
        if (holder == null) {
            return;
        }
        double rangeSquared = 25.0D * 25.0D;
        UUID ownerId = owner.getUUID();
        for (ServerPlayer player : level.players()) {
            if (player.getUUID().equals(ownerId)
                || player.position().distanceToSqr(owner.position()) <= rangeSquared) {
                player.connection.send(new ClientboundSoundPacket(holder, SoundSource.HOSTILE,
                    origin.x, origin.y, origin.z, volume, pitch, level.random.nextLong()));
            }
        }
    }

    private static void playBladesWhipSound(ServerLevel level, LivingEntity owner, Vec3 origin,
                                            Vec3 forward, String soundId, float volume,
                                            float pitch) {
        playBiokinesesSound(level, origin, soundId, volume, pitch);
        playBiokinesesSound(level, owner.position().add(forward.scale(5.0D)),
            soundId, volume, pitch);
    }

    static void scheduleBackTentacleEmergenceSounds(ServerLevel level, LivingEntity owner) {
        playBiokinesesSound(level, owner.position(), "block.sculk.spread",
            1.0F, 0.7F);
        AbilityScheduler.scheduleOnce(owner, () -> playBiokinesesSound(level, owner.position(),
            "entity.warden.emerge", 1.0F, 1.15F), 2);
        AbilityScheduler.scheduleOnce(owner, () -> playBiokinesesSound(level, owner.position(),
            "block.sculk_shrieker.shriek", 1.0F, 0.55F), 5);
    }

    private static void updateStaticAura(ServerLevel level, UUID auraId,
                                         BiokinesesAuraTexture texture, Vec3 origin,
                                         Direction gravity, float opacity, double radius,
                                         double maxDepth, double upOffset, float rotation,
                                         float rotationSpeed, boolean resetLifetime, int lifetime) {
        ModNetworking.sendToNearby(new BiokinesesAuraSyncPacket(auraId, true, resetLifetime, texture,
            origin, -1, gravity, opacity, (float) radius, maxDepth, upOffset,
            rotation, rotationSpeed, lifetime), level, origin.x, origin.y, origin.z, 128.0D);
    }

    private static void clearAura(ServerLevel level, LivingEntity owner, UUID auraId) {
        Vec3 origin = owner.position();
        ModNetworking.sendToNearby(new BiokinesesAuraSyncPacket(auraId, false, false,
            BiokinesesAuraTexture.DARK, origin, owner.getId(), Direction.DOWN,
            0.0F, 1.0F, 0.0D, 0.0D, 0.0F, 0.0F, 1), level,
            origin.x, origin.y, origin.z, 128.0D);
    }

    private static void updateAbhorrentCore(ServerLevel level, LivingEntity owner, UUID auraId,
                                            int tick, boolean resetLifetime, int lifetime) {
        Vec3 center = shockwaveCenter(owner);
        double chargeProgress = Math.max(0.0D, Math.min(1.0D,
            tick / (double) ABHORRENT_CHARGE_END_TICK));
        double easedProgress = chargeProgress * chargeProgress
            * (3.0D - 2.0D * chargeProgress);
        float radius = (float) (ABHORRENT_CORE_RADIUS * (0.06D + 0.94D * easedProgress));
        ModNetworking.sendToNearby(new BiokinesesAuraSyncPacket(auraId, true, resetLifetime,
            BiokinesesAuraTexture.CORE, center, owner.getId(),
            KNYGravity.getGravityDirection(owner), 0.92F, radius,
            0.0D, 0.0D, 0.0F, 0.0F, lifetime), level,
            center.x, center.y, center.z, 128.0D);
    }

    private static void spawnAbhorrentChargeSpiralParticles(ServerLevel level, Vec3 center,
                                                             Vec3 forward, Vec3 up, int tick) {
        double progress = Math.max(0.0D, Math.min(1.0D,
            tick / (double) ABHORRENT_CHARGE_END_TICK));
        double radius = 0.45D + progress * 1.8D;
        int particleCount = 12;
        for (int index = 0; index < particleCount; index++) {
            double strandProgress = (index + 0.5D) / particleCount;
            double angle = -tick * 0.28D + strandProgress * Math.PI * 4.0D;
            double strandRadius = radius * (0.35D + strandProgress * 0.65D);
            Vec3 point = center
                .add(horizontalDirection(forward, up, angle).scale(strandRadius))
                .add(up.scale(0.15D + Math.sin(angle * 0.75D + tick * 0.12D) * 0.35D));
            level.sendParticles(ModParticles.BLACKRED_SLASH.get(), point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void spawnAbhorrentVines(ServerLevel level, LivingEntity owner,
                                            List<FleshVineEntity> vines) {
        Vec3 center = shockwaveCenter(owner);
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = gravityHorizontalForward(owner);
        for (int index = 0; index < 4; index++) {
            Vec3 start = galaxyArmStart(owner, index, up, forward);
            Vec3 end = abhorrentGalaxyVineEnd(center, forward, up, index,
                ABHORRENT_CHARGE_END_TICK, ABHORRENT_VINE_RADIUS);
            FleshVineEntity vine = createFleshVine(level, owner);
            if (vine == null) {
                continue;
            }
            vine.initializeTransition(start, owner, owner.getRandom().nextInt(),
                ABHORRENT_VINE_DIAMETER, ABHORRENT_CLEANUP_TICK + 2);
            vine.setMouthCount(ABHORRENT_MOUTH_COUNT);
            vine.updateTransition(start, end, buildAbhorrentGalaxyVinePath(start, center,
                forward, up, index, ABHORRENT_CHARGE_END_TICK, ABHORRENT_VINE_RADIUS));
            level.addFreshEntity(vine);
            vines.add(vine);
        }
    }

    private static Vec3 galaxyArmStart(LivingEntity owner, int index, Vec3 up, Vec3 forward) {
        Vec3 side = up.cross(forward).normalize();
        boolean left = index < 2;
        Vec3 start = armAnchor(owner, left, up, forward);
        return start.add(side.scale((index % 2 == 0 ? -1.0D : 1.0D) * 0.35D))
            .add(up.scale((index % 2 == 0 ? 0.25D : -0.25D)));
    }

    private static List<List<Vec3>> updateAbhorrentVines(LivingEntity owner,
                                                         List<FleshVineEntity> vines, int tick,
                                                         Vec3 center, Vec3 forward, Vec3 up) {
        double retract = tick > ABHORRENT_DANCE_END_TICK
            ? (tick - ABHORRENT_DANCE_END_TICK) / 11.0D : 0.0D;
        double radius = ABHORRENT_VINE_RADIUS
            + (1.0D - ABHORRENT_VINE_RADIUS) * Math.min(1.0D, retract);
        List<List<Vec3>> paths = new ArrayList<>(vines.size());
        for (int index = 0; index < vines.size(); index++) {
            FleshVineEntity vine = vines.get(index);
            if (!vine.isAlive()) {
                paths.add(List.of());
                continue;
            }
            Vec3 start = galaxyArmStart(owner, index, up, forward);
            Vec3 end = abhorrentGalaxyVineEnd(center, forward, up, index, tick, radius);
            List<Vec3> path = buildAbhorrentGalaxyVinePath(start, center, forward, up,
                index, tick, radius);
            vine.updateTransition(start, end, path);
            paths.add(path);
            if (tick % 3 == 0) {
                for (int pathIndex = 2; pathIndex < path.size(); pathIndex += 4) {
                    Vec3 mouth = path.get(pathIndex);
                    if (owner.level() instanceof ServerLevel level) {
                        level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z,
                            1, 0.0D, 0.02D, 0.0D, 0.0D);
                    }
                }
            }
        }
        return paths;
    }

    private static int spawnAbhorrentInhaleEffects(ServerLevel level, List<List<Vec3>> vinePaths,
                                                   int[][] cooldowns, int tick,
                                                   int nextSniffTick, RandomSource random) {
        List<Vec3> allMouths = new ArrayList<>(vinePaths.size() * ABHORRENT_MOUTH_COUNT);
        for (int vineIndex = 0; vineIndex < vinePaths.size(); vineIndex++) {
            List<Vec3> path = vinePaths.get(vineIndex);
            if (path.size() < 2) {
                continue;
            }
            List<Vec3> mouths = abhorrentMouthPoints(path);
            allMouths.addAll(mouths);
            spawnFissureInhaleParticles(level, mouths, cooldowns[vineIndex], random);
        }

        if (tick >= nextSniffTick && !allMouths.isEmpty()) {
            playFissureMouthSniffSounds(level, allMouths);
            return tick + 8 + random.nextInt(5);
        }
        return nextSniffTick;
    }

    /** Matches the mouth placement used by FleshVineRenderer. */
    private static List<Vec3> abhorrentMouthPoints(List<Vec3> path) {
        List<Vec3> mouths = new ArrayList<>(ABHORRENT_MOUTH_COUNT);
        double totalLength = 0.0D;
        for (int index = 1; index < path.size(); index++) {
            totalLength += path.get(index - 1).distanceTo(path.get(index));
        }
        if (totalLength < 1.0E-5D) {
            return mouths;
        }

        for (int index = 0; index < ABHORRENT_MOUTH_COUNT; index++) {
            double distance = totalLength * (index + 1.0D)
                / (ABHORRENT_MOUTH_COUNT + 1.0D);
            mouths.add(sampleAbhorrentPath(path, distance));
        }
        return mouths;
    }

    private static Vec3 sampleAbhorrentPath(List<Vec3> path, double distance) {
        double remaining = Math.max(0.0D, distance);
        for (int index = 1; index < path.size(); index++) {
            Vec3 start = path.get(index - 1);
            Vec3 end = path.get(index);
            Vec3 segment = end.subtract(start);
            double segmentLength = segment.length();
            if (segmentLength < 1.0E-6D) {
                continue;
            }
            if (remaining <= segmentLength) {
                return start.lerp(end, remaining / segmentLength);
            }
            remaining -= segmentLength;
        }
        return path.get(path.size() - 1);
    }

    private static void spawnAbhorrentTornados(ServerLevel level, LivingEntity owner,
                                               List<BloodTornadoEntity> tornados, Vec3 center,
                                               Vec3 forward, Vec3 up) {
        for (int index = 0; index < 4; index++) {
            double angle = index * Math.PI * 0.5D;
            Vec3 radial = horizontalDirection(forward, up, angle);
            BloodTornadoEntity tornado = BloodTornadoSpawner.spawnNoGravity(level, center.add(radial.scale(18.0D)),
                Vec3.ZERO, owner, ABHORRENT_TORNADO_LIFETIME);
            if (tornado != null) {
                tornado.setOrbitPosition(center.add(radial.scale(18.0D)));
                tornados.add(tornado);
            }
        }
    }

    private static void updateAbhorrentTornados(LivingEntity owner, List<BloodTornadoEntity> tornados,
                                                Vec3 center, Vec3 forward, Vec3 up, int tick) {
        for (int index = 0; index < tornados.size(); index++) {
            BloodTornadoEntity tornado = tornados.get(index);
            if (!tornado.isAlive()) {
                continue;
            }
            Vec3 radial = horizontalDirection(forward, up,
                index * Math.PI * 0.5D + tick * 0.12D);
            tornado.setOrbitPosition(center.add(radial.scale(18.0D)));
        }
    }

    private static Vec3 abhorrentGalaxyVineEnd(Vec3 center, Vec3 forward, Vec3 up,
                                                int index, int tick, double radius) {
        double startAngle = index * Math.PI * 0.5D + tick * ABHORRENT_VINE_ROTATION_SPEED;
        return center.add(horizontalDirection(forward, up, startAngle + Math.PI).scale(radius));
    }

    private static List<Vec3> buildAbhorrentGalaxyVinePath(Vec3 start, Vec3 center,
                                                            Vec3 forward, Vec3 up, int index,
                                                            int tick, double radius) {
        int points = 32;
        List<Vec3> path = new ArrayList<>(points + 1);
        double startAngle = index * Math.PI * 0.5D + tick * ABHORRENT_VINE_ROTATION_SPEED;
        for (int pointIndex = 0; pointIndex <= points; pointIndex++) {
            double progress = pointIndex / (double) points;
            if (pointIndex == 0) {
                path.add(start);
                continue;
            }

            double eased = progress * progress * (3.0D - 2.0D * progress);
            // Keep the orbit's counterclockwise rotation, but bend each vine
            // clockwise toward the same opposite-side endpoint.
            double angle = startAngle - Math.PI * eased;
            double spiralRadius = 0.65D + (radius - 0.65D) * eased;
            Vec3 orbitPoint = center.add(horizontalDirection(forward, up, angle)
                    .scale(spiralRadius))
                .add(up.scale(Math.sin(progress * Math.PI) * 2.5D));
            double attachment = Math.min(1.0D, progress * 6.0D);
            double attachmentEased = attachment * attachment * (3.0D - 2.0D * attachment);
            path.add(start.lerp(orbitPoint, attachmentEased));
        }
        return path;
    }

    private static void pullAbhorrentTargets(ServerLevel level, LivingEntity owner, Vec3 center, Vec3 up) {
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(center, center).inflate(35.0D), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 delta = center.subtract(bodyPoint(target, target.getBbHeight() * 0.5D));
            double vertical = delta.dot(up);
            Vec3 horizontal = delta.subtract(up.scale(vertical));
            double distance = horizontal.length();
            if (distance > 5.0D && (Math.abs(vertical) > 3.0D || distance > 20.0D)) {
                MovementHelper.addVelocity(target,
                    CombatGravityFrame.local(delta.normalize().scale(0.12D)));
            }
        }
    }

    private static void spawnAbhorrentLances(ServerLevel level, LivingEntity owner, Vec3 center,
                                             Vec3 forward, Vec3 up, int tick) {
        double offset = Math.toRadians(tick * 3.0D);
        for (int index = 0; index < 4; index++) {
            Vec3 direction = horizontalDirection(forward, up, offset + index * Math.PI * 0.5D);
            BloodLanceEntity lance = BloodLanceEntity.create(level, owner, center,
                direction.scale(1.4D), ABHORRENT_DAMAGE);
        }
    }

    private static void damageAbhorrentDisk(ServerLevel level, LivingEntity owner, Vec3 center, Vec3 up) {
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(center, center).inflate(25.0D), candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 delta = bodyPoint(target, target.getBbHeight() * 0.5D).subtract(center);
            double vertical = delta.dot(up);
            double horizontal = delta.subtract(up.scale(vertical)).length();
            if (horizontal <= 25.0D && Math.abs(vertical) <= 4.0D
                && target.getRandom().nextBoolean()
                && Damager.hurt(owner, target, ABHORRENT_DAMAGE, true, false, false, true)) {
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), impact.x, impact.y, impact.z,
                    2, 0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static Vec3 randomDiskPoint(Vec3 center, Vec3 up, RandomSource random) {
        Vec3 reference = Math.abs(up.y) < 0.9D
            ? new Vec3(0.0D, 1.0D, 0.0D) : new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 side = up.cross(reference);
        if (side.lengthSqr() < 1.0E-8D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            side = side.normalize();
        }
        Vec3 otherSide = up.cross(side).normalize();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double radius = Math.sqrt(random.nextDouble()) * 25.0D;
        return center.add(side.scale(Math.cos(angle) * radius))
            .add(otherSide.scale(Math.sin(angle) * radius));
    }

    private static void discardBloodTornados(List<BloodTornadoEntity> tornados) {
        for (BloodTornadoEntity tornado : tornados) {
            if (tornado.isAlive()) {
                tornado.discard();
            }
        }
        tornados.clear();
    }

    private static void executeBloodKingsMassacre(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        CombatGravityFrame.run(entity, () -> {
            List<BoneWhipEntity> whips = new ArrayList<>();
            Map<UUID, FleshVineEntity> tethers = new HashMap<>();
            UUID crackedAuraId = UUID.randomUUID();
            playBiokinesesSound(serverLevel, entity.position(), "entity.ravager.roar",
                1.0F, 0.55F);
            setModelVariant(entity, 2);
            GuardStateHelper.setGuardState(entity, MASSACRE_DAMAGE, formId, true);
            AnimationHelper.playAnimation(entity, "summon", MASSACRE_CLEANUP_TICK);
            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private boolean tentaclesClaimed;
                private boolean tentaclesRetracting;
                private final Vec3 movementLockOrigin = entity.position();
                private Vec3 crackedAuraOrigin;
                private Direction crackedAuraGravity = Direction.DOWN;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardBoneWhips(whips, true);
                        discardTethers(tethers, true);
                        clearAura(serverLevel, entity, crackedAuraId);
                        if (tentaclesClaimed && !tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                        }
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        return;
                    }
                    if (tick > MASSACRE_CLEANUP_TICK) {
                        if (crackedAuraOrigin != null && tick < MASSACRE_AURA_END_TICK) {
                            float fadeProgress = Math.max(0.0F,
                                (tick - MASSACRE_CLEANUP_TICK
                                    - MASSACRE_AURA_POST_CLEANUP_TICKS)
                                    / (float) MASSACRE_AURA_FADE_TICKS);
                            float opacity = MASSACRE_AURA_OPACITY * (1.0F - fadeProgress);
                            updateStaticAura(serverLevel, crackedAuraId,
                                BiokinesesAuraTexture.CRACKED, crackedAuraOrigin,
                                crackedAuraGravity, opacity, MASSACRE_CRACKED_AURA_RADIUS,
                                MASSACRE_AURA_MAX_DEPTH, MASSACRE_AURA_UP_OFFSET, 0.0F, 0.0F,
                                false, MASSACRE_AURA_END_TICK + 2);
                        } else if (tick == MASSACRE_AURA_END_TICK) {
                            clearAura(serverLevel, entity, crackedAuraId);
                        }
                        tick++;
                        return;
                    }
                    Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                    Vec3 forward = GravityDirectionHelper.getLookDirection(entity).normalize();
                    lockFormMovementAllowGravity(entity, movementLockOrigin, up);
                    Vec3 center = shockwaveCenter(entity);
                    if (tick == MASSACRE_AURA_START_TICK) {
                        crackedAuraOrigin = CombatGravityFrame.world(CombatGravityFrame.position(entity));
                        crackedAuraGravity = KNYGravity.getGravityDirection(entity);
                    }
                    if (tick >= MASSACRE_AURA_START_TICK && tick < MASSACRE_CLEANUP_TICK
                        && crackedAuraOrigin != null) {
                        double growth = Math.min(1.0D,
                            (tick - MASSACRE_AURA_START_TICK + 1.0D)
                                / (double) MASSACRE_AURA_GROW_TICKS);
                        updateStaticAura(serverLevel, crackedAuraId, BiokinesesAuraTexture.CRACKED,
                            crackedAuraOrigin, crackedAuraGravity, MASSACRE_AURA_OPACITY,
                            MASSACRE_CRACKED_AURA_RADIUS * growth, MASSACRE_AURA_MAX_DEPTH,
                            MASSACRE_AURA_UP_OFFSET, 0.0F, 0.0F,
                            tick == MASSACRE_AURA_START_TICK,
                            MASSACRE_AURA_END_TICK - MASSACRE_AURA_START_TICK + 2);
                    }
                    if (tick == 11) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "block.honey_block.slide", 1.0F, 0.65F);
                        spawnMassacreFlash(serverLevel, entity, center);
                        Vec3 start = armAnchor(entity, true);
                        Vec3 end = center.add(horizontalDirection(forward, up, -Math.PI * 0.5D).scale(0.75D));
                        List<Vec3> path = buildMassacreHorizontalSpiral(start, center, forward, up,
                            -Math.PI * 0.5D, 0.75D, entity.getId());
                        path.set(path.size() - 1, end);
                        BoneWhipEntity whip = createBoneWhip(serverLevel, entity, start, end,
                            path, MASSACRE_CLEANUP_TICK, MASSACRE_BONE_WHIP_DIAMETER);
                        if (whip != null) {
                            whips.add(whip);
                            spawnMassacreWhipParticles(serverLevel, path);
                        }
                        AnimationHelper.playAnimation(entity, "left_sword_to_left", 12);
                        spawnBloodLanceRing(serverLevel, entity, center, forward, up, 12, 2.0D,
                            false, false, 0.0D, MASSACRE_DAMAGE);
                    } else if (tick == 13) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.player.attack.sweep", 1.0F, 0.75F);
                    } else if (tick == 18) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "item.trident.riptide_1", 1.0F, 1.3F);
                    } else if (tick == 23) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.evoker_fangs.attack", 1.0F, 0.9F);
                    } else if (tick == 26) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "block.nether_wart_block.break", 1.0F, 0.5F);
                        spawnMassacreFlash(serverLevel, entity, center);
                        Vec3 start = armAnchor(entity, false);
                        Vec3 end = center.add(horizontalDirection(forward, up, Math.PI * 0.25D).scale(1.0D));
                        List<Vec3> path = buildMassacreVerticalSpiral(start, center, forward, up,
                            Math.PI * 0.25D, 1.0D, entity.getId() + 1);
                        path.set(path.size() - 1, end);
                        BoneWhipEntity whip = createBoneWhip(serverLevel, entity, start, end,
                            path, MASSACRE_CLEANUP_TICK, MASSACRE_BONE_WHIP_DIAMETER);
                        if (whip != null) {
                            whips.add(whip);
                            spawnMassacreWhipParticles(serverLevel, path);
                        }
                        AnimationHelper.playAnimation(entity, "sword_overhead", 12);
                        spawnBloodLanceRing(serverLevel, entity, center, forward, up, 12, 8.0D,
                            true, true, 6.0D, MASSACRE_DAMAGE);
                    } else if (tick == MASSACRE_STOMP_TICK) {
                        spawnMassacreFlash(serverLevel, entity, center);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.lightning_bolt.thunder", 1.0F, 0.75F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.warden.attack_impact", 1.0F, 0.65F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.generic.explode", 0.85F, 0.6F);
                        BiokinesesArmController.claimAllForAbility(entity);
                        tentaclesClaimed = true;
                        AnimationHelper.playAnimation(entity, "heel_drop", 30);
                        spawnBloodLanceRing(serverLevel, entity, center, forward, up, 12, 18.0D,
                            true, true, 18.0D, MASSACRE_DAMAGE);
                        spawnBloodLanceRing(serverLevel, entity, center, forward, up, 12, 2.0D,
                            false, false, 0.0D, MASSACRE_DAMAGE);
                    } else if (tick == 56) {
                        spawnBloodLanceRing(serverLevel, entity, center, forward, up, 12, 2.0D,
                            false, false, 0.0D, MASSACRE_DAMAGE);
                    }

                    if (tick >= 28 && tick <= 34 && (tick - 26) % 2 == 0) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "block.nether_wart_block.break", 1.0F,
                            0.5F + ((tick - 26) / 2) * 0.1F);
                    }
                    if (tick == 30) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.player.attack.sweep", 1.0F, 0.6F);
                    } else if (tick == 34) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "item.trident.riptide_2", 1.0F, 0.85F);
                    } else if (tick == 37) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.ender_dragon.flap", 1.0F, 1.4F);
                    }

                    if (tick >= 46 && tick <= 56 && (tick - 46) % 2 == 0) {
                        int debrisIndex = (tick - 46) / 2;
                        playBiokinesesSound(serverLevel, entity.position(),
                            debrisIndex % 2 == 0
                                ? "block.basalt.break" : "block.pointed_dripstone.break",
                            1.0F, 0.65F + entity.getRandom().nextFloat() * 0.2F);
                    }

                    if (tick == MASSACRE_AURA_START_TICK) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "block.sculk_shrieker.shriek", 1.0F, 0.55F);
                    }

                    if (tick > MASSACRE_STOMP_TICK && tick <= 71 && tick % 4 == 1) {
                        switch (entity.getRandom().nextInt(3)) {
                            case 0 -> playBiokinesesSound(serverLevel, entity.position(),
                                "item.trident.riptide_1", 1.0F,
                                0.85F + entity.getRandom().nextFloat() * 0.45F);
                            case 1 -> playBiokinesesSound(serverLevel, entity.position(),
                                "entity.player.attack.sweep", 1.0F,
                                0.8F + entity.getRandom().nextFloat() * 0.6F);
                            default -> playBiokinesesSound(serverLevel, entity.position(),
                                "entity.ender_dragon.flap", 1.0F,
                                1.2F + entity.getRandom().nextFloat() * 0.4F);
                        }
                    }

                    if (tick > MASSACRE_STOMP_TICK && tick <= 71
                        && (tick - MASSACRE_STOMP_TICK) % 10 == 0) {
                        String animation = MASSACRE_REPEAT_ANIMATIONS[
                            entity.getRandom().nextInt(MASSACRE_REPEAT_ANIMATIONS.length)];
                        playBiokinesesAnimation(entity, animation, 10);
                    }

                    if (tick >= 41 && tick <= 71) {
                        setMassacreArmTargets(entity, tick);
                    }

                    if (tick >= 11 && tick < MASSACRE_STOMP_TICK && !whips.isEmpty()) {
                        Vec3 leftStart = armAnchor(entity, true);
                        double elapsed = (tick - 11) * MASSACRE_WHIP_SPEED_MULTIPLIER;
                        double progress = elapsed / 15.0D;
                        double launchProgress = Math.pow(Math.max(0.0D, Math.min(1.0D, progress)), 0.35D);
                        double radius = 0.75D + launchProgress * 4.25D;
                        double angle = -Math.PI * 0.5D
                            + elapsed * Math.PI * 3.5D / 15.0D;
                        Vec3 leftEnd = center.add(horizontalDirection(forward, up, angle).scale(radius));
                        List<Vec3> leftPath = buildMassacreHorizontalSpiral(leftStart, center, forward, up,
                            angle, radius, entity.getId() + tick);
                        leftPath.set(leftPath.size() - 1, leftEnd);
                        updateBoneWhip(whips.get(0), leftStart, leftEnd, up, leftPath);
                        spawnMassacreWhipParticles(serverLevel, leftPath);
                    }
                    if (tick >= 26 && tick < MASSACRE_STOMP_TICK && whips.size() > 1) {
                        Vec3 rightStart = armAnchor(entity, false);
                        double elapsed = (tick - 26) * MASSACRE_WHIP_SPEED_MULTIPLIER;
                        double progress = elapsed / 15.0D;
                        double launchProgress = Math.pow(Math.max(0.0D, Math.min(1.0D, progress)), 0.32D);
                        double radius = 1.0D + launchProgress * 9.0D;
                        double spin = elapsed * Math.PI * 4.5D / 15.0D;
                        double angle = Math.PI * 0.25D + spin;
                        Vec3 rightEnd = center.add(horizontalDirection(forward, up, angle)
                            .scale(radius * Math.cos(spin)))
                            .add(up.scale(radius * Math.sin(spin)));
                        List<Vec3> rightPath = buildMassacreVerticalSpiral(rightStart, center, forward, up,
                            angle, radius, entity.getId() + tick + 7);
                        rightPath.set(rightPath.size() - 1, rightEnd);
                        updateBoneWhip(whips.get(1), rightStart, rightEnd, up, rightPath);
                        spawnMassacreWhipParticles(serverLevel, rightPath);
                    }
                    if (tick >= 41 && tick <= 71 && whips.size() == 2) {
                        Vec3 leftEnd = massacreBoneWhipTarget(entity, center, forward, up, 0, tick,
                            MASSACRE_AURA_RADIUS);
                        List<Vec3> leftPath = buildMassacreBoneWhipPath(entity, center, forward, up,
                            0, tick, MASSACRE_AURA_RADIUS);
                        Vec3 leftStart = armAnchor(entity, true);
                        updateBoneWhip(whips.get(0), leftStart, leftEnd, up, leftPath);
                        spawnMassacreWhipParticles(serverLevel, leftPath);
                        damageBoneWhipPath(serverLevel, entity, leftPath, MASSACRE_DAMAGE, 0.75D);

                        Vec3 rightEnd = massacreBoneWhipTarget(entity, center, forward, up, 1, tick,
                            MASSACRE_AURA_RADIUS);
                        List<Vec3> rightPath = buildMassacreBoneWhipPath(entity, center, forward, up,
                            1, tick, MASSACRE_AURA_RADIUS);
                        Vec3 rightStart = armAnchor(entity, false);
                        updateBoneWhip(whips.get(1), rightStart, rightEnd, up, rightPath);
                        spawnMassacreWhipParticles(serverLevel, rightPath);
                        damageBoneWhipPath(serverLevel, entity, rightPath, MASSACRE_DAMAGE, 0.75D);
                        spawnMassacreSlashField(serverLevel, entity, center);
                    }
                    if (tick >= MASSACRE_RETRACTION_TICK && tick < MASSACRE_CLEANUP_TICK
                        && whips.size() == 2) {
                        double progress = Math.min(1.0D,
                            (tick - MASSACRE_RETRACTION_TICK) / 15.0D);
                        double radius = 25.0D - progress * 24.0D;
                        Vec3 leftStart = armAnchor(entity, true);
                        Vec3 leftEnd = massacreBoneWhipTarget(entity, center, forward, up, 0, tick, radius);
                        List<Vec3> leftPath = buildMassacreBoneWhipPath(entity, center, forward, up,
                            0, tick, radius);
                        updateBoneWhip(whips.get(0), leftStart, leftEnd, up, leftPath);
                        Vec3 rightStart = armAnchor(entity, false);
                        Vec3 rightEnd = massacreBoneWhipTarget(entity, center, forward, up, 1, tick, radius);
                        List<Vec3> rightPath = buildMassacreBoneWhipPath(entity, center, forward, up,
                            1, tick, radius);
                        updateBoneWhip(whips.get(1), rightStart, rightEnd, up, rightPath);
                    }
                    if (tick == MASSACRE_CLEANUP_TICK - 1 && whips.size() == 2) {
                        for (int index = 0; index < whips.size(); index++) {
                            BoneWhipEntity whip = whips.get(index);
                            if (whip.isAlive()) {
                                whip.beginRetract(armAnchor(entity, index == 0), center, forward, up);
                            }
                        }
                        whips.clear();
                    }
                    if (tick >= 41 && tick <= 71) {
                        applyMassacreDamage(serverLevel, entity, center, 25.0D, MASSACRE_DAMAGE);
                        updateMassacreTethers(serverLevel, entity, tethers);
                    }
                    if (tick == MASSACRE_RETRACTION_TICK
                        && tentaclesClaimed && !tentaclesRetracting) {
                        BiokinesesArmController.retract(entity);
                        tentaclesRetracting = true;
                    }
                    if (tick == MASSACRE_RETRACTION_TICK) {
                        AnimationHelper.playAnimation(entity, "kimetsunoyaiba:cancel", 1);
                    }
                    if (tick == MASSACRE_CLEANUP_TICK) {
                        discardBoneWhips(whips, true);
                        discardTethers(tethers, true);
                        if (tentaclesClaimed && !tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                        }
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                    }
                    tick++;
                }
            }, 1, MASSACRE_AURA_END_TICK + 1);
        });
    }

    private static void executeDemonKingsWrath(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        CombatGravityFrame.run(entity, () -> {
            List<BoneWhipEntity> whips = new ArrayList<>();
            List<UUID> radialSparks = new ArrayList<>();
            Map<UUID, UUID> targetSparks = new HashMap<>();
            Set<UUID> shockedTargets = new HashSet<>();
            UUID darkAuraId = UUID.randomUUID();
            UUID redAuraId = UUID.randomUUID();
            setModelVariant(entity, 2);
            BiokinesesArmController.claimAllForAbility(entity);
            GuardStateHelper.setGuardState(entity, WRATH_DAMAGE, formId, true);
            AnimationHelper.playAnimation(entity, "summon", WRATH_CLEANUP_TICK);
            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private boolean tentaclesRetracting;
                private final Vec3 movementLockOrigin = entity.position();

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardBoneWhips(whips, true);
                        clearShockwaveSparks(serverLevel, radialSparks, targetSparks, entity);
                        clearAura(serverLevel, entity, darkAuraId);
                        clearAura(serverLevel, entity, redAuraId);
                        entity.setNoGravity(false);
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                        }
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                        return;
                    }
                    Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                    Vec3 forward = GravityDirectionHelper.getLookDirection(entity).normalize();
                    lockFormMovementAllowGravity(entity, movementLockOrigin, up);
                    Vec3 center = shockwaveCenter(entity);
                    updateWrathAuras(serverLevel, entity, darkAuraId, redAuraId, tick);
                    playWrathChargeSounds(serverLevel, entity, tick);
                    playWrathMassacreSounds(serverLevel, entity, tick);

                    if (tick <= WRATH_CHARGE_END_TICK) {
                        entity.setNoGravity(false);
                        setWrathArmTargets(entity, tick, WRATH_RADIUS, true);
                        spawnChargeDust(serverLevel, entity, tick);
                    }

                    if (tick == WRATH_WHIP_START_TICK) {
                        for (int index = 0; index < 4; index++) {
                            boolean left = index < 2;
                            Vec3 start = armAnchor(entity, left);
                            Vec3 end = center.add(CombatGravityFrame.world(
                                randomUnitVector(entity.getRandom())).scale(WRATH_RADIUS));
                            BoneWhipEntity whip = createBoneWhip(serverLevel, entity, start, end,
                                buildWhipPath(start, end,
                                    CombatGravityFrame.world(
                                        randomUnitVector(entity.getRandom())).scale(6.0D), 1.0D,
                                    entity.getId() + index * 17),
                                WRATH_CLEANUP_TICK + FleshVineEntity.FADE_DURATION + 2);
                            if (whip != null) {
                                whips.add(whip);
                            }
                        }
                    }

                    if (tick >= WRATH_WHIP_START_TICK && tick <= WRATH_WHIP_END_TICK) {
                        entity.setNoGravity(false);
                        setWrathArmTargets(entity, tick, WRATH_RADIUS, false);
                        spawnWrathImpactSpiral(serverLevel, entity, tick);
                        if ((tick - WRATH_WHIP_START_TICK) % 3 == 0) {
                            String animation = WRATH_REPEAT_ANIMATIONS[
                                entity.getRandom().nextInt(WRATH_REPEAT_ANIMATIONS.length)];
                            playBiokinesesAnimation(entity, animation, 3, 3.0F);
                        }
                        for (int index = 0; index < whips.size(); index++) {
                            Vec3 start = armAnchor(entity, index < 2);
                            Vec3 end = center.add(CombatGravityFrame.world(
                                randomUnitVector(entity.getRandom())).scale(WRATH_RADIUS));
                            List<Vec3> path = buildWhipPath(start, end,
                                CombatGravityFrame.world(
                                    randomUnitVector(entity.getRandom())).scale(6.0D), 1.0D,
                                tick + index * 19);
                            updateBoneWhip(whips.get(index), start, end, up, path);
                            serverLevel.sendParticles(ModParticles.BLACKRED_SLASH.get(), end.x, end.y, end.z,
                                1, 0.0D, 0.0D, 0.0D, 0.0D);
                        }
                        for (int arm = 0; arm < IBiokinesesArmData.ARM_COUNT; arm++) {
                            Vec3 endpoint = massacreWhipTarget(entity, center, forward, up,
                                arm, tick, WRATH_RADIUS);
                            serverLevel.sendParticles(ModParticles.BLACKRED_SLASH.get(),
                                endpoint.x, endpoint.y, endpoint.z, 1,
                                0.0D, 0.0D, 0.0D, 0.0D);
                        }
                        spawnWrathSlashSphere(serverLevel, center, WRATH_RADIUS, entity, 8);
                        if (tick % 5 == 0) {
                            applyWrathDamage(serverLevel, entity, center, WRATH_RADIUS, WRATH_DAMAGE);
                        }
                        if (tick % 2 == 0) {
                            Vec3 explosion = randomPointWithinSphere(center, WRATH_RADIUS, entity);
                            Level.ExplosionInteraction interaction =
                                serverLevel.getGameRules().getBoolean(
                                    net.mcreator.kimetsunoyaiba.init.KimetsunoyaibaModGameRules.KIMETSUBLOCKBREAK)
                                    ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE;
                            serverLevel.explode(entity, explosion.x, explosion.y, explosion.z,
                                WRATH_EXPLOSION_POWER,
                                interaction);
                        }
                    }
                    if (tick == WRATH_SHOCKWAVE_TICK) {
                        for (int index = 0; index < SHOCKWAVE_BLAST_SPARK_COUNT; index++) {
                            UUID sparkId = UUID.randomUUID();
                            radialSparks.add(sparkId);
                            sendShockwaveSpark(serverLevel, sparkId, center,
                                randomSpherePoint(center, 1.0D, entity), true, 10);
                        }
                    }
                    if (tick >= WRATH_SHOCKWAVE_TICK && tick <= WRATH_SHOCKWAVE_TICK + 10) {
                        double radius = 1.0D + 39.0D * (tick - WRATH_SHOCKWAVE_TICK) / 10.0D;
                        spawnShockwaveFlashSphere(serverLevel, center, radius, entity);
                        for (UUID sparkId : radialSparks) {
                            sendShockwaveSpark(serverLevel, sparkId, center,
                                randomSpherePoint(center, radius, entity), false, 10);
                        }
                        applyShockwaveTargets(serverLevel, entity, center, radius, shockedTargets, targetSparks);
                    }
                    if (tick >= WRATH_RETRACTION_START_TICK && tick <= WRATH_RETRACTION_END_TICK) {
                        entity.setNoGravity(false);
                        double radius = WRATH_RADIUS
                            - (WRATH_RADIUS - 1.0D)
                                * (tick - WRATH_RETRACTION_START_TICK)
                                / (double) (WRATH_RETRACTION_END_TICK - WRATH_RETRACTION_START_TICK);
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                            tentaclesRetracting = true;
                        }
                        for (int index = 0; index < whips.size(); index++) {
                            BoneWhipEntity whip = whips.get(index);
                            Vec3 start = armAnchor(entity, index < 2);
                            Vec3 end = massacreWhipTarget(entity, center, forward, up, index, tick, radius);
                            Vec3 tangent = horizontalDirection(forward, up,
                                tick * 0.35D + index * Math.PI * 0.5D + Math.PI * 0.5D);
                            updateBoneWhip(whip, start, end, up,
                                buildWhipPath(start, end, tangent.scale(2.0D), 0.4D,
                                    tick + index * 19));
                        }
                        spawnWrathDustSphere(serverLevel, center, radius, entity);
                    }
                    if (tick == WRATH_CLEANUP_TICK - 1 && !whips.isEmpty()) {
                        for (int index = 0; index < whips.size(); index++) {
                            BoneWhipEntity whip = whips.get(index);
                            if (whip.isAlive()) {
                                whip.beginRetract(armAnchor(entity, index < 2), center, forward, up);
                            }
                        }
                        whips.clear();
                    }
                    if (tick == WRATH_CLEANUP_TICK) {
                        discardBoneWhips(whips, true);
                        clearShockwaveSparks(serverLevel, radialSparks, targetSparks, entity);
                        clearAura(serverLevel, entity, darkAuraId);
                        clearAura(serverLevel, entity, redAuraId);
                        entity.setNoGravity(false);
                        if (!tentaclesRetracting) {
                            BiokinesesArmController.retract(entity);
                        }
                        BiokinesesArmController.releaseAbilityClaim(entity);
                        setModelVariant(entity, 0);
                        cleanupForm(entity);
                    }
                    tick++;
                }
            }, 1, WRATH_CLEANUP_TICK + 1);
        });
    }

    public static void toggleClimbing(Player player) {
        if (player == null || player.level().isClientSide() || !isBiokinesesItem(player.getMainHandItem())
            || isEmergencyActive(player)
            || KnYEffects.hasSuffocation(player)
            || (!player.getAbilities().instabuild && !Damager.isDemon(player))) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        long now = player.level().getGameTime();
        if (player.getPersistentData().getLong(ARM_TOGGLE_COOLDOWN_UNTIL_TAG) > now) {
            return;
        }

        var data = BiokinesesArmController.data(player);
        if (data == null) {
            return;
        }
        if (data.isClimbing()) {
            BiokinesesArmController.retract(player);
        } else {
            BiokinesesArmController.activateForClimbing(player);
        }
        player.getPersistentData().putLong(ARM_TOGGLE_COOLDOWN_UNTIL_TAG, now + ARM_TOGGLE_COOLDOWN_TICKS);
    }

    private static void executeMercilessPunishment(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            setModelVariant(entity, 0);
            final Vec3 direction = CombatGravityFrame.world(CombatGravityFrame.lookDirection(entity)).normalize();
            final Vec3 position = CombatGravityFrame.world(CombatGravityFrame.position(entity));
            final BloodTornadoEntity tornado = BloodTornadoSpawner.spawnExplosive(
                serverLevel, position, direction, entity, MERCILESS_END_TICK);
            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        if (tornado != null) {
                            tornado.triggerExplosion();
                        }
                        cleanupForm(entity);
                        return;
                    }

                    if (tick <= 20) {
                        limitMovement(entity, 0.5D);
                    }
                    if (tick == 0) {
                        performClawSlash(entity, null, "left_arm_overhead", formId);
                    } else if (tick == MERCILESS_END_TICK) {
                        if (tornado != null) {
                            tornado.triggerExplosion();
                        }
                        cleanupForm(entity);
                    }

                    tick++;
                }
            }, 1, MERCILESS_END_TICK + 1);
        });
    }

    /**
     * Starts the sustained detonation released by the explosive blood tornado variant.
     * The method is public because the tornado entity owns the lifetime/hit threshold
     * that decides when this effect begins.
     */
    public static void startExplosiveBloodTornadoExplosion(ServerLevel level, LivingEntity owner,
                                                            Vec3 origin, Vec3 up) {
        if (owner != null) {
            CombatGravityFrame.run(owner,
                () -> startExplosiveBloodTornadoExplosionInFrame(level, owner, origin, up));
            return;
        }
        startExplosiveBloodTornadoExplosionInFrame(level, null, origin, up);
    }

    private static void startExplosiveBloodTornadoExplosionInFrame(ServerLevel level,
                                                                   LivingEntity owner,
                                                                   Vec3 origin, Vec3 up) {
        Vec3 explosionUp = up.lengthSqr() < 1.0E-8D
            ? new Vec3(0.0D, 1.0D, 0.0D) : up.normalize();
        playBiokinesesSound(level, origin, "entity.generic.explode", 1.35F, 0.65F);
        playBiokinesesSound(level, origin, "entity.warden.attack_impact", 1.2F, 0.7F);
        playBiokinesesSound(level, origin, "block.sculk_catalyst.bloom", 1.1F, 0.8F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, origin.x, origin.y, origin.z,
            1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ModParticles.BLACKRED_IMPACT.get(), origin.x, origin.y, origin.z,
            18, 0.8D, 0.8D, 0.8D, 0.04D);

        List<FleshVineEntity> vines = new ArrayList<>(MERCILESS_EXPLOSION_VINE_COUNT);
        RandomSource random = level.getRandom();
        for (int index = 0; index < MERCILESS_EXPLOSION_VINE_COUNT; index++) {
            FleshVineEntity vine = createFleshVine(level, owner);
            if (vine == null) {
                continue;
            }
            vine.initializeTransition(origin, owner, random.nextInt(),
                MERCILESS_EXPLOSION_VINE_DIAMETER,
                MERCILESS_EXPLOSION_TICKS + FleshVineEntity.FADE_DURATION + 2);
            vine.setUp(explosionUp);
            List<Vec3> path = buildExplosiveBloodVinePath(origin, explosionUp, index,
                vine.getSeed(), 0);
            vine.updateTransition(origin, path.get(path.size() - 1), path);
            level.addFreshEntity(vine);
            vines.add(vine);
        }

        if (owner == null) {
            return;
        }

        AbilityScheduler.scheduleRepeating(owner, new Runnable() {
            private int tick;

            @Override
            public void run() {
                if (!owner.isAlive()) {
                    discardExplosiveBloodVines(vines);
                    return;
                }
                if (tick >= MERCILESS_EXPLOSION_TICKS) {
                    discardExplosiveBloodVines(vines);
                    playBiokinesesSound(level, origin, "block.sculk_shrieker.shriek",
                        1.0F, 0.6F);
                    return;
                }

                List<List<Vec3>> paths = new ArrayList<>(vines.size());
                for (FleshVineEntity vine : vines) {
                    if (!vine.isAlive()) {
                        paths.add(List.of());
                        continue;
                    }
                    List<Vec3> path = buildExplosiveBloodVinePath(origin, explosionUp,
                        paths.size(), vine.getSeed(), tick);
                    vine.updateTransition(origin, path.get(path.size() - 1), path);
                    paths.add(path);
                }
                damageExplosiveBloodVines(level, owner, origin, paths, explosionUp);

                if (tick % 2 == 0) {
                    level.sendParticles(ParticleTypes.EXPLOSION, origin.x, origin.y, origin.z,
                        2, 1.0D, 1.0D, 1.0D, 0.02D);
                }
                for (List<Vec3> path : paths) {
                    if (path.isEmpty()) {
                        continue;
                    }
                    Vec3 endpoint = path.get(path.size() - 1);
                    level.sendParticles(ModParticles.BLACKRED_SLASH.get(),
                        endpoint.x, endpoint.y, endpoint.z, 1,
                        0.0D, 0.0D, 0.0D, 0.0D);
                    for (int pathIndex = 2; pathIndex < path.size(); pathIndex += 2) {
                        Vec3 particlePoint = path.get(pathIndex);
                        level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                            particlePoint.x, particlePoint.y, particlePoint.z, 1,
                            0.08D, 0.08D, 0.08D, 0.0D);
                        if (pathIndex % 8 == 4) {
                            level.sendParticles(ModParticles.BLACKRED_SLASH.get(),
                                particlePoint.x, particlePoint.y, particlePoint.z, 1,
                                0.0D, 0.0D, 0.0D, 0.0D);
                        }
                    }
                }
                if (tick % 4 == 0) {
                    playBiokinesesSound(level, origin, "entity.player.attack.sweep",
                        1.0F, 0.8F + random.nextFloat() * 0.35F);
                    playBiokinesesSound(level, origin, "block.weeping_vines.break",
                        1.0F, 0.7F + random.nextFloat() * 0.25F);
                }
                if (tick % 5 == 0) {
                    playBiokinesesSound(level, origin, "entity.warden.heartbeat",
                        0.8F, 0.65F + random.nextFloat() * 0.2F);
                }
                tick++;
            }
        }, 1, MERCILESS_EXPLOSION_TICKS + 2);
    }

    private static List<Vec3> buildExplosiveBloodVinePath(Vec3 origin, Vec3 up, int vineIndex,
                                                          int seed, int tick) {
        Vec3 reference = Math.abs(up.y) < 0.9D
            ? new Vec3(0.0D, 1.0D, 0.0D) : new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 axisA = up.cross(reference);
        if (axisA.lengthSqr() < 1.0E-8D) {
            axisA = up.cross(new Vec3(0.0D, 0.0D, 1.0D));
        }
        axisA = axisA.normalize();
        Vec3 axisB = up.cross(axisA).normalize();
        double phase = vineIndex * Math.PI * 2.0D / MERCILESS_EXPLOSION_VINE_COUNT
            + seed * 0.071D;
        double rotationVariation = 0.5D + 0.5D * Math.sin(seed * 0.113D);
        double rotations = MERCILESS_EXPLOSION_VINE_ROTATIONS_MIN
            + rotationVariation * (MERCILESS_EXPLOSION_VINE_ROTATIONS_MAX
                - MERCILESS_EXPLOSION_VINE_ROTATIONS_MIN);
        double height = 15.5D + 2.0D * Math.sin(seed * 0.047D);
        double heightProgress = Math.max(0.0D, Math.min(1.0D,
            tick / (double) MERCILESS_EXPLOSION_VINE_HEIGHT_TICKS));
        heightProgress = heightProgress * heightProgress
            * (3.0D - 2.0D * heightProgress);
        double growth = 0.04D + 0.96D * heightProgress;
        double rotationProgress = Math.max(0.0D, Math.min(1.0D,
            tick / (double) MERCILESS_EXPLOSION_TICKS));
        rotationProgress = rotationProgress * rotationProgress
            * (3.0D - 2.0D * rotationProgress);
        double maximumRadius = Math.sqrt(Math.max(1.0D,
            MERCILESS_EXPLOSION_RADIUS * MERCILESS_EXPLOSION_RADIUS - height * height));
        List<Vec3> path = new ArrayList<>(MERCILESS_EXPLOSION_VINE_POINTS + 1);
        path.add(origin);
        for (int index = 1; index <= MERCILESS_EXPLOSION_VINE_POINTS; index++) {
            double progress = index / (double) MERCILESS_EXPLOSION_VINE_POINTS;
            double eased = progress * progress * (3.0D - 2.0D * progress);
            double angle = phase + rotations * Math.PI * 2.0D * rotationProgress * eased;
            double verticalSpin = Math.sin(seed * 0.19D + tick * 0.72D
                + progress * Math.PI * 4.0D) * 0.45D * growth
                * Math.sin(progress * Math.PI);
            double radialSpin = Math.sin(seed * 0.13D + tick * 0.61D
                + progress * Math.PI * 5.0D) * 0.32D * growth
                * Math.sin(progress * Math.PI);
            double radius = (0.35D + maximumRadius * Math.pow(eased, 1.12D) * growth)
                + radialSpin;
            Vec3 point = origin
                .add(axisA.scale(Math.cos(angle) * radius))
                .add(axisB.scale(Math.sin(angle) * radius))
                .add(up.scale(height * eased * growth + verticalSpin));
            path.add(point);
        }
        return path;
    }

    private static void damageExplosiveBloodVines(ServerLevel level, LivingEntity owner,
                                                  Vec3 origin, List<List<Vec3>> paths,
                                                  Vec3 up) {
        if (paths.isEmpty()) {
            return;
        }
        Set<UUID> damagedThisTick = new HashSet<>();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
            new AABB(origin, origin).inflate(MERCILESS_EXPLOSION_RADIUS),
            candidate -> candidate != owner
                && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 targetPoint = bodyPoint(target, target.getBbHeight() * 0.5D);
            boolean hit = false;
            for (List<Vec3> path : paths) {
                for (int index = 1; index < path.size(); index++) {
                    double radius = 0.7D + target.getBbWidth() * 0.5D;
                    if (distanceToSegmentSqr(targetPoint, path.get(index - 1), path.get(index))
                        <= radius * radius) {
                        hit = true;
                        break;
                    }
                }
                if (hit) {
                    break;
                }
            }
            boolean inCone = isInsideExplosiveCone(targetPoint, origin, up,
                target.getBbWidth());
            if ((hit || inCone) && damagedThisTick.add(target.getUUID())
                && Damager.hurt(owner, target, MERCILESS_EXPLOSION_VINE_DAMAGE,
                    true, false, false, true)) {
                Vec3 tangent = nearestExplosiveVineTangent(targetPoint, origin, paths, up);
                launchExplosiveVineTarget(target, tangent, up);
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(ModParticles.BLACKRED_IMPACT.get(),
                    impact.x, impact.y, impact.z, 2,
                    0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static boolean isInsideExplosiveCone(Vec3 point, Vec3 coneOrigin, Vec3 up,
                                                 double targetWidth) {
        Vec3 offset = point.subtract(coneOrigin);
        double sphereRadius = MERCILESS_EXPLOSION_RADIUS + targetWidth * 0.5D;
        if (offset.lengthSqr() > sphereRadius * sphereRadius) {
            return false;
        }
        double vertical = offset.dot(up);
        if (vertical < -1.0D || vertical > MERCILESS_EXPLOSION_CONE_HEIGHT) {
            return false;
        }
        double progress = Math.max(0.0D, Math.min(1.0D,
            vertical / MERCILESS_EXPLOSION_CONE_HEIGHT));
        double coneRadius = 0.5D + MERCILESS_EXPLOSION_CONE_TOP_RADIUS
            * Math.pow(progress, 1.12D) + targetWidth * 0.5D;
        Vec3 horizontal = offset.subtract(up.scale(vertical));
        return horizontal.lengthSqr() <= coneRadius * coneRadius;
    }

    private static Vec3 nearestExplosiveVineTangent(Vec3 point, Vec3 origin,
                                                    List<List<Vec3>> paths, Vec3 up) {
        double closestDistance = Double.MAX_VALUE;
        Vec3 tangent = Vec3.ZERO;
        for (List<Vec3> path : paths) {
            for (int index = 1; index < path.size(); index++) {
                Vec3 first = path.get(index - 1);
                Vec3 second = path.get(index);
                double distance = distanceToSegmentSqr(point, first, second);
                if (distance >= closestDistance) {
                    continue;
                }
                Vec3 radial = first.add(second).scale(0.5D).subtract(origin);
                Vec3 horizontalRadial = radial.subtract(up.scale(radial.dot(up)));
                Vec3 spinTangent = up.cross(horizontalRadial);
                if (spinTangent.lengthSqr() > 1.0E-8D) {
                    closestDistance = distance;
                    tangent = spinTangent.normalize();
                }
            }
        }
        if (tangent.lengthSqr() >= 1.0E-8D) {
            return tangent;
        }

        Vec3 radial = point.subtract(origin);
        if (radial.lengthSqr() < 1.0E-8D) {
            radial = Math.abs(up.y) < 0.9D
                ? new Vec3(0.0D, 1.0D, 0.0D) : new Vec3(1.0D, 0.0D, 0.0D);
        }
        radial = radial.subtract(up.scale(radial.dot(up)));
        if (radial.lengthSqr() < 1.0E-8D) {
            Vec3 reference = Math.abs(up.x) < 0.9D
                ? new Vec3(1.0D, 0.0D, 0.0D)
                : new Vec3(0.0D, 0.0D, 1.0D);
            radial = reference.subtract(up.scale(reference.dot(up)));
        }
        return up.cross(radial).normalize();
    }

    private static void launchExplosiveVineTarget(LivingEntity target, Vec3 tangent, Vec3 up) {
        Vec3 launch = tangent.scale(MERCILESS_EXPLOSION_LAUNCH_TANGENTIAL)
            .add(up.scale(MERCILESS_EXPLOSION_LAUNCH_UPWARD));
        Vec3 current = CombatGravityFrame.velocity(target).scale(0.35D);
        Vec3 localLaunch = CombatGravityFrame.local(launch);
        MovementHelper.setVelocity(target, current.add(localLaunch));
    }

    private static void discardExplosiveBloodVines(List<FleshVineEntity> vines) {
        for (FleshVineEntity vine : vines) {
            if (vine.isAlive()) {
                vine.discard();
            }
        }
        vines.clear();
    }

    private static void executeUltimateAuthority(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            setModelVariant(entity, 1);
            Vec3 startPosition = entity.position();
            List<FleshVineEntity> chargeVines = new ArrayList<>();
            spawnChargeVines(serverLevel, entity, chargeVines, startPosition, 0);
            Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
            Vec3 hoverTarget = startPosition.add(up.scale(ULTIMATE_HOVER_HEIGHT));
            GuardStateHelper.setGuardState(entity, CLAW_DAMAGE, formId, true);

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private boolean slamming;
                private boolean impacted;
                private int impactTick = -1;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardVines(chargeVines);
                        cleanupForm(entity);
                        return;
                    }

                    playUltimateAuthorityChargeSounds(serverLevel, entity, tick);
                    if (tick <= ULTIMATE_CHARGE_END_TICK) {
                        limitMovement(entity, 0.25D);
                        if (tick <= 5) {
                            double rise = ULTIMATE_HOVER_HEIGHT * tick / 5.0D;
                            entity.teleportTo(startPosition.add(up.scale(rise)).x,
                                startPosition.add(up.scale(rise)).y,
                                startPosition.add(up.scale(rise)).z);
                        } else {
                            entity.teleportTo(hoverTarget.x, hoverTarget.y, hoverTarget.z);
                        }
                        updateChargeVines(entity, chargeVines, tick);
                    } else if (tick <= ULTIMATE_CHARGE_VINE_END_TICK) {
                        // Keep the vine bases attached to the user while the slam begins.
                        updateChargeVines(entity, chargeVines, tick);
                    }
                    if (tick == 0) {
                        AnimationHelper.playAnimation(entity, "right_arm_chargeup", ULTIMATE_SLAM_TICK);
                    } else if (tick == ULTIMATE_SLAM_TICK) {
                        slamming = true;
                        AnimationHelper.playAnimation(entity, "heel_drop", ULTIMATE_CANCEL_TICK - tick);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "item.trident.throw", 1.0F, 0.8F);
                        MovementHelper.setVelocity(entity,
                            new Vec3(0.0D, -1.1D, 0.0D));
                    } else if (slamming && !impacted && findGroundHit(serverLevel, entity) != null) {
                        impacted = true;
                        impactTick = tick;
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.generic.explode", 1.0F, 0.8F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.warden.attack_impact", 1.0F, 0.7F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.lightning_bolt.thunder", 1.0F, 0.75F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "block.nether_wart_block.break", 1.0F, 0.65F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "block.weeping_vines.break", 1.0F, 0.9F);
                        discardVines(chargeVines);
                        spawnSurgeVines(serverLevel, entity, findGroundHit(serverLevel, entity));
                        MovementHelper.setVelocity(entity, Vec3.ZERO);
                    } else if (slamming && !impacted && tick >= ULTIMATE_CANCEL_TICK) {
                        discardVines(chargeVines);
                        cleanupForm(entity);
                    } else if (impacted && tick >= ULTIMATE_SEQUENCE_END_TICK) {
                        cleanupForm(entity);
                    }
                    if (impactTick >= 0) {
                        int surgeElapsed = tick - impactTick;
                        if (surgeElapsed == 2) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "block.sculk_catalyst.bloom", 1.0F, 1.2F);
                        } else if (surgeElapsed == 4) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "entity.evoker_fangs.attack", 1.0F, 1.4F);
                        }
                    }

                    if (tick == ULTIMATE_CHARGE_VINE_END_TICK + 1 && !impacted) {
                        discardVines(chargeVines);
                    }

                    tick++;
                }
            }, 1, ULTIMATE_SEQUENCE_END_TICK + 1);
        });
    }

    private static void executeBlackBloodDescendence(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            setModelVariant(entity, 0);
            Vec3 startPosition = entity.position();
            Vec3 up = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
            Vec3 hoverForward = CombatGravityFrame.world(CombatGravityFrame.lookDirection(entity)).normalize();
            Vec3 hoverTarget = startPosition.add(up.scale(DESCENDENCE_HOVER_HEIGHT))
                .subtract(hoverForward.scale(DESCENDENCE_BACKWARD_DISTANCE));
            GuardStateHelper.setGuardState(entity, DESCENDENCE_IMPACT_DAMAGE, formId, true);

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                private Vec3 targetPosition;
                private Vec3 launchDirection;
                private final List<DescendenceBramble> brambles = new ArrayList<>();

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        clearDescendenceBrambles(serverLevel, entity, brambles);
                        cleanupForm(entity);
                        return;
                    }

                    playBlackBloodBrambleChargeSounds(serverLevel, entity, tick);
                    if (tick >= DESCENDENCE_IMPACT_TICK && tick <= DESCENDENCE_CLEANUP_TICK) {
                        int brambleElapsed = tick - DESCENDENCE_IMPACT_TICK;
                        Vec3 brambleSoundOrigin = entity.position().add(
                            GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 5.0D, 0.0D)));
                        playBlackBloodBrambleLaunchSoundsAtOrigin(serverLevel, brambleSoundOrigin,
                            brambleElapsed);
                        playBlackBloodBrambleSwingSoundsAtOrigin(serverLevel, brambleSoundOrigin,
                            brambleElapsed);
                    }

                    if (tick <= DESCENDENCE_CHARGE_END_TICK) {
                        limitMovement(entity, 0.25D);
                        if (tick <= 10) {
                            double progress = tick / 10.0D;
                            Vec3 position = startPosition.lerp(hoverTarget, progress);
                            entity.teleportTo(position.x, position.y, position.z);
                        } else {
                            entity.teleportTo(hoverTarget.x, hoverTarget.y, hoverTarget.z);
                        }
                        spawnDescendenceDust(serverLevel, entity, tick);
                    }

                    if (tick == 0) {
                        AnimationHelper.playAnimation(entity, "right_arm_chargeup", DESCENDENCE_CHARGE_END_TICK);
                    } else if (tick == DESCENDENCE_CHARGE_END_TICK) {
                        // Capture aim only after the full hover/charge phase so the
                        // player can adjust their view while levitating.
                        launchDirection = CombatGravityFrame.world(
                            CombatGravityFrame.lookDirection(entity)).normalize();
                        targetPosition = findDescendenceTarget(serverLevel, entity,
                            launchDirection);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "item.trident.throw", 1.0F, 1.0F);
                        AnimationHelper.playAnimation(entity, "heel_drop",
                            DESCENDENCE_CLEANUP_TICK - DESCENDENCE_CHARGE_END_TICK);
                    } else if (tick > DESCENDENCE_CHARGE_END_TICK && tick <= DESCENDENCE_IMPACT_TICK) {
                        double progress = (tick - DESCENDENCE_CHARGE_END_TICK)
                            / (double) (DESCENDENCE_IMPACT_TICK - DESCENDENCE_CHARGE_END_TICK);
                        Vec3 position = hoverTarget.lerp(targetPosition, progress);
                        entity.teleportTo(position.x, position.y, position.z);
                        MovementHelper.setVelocity(entity, Vec3.ZERO);
                        if (tick == DESCENDENCE_IMPACT_TICK) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "entity.generic.explode", 1.0F, 0.8F);
                            playBiokinesesSound(serverLevel, entity.position(),
                                "entity.lightning_bolt.thunder", 1.0F, 0.75F);
                            applyDescendenceImpact(serverLevel, entity, targetPosition);
                            spawnDescendenceBrambles(serverLevel, entity, targetPosition, brambles);
                        }
                    } else if (tick <= DESCENDENCE_CLEANUP_TICK) {
                        limitMovement(entity, 0.25D);
                        if (tick == DESCENDENCE_CLEANUP_TICK) {
                            clearDescendenceBrambles(serverLevel, entity, brambles);
                            cleanupForm(entity);
                        }
                    }

                    tick++;
                }
            }, 1, DESCENDENCE_CLEANUP_TICK + 1);
        });
    }

    private static Vec3 findDescendenceTarget(ServerLevel level, LivingEntity entity,
                                              Vec3 direction) {
        Vec3 start = CombatGravityFrame.world(CombatGravityFrame.eye(entity));
        Vec3 end = start.add(direction.scale(DESCENDENCE_TARGET_RANGE));
        BlockHitResult forwardHit = level.clip(new ClipContext(start, end,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        Vec3 up = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        if (forwardHit.getType() == HitResult.Type.BLOCK) {
            return forwardHit.getLocation().add(up.scale(0.1D));
        }

        Vec3 down = up.scale(-1.0D);
        Vec3 fallbackEnd = end.add(down.scale(DESCENDENCE_FALLBACK_RAYCAST));
        BlockHitResult groundHit = level.clip(new ClipContext(end, fallbackEnd,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        return groundHit.getType() == HitResult.Type.BLOCK
            ? groundHit.getLocation().add(up.scale(0.1D)) : end;
    }

    private static void applyDescendenceImpact(ServerLevel level, LivingEntity attacker, Vec3 impact) {
        CombatGravityFrame.sendWorldParticles(level, ModParticles.BLACKRED_IMPACT.get(),
            impact.x, impact.y, impact.z, 24, 1.0D, 0.25D, 1.0D, 0.05D);

        AABB area = new AABB(impact, impact).inflate(DESCENDENCE_IMPACT_RADIUS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
            candidate -> candidate != attacker && candidate.isAlive() && !candidate.isSpectator())) {
            if (!EnhancedLoveForms.isTargetable(attacker, target)
                || bodyPoint(target, target.getBbHeight() * 0.5D).distanceToSqr(impact)
                    > DESCENDENCE_IMPACT_RADIUS * DESCENDENCE_IMPACT_RADIUS) {
                continue;
            }
            if (Damager.hurt(attacker, target, DESCENDENCE_IMPACT_DAMAGE,
                true, false, false, true)) {
                Vec3 localOffset = CombatGravityFrame.local(
                    bodyPoint(target, target.getBbHeight() * 0.5D).subtract(impact));
                if (localOffset.lengthSqr() < 1.0E-8D) {
                    localOffset = new Vec3(0.0D, 0.0D, 1.0D);
                }
                Vec3 knockback = localOffset.normalize().scale(DESCENDENCE_KNOCKBACK)
                    .add(0.0D, 0.75D, 0.0D);
                MovementHelper.addVelocity(target, knockback);
            }
        }
    }

    private static void spawnDescendenceBrambles(ServerLevel level, LivingEntity owner,
                                                  Vec3 impact, List<DescendenceBramble> brambles) {
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner);
        forward = forward.subtract(up.scale(forward.dot(up)));
        if (forward.lengthSqr() < 1.0E-8D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            forward = forward.normalize();
        }
        Vec3 side = up.cross(forward).normalize();

        for (int index = 0; index < DESCENDENCE_BRAMBLE_COUNT; index++) {
            double angle = owner.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(owner.getRandom().nextDouble())
                * DESCENDENCE_BRAMBLE_START_SPREAD;
            Vec3 rawStart = impact
                .add(side.scale(Math.cos(angle) * distance))
                .add(forward.scale(Math.sin(angle) * distance));
            BlockHitResult ground = findGroundBelow(level, owner, rawStart, up);
            Vec3 start = ground == null ? rawStart : ground.getLocation();
            Vec3 horizontalOffset = side.scale((owner.getRandom().nextDouble() * 2.0D - 1.0D)
                * DESCENDENCE_BRAMBLE_HORIZONTAL_OFFSET)
                .add(forward.scale((owner.getRandom().nextDouble() * 2.0D - 1.0D)
                    * DESCENDENCE_BRAMBLE_HORIZONTAL_OFFSET));
            Vec3 end = start.add(up.scale(DESCENDENCE_BRAMBLE_HEIGHT)).add(horizontalOffset);
            Vec3 arcing = randomUnitVector().scale(owner.getRandom().nextDouble()
                * DESCENDENCE_BRAMBLE_ARC);
            DescendenceBramble bramble = new DescendenceBramble(UUID.randomUUID(), start, end,
                arcing, DESCENDENCE_BRAMBLE_WIDTH);
            brambles.add(bramble);
            ModNetworking.sendToNearby(new BrambleSyncPacket(
                bramble.id, true, true, bramble.start, bramble.end, Vec3.ZERO, bramble.arcing,
                RED, BLACK, bramble.width, DESCENDENCE_BRAMBLE_LIFETIME), level,
                start.x, start.y, start.z, 128.0D);
            damageDescendenceBramble(level, owner, bramble);
        }
    }

    private static void damageDescendenceBramble(ServerLevel level, LivingEntity attacker,
                                                 DescendenceBramble bramble) {
        AABB area = new AABB(bramble.start, bramble.end).inflate(1.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
            candidate -> candidate != attacker && candidate.isAlive() && !candidate.isSpectator())) {
            if (!EnhancedLoveForms.isTargetable(attacker, target)
                || !isNearDescendenceBramble(target, bramble)) {
                continue;
            }
            if (Damager.hurt(attacker, target, DESCENDENCE_BRAMBLE_DAMAGE,
                true, false, false, true)) {
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                playBlackBloodBrambleDamageSound(level, impact);
                CombatGravityFrame.sendWorldParticles(level, ModParticles.BLACKRED_SLASH.get(),
                    impact.x, impact.y, impact.z, 2, 0.15D, 0.15D, 0.15D, 0.02D);
            }
        }
    }

    private static boolean isNearDescendenceBramble(LivingEntity target, DescendenceBramble bramble) {
        Vec3 targetPoint = bodyPoint(target, target.getBbHeight() * 0.5D);
        Vec3 previous = bramble.start;
        for (int segment = 1; segment <= 8; segment++) {
            double progress = segment / 8.0D;
            Vec3 current = bramble.start.lerp(bramble.end, progress)
                .add(bramble.arcing.scale(1.0D - Math.abs(progress * 2.0D - 1.0D)));
            if (distanceToSegmentSqr(targetPoint, previous, current)
                <= Math.max(0.85D, target.getBbWidth() * 0.5D + bramble.width)
                    * Math.max(0.85D, target.getBbWidth() * 0.5D + bramble.width)) {
                return true;
            }
            previous = current;
        }
        return false;
    }

    private static double distanceToSegmentSqr(Vec3 point, Vec3 start, Vec3 end) {
        Vec3 segment = end.subtract(start);
        double lengthSqr = segment.lengthSqr();
        if (lengthSqr < 1.0E-8D) {
            return point.distanceToSqr(start);
        }
        double progress = point.subtract(start).dot(segment) / lengthSqr;
        progress = Math.max(0.0D, Math.min(1.0D, progress));
        return point.distanceToSqr(start.lerp(end, progress));
    }

    private static void clearDescendenceBrambles(ServerLevel level, LivingEntity owner,
                                                  List<DescendenceBramble> brambles) {
        Vec3 position = owner.position();
        for (DescendenceBramble bramble : brambles) {
            ModNetworking.sendToNearby(new BrambleSyncPacket(
                bramble.id, false, false, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO,
                RED, BLACK, bramble.width, 1), level,
                position.x, position.y, position.z, 128.0D);
        }
        brambles.clear();
    }

    private static void spawnDescendenceDust(ServerLevel level, LivingEntity entity, int tick) {
        Vec3 center = CombatGravityFrame.position(entity).add(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        for (int index = 0; index < 10; index++) {
            double angle = tick * 0.35D + index * (Math.PI * 2.0D / 10.0D);
            double radius = 0.65D + (index % 3) * 0.2D;
            Vec3 point = center.add(Math.cos(angle) * radius, Math.sin(tick * 0.2D + index) * 0.8D,
                Math.sin(angle) * radius);
            DustParticleOptions dust = (index & 1) == 0 ? CHARGE_RED_DUST : CHARGE_BLACK_DUST;
            CombatGravityFrame.sendParticles(level, dust, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void executeForcedTransition(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            setModelVariant(entity, 1);
            TransitionTarget selectedTarget = selectForcedTransitionTarget(serverLevel, entity);
            List<FleshVineEntity> vines = new ArrayList<>();
            FleshVineEntity vine = createFleshVine(serverLevel, entity);
            if (vine != null) {
                Vec3 start = forcedTransitionArmPosition(entity);
                vine.initializeTransition(start, entity, entity.getRandom().nextInt(),
                    FleshVineEntity.DEFAULT_DIAMETER, FORCED_TRANSITION_END_TICK + 4);
                serverLevel.addFreshEntity(vine);
                vines.add(vine);
            }
            GuardStateHelper.setGuardState(entity, FORCED_TRANSITION_DAMAGE, formId, true);
            playBiokinesesAnimation(entity, "right_arm_forward", FORCED_TRANSITION_END_TICK);

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;
                 private LivingEntity latchedTarget;
                 private int latchTick = -1;
                 private boolean outcomeResolved;
                 private Vec3 endpoint;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardVines(vines);
                        cleanupForm(entity);
                        return;
                    }

                    if (tick == 0) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.elder_guardian.curse", 1.0F, 0.6F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "item.trident.throw", 1.0F, 0.75F);
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.warden.sonic_boom", 1.0F, 0.65F);
                    } else if (tick <= 40) {
                        if (tick % 5 == 0) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "entity.warden.heartbeat", 0.4F,
                                0.7F + tick * 0.005F);
                        }
                        if (tick % 4 == 0) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "block.sculk_sensor.clicking", 0.7F,
                                0.65F + tick * 0.003F);
                        }
                        if (tick % 6 == 0) {
                            playBiokinesesSound(serverLevel, entity.position(),
                                "block.honey_block.slide", 0.8F, 0.75F);
                        }
                    }

                    if (tick <= 40) {
                        limitMovement(entity, 0.5D);
                        Vec3 start = forcedTransitionArmPosition(entity);
                        Vec3 targetPoint = selectedTarget == null
                            ? start : forcedTransitionTargetPoint(selectedTarget);

                        if (endpoint == null) {
                            endpoint = start;
                        }

                         if (latchedTarget == null) {
                             endpoint = forcedTransitionNextEndpoint(endpoint, targetPoint, entity, tick);
                             if (!vines.isEmpty() && vines.get(0).isAlive()) {
                                 vines.get(0).updateTransition(start, endpoint,
                                     forcedTransitionPath(start, endpoint, entity, tick));
                             }
                            LivingEntity hit = findForcedTransitionHit(serverLevel, entity, start, endpoint,
                                selectedTarget == null ? null : selectedTarget.entity);
                            if (hit != null) {
                                latchedTarget = hit;
                                latchTick = tick;
                                Vec3 latchPoint = bodyPoint(hit, hit.getBbHeight() * 0.5D);
                                playBiokinesesSound(serverLevel, latchPoint,
                                    "entity.evoker_fangs.attack", 1.0F, 1.2F);
                                playBiokinesesSound(serverLevel, latchPoint,
                                    "block.chain.place", 1.0F, 0.8F);
                                playBiokinesesSound(serverLevel, latchPoint,
                                    "entity.warden.attack_impact", 1.0F, 0.7F);
                            }
                        } else {
                              Vec3 attachedPoint = bodyPoint(latchedTarget,
                                  latchedTarget.getBbHeight() * 0.5D);
                              if (!vines.isEmpty() && vines.get(0).isAlive()) {
                                  vines.get(0).updateTransition(start, attachedPoint,
                                      forcedTransitionPath(start, attachedPoint, entity, tick));
                             }
                            int attachedTicks = tick - latchTick;
                            if (attachedTicks >= 0 && attachedTicks < FORCED_TRANSITION_LATCH_TICKS
                                && attachedTicks % FORCED_TRANSITION_DAMAGE_INTERVAL == 0) {
                                outcomeResolved = damageForcedTransitionTarget(entity, latchedTarget);
                            }
                            if (attachedTicks >= FORCED_TRANSITION_LATCH_TICKS && !outcomeResolved) {
                                applyForcedTransitionDebuffs(latchedTarget);
                                outcomeResolved = true;
                            }
                        }
                      } else if (tick == FORCED_TRANSITION_END_TICK) {
                          discardVines(vines);
                          cleanupForcedTransition(entity);
                      }

                    tick++;
                }
            }, 1, FORCED_TRANSITION_END_TICK + 1);
        });
    }

    private static void executeShockwaveEnergyBlast(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            setModelVariant(entity, 0);
            List<FleshVineEntity> chargeVines = new ArrayList<>();
            List<UUID> radialSparks = new ArrayList<>();
            Map<UUID, UUID> targetSparks = new HashMap<>();
            Set<UUID> shockedTargets = new HashSet<>();
            UUID shockwaveAuraId = UUID.randomUUID();

            AnimationHelper.playAnimation(entity, "shockwave", SHOCKWAVE_CLEANUP_TICK);
            playShockwaveSound(serverLevel, entity.position(), "entity.warden.sonic_charge",
                1.0F, 0.75F);
            playShockwaveSound(serverLevel, entity.position(), "entity.guardian.attack",
                1.0F, 0.75F);
            GuardStateHelper.setGuardState(entity, SHOCKWAVE_DAMAGE, formId, true);

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
                private int tick;

                @Override
                public void run() {
                    if (!entity.isAlive()) {
                        discardShockwaveVines(chargeVines);
                        clearShockwaveSparks(serverLevel, radialSparks, targetSparks, entity);
                        clearAura(serverLevel, entity, shockwaveAuraId);
                        cleanupForm(entity);
                        return;
                    }

                    float heartbeatPitch = switch (tick) {
                        case 0 -> 0.6F;
                        case 4 -> 0.7F;
                        case 7 -> 0.8F;
                        case 9 -> 0.85F;
                        case 11 -> 0.9F;
                        case 12 -> 0.95F;
                        default -> -1.0F;
                    };
                    if (heartbeatPitch > 0.0F) {
                        playBiokinesesSound(serverLevel, entity.position(),
                            "entity.warden.heartbeat", 1.0F, heartbeatPitch);
                    }

                    Vec3 center = shockwaveCenter(entity);
                    if (tick >= SHOCKWAVE_CHARGE_END_TICK + 1
                        && tick <= SHOCKWAVE_CLEANUP_TICK) {
                        updateShockwaveBlastAura(serverLevel, entity, shockwaveAuraId, tick);
                    }
                    if (tick <= SHOCKWAVE_CHARGE_END_TICK) {
                        limitMovement(entity, 0.25D);
                        updateShockwaveChargeVines(serverLevel, entity, chargeVines, center, tick);
                    } else if (tick == SHOCKWAVE_CHARGE_END_TICK + 1) {
                        discardShockwaveVines(chargeVines);
                        playShockwaveSound(serverLevel, center, "entity.warden.sonic_boom",
                            1.0F, 1.0F);
                        playShockwaveSound(serverLevel, center, "entity.lightning_bolt.thunder",
                            1.0F, 1.0F);
                        for (int index = 0; index < SHOCKWAVE_BLAST_SPARK_COUNT; index++) {
                            UUID sparkId = UUID.randomUUID();
                            radialSparks.add(sparkId);
                            sendShockwaveSpark(serverLevel, sparkId, center,
                                randomSpherePoint(center, 1.0D, entity), true, 10);
                        }
                    }

                    if (tick >= SHOCKWAVE_CHARGE_END_TICK + 1 && tick <= SHOCKWAVE_BLAST_END_TICK) {
                        double radius = shockwaveBlastRadius(tick);
                        spawnShockwaveFlashSphere(serverLevel, center, radius, entity);
                        for (UUID sparkId : radialSparks) {
                            sendShockwaveSpark(serverLevel, sparkId, center,
                                randomSpherePoint(center, radius, entity), false, 10);
                        }
                        applyShockwaveTargets(serverLevel, entity, center, radius,
                            shockedTargets, targetSparks);
                    }

                    if (tick == SHOCKWAVE_CLEANUP_TICK) {
                        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                            SHOCKWAVE_TARGET_EFFECT_TICKS, 9, false, true, true));
                        clearShockwaveSparks(serverLevel, radialSparks, targetSparks, entity);
                        clearAura(serverLevel, entity, shockwaveAuraId);
                        cleanupForm(entity);
                    }
                    tick++;
                }
            }, 1, SHOCKWAVE_CLEANUP_TICK + 1);
        });
    }

    private static void updateShockwaveChargeVines(ServerLevel level, LivingEntity owner,
                                                   List<FleshVineEntity> vines, Vec3 center, int tick) {
        while (vines.size() < SHOCKWAVE_CHARGE_VINE_COUNT) {
            FleshVineEntity vine = createFleshVine(level, owner);
            if (vine == null) {
                break;
            }
            vines.add(vine);
            level.addFreshEntity(vine);
        }

        double radius = SHOCKWAVE_CHARGE_START_RADIUS
            * (1.0D - tick / (double) SHOCKWAVE_CHARGE_END_TICK);
        double orientation = owner.getRandom().nextDouble() * Math.PI * 2.0D;
        Vec3 up = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        for (int index = 0; index < vines.size(); index++) {
            FleshVineEntity vine = vines.get(index);
            net.minecraft.util.RandomSource random = owner.getRandom();
            Vec3 axis = CombatGravityFrame.world(randomUnitVector(random)).normalize();
            Vec3 reference = Math.abs(axis.dot(up)) < 0.9D
                ? up : up.cross(new Vec3(1.0D, 0.0D, 0.0D));
            if (reference.lengthSqr() < 1.0E-8D) {
                reference = up.cross(new Vec3(0.0D, 0.0D, 1.0D));
            }
            Vec3 baseRadial = reference.cross(axis).normalize();
            Vec3 baseTangent = axis.cross(baseRadial).normalize();
            double spin = orientation + index * Math.PI * 2.0D / SHOCKWAVE_CHARGE_VINE_COUNT
                + tick * (1.8D + random.nextDouble() * 1.2D);
            Vec3 radial = baseRadial.scale(Math.cos(spin)).add(baseTangent.scale(Math.sin(spin))).normalize();
            Vec3 tangent = axis.cross(radial).normalize();
            List<Vec3> arc = new ArrayList<>(SHOCKWAVE_CHARGE_VINE_ARC_POINTS + 1);
            for (int pointIndex = 0; pointIndex <= SHOCKWAVE_CHARGE_VINE_ARC_POINTS; pointIndex++) {
                double arcAngle = SHOCKWAVE_CHARGE_VINE_ARC * pointIndex
                    / SHOCKWAVE_CHARGE_VINE_ARC_POINTS;
                Vec3 offset = radial.scale(Math.cos(arcAngle) * radius)
                    .add(tangent.scale(Math.sin(arcAngle) * radius));
                arc.add(center.add(offset));
            }
            if (radius <= 1.0E-6D) {
                arc.clear();
                arc.add(center);
                arc.add(center.add(tangent.scale(1.0E-4D)));
            }
            Vec3 start = arc.get(0);
            Vec3 end = arc.get(arc.size() - 1);
            vine.setUp(up);
            if (tick == 0) {
                vine.initializeCharge(start, end, owner, owner.getRandom().nextInt(),
                    FleshVineEntity.DEFAULT_DIAMETER, SHOCKWAVE_CHARGE_END_TICK + 2);
                vine.setUp(up);
            }
            vine.updateChargePath(start, end, arc);
        }
    }

    private static Vec3 randomUnitVector(net.minecraft.util.RandomSource random) {
        double vertical = random.nextDouble() * 2.0D - 1.0D;
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double horizontal = Math.sqrt(Math.max(0.0D, 1.0D - vertical * vertical));
        return new Vec3(horizontal * Math.cos(angle), vertical, horizontal * Math.sin(angle));
    }

    private static void applyShockwaveTargets(ServerLevel level, LivingEntity owner, Vec3 center,
                                              double radius, Set<UUID> shockedTargets,
                                              Map<UUID, UUID> targetSparks) {
        double radiusSquared = radius * radius;
        AABB searchArea = new AABB(center, center).inflate(radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchArea,
            candidate -> candidate != owner && candidate.isAlive() && !candidate.isSpectator())) {
            if (bodyPoint(target, target.getBbHeight() * 0.5D).distanceToSqr(center)
                > radiusSquared) {
                continue;
            }

            Vec3 targetCenter = bodyPoint(target, target.getBbHeight() * 0.5D);
            UUID sparkId = targetSparks.computeIfAbsent(target.getUUID(), ignored -> {
                UUID created = UUID.randomUUID();
                sendShockwaveSpark(level, created, center, targetCenter, true,
                    SHOCKWAVE_TARGET_SPARK_TICKS);
                return created;
            });
            sendShockwaveSpark(level, sparkId, center, targetCenter, false,
                SHOCKWAVE_TARGET_SPARK_TICKS);

            if (shockedTargets.add(target.getUUID())) {
                MovementHelper.setVelocity(target, Vec3.ZERO);
                if (Damager.hurt(owner, target, SHOCKWAVE_DAMAGE,
                    true, false, false, true)) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                        SHOCKWAVE_TARGET_EFFECT_TICKS, 19, false, false, true));
                    MobEffect suffocation = KnYEffects.getSuffocationEffect();
                    if (suffocation != null) {
                        target.addEffect(new MobEffectInstance(suffocation,
                            SHOCKWAVE_TARGET_EFFECT_TICKS, 0, false, false, true));
                    }
                    cancelShockwaveTargetActions(target);
                    scheduleShockwaveLightningParticles(owner, target);
                }
            }
        }
    }

    private static void scheduleShockwaveLightningParticles(LivingEntity owner, LivingEntity target) {
        AbilityScheduler.scheduleRepeating(owner, () -> {
            if (!target.isAlive() || !(target.level() instanceof ServerLevel level)) {
                return;
            }
            var particle = ForgeRegistries.PARTICLE_TYPES.getValue(KNY_LIGHTNING_PARTICLE);
            if (particle instanceof SimpleParticleType simpleParticle) {
                Vec3 point = bodyPoint(target, target.getBbHeight() * 0.5D);
                level.sendParticles(simpleParticle, point.x, point.y, point.z,
                    3, 0.25D, 0.4D, 0.25D, 0.0D);
            }
        }, 1, SHOCKWAVE_TARGET_EFFECT_TICKS);
    }

    private static void cancelShockwaveTargetActions(LivingEntity target) {
        AbilityScheduler.cancelAll(target.getUUID());
        GuardStateHelper.clearGuardState(target);
        GuardStateHelper.clearAttackFlag(target);
        if (target instanceof Player player) {
            ModNetworking.sendToAllClients(AnimationSyncPacket.createStopPacket(player.getUUID()));
        }
    }

    private static void sendShockwaveSpark(ServerLevel level, UUID sparkId, Vec3 start, Vec3 end,
                                           boolean spawn, int lifetime) {
        ThunderLightningSparkSyncPacket packet = new ThunderLightningSparkSyncPacket(
            sparkId, true, spawn, start, end, Vec3.ZERO, Vec3.ZERO,
            WHITE, WHITE, SHOCKWAVE_SPARK_WIDTH, lifetime, true);
        ModNetworking.sendToNearby(packet, level, end.x, end.y, end.z, 128.0D);
    }

    private static void clearShockwaveSparks(ServerLevel level, List<UUID> radialSparks,
                                             Map<UUID, UUID> targetSparks, LivingEntity owner) {
        Vec3 center = shockwaveCenter(owner);
        for (UUID sparkId : radialSparks) {
            clearShockwaveSpark(level, sparkId, center);
        }
        for (UUID sparkId : targetSparks.values()) {
            clearShockwaveSpark(level, sparkId, center);
        }
        radialSparks.clear();
        targetSparks.clear();
    }

    private static void clearShockwaveSpark(ServerLevel level, UUID sparkId, Vec3 position) {
        ModNetworking.sendToNearby(new ThunderLightningSparkSyncPacket(
            sparkId, false, false, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO,
            WHITE, WHITE, SHOCKWAVE_SPARK_WIDTH, 1, true), level,
            position.x, position.y, position.z, 128.0D);
    }

    private static void discardShockwaveVines(List<FleshVineEntity> vines) {
        for (FleshVineEntity vine : vines) {
            vine.discard();
        }
        vines.clear();
    }

    private static void spawnShockwaveFlashSphere(ServerLevel level, Vec3 center, double radius,
                                                   LivingEntity owner) {
        for (int index = 0; index < SHOCKWAVE_FLASH_PARTICLE_COUNT; index++) {
            Vec3 point = randomSpherePoint(center, radius, owner);
            level.sendParticles(ParticleTypes.FLASH, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void updateShockwaveBlastAura(ServerLevel level, LivingEntity owner,
                                                 UUID auraId, int tick) {
        int blastStart = SHOCKWAVE_CHARGE_END_TICK + 1;
        double blastProgress = (tick - blastStart)
            / (double) (SHOCKWAVE_BLAST_END_TICK - blastStart);
        blastProgress = Math.max(0.0D, Math.min(1.0D, blastProgress));
        double radius = 2.0D + 18.0D * Math.pow(blastProgress, 0.55D);
        float opacity = 0.9F;
        if (tick > SHOCKWAVE_BLAST_END_TICK) {
            double fadeProgress = (tick - SHOCKWAVE_BLAST_END_TICK)
                / (double) (SHOCKWAVE_CLEANUP_TICK - SHOCKWAVE_BLAST_END_TICK + 1);
            opacity *= (float) Math.max(0.0D, 1.0D - fadeProgress);
        }
        updateAura(level, owner, auraId, BiokinesesAuraTexture.WHITE, opacity, radius,
            8.0D, 1.0D, tick * 0.08F, 0.08F,
            tick == blastStart, SHOCKWAVE_CLEANUP_TICK + 2);
    }

    private static double shockwaveBlastRadius(int tick) {
        double progress = (tick - (SHOCKWAVE_CHARGE_END_TICK + 1))
            / (double) (SHOCKWAVE_BLAST_END_TICK - SHOCKWAVE_CHARGE_END_TICK - 1);
        progress = Math.max(0.0D, Math.min(1.0D, progress));
        return 1.0D + (SHOCKWAVE_MAX_RADIUS - 1.0D) * progress;
    }

    private static Vec3 shockwaveCenter(LivingEntity entity) {
        Vec3 localFeet = CombatGravityFrame.position(entity);
        Vec3 localHead = CombatGravityFrame.eye(entity);
        return CombatGravityFrame.world(localFeet.lerp(localHead, 0.5D));
    }

    private static Vec3 bodyPoint(Entity entity, double height) {
        return entity.position().add(GravityDirectionHelper.localToWorld(entity,
            new Vec3(0.0D, height, 0.0D)));
    }

    private static Vec3 randomSpherePoint(Vec3 center, double radius, LivingEntity owner) {
        Vec3 direction;
        do {
            direction = new Vec3(owner.getRandom().nextDouble() * 2.0D - 1.0D,
                owner.getRandom().nextDouble() * 2.0D - 1.0D,
                owner.getRandom().nextDouble() * 2.0D - 1.0D);
        } while (direction.lengthSqr() < 1.0E-8D || direction.lengthSqr() > 1.0D);
        return center.add(direction.normalize().scale(radius));
    }

    private static Vec3 randomPointWithinSphere(Vec3 center, double radius, LivingEntity owner) {
        Vec3 direction;
        do {
            direction = new Vec3(owner.getRandom().nextDouble() * 2.0D - 1.0D,
                owner.getRandom().nextDouble() * 2.0D - 1.0D,
                owner.getRandom().nextDouble() * 2.0D - 1.0D);
        } while (direction.lengthSqr() < 1.0E-8D || direction.lengthSqr() > 1.0D);
        double distance = Math.cbrt(owner.getRandom().nextDouble()) * radius;
        return center.add(direction.normalize().scale(distance));
    }

    private static void spawnWrathSlashSphere(ServerLevel level, Vec3 center, double radius,
                                              LivingEntity owner, int count) {
        for (int index = 0; index < count; index++) {
            Vec3 point = randomSpherePoint(center, radius, owner);
            level.sendParticles(ModParticles.BLACKRED_SLASH.get(), point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void spawnWrathDustSphere(ServerLevel level, Vec3 center, double radius,
                                             LivingEntity owner) {
        for (int index = 0; index < 18; index++) {
            Vec3 point = randomSpherePoint(center, radius, owner);
            CombatGravityFrame.sendWorldParticles(level, BLACK_DUST, point.x, point.y, point.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static TransitionTarget selectForcedTransitionTarget(ServerLevel level, LivingEntity owner) {
        Vec3 start = CombatGravityFrame.world(CombatGravityFrame.eye(owner));
        Vec3 direction = CombatGravityFrame.world(CombatGravityFrame.lookDirection(owner)).normalize();
        Vec3 maxEnd = start.add(direction.scale(FORCED_TRANSITION_RANGE));
        BlockHitResult blockHit = level.clip(new ClipContext(start, maxEnd,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        Vec3 rayEnd = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : maxEnd;

        LivingEntity closest = null;
        double closestDistance = Double.MAX_VALUE;
        AABB searchArea = new AABB(start, rayEnd).inflate(FORCED_TRANSITION_VINE_WIDTH);
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, searchArea,
            target -> target != owner && target.isAlive() && !target.isSpectator())) {
            var hit = candidate.getBoundingBox().clip(start, rayEnd);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < closestDistance) {
                    closest = candidate;
                    closestDistance = distance;
                }
            }
        }
        return new TransitionTarget(closest, rayEnd);
    }

    private static Vec3 forcedTransitionArmPosition(LivingEntity entity) {
        // PlayerAnimator's arm bone is client-only. Use the same head-relative
        // right-arm anchor on the server, recalculated while the user moves.
         Vec3 head = CombatGravityFrame.eye(entity);
         Vec3 forward = CombatGravityFrame.lookDirection(entity).normalize();
         // In the local combat frame, forward x up is the user's right side.
         // Using up x forward mirrored the flesh vine onto the left arm.
         Vec3 localUp = new Vec3(0.0D, 1.0D, 0.0D);
         Vec3 right = forward.cross(localUp);
         if (right.lengthSqr() < 1.0E-8D) {
             Vec3 reference = Math.abs(forward.x) < 0.9D
                 ? new Vec3(1.0D, 0.0D, 0.0D)
                 : new Vec3(0.0D, 0.0D, 1.0D);
             right = forward.cross(reference);
         }
         right = right.normalize();
         Vec3 localArm = head.add(0.0D, -0.4D, 0.0D)
             .add(right.scale(0.3D)).add(forward.scale(0.2D));
         return CombatGravityFrame.world(localArm);
    }

    private static List<Vec3> forcedTransitionPath(Vec3 start, Vec3 endpoint,
                                                    LivingEntity owner, int tick) {
        Vec3 forward = CombatGravityFrame.world(CombatGravityFrame.lookDirection(owner)).normalize();
        if (forward.lengthSqr() < 1.0E-8D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        Vec3 up = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 right = up.cross(forward);
        if (right.lengthSqr() < 1.0E-8D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }

        double distance = start.distanceTo(endpoint);
        double stemLength = Math.min(FORCED_TRANSITION_ARM_STEM_LENGTH,
            Math.max(0.15D, distance * 0.35D));
        Vec3 stemEnd = start.add(forward.scale(stemLength));
        Vec3 toEndpoint = endpoint.subtract(stemEnd);
        Vec3 control = stemEnd.add(forward.scale(Math.min(1.5D, distance * 0.25D)))
            .add(toEndpoint.scale(0.35D));
        double phase = owner.getId() * 0.37D;

        List<Vec3> path = new ArrayList<>(FORCED_TRANSITION_PATH_SEGMENTS + 1);
        path.add(start);
        path.add(stemEnd);
        for (int index = 2; index <= FORCED_TRANSITION_PATH_SEGMENTS; index++) {
            double progress = (index - 1.0D) / (FORCED_TRANSITION_PATH_SEGMENTS - 1.0D);
            double inverse = 1.0D - progress;
            Vec3 point = stemEnd.scale(inverse * inverse)
                .add(control.scale(2.0D * inverse * progress))
                .add(endpoint.scale(progress * progress));
            double envelope = Math.sin(progress * Math.PI);
            double sideWave = Math.sin(tick * 0.72D + progress * 8.0D + phase)
                * 0.35D * envelope;
            double upWave = Math.cos(tick * 0.54D + progress * 6.0D + phase)
                * 0.18D * envelope;
            path.add(point.add(right.scale(sideWave)).add(up.scale(upWave)));
        }
        path.set(path.size() - 1, endpoint);
        return path;
    }

    private static Vec3 forcedTransitionTargetPoint(TransitionTarget target) {
        if (target.entity != null && target.entity.isAlive()) {
            return bodyPoint(target.entity, target.entity.getBbHeight() * 0.5D);
        }
        return target.location;
    }

    private static Vec3 forcedTransitionNextEndpoint(Vec3 current, Vec3 target,
                                                      LivingEntity owner, int tick) {
        Vec3 toTarget = target.subtract(current);
        if (toTarget.lengthSqr() <= FORCED_TRANSITION_VINE_SPEED * FORCED_TRANSITION_VINE_SPEED) {
            return target;
        }
        Vec3 direction = toTarget.normalize();
        Vec3 up = CombatGravityFrame.world(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 side = up.cross(direction);
        if (side.lengthSqr() < 1.0E-8D) {
            side = direction.cross(new Vec3(1.0D, 0.0D, 0.0D));
        }
        side = side.normalize();
        Vec3 otherSide = direction.cross(side).normalize();
        double phase = owner.getId() * 0.37D;
        Vec3 slither = side.scale(Math.sin(tick * 0.75D + phase) * FORCED_TRANSITION_SLITHER_AMPLITUDE)
            .add(otherSide.scale(Math.cos(tick * 0.61D + phase) * 0.6D));
        return current.add(direction.add(slither).normalize().scale(FORCED_TRANSITION_VINE_SPEED));
    }

    private static LivingEntity findForcedTransitionHit(ServerLevel level, LivingEntity owner,
                                                         Vec3 start, Vec3 end, LivingEntity preferred) {
        if (preferred != null && preferred.isAlive()
            && preferred.getBoundingBox().inflate(FORCED_TRANSITION_VINE_WIDTH).clip(start, end).isPresent()) {
            return preferred;
        }

        LivingEntity closest = null;
        double closestDistance = Double.MAX_VALUE;
        AABB area = new AABB(start, end).inflate(FORCED_TRANSITION_VINE_WIDTH);
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, area,
            target -> target != owner && target.isAlive() && !target.isSpectator())) {
            var hit = candidate.getBoundingBox().inflate(FORCED_TRANSITION_VINE_WIDTH).clip(start, end);
            if (hit.isPresent()) {
                double distance = start.distanceToSqr(hit.get());
                if (distance < closestDistance) {
                    closest = candidate;
                    closestDistance = distance;
                }
            }
        }
        return closest;
    }

    private static boolean damageForcedTransitionTarget(LivingEntity owner, LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return true;
        }

        if (target.getHealth() <= FORCED_TRANSITION_DAMAGE
            && target.getRandom().nextBoolean() && tryInstantDemonize(target)) {
            if (owner.level() instanceof ServerLevel level) {
                playForcedTransitionTransformationSounds(level, target);
            }
            return true;
        }
        if (Damager.hurt(owner, target, FORCED_TRANSITION_DAMAGE,
            true, false, false, true)
            && owner.level() instanceof ServerLevel level) {
            Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
            playBiokinesesSound(level, impact, "entity.evoker_fangs.attack", 1.0F,
                1.3F + level.random.nextFloat() * 0.3F);
        }
        return !target.isAlive();
    }

    private static void playForcedTransitionTransformationSounds(ServerLevel level,
                                                                  LivingEntity target) {
        Vec3 origin = bodyPoint(target, target.getBbHeight() * 0.5D);
        playBiokinesesSound(level, origin, "entity.warden.emerge", 1.0F, 0.55F);
        playBiokinesesSound(level, origin, "entity.wither.spawn", 1.0F, 0.7F);
        playBiokinesesSound(level, origin, "entity.ender_dragon.growl", 1.0F, 0.6F);
        playBiokinesesSound(level, origin, "block.sculk_catalyst.bloom", 1.0F, 1.2F);
        if (target instanceof ServerPlayer) {
            playBiokinesesSound(level, origin, "entity.generic.drink", 1.0F, 0.8F);
            playBiokinesesSound(level, origin, "entity.player.burp", 1.0F, 0.9F);
        }
    }

    private static void applyForcedTransitionDebuffs(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.WITHER,
            FORCED_TRANSITION_DEBUFF_TICKS, 4, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
            FORCED_TRANSITION_DEBUFF_TICKS, 2, false, true, true));
    }

    private static boolean tryInstantDemonize(LivingEntity target) {
        if (Damager.isDemon(target)) {
            return false;
        }
        if (target instanceof ServerPlayer player) {
            DemonTransformationHandler.cancelTransformation(player);
            DemonTransformationHandler.consumeBaseMuzanBlood(player, 10 + player.getRandom().nextInt(11));
            player.getPersistentData().putBoolean("oni", true);
            DemonEyesSyncHandler.broadcastState(player);
            return true;
        }
        if (target instanceof BreathingSlayerEntity slayer && !slayer.isDemonized()) {
            slayer.demonize();
            return true;
        }
        if (MinecraftComesAliveCompat.demonize(target)) {
            return true;
        }
        Entity replacement = createForcedTransitionDemon(target);
        return replacement != null;
    }

    private static Entity createForcedTransitionDemon(LivingEntity source) {
        Entity replacement;
        if (source instanceof Villager) {
            replacement = ModEntities.DEMON_VILLAGER.get().create(source.level());
        } else if (source instanceof Pillager) {
            replacement = ModEntities.DEMON_PILLAGER.get().create(source.level());
        } else if (source instanceof Creeper) {
            replacement = ModEntities.DEMON_CREEPER.get().create(source.level());
        } else if (source instanceof Vindicator) {
            replacement = ModEntities.DEMON_VINDICATOR.get().create(source.level());
        } else {
            return null;
        }
        if (replacement == null) {
            return null;
        }
        CombatGravityFrame.inheritVisual(replacement, source);
        replacement.moveTo(source.getX(), source.getY(), source.getZ(), source.getYRot(), source.getXRot());
        replacement.setCustomName(source.getCustomName());
        replacement.setCustomNameVisible(source.isCustomNameVisible());
        source.level().addFreshEntity(replacement);
        source.discard();
        return replacement;
    }

    private static void spawnChargeVines(ServerLevel level, LivingEntity owner,
                                          List<FleshVineEntity> vines, Vec3 center, int tick) {
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        for (int index = 0; index < 3; index++) {
            FleshVineEntity vine = createFleshVine(level, owner);
            if (vine == null) {
                continue;
            }
            Vec3 start = center.subtract(up.scale(ULTIMATE_CHARGE_START_BELOW));
            Vec3 end = center.add(up.scale(ULTIMATE_CHARGE_END_ABOVE))
                .add(randomPerpendicular(up, owner).scale(1.5D));
            vine.initializeCharge(start, end, owner, owner.getRandom().nextInt(),
                FleshVineEntity.DEFAULT_DIAMETER, ULTIMATE_CHARGE_VINE_LIFETIME);
            vine.setUp(up);
            level.addFreshEntity(vine);
            vines.add(vine);
        }
    }

    private static void updateChargeVines(LivingEntity owner, List<FleshVineEntity> vines, int tick) {
        Vec3 center = owner.position();
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 side = GravityDirectionHelper.getLookDirection(owner);
        side = side.subtract(up.scale(side.dot(up)));
        if (side.lengthSqr() < 1.0E-8D) {
            side = randomPerpendicular(up, owner);
        } else {
            side = side.normalize();
        }
        Vec3 otherSide = up.cross(side).normalize();
        for (int index = 0; index < vines.size(); index++) {
            FleshVineEntity vine = vines.get(index);
            if (!vine.isAlive()) {
                continue;
            }
            Vec3 start = center.subtract(up.scale(ULTIMATE_CHARGE_START_BELOW));
            double angle = tick * 0.55D + index * Math.PI * 2.0D / 3.0D;
            Vec3 offset = side.scale(Math.cos(angle) * 1.5D)
                .add(otherSide.scale(Math.sin(angle) * 1.5D));
            Vec3 end = center.add(up.scale(ULTIMATE_CHARGE_END_ABOVE))
                .add(offset);
            vine.updateCharge(start, end);
        }
    }

    private static void spawnSurgeVines(ServerLevel level, LivingEntity owner, BlockHitResult impact) {
        Vec3 up = GravityDirectionHelper.localToWorld(owner, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner);
        forward = forward.subtract(up.scale(forward.dot(up)));
        if (forward.lengthSqr() < 1.0E-8D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        forward = forward.normalize();
        Vec3 line = forward.cross(up);
        if (line.lengthSqr() < 1.0E-8D) {
            line = new Vec3(1.0D, 0.0D, 0.0D);
        }
        line = line.normalize();

        for (int index = 0; index < ULTIMATE_SURGE_COUNT; index++) {
            double offset = (index - (ULTIMATE_SURGE_COUNT - 1) * 0.5D) * ULTIMATE_SURGE_SPACING;
            Vec3 point = impact.getLocation().add(line.scale(offset));
            BlockHitResult ground = findGroundBelow(level, owner, point, up);
            Vec3 surface = ground == null ? point : ground.getLocation();
            Vec3 start = surface.subtract(up.scale(ULTIMATE_SURGE_START_BELOW_GROUND));
            FleshVineEntity vine = createFleshVine(level, owner);
            if (vine == null) {
                continue;
            }
            vine.initializeSurge(start, forward, up, owner, owner.getRandom().nextInt(),
                FleshVineEntity.DEFAULT_DIAMETER, owner.getRandom().nextDouble() * Math.PI * 2.0D);
            vine.setHomingEnabled(true);
            level.addFreshEntity(vine);
        }
    }

    private static BlockHitResult findGroundHit(ServerLevel level, LivingEntity entity) {
        Vec3 up = GravityDirectionHelper.localToWorld(entity, new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 position = entity.position();
        return findGroundBelow(level, entity, position, up);
    }

    private static BlockHitResult findGroundBelow(ServerLevel level, LivingEntity entity,
                                                   Vec3 point, Vec3 up) {
        Vec3 from = point.add(up.scale(0.25D));
        Vec3 to = point.subtract(up.scale(2.0D));
        BlockHitResult hit = level.clip(new ClipContext(from, to,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        return hit.getType() == HitResult.Type.BLOCK ? hit : null;
    }

    private static Vec3 findAbhorrentLevitationGround(ServerLevel level, LivingEntity entity,
                                                       Vec3 position, Vec3 up) {
        Vec3 from = position.add(up.scale(0.25D));
        Vec3 to = position.subtract(up.scale(64.0D));
        BlockHitResult hit = level.clip(new ClipContext(from, to,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        if (hit.getType() == HitResult.Type.BLOCK) {
            return hit.getLocation();
        }
        return position;
    }

    private static void applyAbhorrentLevitation(LivingEntity entity, Vec3 ground,
                                                  double initialHeight, double rise,
                                                  Vec3 up, int tick) {
        double progress = Math.max(0.0D, Math.min(1.0D,
            tick / (double) ABHORRENT_CLEANUP_TICK));
        double targetHeight = initialHeight + rise * smoothStep(progress);
        Vec3 position = entity.position();
        double currentHeight = position.subtract(ground).dot(up);
        double adjustment = targetHeight - currentHeight;
        if (Math.abs(adjustment) > 1.0E-4D) {
            Vec3 adjusted = position.add(up.scale(adjustment));
            entity.teleportTo(adjusted.x, adjusted.y, adjusted.z);
            Vec3 velocity = CombatGravityFrame.velocity(entity);
            MovementHelper.setVelocity(entity, new Vec3(velocity.x, 0.0D, velocity.z));
        }
    }

    private static void discardVines(List<FleshVineEntity> vines) {
        discardVines(vines, false);
    }

    private static void discardVines(List<FleshVineEntity> vines, boolean retract) {
        for (FleshVineEntity vine : vines) {
            if (vine.isAlive()) {
                if (retract) {
                    vine.beginRetract();
                } else {
                    vine.beginFade();
                }
            }
        }
        vines.clear();
    }

    private static void retractAbhorrentVines(List<FleshVineEntity> vines, LivingEntity owner) {
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner).normalize();
        Vec3 ownerCenter = shockwaveCenter(owner);
        for (int index = 0; index < vines.size(); index++) {
            FleshVineEntity vine = vines.get(index);
            if (vine.isAlive()) {
                vine.beginRetract(galaxyArmStart(owner, index, up, forward),
                    ownerCenter, forward, up);
            }
        }
        vines.clear();
    }

    private static Vec3 randomPerpendicular(Vec3 normal, LivingEntity owner) {
        Vec3 random = new Vec3(owner.getRandom().nextDouble() * 2.0D - 1.0D,
            owner.getRandom().nextDouble() * 2.0D - 1.0D,
            owner.getRandom().nextDouble() * 2.0D - 1.0D);
        Vec3 perpendicular = random.subtract(normal.scale(random.dot(normal)));
        if (perpendicular.lengthSqr() < 1.0E-8D) {
            perpendicular = normal.cross(new Vec3(1.0D, 0.0D, 0.0D));
        }
        return perpendicular.lengthSqr() < 1.0E-8D
            ? new Vec3(0.0D, 0.0D, 1.0D) : perpendicular.normalize();
    }

    private static void executeTitanicGlobe(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity,
            () -> executeTitanicGlobeInFrame(entity, serverLevel, formId));
    }

    private static void executeTitanicGlobeInFrame(LivingEntity entity, ServerLevel serverLevel,
                                                   int formId) {
        MovementHelper.setStepHeight(entity, 2.0F);
        setModelVariant(entity, 1);
        playBiokinesesAnimation(entity, "summon", GENOCIDE_END_TICK);
        List<FleshVineEntity> chargeVines = new ArrayList<>();
        spawnGenocideChargeVines(serverLevel, entity, chargeVines, 0);

        BallOfGenocideEntity ball = findGenocideBall(serverLevel, entity);
        if (ball == null) {
            ball = ModEntities.BALL_OF_GENOCIDE.get().create(serverLevel);
            if (ball != null) {
                ball.initialize(entity, GENOCIDE_END_TICK
                    + BallOfGenocideEntity.DESPAWN_ANIMATION_TICKS + 2);
                serverLevel.addFreshEntity(ball);
            }
        }
        BallOfGenocideEntity globe = ball;
        UUID auraId = UUID.randomUUID();
        entity.getPersistentData().putUUID(GENOCIDE_AURA_ID_TAG, auraId);
        updateAura(serverLevel, entity, auraId, BiokinesesAuraTexture.DARK, 0.9F,
            GENOCIDE_AURA_RADIUS, 10.0D, 1.0D, 0.0F, 0.0F, true,
            GENOCIDE_END_TICK + 2);

        AbilityScheduler.scheduleRepeating(entity, new Runnable() {
            private int tick;

            @Override
            public void run() {
                if (!entity.isAlive()) {
                    discardVines(chargeVines);
                    if (globe != null && globe.isAlive()) {
                        globe.beginDespawn();
                    }
                    clearAura(serverLevel, entity, auraId);
                    MovementHelper.resetStepHeight(entity);
                    cleanupForm(entity);
                    return;
                }

                if (tick <= GENOCIDE_CHARGE_END_TICK) {
                    MovementHelper.setVelocity(entity, Vec3.ZERO);
                    entity.setSprinting(false);
                    updateGenocideChargeVines(entity, chargeVines, tick);
                    spawnGenocideChargeDust(serverLevel, entity);
                } else if (tick == GENOCIDE_TENTACLE_RELEASE_TICK) {
                    discardVines(chargeVines);
                    if (globe != null && globe.isAlive()) {
                        globe.setActive(true);
                    }
                } else if (tick % 10 == 0) {
                    updateAura(serverLevel, entity, auraId, BiokinesesAuraTexture.DARK, 0.9F,
                        GENOCIDE_AURA_RADIUS, 10.0D, 1.0D, 0.0F, 0.0F, false,
                        GENOCIDE_END_TICK + 2);
                }

                if (tick >= GENOCIDE_END_TICK) {
                    discardVines(chargeVines);
                    if (globe != null && globe.isAlive()) {
                        globe.beginDespawn();
                    }
                    clearAura(serverLevel, entity, auraId);
                    MovementHelper.resetStepHeight(entity);
                    cleanupForm(entity);
                    return;
                }
                tick++;
            }
        }, 1, GENOCIDE_END_TICK + 1);
    }

    private static BallOfGenocideEntity findGenocideBall(ServerLevel level, LivingEntity owner) {
        return level.getEntitiesOfClass(BallOfGenocideEntity.class,
            owner.getBoundingBox().inflate(128.0D),
            ball -> ball.isAlive() && owner.getUUID().equals(
                ball.getOwner() == null ? null : ball.getOwner().getUUID()))
            .stream().findFirst().orElse(null);
    }

    private static void spawnGenocideChargeVines(ServerLevel level, LivingEntity owner,
                                                   List<FleshVineEntity> vines, int tick) {
        for (int index = 0; index < 4; index++) {
            FleshVineEntity vine = createFleshVine(level, owner);
            if (vine == null) {
                continue;
            }
            Vec3 center = owner.position();
            Vec3 up = GravityDirectionHelper.localToWorld(owner,
                new Vec3(0.0D, 1.0D, 0.0D)).normalize();
            vine.initializeCharge(center, center.add(up), owner, owner.getRandom().nextInt(),
                GENOCIDE_CHARGE_VINE_DIAMETER, GENOCIDE_CHARGE_END_TICK + 3);
            vine.setUp(up);
            level.addFreshEntity(vine);
            vines.add(vine);
        }
        updateGenocideChargeVines(owner, vines, tick);
    }

    private static void updateGenocideChargeVines(LivingEntity owner, List<FleshVineEntity> vines,
                                                   int tick) {
        Vec3 center = owner.position();
        Vec3 up = GravityDirectionHelper.localToWorld(owner,
            new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 forward = GravityDirectionHelper.getLookDirection(owner);
        forward = forward.subtract(up.scale(forward.dot(up)));
        if (forward.lengthSqr() < 1.0E-8D) {
            forward = randomPerpendicular(up, owner);
        } else {
            forward = forward.normalize();
        }
        Vec3 side = up.cross(forward).normalize();
        Vec3 otherSide = forward.cross(up).normalize();

        for (int index = 0; index < vines.size(); index++) {
            FleshVineEntity vine = vines.get(index);
            if (!vine.isAlive()) {
                continue;
            }
            double angle = tick * 0.92D + index * Math.PI * 0.5D;
            Vec3 offset = side.scale(Math.cos(angle) * GENOCIDE_CHARGE_RADIUS)
                .add(otherSide.scale(Math.sin(angle) * GENOCIDE_CHARGE_RADIUS))
                .add(up.scale(Math.sin(tick * 0.7D + index) * 1.5D));
            Vec3 end = center.add(offset);
            Vec3 arc = up.scale(Math.cos(angle * 1.7D) * 1.8D)
                .add(side.scale(Math.sin(angle * 1.3D) * 1.2D));
            vine.setUp(up);
            vine.updateChargePath(center, end, buildWhipPath(center, end, arc, 0.35D,
                vine.getSeed()));
        }
    }

    private static void spawnGenocideChargeDust(ServerLevel level, LivingEntity owner) {
        Vec3 center = owner.position();
        for (int index = 0; index < 4; index++) {
            Vec3 offset = randomUnitVector().scale(owner.getRandom().nextDouble() * 3.0D);
            Vec3 point = center.add(offset);
            level.sendParticles(index % 2 == 0 ? GENOCIDE_RED_DUST : GENOCIDE_BLACK_DUST,
                point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void playBlackBloodBrambleChargeSounds(ServerLevel level, LivingEntity owner, int tick) {
        float sensorPitch = switch (tick) {
            case 0 -> 0.6F;
            case 4 -> 0.65F;
            case 8 -> 0.7F;
            case 11 -> 0.75F;
            case 13 -> 0.8F;
            case 15 -> 0.85F;
            case 17 -> 0.9F;
            default -> -1.0F;
        };
        if (sensorPitch > 0.0F) {
            playBiokinesesSound(level, owner.position(),
                "entity.guardian.attack", 0.9F, sensorPitch);
        }
        if (tick == 0) {
            playBiokinesesSound(level, owner.position(),
                "block.sculk_catalyst.bloom", 1.0F, 0.7F);
        } else if (tick == 12) {
            playBiokinesesSound(level, owner.position(),
                "block.sculk.spread", 1.0F, 0.8F);
        }
    }

    private static void playBlackBloodBrambleLaunchSounds(ServerLevel level, LivingEntity owner,
                                                           int elapsed) {
        if (elapsed == 0) {
            playBlackBloodBrambleSoundAtOwnerAndFront(level, owner,
                "block.nether_wart_block.break", 1.0F, 0.65F);
            playBlackBloodBrambleSoundAtOwnerAndFront(level, owner,
                "block.weeping_vines.break", 1.0F, 0.9F);
        } else if (elapsed == 2) {
            playBlackBloodBrambleSoundAtOwnerAndFront(level, owner,
                "block.sculk_catalyst.bloom", 1.0F, 1.2F);
        } else if (elapsed == 4) {
            playBlackBloodBrambleSoundAtOwnerAndFront(level, owner,
                "entity.evoker_fangs.attack", 1.0F, 1.4F);
        } else if (elapsed == 5) {
            playBlackBloodBrambleSoundAtOwnerAndFront(level, owner,
                "entity.player.attack.sweep", 1.0F, 1.7F);
            playBlackBloodBrambleSoundAtOwnerAndFront(level, owner,
                "entity.ender_dragon.shoot", 1.0F, 1.3F);
        }
    }

    private static void playBlackBloodBrambleLaunchSoundsAtOrigin(ServerLevel level,
                                                                   Vec3 origin, int elapsed) {
        if (elapsed == 0) {
            playBiokinesesSound(level, origin,
                "block.nether_wart_block.break", 1.0F, 0.65F);
            playBiokinesesSound(level, origin,
                "block.weeping_vines.break", 1.0F, 0.9F);
        } else if (elapsed == 2) {
            playBiokinesesSound(level, origin,
                "block.sculk_catalyst.bloom", 1.0F, 1.2F);
        } else if (elapsed == 4) {
            playBiokinesesSound(level, origin,
                "entity.evoker_fangs.attack", 1.0F, 1.4F);
        } else if (elapsed == 5) {
            playBiokinesesSound(level, origin,
                "entity.player.attack.sweep", 1.0F, 1.7F);
            playBiokinesesSound(level, origin,
                "entity.ender_dragon.shoot", 1.0F, 1.3F);
        }
    }

    private static void playBlackBloodBrambleSwingSounds(ServerLevel level, LivingEntity owner,
                                                          Vec3 origin,
                                                          int elapsed) {
        if (elapsed % 3 == 0) {
            float pitch = 1.5F + level.random.nextFloat() * 0.4F;
            playBlackBloodBrambleSoundAtOriginAndFront(level, owner, origin,
                "entity.player.attack.sweep", 1.0F, pitch);
        }
        if (elapsed % 4 == 0) {
            float pitch = 1.3F + level.random.nextFloat() * 0.4F;
            playBlackBloodBrambleSoundAtOriginAndFront(level, owner, origin,
                "entity.player.attack.crit", 1.0F, pitch);
        }
        if (elapsed % 2 == 0) {
            String soundId =
                (elapsed / 2) % 2 == 0
                    ? "block.bamboo.break" : "block.hanging_roots.break";
            float pitch = 1.2F + level.random.nextFloat() * 0.4F;
            playBlackBloodBrambleSoundAtOriginAndFront(level, owner, origin,
                soundId, 1.0F, pitch);
        }
    }

    private static void playBlackBloodBrambleSwingSoundsAtOrigin(ServerLevel level,
                                                                  Vec3 origin, int elapsed) {
        if (elapsed % 3 == 0) {
            playBiokinesesSound(level, origin, "entity.player.attack.sweep", 1.0F,
                1.5F + level.random.nextFloat() * 0.4F);
        }
        if (elapsed % 4 == 0) {
            playBiokinesesSound(level, origin, "entity.player.attack.crit", 1.0F,
                1.3F + level.random.nextFloat() * 0.4F);
        }
        if (elapsed % 2 == 0) {
            playBiokinesesSound(level, origin,
                (elapsed / 2) % 2 == 0
                    ? "block.bamboo.break" : "block.hanging_roots.break",
                1.0F, 1.2F + level.random.nextFloat() * 0.4F);
        }
    }

    private static void playBlackBloodBrambleSoundAtOwnerAndFront(ServerLevel level,
                                                                   LivingEntity owner,
                                                                   String soundId,
                                                                   float volume, float pitch) {
        playBiokinesesSound(level, owner.position(), soundId, volume, pitch);
        playBiokinesesSound(level, blackBloodBrambleFrontSoundOrigin(owner),
            soundId, volume, pitch);
    }

    private static void playBlackBloodBrambleSoundAtOriginAndFront(ServerLevel level,
                                                                    LivingEntity owner,
                                                                    Vec3 origin,
                                                                    String soundId,
                                                                    float volume, float pitch) {
        playBiokinesesSound(level, origin, soundId, volume, pitch);
        playBiokinesesSound(level, blackBloodBrambleFrontSoundOrigin(owner),
            soundId, volume, pitch);
    }

    private static Vec3 blackBloodBrambleFrontSoundOrigin(LivingEntity owner) {
        return CombatGravityFrame.world(CombatGravityFrame.eye(owner).add(
            CombatGravityFrame.lookDirection(owner).normalize().scale(10.0D)));
    }

    private static void playBlackBloodBrambleDamageSound(ServerLevel level, Vec3 origin) {
        playBiokinesesSound(level, origin, "entity.evoker_fangs.attack", 1.0F,
            1.5F + level.random.nextFloat() * 0.3F);
    }

    private static void playUltimateAuthorityChargeSounds(ServerLevel level, LivingEntity owner,
                                                           int tick) {
        if (tick <= ULTIMATE_CHARGE_END_TICK && tick % 2 == 0) {
            float ravagerPitch = 0.58F + (tick / (float) ULTIMATE_CHARGE_END_TICK) * 0.72F;
            playBiokinesesSound(level, owner.position(),
                "entity.ravager.hurt", 1.0F, ravagerPitch);
        }
    }

    private static void executeBlackBloodBrambles(LivingEntity entity, Level level, int formId) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        CombatGravityFrame.run(entity, () -> {
            setModelVariant(entity, 0);
            if (entity instanceof Player player) {
                KnYAPI.playAnimation(player, "brambles", BRAMBLE_END_TICK);
            }
            GuardStateHelper.setGuardState(entity, BRAMBLE_DAMAGE, formId, true);

            AbilityScheduler.scheduleRepeating(entity, new Runnable() {
            private int tick;
            private final List<Bramble> brambles = new ArrayList<>();

            @Override
            public void run() {
                if (!entity.isAlive()) {
                    clearBrambles(serverLevel, entity, brambles);
                    cleanupForm(entity);
                    return;
                }

                playBlackBloodBrambleChargeSounds(serverLevel, entity, tick);

                if (tick < CHARGE_TICKS) {
                    limitChargeMovement(entity);
                    spawnChargeDust(serverLevel, entity, tick);
                } else if (tick <= BRAMBLE_END_TICK) {
                    int launchElapsed = tick - CHARGE_TICKS;
                    playBlackBloodBrambleLaunchSounds(serverLevel, entity, launchElapsed);
                    Vec3 swingOrigin = CombatGravityFrame.world(
                        CombatGravityFrame.eye(entity).add(
                            CombatGravityFrame.lookDirection(entity).normalize().scale(15.0D)));
                    playBlackBloodBrambleSwingSounds(serverLevel, entity, swingOrigin, launchElapsed);
                    double range = Math.min(BRAMBLE_MAX_RANGE,
                        (tick - CHARGE_TICKS + 1) * BRAMBLE_RANGE_STEP);
                    if (tick == CHARGE_TICKS) {
                        createBrambles(brambles);
                    }
                    updateBrambles(serverLevel, entity, brambles, range, tick == CHARGE_TICKS);
                    spawnConeParticles(serverLevel, brambleStartLocal(entity),
                        CombatGravityFrame.lookDirection(entity).normalize(), range, tick);
                    if ((tick - CHARGE_TICKS) % 2 == 0) {
                        damageCone(serverLevel, entity, range);
                        spawnRaycastSlashes(serverLevel, entity);
                    }
                } else if (tick == SEQUENCE_END_TICK) {
                    clearBrambles(serverLevel, entity, brambles);
                    cleanupForm(entity);
                }

                tick++;
            }
            }, 1, SEQUENCE_END_TICK + 1);
        });
    }

    public static boolean isBiokinesesItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof com.lerdorf.kimetsunoyaibamultiplayer.items.BloodDemonArtItem item
            && ART_ID.equals(item.getArtId());
    }

    private static boolean shouldStartEmergency(LivingEntity entity) {
        return entity instanceof Player
            && entity.isAlive()
            && !entity.isDeadOrDying()
            && !isEmergencyActive(entity)
            && isBiokinesesItem(entity.getMainHandItem())
            && GuardStateHelper.isCustomBreathingActive(entity)
            && entity.getHealth() > 0.0F
            && entity.getHealth() <= entity.getMaxHealth() * 0.10F;
    }

    private static boolean isEmergencyActive(LivingEntity entity) {
        return entity.getPersistentData().getBoolean(BIOKINESES_EMERGENCY_ACTIVE_TAG);
    }

    /** Public state query used by the emergency flight input bridge. */
    public static boolean isEmergencyFormActive(LivingEntity entity) {
        return entity != null && isEmergencyActive(entity);
    }

    /**
     * Stores the latest client movement input for the server-authoritative
     * emergency flight mode. This deliberately does not touch arm capability
     * state, so emergency form never re-enables tentacles or climbing poses.
     */
    public static void setEmergencyFlightInput(ServerPlayer player, float forward,
                                                float strafe, boolean jumping,
                                                boolean descending) {
        if (player == null || !isEmergencyActive(player)
            || !Float.isFinite(forward) || !Float.isFinite(strafe)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        data.putFloat(BIOKINESES_EMERGENCY_FLIGHT_FORWARD_TAG,
            Math.max(-1.0F, Math.min(1.0F, forward)));
        data.putFloat(BIOKINESES_EMERGENCY_FLIGHT_STRAFE_TAG,
            Math.max(-1.0F, Math.min(1.0F, strafe)));
        data.putBoolean(BIOKINESES_EMERGENCY_FLIGHT_JUMPING_TAG, jumping);
        data.putBoolean(BIOKINESES_EMERGENCY_FLIGHT_DESCENDING_TAG, descending);
        data.putLong(BIOKINESES_EMERGENCY_FLIGHT_INPUT_TICK_TAG,
            player.level().getGameTime());
    }

    private static void startEmergency(LivingEntity entity, ServerLevel level) {
        if (isEmergencyActive(entity)) {
            return;
        }

        entity.getPersistentData().putBoolean(BIOKINESES_EMERGENCY_ACTIVE_TAG, true);
        entity.getPersistentData().putLong(BIOKINESES_EMERGENCY_START_TAG,
            level.getGameTime());
        entity.getPersistentData().putBoolean(BIOKINESES_EMERGENCY_PREVIOUS_NO_GRAVITY_TAG,
            entity.isNoGravity());
        entity.getPersistentData().putLongArray(BIOKINESES_EMERGENCY_DESTROYED_FRAGMENTS_TAG,
            new long[BIOKINESES_EMERGENCY_FRAGMENT_LONG_COUNT]);
        saveEmergencyResistance(entity);
        clearEmergencyFlightInput(entity);
        applyEmergencyResistance(entity);
        entity.setNoGravity(true);
        syncEmergencyCollisionBox(entity);
        clearEmergencyAggro(entity, level);

        // End the selectable form cleanly before replacing it with the automatic state.
        AbilityScheduler.cancelAll(entity.getUUID());
        cleanupForm(entity);
        BiokinesesArmController.suppressForEmergency(entity);
        CombatGravityFrame.run(entity, () -> MovementHelper.setVelocity(entity, Vec3.ZERO));

        sendEmergencyPhase(entity, true, 0);
        playBiokinesesSound(level, entity.position(), "entity.generic.explode", 1.5F, 0.65F);
        playBiokinesesSound(level, entity.position(), "entity.wither.spawn", 1.0F, 0.72F);
        playBiokinesesSound(level, entity.position(), "entity.zoglin.hurt", 0.9F, 0.62F);
    }

    private static void tickEmergency(LivingEntity entity, ServerLevel level) {
        if (!entity.isAlive()) {
            finishEmergency(entity, level, false);
            return;
        }

        entity.setNoGravity(true);
        applyEmergencyResistance(entity);
        CombatGravityFrame.run(entity,
            () -> MovementHelper.setVelocity(entity, emergencyFlightVelocity(entity)));
        entity.fallDistance = 0.0F;
        syncEmergencyCollisionBox(entity);
        clearEmergencyAggro(entity, level);

        long start = entity.getPersistentData().getLong(BIOKINESES_EMERGENCY_START_TAG);
        int elapsed = (int) Math.max(0L, level.getGameTime() - start);
        if (elapsed == BIOKINESES_EMERGENCY_EXPLODE_TICKS) {
            sendEmergencyPhase(entity, true, 1);
            playBiokinesesSound(level, entity.position(), "entity.warden.heartbeat", 0.8F, 0.75F);
        } else if (elapsed > BIOKINESES_EMERGENCY_EXPLODE_TICKS
            && elapsed < BIOKINESES_EMERGENCY_REFORM_START
            && (elapsed - BIOKINESES_EMERGENCY_EXPLODE_TICKS) % 20 == 0) {
            playBiokinesesSound(level, entity.position(), "entity.warden.heartbeat", 0.65F, 0.82F);
        }

        if (elapsed == BIOKINESES_EMERGENCY_REFORM_START) {
            sendEmergencyPhase(entity, true, 2);
            playBiokinesesSound(level, entity.position(), "entity.wither.hurt", 1.2F, 0.82F);
            playBiokinesesSound(level, entity.position(), "block.hanging_roots.break", 1.0F, 0.7F);
        }

        if (elapsed >= BIOKINESES_EMERGENCY_END_TICK) {
            finishEmergency(entity, level, true);
        }
    }

    private static void finishEmergency(LivingEntity entity, ServerLevel level, boolean restoreHealth) {
        boolean previousNoGravity = entity.getPersistentData()
            .getBoolean(BIOKINESES_EMERGENCY_PREVIOUS_NO_GRAVITY_TAG);
        boolean shouldDie = false;
        float recoveredHealth = 0.0F;
        if (restoreHealth && entity.isAlive()) {
            int remainingFragments = countRemainingEmergencyFragments(entity);
            if (remainingFragments <= 0) {
                shouldDie = true;
            } else {
                recoveredHealth = entity.getMaxHealth() * 0.5F
                    * ((float) remainingFragments / (float) BIOKINESES_EMERGENCY_FRAGMENT_COUNT);
            }
        }

        entity.setNoGravity(previousNoGravity);
        CombatGravityFrame.run(entity, () -> MovementHelper.setVelocity(entity, Vec3.ZERO));
        entity.fallDistance = 0.0F;
        entity.setOnGround(false);
        restoreEmergencyResistance(entity);
        clearEmergencyFlightInput(entity);
        entity.refreshDimensions();
        entity.setBoundingBox(entity.getDimensions(entity.getPose())
            .makeBoundingBox(entity.position()));

        if (restoreHealth && entity.isAlive() && !shouldDie) {
            entity.setHealth(recoveredHealth);
            playBiokinesesSound(level, entity.position(), "entity.player.attack.crit", 0.9F, 0.75F);
            playBiokinesesSound(level, entity.position(), "entity.zoglin.hurt", 0.8F, 1.15F);
        }

        entity.getPersistentData().remove(BIOKINESES_EMERGENCY_ACTIVE_TAG);
        entity.getPersistentData().remove(BIOKINESES_EMERGENCY_START_TAG);
        entity.getPersistentData().remove(BIOKINESES_EMERGENCY_PREVIOUS_NO_GRAVITY_TAG);
        entity.getPersistentData().remove(BIOKINESES_EMERGENCY_DESTROYED_FRAGMENTS_TAG);
        sendEmergencyPhase(entity, false, 0);
        if (shouldDie && entity.isAlive()) {
            entity.setHealth(0.0F);
            entity.die(entity.damageSources().genericKill());
        }
    }

    private static void saveEmergencyResistance(LivingEntity entity) {
        CompoundTag saved = new CompoundTag();
        MobEffectInstance previous = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
        saved.putBoolean("Present", previous != null);
        if (previous != null) {
            saved.putInt("Duration", previous.getDuration());
            saved.putInt("Amplifier", previous.getAmplifier());
            saved.putBoolean("Ambient", previous.isAmbient());
            saved.putBoolean("Visible", previous.isVisible());
            saved.putBoolean("ShowIcon", previous.showIcon());
        }
        entity.getPersistentData().put(
            BIOKINESES_EMERGENCY_PREVIOUS_RESISTANCE_TAG, saved);
    }

    private static void applyEmergencyResistance(LivingEntity entity) {
        MobEffectInstance current = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (current != null && current.getAmplifier() == BIOKINESES_EMERGENCY_RESISTANCE_AMPLIFIER
            && current.getDuration() >= 40 && !current.isVisible() && !current.showIcon()) {
            return;
        }
        entity.addEffect(new MobEffectInstance(
            MobEffects.DAMAGE_RESISTANCE,
            BIOKINESES_EMERGENCY_END_TICK + 20,
            BIOKINESES_EMERGENCY_RESISTANCE_AMPLIFIER,
            false, false, false));
    }

    private static void restoreEmergencyResistance(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(BIOKINESES_EMERGENCY_PREVIOUS_RESISTANCE_TAG)) {
            return;
        }

        CompoundTag saved = data.getCompound(BIOKINESES_EMERGENCY_PREVIOUS_RESISTANCE_TAG);
        entity.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        if (saved.getBoolean("Present")) {
            entity.addEffect(new MobEffectInstance(
                MobEffects.DAMAGE_RESISTANCE,
                saved.getInt("Duration"),
                saved.getInt("Amplifier"),
                saved.getBoolean("Ambient"),
                saved.getBoolean("Visible"),
                saved.getBoolean("ShowIcon")));
        }
        data.remove(BIOKINESES_EMERGENCY_PREVIOUS_RESISTANCE_TAG);
    }

    private static void clearEmergencyFlightInput(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();
        data.putFloat(BIOKINESES_EMERGENCY_FLIGHT_FORWARD_TAG, 0.0F);
        data.putFloat(BIOKINESES_EMERGENCY_FLIGHT_STRAFE_TAG, 0.0F);
        data.putBoolean(BIOKINESES_EMERGENCY_FLIGHT_JUMPING_TAG, false);
        data.putBoolean(BIOKINESES_EMERGENCY_FLIGHT_DESCENDING_TAG, false);
        data.putLong(BIOKINESES_EMERGENCY_FLIGHT_INPUT_TICK_TAG,
            entity.level().getGameTime());
    }

    private static Vec3 emergencyFlightVelocity(LivingEntity entity) {
        CompoundTag data = entity.getPersistentData();
        long now = entity.level().getGameTime();
        long inputTick = data.getLong(BIOKINESES_EMERGENCY_FLIGHT_INPUT_TICK_TAG);
        if (inputTick < now - BIOKINESES_EMERGENCY_FLIGHT_INPUT_TIMEOUT) {
            return Vec3.ZERO;
        }

        Vec3 forward = CombatGravityFrame.lookDirection(entity);
        if (forward.lengthSqr() < 1.0E-6D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            forward = forward.normalize();
        }
        Vec3 right = new Vec3(0.0D, 1.0D, 0.0D).cross(forward);
        if (right.lengthSqr() < 1.0E-6D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }

        double vertical = data.getBoolean(BIOKINESES_EMERGENCY_FLIGHT_JUMPING_TAG)
            == data.getBoolean(BIOKINESES_EMERGENCY_FLIGHT_DESCENDING_TAG)
            ? 0.0D
            : data.getBoolean(BIOKINESES_EMERGENCY_FLIGHT_JUMPING_TAG) ? 1.0D : -1.0D;
        Vec3 input = forward.scale(data.getFloat(BIOKINESES_EMERGENCY_FLIGHT_FORWARD_TAG))
            .add(right.scale(data.getFloat(BIOKINESES_EMERGENCY_FLIGHT_STRAFE_TAG)))
            .add(0.0D, vertical, 0.0D);
        if (input.lengthSqr() < 1.0E-6D) {
            return Vec3.ZERO;
        }

        double speed = BIOKINESES_EMERGENCY_FLIGHT_SPEED;
        if (entity.getEffect(MobEffects.MOVEMENT_SPEED) != null) {
            MobEffectInstance speedEffect = entity.getEffect(MobEffects.MOVEMENT_SPEED);
            speed *= 1.0D + 0.2D * (speedEffect.getAmplifier() + 1);
        }
        if (entity.isSprinting()) {
            speed *= 2.0D;
        }
        return input.normalize().scale(speed);
    }

    private static void syncEmergencyCollisionBox(LivingEntity entity) {
        Vec3 position = entity.position();
        entity.setBoundingBox(new AABB(
            position.x - 0.1D, position.y, position.z - 0.1D,
            position.x + 0.1D, position.y + 0.2D, position.z + 0.1D));
    }

    private static void clearEmergencyAggro(LivingEntity target, ServerLevel level) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class,
            target.getBoundingBox().inflate(128.0D),
            candidate -> candidate.getTarget() == target
                || candidate.getLastHurtByMob() == target)) {
            if (mob.getTarget() == target) {
                mob.setTarget(null);
            }
            if (mob.getLastHurtByMob() == target) {
                mob.setLastHurtByMob(null);
            }
            mob.getNavigation().stop();
        }
        if (target.getLastHurtByMob() instanceof Mob mob
            && mob.getLastHurtByMob() == target) {
            mob.setLastHurtByMob(null);
        }
        target.setLastHurtByMob(null);
    }

    private static void sendEmergencyPhase(LivingEntity entity, boolean active, int phase) {
        ModNetworking.sendToTrackingAndSelf(new BiokinesesEmergencySyncPacket(
            entity.getUUID(), active, phase, getEmergencyDestroyedFragments(entity)), entity);
    }

    private static long[] getEmergencyDestroyedFragments(LivingEntity entity) {
        long[] stored = entity.getPersistentData()
            .getLongArray(BIOKINESES_EMERGENCY_DESTROYED_FRAGMENTS_TAG);
        if (stored.length == BIOKINESES_EMERGENCY_FRAGMENT_LONG_COUNT) {
            return stored;
        }
        return new long[BIOKINESES_EMERGENCY_FRAGMENT_LONG_COUNT];
    }

    private static int countRemainingEmergencyFragments(LivingEntity entity) {
        long[] destroyed = getEmergencyDestroyedFragments(entity);
        int destroyedCount = 0;
        for (long value : destroyed) {
            destroyedCount += Long.bitCount(value);
        }
        return Math.max(0, BIOKINESES_EMERGENCY_FRAGMENT_COUNT - destroyedCount);
    }

    private static boolean destroyEmergencyFragments(LivingEntity entity, float damage,
                                                     DamageSource source) {
        if (!isEmergencyActive(entity)) {
            return false;
        }

        long[] destroyed = getEmergencyDestroyedFragments(entity);
        int fragmentsToDestroy = Math.max(1, (int) Math.ceil(Math.max(0.0F, damage)));
        int remaining = countRemainingEmergencyFragments(entity);
        fragmentsToDestroy = Math.min(fragmentsToDestroy, remaining);

        for (int destroyedNow = 0; destroyedNow < fragmentsToDestroy; destroyedNow++) {
            int start = entity.getRandom().nextInt(BIOKINESES_EMERGENCY_FRAGMENT_COUNT);
            for (int offset = 0; offset < BIOKINESES_EMERGENCY_FRAGMENT_COUNT; offset++) {
                int index = (start + offset) % BIOKINESES_EMERGENCY_FRAGMENT_COUNT;
                int word = index / Long.SIZE;
                long mask = 1L << (index % Long.SIZE);
                if ((destroyed[word] & mask) == 0L) {
                    destroyed[word] |= mask;
                    break;
                }
            }
        }

        entity.getPersistentData().putLongArray(
            BIOKINESES_EMERGENCY_DESTROYED_FRAGMENTS_TAG, destroyed);
        sendEmergencyPhase(entity, true, getEmergencyPhase(entity));

        if (countRemainingEmergencyFragments(entity) == 0) {
            entity.setHealth(0.0F);
            entity.die(source);
        }
        return true;
    }

    private static int getEmergencyPhase(LivingEntity entity) {
        long elapsed = Math.max(0L, entity.level().getGameTime()
            - entity.getPersistentData().getLong(BIOKINESES_EMERGENCY_START_TAG));
        if (elapsed < BIOKINESES_EMERGENCY_EXPLODE_TICKS) {
            return 0;
        }
        if (elapsed < BIOKINESES_EMERGENCY_REFORM_START) {
            return 1;
        }
        return 2;
    }

    /** Forces the emergency sequence for the server-side renderer test command. */
    public static boolean triggerEmergencyForTest(ServerPlayer player) {
        if (player == null || !player.isAlive() || isEmergencyActive(player)) {
            return false;
        }
        startEmergency(player, player.serverLevel());
        return true;
    }

    private static boolean handleGenocideRightClick(Player player) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || !isBiokinesesItem(player.getMainHandItem())) {
            return false;
        }
        long gameTime = serverLevel.getGameTime();
        if (player.getPersistentData().getLong(GENOCIDE_LAST_TETHER_TICK_TAG) == gameTime) {
            return true;
        }
        BallOfGenocideEntity ball = findGenocideBall(serverLevel, player);
        if (ball == null || !ball.isActive()) {
            return false;
        }
        player.getPersistentData().putLong(GENOCIDE_LAST_TETHER_TICK_TAG, gameTime);
        ball.launchTentacle(player);
        return true;
    }

    private static void handleLeftClick(LivingEntity attacker, Entity clickedEntity) {
        if (isEmergencyActive(attacker)
            || KnYEffects.hasSuffocation(attacker)
            || !isBiokinesesItem(attacker.getMainHandItem())) {
            return;
        }
        if (!markClawHandled(attacker)) {
            return;
        }
        if (attacker instanceof Player player) {
            BiokinesesArmController.startCombatWhip(player, clickedEntity);
        }
        performClawSlash(attacker, clickedEntity == null ? null : clickedEntity.getUUID());
    }

    public static void handleClientLeftClick(Player player, java.util.UUID excludedTargetId) {
        if (isEmergencyActive(player)
            || !isBiokinesesItem(player.getMainHandItem())
            || !markClawHandled(player)) {
            return;
        }
        BiokinesesArmController.startCombatWhip(player, null);
        performClawSlash(player, excludedTargetId);
    }

    private static boolean markClawHandled(LivingEntity attacker) {
        if (!(attacker.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        long gameTime = serverLevel.getGameTime();
        if (attacker.getPersistentData().getLong(LAST_CLAW_TICK_TAG) == gameTime) {
            return false;
        }
        attacker.getPersistentData().putLong(LAST_CLAW_TICK_TAG, gameTime);
        return true;
    }

    private static void performClawSlash(LivingEntity attacker, java.util.UUID excludedTargetId) {
        int index = Math.floorMod(attacker.getPersistentData().getInt(CLAW_ANIMATION_INDEX_TAG), CLAW_ANIMATIONS.length);
        String animation = CLAW_ANIMATIONS[index];
        attacker.getPersistentData().putInt(CLAW_ANIMATION_INDEX_TAG, (index + 1) % CLAW_ANIMATIONS.length);
        performClawSlash(attacker, excludedTargetId, animation, FORM_BLACK_BLOOD_BRAMBLES);
    }

    private static void performClawSlash(LivingEntity attacker, java.util.UUID excludedTargetId,
                                         String animation, int formId) {
        if (!(attacker.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        var previousGravityFrame = CombatGravityFrame.enter(attacker);
        try {
            AnimationHelper.playAnimation(attacker, animation, CLAW_GUARD_TICKS);
            if (attacker instanceof ServerPlayer serverPlayer) {
                ModNetworking.sendToPlayer(new AnimationSyncPacket(
                    attacker.getUUID(),
                    ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", animation),
                    0,
                    CLAW_GUARD_TICKS,
                    false,
                    false,
                    null,
                    1.0F,
                    3000
                ), serverPlayer);
            }
            ModNetworking.sendToAllClients(new MobSwordSlashPacket(
                attacker.getUUID(), animation, 0, "claw_nezuko"));
            attacker.level().playSound(null, attacker.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.0F, 1.0F);

            GuardStateHelper.setGuardState(attacker, CLAW_DAMAGE, formId, false);
            AbilityScheduler.scheduleOnce(attacker, () -> GuardStateHelper.clearGuardState(attacker), CLAW_GUARD_TICKS);
            damageClawArea(serverLevel, attacker, excludedTargetId);
        } finally {
            CombatGravityFrame.restore(previousGravityFrame);
        }
    }

    private static void damageClawArea(ServerLevel level, LivingEntity attacker, java.util.UUID excludedTargetId) {
        Vec3 eye = CombatGravityFrame.eye(attacker);
        Vec3 forward = CombatGravityFrame.lookDirection(attacker).normalize();
        Vec3 center = eye.add(forward.scale(CLAW_AOE_SIZE / 1.5D));
        AABB localArea = new AABB(center, center).inflate(CLAW_AOE_SIZE * 0.5D);
        AABB worldArea = CombatGravityFrame.world(localArea);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, worldArea,
            entity -> entity != attacker && entity.isAlive() && !entity.isSpectator()
                && (excludedTargetId == null || !entity.getUUID().equals(excludedTargetId)))) {
            if (EnhancedLoveForms.isTargetable(attacker, target)) {
                Damager.hurt(attacker, target, CLAW_DAMAGE, false, true, false, true);
            }
        }
    }

    private static void createBrambles(List<Bramble> brambles) {
        for (int i = 0; i < BRAMBLE_COUNT; i++) {
            Vec3 deviation = randomUnitVector().scale(Math.random() * BRAMBLE_CONE_RADIUS_RATIO);
            BrambleColor color = i == 0 ? BrambleColor.BLACK_ONLY
                : i == 1 ? BrambleColor.RED_ONLY : BrambleColor.BOTH;
            float width = (float) (BRAMBLE_MIN_WIDTH
                + Math.random() * (BRAMBLE_MAX_WIDTH - BRAMBLE_MIN_WIDTH));
            brambles.add(new Bramble(UUID.randomUUID(), deviation, color, width));
        }
    }

    private static void updateBrambles(ServerLevel level, LivingEntity entity, List<Bramble> brambles,
                                       double range, boolean spawn) {
        Vec3 baseStartLocal = brambleStartLocal(entity);
        Vec3 forward = CombatGravityFrame.lookDirection(entity).normalize();

        for (Bramble bramble : brambles) {
            Vec3 startLocal = baseStartLocal.add(randomUnitVector().scale(Math.random() * BRAMBLE_START_OFFSET));
            bramble.deviation = randomUnitVector().scale(Math.random() * BRAMBLE_CONE_RADIUS_RATIO);
            Vec3 arcing = CombatGravityFrame.world(randomUnitVector().scale(Math.random() * range * 0.2D));
            Vec3 endLocal = startLocal.add(forward.scale(range)).add(bramble.deviation.scale(range));
            Vec3 startWorld = CombatGravityFrame.world(startLocal);
            Vec3 endWorld = CombatGravityFrame.world(endLocal);
            Vec3 brambleRed = bramble.color == BrambleColor.BLACK_ONLY ? BLACK : RED;
            Vec3 brambleBlack = bramble.color == BrambleColor.RED_ONLY ? RED : BLACK;
            ModNetworking.sendToNearby(new BrambleSyncPacket(
                bramble.id, true, spawn, startWorld, endWorld, Vec3.ZERO, arcing,
                brambleRed, brambleBlack, bramble.width, BRAMBLE_LIFETIME), level,
                startWorld.x, startWorld.y, startWorld.z, 128.0D);
            CombatGravityFrame.sendParticles(level, ModParticles.BLACKRED_SLASH.get(),
                endLocal.x, endLocal.y, endLocal.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void clearBrambles(ServerLevel level, LivingEntity entity, List<Bramble> brambles) {
        Vec3 position = entity.position();
        for (Bramble bramble : brambles) {
            ModNetworking.sendToNearby(new BrambleSyncPacket(
                bramble.id, false, false, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO,
                RED, BLACK, bramble.width, 1), level,
                position.x, position.y, position.z, 128.0D);
        }
        brambles.clear();
    }

    private static Vec3 brambleStartLocal(LivingEntity entity) {
        Vec3 forward = CombatGravityFrame.lookDirection(entity).normalize();
        Vec3 left = localLeft(forward);
        Vec3 down = CombatGravityFrame.local(GravityDirectionHelper.getLocalDown(entity)).normalize();
        return CombatGravityFrame.eye(entity)
            .add(forward.scale(BRAMBLE_START_FORWARD_OFFSET))
            .add(left.scale(BRAMBLE_START_LEFT_OFFSET))
            .add(down.scale(BRAMBLE_START_DOWN_OFFSET));
    }

    private static void limitChargeMovement(LivingEntity entity) {
        limitMovement(entity, 0.25D);
    }

    private static void limitMovement(LivingEntity entity, double horizontalScale) {
        Vec3 velocity = CombatGravityFrame.velocity(entity);
        MovementHelper.setVelocity(entity, velocity.multiply(horizontalScale, 1.0D, horizontalScale));
        entity.setSprinting(false);
    }

    private static void lockFormMovementAllowGravity(LivingEntity entity, Vec3 origin, Vec3 up) {
        Vec3 displacement = entity.position().subtract(origin);
        double verticalDisplacement = displacement.dot(up);
        Vec3 lockedPosition = origin.add(up.scale(verticalDisplacement));
        entity.setPos(lockedPosition.x, lockedPosition.y, lockedPosition.z);

        Vec3 localVelocity = CombatGravityFrame.velocity(entity);
        MovementHelper.setVelocity(entity, new Vec3(0.0D, localVelocity.y, 0.0D));
        entity.setSprinting(false);
    }

    private static void spawnChargeDust(ServerLevel level, LivingEntity entity, int tick) {
        Vec3 forward = CombatGravityFrame.lookDirection(entity).normalize();
        Vec3 horizontalForward = new Vec3(forward.x, 0.0D, forward.z);
        if (horizontalForward.lengthSqr() < 1.0E-8D) {
            horizontalForward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            horizontalForward = horizontalForward.normalize();
        }
        Vec3 left = localLeft(horizontalForward);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 center = CombatGravityFrame.eye(entity).add(forward.scale(0.5D)).add(left.scale(0.4D));

        for (int ring = 0; ring < CHARGE_RING_COUNT; ring++) {
            double height = (ring / (double) (CHARGE_RING_COUNT - 1) - 0.5D) * CHARGE_COLUMN_HEIGHT;
            double spiralOffset = tick * 0.2D + ring * 0.55D;
            for (int particleIndex = 0; particleIndex < CHARGE_RING_PARTICLES; particleIndex++) {
                double angle = spiralOffset + particleIndex * (Math.PI * 2.0D / CHARGE_RING_PARTICLES);
                Vec3 particle = center.add(up.scale(height))
                    .add(horizontalForward.scale(Math.cos(angle) * CHARGE_RING_RADIUS))
                    .add(left.scale(Math.sin(angle) * CHARGE_RING_RADIUS));
                DustParticleOptions dust = ((ring + particleIndex) & 1) == 0
                    ? CHARGE_RED_DUST : CHARGE_BLACK_DUST;
                CombatGravityFrame.sendParticles(level, dust, particle.x, particle.y, particle.z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private static Vec3 localLeft(Vec3 forward) {
        Vec3 left = new Vec3(0.0D, 1.0D, 0.0D).cross(forward);
        if (left.lengthSqr() < 1.0E-8D) {
            return new Vec3(-1.0D, 0.0D, 0.0D);
        }
        return left.normalize();
    }

    private static Vec3 localUp(Vec3 forward) {
        Vec3 left = new Vec3(0.0D, 1.0D, 0.0D).cross(forward);
        if (left.lengthSqr() < 1.0E-8D) {
            left = new Vec3(-1.0D, 0.0D, 0.0D);
        }
        Vec3 up = left.cross(forward);
        return up.normalize();
    }

    private static void spawnConeParticles(ServerLevel level, Vec3 start, Vec3 forward,
                                           double range, int tick) {
        Vec3 side = randomPerpendicular(forward);
        Vec3 otherSide = forward.cross(side).normalize();
        for (int i = 0; i < 12; i++) {
            double progress = level.random.nextDouble();
            double distance = Math.max(0.15D, progress * range);
            double coneRadius = range * BRAMBLE_CONE_RADIUS_RATIO * progress;
            double angle = level.random.nextDouble() * Math.PI * 2.0D + tick * 0.35D;
            double offset = Math.sqrt(level.random.nextDouble()) * coneRadius;
            Vec3 point = start.add(forward.scale(distance))
                .add(side.scale(Math.cos(angle) * offset))
                .add(otherSide.scale(Math.sin(angle) * offset));
            DustParticleOptions dust = (i & 1) == 0 ? RED_DUST : BLACK_DUST;
            CombatGravityFrame.sendParticles(level, dust, point.x, point.y, point.z,
                1, 0.035D, 0.035D, 0.035D, 0.025D);
            if ((i & 3) == 0) {
                CombatGravityFrame.sendParticles(level, ParticleTypes.CRIT, point.x, point.y, point.z,
                    1, 0.04D, 0.04D, 0.04D, 0.08D);
            }
        }
    }

    private static Vec3 randomPerpendicular(Vec3 forward) {
        Vec3 random = randomUnitVector();
        Vec3 side = random.subtract(forward.scale(random.dot(forward)));
        if (side.lengthSqr() < 1.0E-8D) {
            side = forward.cross(new Vec3(0.0D, 1.0D, 0.0D));
        }
        return side.lengthSqr() < 1.0E-8D
            ? new Vec3(1.0D, 0.0D, 0.0D) : side.normalize();
    }

    private static void damageCone(ServerLevel level, LivingEntity attacker, double range) {
        Vec3 start = brambleStartLocal(attacker);
        Vec3 forward = CombatGravityFrame.lookDirection(attacker).normalize();
        double radius = range * BRAMBLE_CONE_RADIUS_RATIO;
        Vec3 center = start.add(forward.scale(range * 0.5D));
        AABB localArea = new AABB(center, center).inflate(range * 0.5D + radius);
        AABB worldArea = CombatGravityFrame.world(localArea);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, worldArea,
            candidate -> candidate != attacker && candidate.isAlive() && !candidate.isSpectator())) {
            Vec3 targetCenter = CombatGravityFrame.local(
                bodyPoint(target, target.getBbHeight() * 0.5D));
            Vec3 offset = targetCenter.subtract(start);
            double projection = offset.dot(forward);
            if (projection < 0.0D || projection > range) {
                continue;
            }
            double lateralDistance = offset.subtract(forward.scale(projection)).length();
            double allowedRadius = radius * (projection / range) + target.getBbWidth() * 0.5D;
            if (lateralDistance <= allowedRadius
                && Damager.hurt(attacker, target, BRAMBLE_DAMAGE,
                    true, false, false, true)) {
                Vec3 impact = bodyPoint(target, target.getBbHeight() * 0.5D);
                playBlackBloodBrambleDamageSound(level, impact);
                CombatGravityFrame.sendWorldParticles(level, ModParticles.BLACKRED_IMPACT.get(),
                    impact.x, impact.y, impact.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private static void spawnRaycastSlashes(ServerLevel level, LivingEntity entity) {
        Vec3 start = CombatGravityFrame.eye(entity);
        Vec3 forward = CombatGravityFrame.lookDirection(entity).normalize();
        Set<BlockPos> visitedBlocks = new HashSet<>();
        for (double distance = 0.0D; distance <= BRAMBLE_RAYCAST_RANGE; distance += 0.2D) {
            Vec3 point = start.add(forward.scale(distance));
            Vec3 worldPoint = CombatGravityFrame.world(point);
            BlockPos blockPos = BlockPos.containing(worldPoint);
            if (visitedBlocks.add(blockPos)
                && level.getBlockState(blockPos).isSolidRender(level, blockPos)) {
                CombatGravityFrame.sendWorldParticles(level, ModParticles.BLACKRED_SLASH.get(),
                    worldPoint.x, worldPoint.y, worldPoint.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                for (int particle = 0; particle < 3; particle++) {
                    Vec3 offset = randomUnitVector().scale(level.random.nextDouble() * 7.0D);
                    Vec3 nearbySlash = worldPoint.add(offset);
                    CombatGravityFrame.sendWorldParticles(level, ModParticles.BLACKRED_SLASH.get(),
                        nearbySlash.x, nearbySlash.y, nearbySlash.z,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    private static Vec3 randomUnitVector() {
        Vec3 vector = new Vec3(
            Math.random() * 2.0D - 1.0D,
            Math.random() * 2.0D - 1.0D,
            Math.random() * 2.0D - 1.0D);
        return vector.lengthSqr() < 1.0E-8D ? new Vec3(1.0D, 0.0D, 0.0D) : vector.normalize();
    }

    @Mod.EventBusSubscriber(modid = com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Events {
        private Events() {
        }

        @SubscribeEvent
        public static void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
            LivingEntity entity = event.getEntity();
            if (!entity.level().isClientSide()) {
                try {
                    ServerLevel serverLevel = (ServerLevel) entity.level();
                    if (isEmergencyActive(entity)) {
                        tickEmergency(entity, serverLevel);
                    } else if (shouldStartEmergency(entity)) {
                        startEmergency(entity, serverLevel);
                    } else if (BiokinesesArmController.isActive(entity)) {
                        BiokinesesArmController.tick(entity);
                    }
                } catch (Exception exception) {
                    System.err.println("[Biokineses] Arm controller tick failed: " + exception);
                }
            }
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onEmergencyChangeTarget(LivingChangeTargetEvent event) {
            LivingEntity target = event.getNewTarget();
            if (target != null && isEmergencyActive(target)) {
                event.setCanceled(true);
                if (event.getEntity() instanceof Mob mob) {
                    if (mob.getTarget() == target) {
                        mob.setTarget(null);
                    }
                    mob.getNavigation().stop();
                }
            }
        }

        @SubscribeEvent
        public static void onStartTracking(PlayerEvent.StartTracking event) {
            if (!(event.getEntity() instanceof ServerPlayer tracker)
                || !(event.getTarget() instanceof LivingEntity target)
                || !isEmergencyActive(target)) {
                return;
            }
            ModNetworking.sendToPlayer(new BiokinesesEmergencySyncPacket(
                target.getUUID(), true, getEmergencyPhase(target),
                getEmergencyDestroyedFragments(target)), tracker);
        }

        @SubscribeEvent
        public static void onAttackEntity(AttackEntityEvent event) {
            if (isEmergencyActive(event.getEntity())) {
                event.setCanceled(true);
                return;
            }
            if (!event.getEntity().level().isClientSide()) {
                handleLeftClick(event.getEntity(), event.getTarget());
            }
        }

        @SubscribeEvent
        public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
            if (!event.getEntity().level().isClientSide()) {
                handleLeftClick(event.getEntity(), null);
            }
        }

        @SubscribeEvent
        public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
            if (!event.getEntity().level().isClientSide()
                && handleGenocideRightClick(event.getEntity())) {
                event.setCanceled(true);
                return;
            }
            if (!event.getEntity().level().isClientSide()
                && KnYEffects.hasSuffocation(event.getEntity())
                && SwordRegistry.getSword(event.getItemStack().getItem()) != null) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            if (!event.getEntity().level().isClientSide()
                && handleGenocideRightClick(event.getEntity())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onEmergencyHurt(LivingHurtEvent event) {
            if (isEmergencyActive(event.getEntity())) {
                // This is a second guard for damage sources or handlers that
                // skip the normal attack event.
                event.setCanceled(true);
            }
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onLivingAttack(LivingAttackEvent event) {
            if (event.getEntity().level().isClientSide()) {
                return;
            }

            LivingEntity target = event.getEntity();
            if (isEmergencyActive(target)) {
                event.setCanceled(true);
                return;
            }

            Entity source = event.getSource().getEntity();
            if (source instanceof LivingEntity attacker && !(source instanceof Player)
                && isBiokinesesItem(attacker.getMainHandItem())) {
                handleLeftClick(attacker, event.getEntity());
            }
        }

        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            LivingEntity entity = event.getEntity();
            if (entity.level().isClientSide()
                || (!isEmergencyActive(entity)
                    && !GuardStateHelper.isCustomBreathingActive(entity)
                    && !entity.getPersistentData().hasUUID(GENOCIDE_AURA_ID_TAG))) {
                return;
            }

            // AbilityScheduler removes dead owners before invoking their task,
            // so perform animation cleanup from the death event as well.
            if (isEmergencyActive(entity) && entity.level() instanceof ServerLevel serverLevel) {
                finishEmergency(entity, serverLevel, false);
            }
            AbilityScheduler.cancelAll(entity.getUUID());
            cleanupForm(entity);
        }

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()
                || !event.player.swinging || event.player.swingTime != 0
                || SwampDemonArt.shouldIgnoreSwingForAbilityUse(event.player)) {
                return;
            }
            handleLeftClick(event.player, null);
        }
    }

    private static void playBiokinesesAnimation(LivingEntity entity, String animationName, int durationTicks) {
        playBiokinesesAnimation(entity, animationName, durationTicks, 1.0F);
    }

    private static void playBiokinesesAnimation(LivingEntity entity, String animationName,
                                                int durationTicks, float speed) {

        if (entity instanceof Player player) {
            // All player BDA action poses share this layer.
            AnimationHelper.playAnimationOnLayer(player, animationName, durationTicks, speed,
                ACTION_ANIMATION_LAYER);
        } else if (entity instanceof BreathingSlayerEntity slayer) {
            slayer.playGeckoAnimation(animationName, durationTicks);
        } else if (entity instanceof AbstractDemonEntity demon) {
            demon.playGeckoAnimation(animationName, durationTicks);
        } else {
            // Generic MobPlayerAnimator entities use their fixed entity action layer.
            AnimationHelper.playAnimationOnLayer(entity, animationName, durationTicks, speed, 1000);
        }
    }

    /**
     * Clears both sides of a Biokineses action pose. PlayerAnimator and
     * MobPlayerAnimator own animation layers independently from GeckoLib, so
     * resetting only the entity's Gecko animation leaves looping poses such as
     * right_arm_forward (including its torso rotation) behind.
     */
    private static void stopBiokinesesAnimation(LivingEntity entity) {
        AnimationHelper.stopAnimation(entity, "right_arm_forward");
        AnimationHelper.stopAnimation(entity, "end_anim");
        AnimationHelper.stopAnimation(entity, "speed_attack_sword");
        if (entity instanceof BreathingSlayerEntity slayer) {
            slayer.playGeckoAnimation("idle", 0);
        } else if (entity instanceof AbstractDemonEntity demon) {
            demon.playGeckoAnimation("idle", 0);
        }
    }

    /**
     * Play Forced Transition's neutral end pose on the same action layer as
     * right_arm_forward, then clear the action animation after the reset clip.
     */
    private static void cleanupForcedTransition(LivingEntity entity) {
        setModelVariant(entity, 0);
        GuardStateHelper.clearGuardState(entity);
        GuardStateHelper.clearAttackFlag(entity);
        stopBiokinesesAnimation(entity);

        playBiokinesesAnimation(entity, "end_anim", FORCED_TRANSITION_RESET_TICKS);
        AbilityScheduler.scheduleOnce(entity,
            () -> stopBiokinesesAnimation(entity),
            FORCED_TRANSITION_RESET_TICKS);
    }

    private static void cleanupForm(LivingEntity entity) {
        setModelVariant(entity, 0);
        GuardStateHelper.clearGuardState(entity);
        GuardStateHelper.clearAttackFlag(entity);
        stopBiokinesesAnimation(entity);
        if (entity.level() instanceof ServerLevel serverLevel
            && entity.getPersistentData().hasUUID(GENOCIDE_AURA_ID_TAG)) {
            MovementHelper.resetStepHeight(entity);
            clearAura(serverLevel, entity, entity.getPersistentData().getUUID(GENOCIDE_AURA_ID_TAG));
            entity.getPersistentData().remove(GENOCIDE_AURA_ID_TAG);
            BallOfGenocideEntity ball = findGenocideBall(serverLevel, entity);
            if (ball != null) {
                ball.beginDespawn();
            }
        }
    }

    private static final class Bramble {
        private final UUID id;
        private Vec3 deviation;
        private final BrambleColor color;
        private final float width;

        private Bramble(UUID id, Vec3 deviation, BrambleColor color, float width) {
            this.id = id;
            this.deviation = deviation;
            this.color = color;
            this.width = width;
        }
    }

    private static final class DescendenceBramble {
        private final UUID id;
        private final Vec3 start;
        private final Vec3 end;
        private final Vec3 arcing;
        private final float width;

        private DescendenceBramble(UUID id, Vec3 start, Vec3 end, Vec3 arcing, float width) {
            this.id = id;
            this.start = start;
            this.end = end;
            this.arcing = arcing;
            this.width = width;
        }
    }

    private static final class TransitionTarget {
        private final LivingEntity entity;
        private final Vec3 location;

        private TransitionTarget(LivingEntity entity, Vec3 location) {
            this.entity = entity;
            this.location = location;
        }
    }

    private enum BrambleColor {
        BLACK_ONLY,
        RED_ONLY,
        BOTH
    }
}
