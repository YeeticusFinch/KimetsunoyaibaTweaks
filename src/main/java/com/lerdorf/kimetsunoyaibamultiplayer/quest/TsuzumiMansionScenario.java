package com.lerdorf.kimetsunoyaibamultiplayer.quest;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.TsuzumiMansionCandidates;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.AnimationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EnhancedBreathingConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.StructureMarkerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.KyogaiEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BreathingSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.meditation.MeditationMenuService;
import com.lerdorf.kimetsunoyaibamultiplayer.raids.StructureLocationCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.BossEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Runtime behavior for the Cruel quest line's Tsuzumi Mansion stage. */
public final class TsuzumiMansionScenario {
    public static final ResourceLocation STRUCTURE_ID = ResourceLocation.fromNamespaceAndPath(
        KimetsunoyaibaMultiplayer.MODID, "tsuzumi_mansion");
    private static final ResourceLocation WISTERIA_STRUCTURE_ID = ResourceLocation.fromNamespaceAndPath(
        KimetsunoyaibaMultiplayer.MODID, "wisteria_house");

    private static final String PREFIX = "KnYTsuzumi";
    private static final String CENTER_X = PREFIX + "CenterX";
    private static final String CENTER_Y = PREFIX + "CenterY";
    private static final String CENTER_Z = PREFIX + "CenterZ";
    private static final String CENTER_ALGORITHM_VERSION = PREFIX + "CenterAlgorithmVersion";
    private static final String CENTER_SEARCH_ATTEMPTED = PREFIX + "CenterSearchAttempted";
    private static final String CENTER_SEARCH_NEXT_TICK = PREFIX + "CenterSearchNextTick";
    private static final String ROOMS_INITIALIZED = PREFIX + "RoomsInitialized";
    private static final String NPC_PREFIX = PREFIX + "Npc_";
    private static final String ROOM_PREFIX = PREFIX + "Room_";
    private static final String PATH_INDEX = PREFIX + "PathIndex";
    private static final String ZENITSU_MET = PREFIX + "ZenitsuMet";
    private static final String ZENITSU_DIALOGUE_END = PREFIX + "ZenitsuDialogueEnd";
    private static final String ZENITSU_DIALOGUE_STARTED = PREFIX + "ZenitsuDialogueStarted";
    private static final String CHILDREN_DIALOGUE_STARTED = PREFIX + "ChildrenDialogueStarted";
    private static final String CHILDREN_DIALOGUE_END = PREFIX + "ChildrenDialogueEnd";
    private static final String OUTSIDE_DIALOGUE_STARTED = PREFIX + "OutsideDialogueStarted";
    private static final String OUTSIDE_DIALOGUE_END = PREFIX + "OutsideDialogueEnd";
    private static final String WISTERIA_SCENE_STARTED = PREFIX + "WisteriaSceneStarted";
    private static final String WISTERIA_GREETING_STARTED = PREFIX + "WisteriaGreetingStarted";
    private static final String WISTERIA_GREETING_END = PREFIX + "WisteriaGreetingEnd";
    private static final String WISTERIA_CENTER_X = PREFIX + "WisteriaCenterX";
    private static final String WISTERIA_CENTER_Y = PREFIX + "WisteriaCenterY";
    private static final String WISTERIA_CENTER_Z = PREFIX + "WisteriaCenterZ";
    private static final String WISTERIA_SEARCH_NEXT_TICK = PREFIX + "WisteriaSearchNextTick";
    private static final String KYOGAI_PHASE_TWO = PREFIX + "KyogaiPhaseTwo";
    private static final String KYOGAI_ENCOUNTER_START = PREFIX + "KyogaiEncounterStart";
    private static final String KYOGAI_DIALOGUE_STARTED = PREFIX + "KyogaiDialogueStarted";
    private static final String KYOGAI_INOSUKE_SPAWNED = PREFIX + "KyogaiInosukeSpawned";
    private static final String KYOGAI_COMBAT_STARTED = PREFIX + "KyogaiCombatStarted";
    private static final String KYOGAI_BOSS_UUID_MOST = PREFIX + "KyogaiBossUuidMost";
    private static final String KYOGAI_BOSS_UUID_LEAST = PREFIX + "KyogaiBossUuidLeast";
    private static final String DOOR_OPEN_EXPIRES = PREFIX + "DoorOpenExpires";
    private static final long KYOGAI_INOSUKE_DELAY_TICKS = 105L;
    private static final String KIYOSHI_DIALOGUE_STARTED = PREFIX + "KiyoshiDialogueStarted";
    private static final String KIYOSHI_SCENE_END = PREFIX + "KiyoshiSceneEnd";
    private static final String TOP_PATH_INDEX = PREFIX + "TopPathIndex";
    private static final String RETURN_BUTTON_PROMPT_SENT = PREFIX + "ReturnButtonPromptSent";
    private static final String SUPPORT_NPC_CLEANUP_TICK = PREFIX + "SupportNpcCleanupTick";
    private static final int ROOM_COUNT = 13;
    private static final double MARKER_RADIUS = 512.0D;
    private static final String[] FIND_DEMON_PATH = {
        "entrance", "hall_0", "hall_1", "hall_2", "hall_3", "hall_4", "hall_5", "room_center"
    };
    private static final String[] ESCAPE_PATH = {
        "hall_5", "hall_4", "hall_3", "hall_2", "hall_1", "hall_0", "entrance", "outside"
    };
    private static final String[] TOP_PATH = {"top_0", "top_1", "top_2", "top_3", "inosuke"};
    private static final Map<String, List<BlockPos>> KNOWN_MANSIONS = new HashMap<>();
    private static final Map<java.util.UUID, ServerBossEvent> KYOGAI_BOSS_BARS = new HashMap<>();

    private static final ResourceLocation DEMON = id("kimetsunoyaiba", "demon");
    private static final ResourceLocation DEMON_TONGUE = id("kimetsunoyaiba", "demon_2");
    private static final ResourceLocation DEMON_HORNED = id("kimetsunoyaiba", "demon_3");
    private static final ResourceLocation KYOGAI = id(KimetsunoyaibaMultiplayer.MODID, "kyogai");
    private static final ResourceLocation BASE_ZENITSU = id("kimetsunoyaiba", "zenitsu");
    private static final ResourceLocation LEGACY_BASE_ZENITSU = id("kimetsunoyaiba", "zennitsu");
    private static final ResourceLocation MOD_ZENITSU =
        id(KimetsunoyaibaMultiplayer.MODID, "zenitsu");
    private static final ResourceLocation BASE_INOSUKE = id("kimetsunoyaiba", "inosuke");
    private static final ResourceLocation MOD_INOSUKE =
        id(KimetsunoyaibaMultiplayer.MODID, "inosuke");
    private static final ResourceLocation ENHANCED_INOSUKE =
        id("kimetsunoyaibatweaks", "inosuke");
    public static final String ZENITSU_TAG = NPC_PREFIX + "zenitsu";
    private static final String LEGACY_ZENITSU_TAG = NPC_PREFIX + "zennitsu";
    private static final int CURRENT_CENTER_ALGORITHM_VERSION = 2;

    private TsuzumiMansionScenario() {
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    public static void startStage(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        player.getPersistentData().remove(ZENITSU_MET);
        player.getPersistentData().remove(ZENITSU_DIALOGUE_STARTED);
        player.getPersistentData().remove(ZENITSU_DIALOGUE_END);
        player.getPersistentData().remove(KYOGAI_PHASE_TWO);
        player.getPersistentData().remove(KYOGAI_ENCOUNTER_START);
        player.getPersistentData().remove(KYOGAI_COMBAT_STARTED);
        player.getPersistentData().remove(KYOGAI_INOSUKE_SPAWNED);
        player.getPersistentData().remove(CHILDREN_DIALOGUE_STARTED);
        player.getPersistentData().remove(CHILDREN_DIALOGUE_END);
        player.getPersistentData().remove(OUTSIDE_DIALOGUE_STARTED);
        player.getPersistentData().remove(OUTSIDE_DIALOGUE_END);
        if (player.getPersistentData().getInt(CENTER_ALGORITHM_VERSION)
            != CURRENT_CENTER_ALGORITHM_VERSION) {
            player.getPersistentData().remove(CENTER_X);
            player.getPersistentData().remove(CENTER_Y);
            player.getPersistentData().remove(CENTER_Z);
            player.getPersistentData().remove(CENTER_SEARCH_ATTEMPTED);
            player.getPersistentData().remove(CENTER_SEARCH_NEXT_TICK);
            player.getPersistentData().putInt(CENTER_ALGORITHM_VERSION,
                CURRENT_CENTER_ALGORITHM_VERSION);
        }
        BlockPos center = getOrFindCenter(player, level);
        if (center == null) {
            return;
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
            "§6Mission No.3 - Tsuzumi Mansion: §fFind Zenitsu near the mansion."));
        trySpawnZenitsu(player, level, center);
    }

    public static void tickApproachMansion(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getOrFindCenter(player, level);
        if (center != null) {
            trySpawnZenitsu(player, level, center);
            if (isInside(player)) {
                spawnRoomDemons(player, context);
            }
            Entity zenitsu = findZenitsu(level, center);
            keepZenitsuStationary(zenitsu, level);
            if (zenitsu != null
                && player.getPersistentData().getBoolean(ZENITSU_DIALOGUE_STARTED)
                && level.getGameTime() >= player.getPersistentData().getLong(ZENITSU_DIALOGUE_END)) {
                player.getPersistentData().putBoolean(ZENITSU_MET, true);
                stopZenitsuCrying(zenitsu);
            }
        }
    }

    public static boolean hasMetZenitsu(ServerPlayer player, QuestRuntimeContext context) {
        if (player.getPersistentData().getBoolean(ZENITSU_MET)) {
            return true;
        }
        if (player.level() instanceof ServerLevel level
            && player.getPersistentData().getBoolean(ZENITSU_DIALOGUE_STARTED)
            && level.getGameTime() >= player.getPersistentData().getLong(ZENITSU_DIALOGUE_END)) {
            // Do not require the NPC to remain in the active entity range for
            // the dialogue-completion check.
            player.getPersistentData().putBoolean(ZENITSU_MET, true);
            return true;
        }
        return false;
    }

    public static BlockPos resolveZenitsuMarker(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        BlockPos center = getStoredCenter(player);
        StructureMarkerEntity outside = findMarker(level, center, "outside");
        if (outside == null) {
            // The candidate center is valid before the structure's chunks and
            // marker entities are loaded. Use it as the provisional waypoint;
            // approaching it will load the structure and allow Zenitsu to
            // spawn at the outside marker.
            return center == null
                ? null
                : new BlockPos(center.getX(), player.getBlockY(), center.getZ());
        }
        Entity zenitsu = findZenitsu(level, outside.blockPosition());
        if (zenitsu != null) {
            return zenitsu.blockPosition();
        }

        // The mansion/outside marker may be outside the simulation distance.
        // Never expose the unresolved candidate's placeholder Y (which can be
        // -64); keep the horizontal destination and use the player's height
        // until Zenitsu is actually loaded and spawned.
        BlockPos approximate = outside == null ? center : outside.blockPosition();
        return approximate == null
            ? null
            : new BlockPos(approximate.getX(), player.getBlockY(), approximate.getZ());
    }

    public static boolean isMansionLocated(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos center = getStoredCenter(player);
        // The deterministic candidate is stored when the stage starts. The
        // waypoint can guide the player to it before its marker entities load.
        // Do not perform a fresh structure search from a crow interaction.
        return center != null;
    }

    public static boolean isZenitsuLoadedForWaypoint(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos center = getStoredCenter(player);
        StructureMarkerEntity outside = findMarker(level, center, "outside");
        return outside != null && findZenitsu(level, outside.blockPosition()) != null;
    }

    public static void startChildrenScene(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getOrFindCenter(player, level);
        if (center != null) {
            StructureMarkerEntity outside = findMarker(level, center, "outside");
            if (outside != null) {
                Entity zenitsu = findZenitsu(level, outside.blockPosition());
                if (zenitsu != null) {
                    stopZenitsuCrying(zenitsu);
                }
            }
            spawnSupportNpcs(level, center, false, false);
            if (!player.getPersistentData().getBoolean(CHILDREN_DIALOGUE_STARTED)) {
                player.getPersistentData().putBoolean(CHILDREN_DIALOGUE_STARTED, true);
                // Four messages are delivered at t=0, 30, 60, and 90.
                player.getPersistentData().putLong(CHILDREN_DIALOGUE_END,
                    level.getGameTime() + 3L * 30L);
                QuestScenarioActions.sendDelayedMessages(player, List.of(
                    net.minecraft.network.chat.Component.literal("<Teruko> Help! A demon has kidnapped our older brother Kiyoshi!"),
                    net.minecraft.network.chat.Component.literal("<Shoichi> Kiyoshi is trapped in the mansion! Please help us kind sir!"),
                    net.minecraft.network.chat.Component.literal("<" + player.getName().getString()
                        + "> We are demon slayers! We'll go save your brother!"),
                    net.minecraft.network.chat.Component.literal("<Zenitsu> Actually... I'll stay out here with the kids...")
                ), 30);
            }
        }
    }

    public static void tickChildrenScene(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getOrFindCenter(player, level);
        if (center == null) {
            return;
        }
        spawnSupportNpcs(level, center, false, false);
        faceNearestNearbyPlayer(level, center, NPC_PREFIX + "teruko");
        faceNearestNearbyPlayer(level, center, NPC_PREFIX + "shoichi");
    }

    public static void startFindDemon(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().putInt(PATH_INDEX, 0);
    }

    public static void tickFindDemon(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        teleportPlayersFromStairsTop(player, level);
        spawnRoomDemons(player, context);
        BlockPos center = getStoredCenter(player);
        StructureMarkerEntity marker = findMarker(level, center, currentFindDemonMarker(player));
        if (marker != null && player.distanceToSqr(marker.getX(), marker.getY(), marker.getZ()) <= 25.0D) {
            int next = player.getPersistentData().getInt(PATH_INDEX) + 1;
            player.getPersistentData().putInt(PATH_INDEX, Math.min(next, FIND_DEMON_PATH.length - 1));
        }
    }

    private static void teleportPlayersFromStairsTop(ServerPlayer source, ServerLevel level) {
        BlockPos center = getStoredCenter(source);
        StructureMarkerEntity stairsTop = findMarker(level, center, "stairs_top");
        StructureMarkerEntity hallZero = findMarker(level, center, "hall_0");
        if (stairsTop == null || hallZero == null) {
            return;
        }

        for (ServerPlayer participant : involvedPlayers(source)) {
            if (!participant.isAlive()
                || participant.level() != level
                || participant.distanceToSqr(stairsTop) > 16.0D) {
                continue;
            }
            participant.teleportTo(
                hallZero.getX() + 0.5D,
                hallZero.getY(),
                hallZero.getZ() + 0.5D);
            participant.setYRot(hallZero.getYRot());
            participant.setXRot(0.0F);
            participant.connection.resetPosition();
            participant.playNotifySound(
                ModSounds.DRUM_BACK.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }

    public static boolean hasReachedKyogaiRoom(ServerPlayer player, QuestRuntimeContext context) {
        return allQuestPlayersNearMarker(player, "room_center", 4.0D);
    }

    public static BlockPos resolveFindDemonMarker(ServerPlayer player, QuestRuntimeContext context) {
        return resolveMarker(player, currentFindDemonMarker(player));
    }

    public static void startEscape(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().putInt(PATH_INDEX, 0);
        player.getPersistentData().remove(OUTSIDE_DIALOGUE_STARTED);
        player.getPersistentData().remove(OUTSIDE_DIALOGUE_END);
        if (player.level() instanceof ServerLevel level) {
            BlockPos center = getStoredCenter(player);
            if (center != null) {
                spawnSupportNpcs(level, center, true, true);
            }
        }
    }

    public static void finishEscape(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getStoredCenter(player);
        if (center == null) {
            return;
        }
        AABB area = new AABB(center).inflate(MARKER_RADIUS);
        for (Entity entity : level.getEntities((Entity) null, area,
                candidate -> isEscapeSupportNpc(candidate))) {
            if (entity instanceof Mob mob) {
                mob.setNoAi(false);
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
        }
        player.getPersistentData().putLong(SUPPORT_NPC_CLEANUP_TICK,
            level.getGameTime() + 200L);
    }

    public static void tickPendingSupportNpcCleanup(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)
            || !player.getPersistentData().contains(SUPPORT_NPC_CLEANUP_TICK)
            || level.getGameTime() < player.getPersistentData().getLong(SUPPORT_NPC_CLEANUP_TICK)) {
            return;
        }
        BlockPos center = getStoredCenter(player);
        if (center != null) {
            AABB area = new AABB(center).inflate(MARKER_RADIUS);
            for (Entity entity : level.getEntities((Entity) null, area,
                    candidate -> isEscapeSupportNpc(candidate))) {
                entity.discard();
            }
        }
        player.getPersistentData().remove(SUPPORT_NPC_CLEANUP_TICK);
    }

    public static void tickEscape(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getStoredCenter(player);
        int index = player.getPersistentData().getInt(PATH_INDEX);
        StructureMarkerEntity marker = findMarker(level, center, ESCAPE_PATH[Math.min(index, ESCAPE_PATH.length - 1)]);
        if (marker != null && player.distanceToSqr(marker.getX(), marker.getY(), marker.getZ()) <= 25.0D
            && index < ESCAPE_PATH.length - 1) {
            player.getPersistentData().putInt(PATH_INDEX, index + 1);
        }
    }

    public static boolean hasReachedOutside(ServerPlayer player, QuestRuntimeContext context) {
        if (context.step().id().equals("meet_tsuzumi_children")) {
            if (!player.getPersistentData().getBoolean(CHILDREN_DIALOGUE_STARTED)
                || player.level().getGameTime()
                    < player.getPersistentData().getLong(CHILDREN_DIALOGUE_END)) {
                return false;
            }
            return isNearMarker(player, "outside");
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        StructureMarkerEntity outside = findMarker(level, getStoredCenter(player), "outside");
        if (outside == null || !involvedPlayers(player).stream()
            .allMatch(involved -> involved.distanceToSqr(outside) <= 25.0D)) {
            return false;
        }

        // Reaching the outside marker directly skips the interior waypoint
        // route and starts the same post-rescue dialogue immediately.
        player.getPersistentData().putInt(PATH_INDEX, ESCAPE_PATH.length - 1);
        if (!player.getPersistentData().getBoolean(OUTSIDE_DIALOGUE_STARTED)) {
            player.getPersistentData().putBoolean(OUTSIDE_DIALOGUE_STARTED, true);
            player.getPersistentData().putLong(OUTSIDE_DIALOGUE_END,
                level.getGameTime() + 5L * 20L);
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                net.minecraft.network.chat.Component.literal(
                    "<Zenitsu> I got all the kids out of the house and I slayed some demons!"),
                net.minecraft.network.chat.Component.literal(
                    "<Inosuke> And I killed even more demons!"),
                net.minecraft.network.chat.Component.literal(
                    "<Inosuke> Did you know that I completed final selection the fastest?"),
                net.minecraft.network.chat.Component.literal(
                    "<Zenitsu> Yes, he was the first one up the mountain, and the first one down."),
                net.minecraft.network.chat.Component.literal(
                    "<Teruko> Thank you for saving us from the demons."),
                net.minecraft.network.chat.Component.literal(
                    "<Zenitsu> It was our pleasure!")
            ), 20);
            return false;
        }
        return level.getGameTime() >= player.getPersistentData()
            .getLong(OUTSIDE_DIALOGUE_END);
    }

    public static BlockPos resolveEscapeMarker(ServerPlayer player, QuestRuntimeContext context) {
        int index = player.getPersistentData().getInt(PATH_INDEX);
        return resolveMarker(player, ESCAPE_PATH[Math.min(index, ESCAPE_PATH.length - 1)]);
    }

    public static BlockPos resolveWisteriaHouseMarker(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        String markerId = player.getPersistentData().getBoolean(WISTERIA_SCENE_STARTED)
            ? "path" : "entrance";
        StructureMarkerEntity marker = findWisteriaMarker(level, player, markerId);
        if (marker != null) {
            return marker.blockPosition();
        }
        return locateWisteriaCenter(player, level);
    }

    public static void startWisteriaHouse(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().remove(WISTERIA_SCENE_STARTED);
        player.getPersistentData().remove(WISTERIA_GREETING_STARTED);
        player.getPersistentData().remove(WISTERIA_GREETING_END);
        player.getPersistentData().remove(WISTERIA_CENTER_X);
        player.getPersistentData().remove(WISTERIA_CENTER_Y);
        player.getPersistentData().remove(WISTERIA_CENTER_Z);
        player.getPersistentData().remove(WISTERIA_SEARCH_NEXT_TICK);

        if (player.level() instanceof ServerLevel level) {
            BlockPos center = getStoredCenter(player);
            StructureMarkerEntity outside = findMarker(level, center, "outside");
            if (outside != null) {
                Entity zenitsu = findZenitsu(level, outside.blockPosition(), 200.0D);
                if (zenitsu != null) {
                    stopZenitsuCrying(zenitsu);
                    zenitsu.discard();
                }
            }
        }
    }

    public static void tickWisteriaHouse(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)
            ) {
            return;
        }
        if (player.getPersistentData().getBoolean(WISTERIA_SCENE_STARTED)) {
            StructureMarkerEntity path = findWisteriaMarker(level, player, "path");
            Entity grandmother = findEntityByTypeNear(level,
                path == null ? player.blockPosition() : path.blockPosition(),
                id("kimetsunoyaiba", "grandmother"), 200.0D);
            if (path != null && grandmother instanceof Mob mob) {
                pathfindMobTo(mob, path.blockPosition(), 1.0D);
                if (mob.distanceToSqr(path) <= 4.0D
                    && !player.getPersistentData().getBoolean(WISTERIA_GREETING_STARTED)) {
                    player.getPersistentData().putBoolean(WISTERIA_GREETING_STARTED, true);
                    player.getPersistentData().putLong(WISTERIA_GREETING_END,
                        level.getGameTime() + 20L);
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "<Grandmother> Welcome to my abode, please stay as long as you like"));
                }
            }
            return;
        }
        StructureMarkerEntity entrance = findWisteriaMarker(level, player, "entrance");
        if (entrance == null || !allPlayersNearMarker(player, entrance, 6.0D)) {
            return;
        }
        setupWisteriaHouseScene(player, entrance);
    }

    public static boolean hasReachedWisteriaEntrance(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(WISTERIA_GREETING_STARTED)
            && player.level().getGameTime()
                >= player.getPersistentData().getLong(WISTERIA_GREETING_END);
    }

    private static StructureMarkerEntity findWisteriaMarker(ServerLevel level, ServerPlayer player,
                                                            String markerId) {
        BlockPos center = locateWisteriaCenter(player, level);
        if (center != null) {
            return level.getEntitiesOfClass(StructureMarkerEntity.class,
                    new AABB(center).inflate(128.0D, 256.0D, 128.0D),
                    marker -> markerId.equals(marker.getMarkerId())
                        && isWisteriaStructureMarker(level, marker))
                .stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                    center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D)))
                .orElse(null);
        }
        return null;
    }

    private static boolean isWisteriaStructureMarker(ServerLevel level, StructureMarkerEntity marker) {
        return StructureLocationCache.getStructureAt(level, marker.blockPosition())
            .map(cached -> WISTERIA_STRUCTURE_ID.equals(cached.structureId))
            .orElse(false);
    }

    private static BlockPos locateWisteriaCenter(ServerPlayer player, ServerLevel level) {
        BlockPos storedCenter = getWisteriaCenter(player);
        if (storedCenter != null) {
            return storedCenter;
        }
        long now = level.getGameTime();
        if (now < player.getPersistentData().getLong(WISTERIA_SEARCH_NEXT_TICK)) {
            return null;
        }
        player.getPersistentData().putLong(WISTERIA_SEARCH_NEXT_TICK, now + 200L);
        BlockPos found = QuestScenarioActions.findNearestStructure(
            level, player.blockPosition(),
            id(KimetsunoyaibaMultiplayer.MODID, "wisteria_house"));
        if (found != null) {
            storeWisteriaCenter(player, found);
        }
        return found;
    }

    private static BlockPos getWisteriaCenter(ServerPlayer player) {
        if (!player.getPersistentData().contains(WISTERIA_CENTER_X)) {
            return null;
        }
        return new BlockPos(
            player.getPersistentData().getInt(WISTERIA_CENTER_X),
            player.getPersistentData().getInt(WISTERIA_CENTER_Y),
            player.getPersistentData().getInt(WISTERIA_CENTER_Z));
    }

    private static void storeWisteriaCenter(ServerPlayer player, BlockPos center) {
        player.getPersistentData().putInt(WISTERIA_CENTER_X, center.getX());
        player.getPersistentData().putInt(WISTERIA_CENTER_Y, center.getY());
        player.getPersistentData().putInt(WISTERIA_CENTER_Z, center.getZ());
    }

    private static boolean allPlayersNearMarker(ServerPlayer source, Entity marker, double radius) {
        return !involvedPlayers(source).isEmpty()
            && involvedPlayers(source).stream()
                .allMatch(player -> player.distanceToSqr(marker) <= radius * radius);
    }

    private static void setupWisteriaHouseScene(ServerPlayer player, StructureMarkerEntity entrance) {
        ServerLevel level = player.serverLevel();
        StructureMarkerEntity path = findWisteriaMarker(level, player, "path");
        StructureMarkerEntity terrace = findWisteriaMarker(level, player, "terrace");
        if (path == null || terrace == null) {
            return;
        }

        ResourceLocation grandmotherId = id("kimetsunoyaiba", "grandmother");
        ResourceLocation inosukeId = getInosukeTypeId();
        ResourceLocation tanjiroId = id("kimetsunoyaiba", "tanjiro");

        Entity grandmother = findEntityByTypeNear(level, entrance.blockPosition(), grandmotherId, 200.0D);
        if (grandmother == null) {
            grandmother = spawnMob(level, grandmotherId, entrance.blockPosition(),
                NPC_PREFIX + "wisteria_grandmother", null);
        } else {
            teleportEntityTo(grandmother, entrance.blockPosition());
        }
        pathfindMobTo(grandmother, path.blockPosition(), 1.0D);

        Entity inosuke = findInosuke(level, entrance.blockPosition(), 200.0D);
        if (inosuke != null
            && !inosukeId.equals(ForgeRegistries.ENTITY_TYPES.getKey(inosuke.getType()))) {
            inosuke.discard();
            inosuke = null;
        }
        if (inosuke == null) {
            BlockPos spawn = findRandomSafeSpawnNear(level, entrance.blockPosition(), 5);
            inosuke = spawn == null ? null : spawnMob(level, inosukeId, spawn,
                NPC_PREFIX + "wisteria_inosuke", null);
        } else {
            teleportEntityTo(inosuke, entrance.blockPosition());
        }
        pathfindMobTo(inosuke, path.blockPosition(), 1.0D);

        Entity zenitsu = findZenitsu(level, entrance.blockPosition(), 200.0D);
        ResourceLocation preferredZenitsuId = getZenitsuTypeId();
        if (zenitsu != null
            && !preferredZenitsuId.equals(ForgeRegistries.ENTITY_TYPES.getKey(zenitsu.getType()))) {
            // Replace a base-mod Zenitsu with this mod's biped GeckoLib
            // entity so the Wisteria scene does not use the wrong model.
            zenitsu.discard();
            zenitsu = null;
        }
        if (zenitsu == null) {
            BlockPos spawn = findRandomSafeSpawnNear(level, entrance.blockPosition(), 5);
            zenitsu = spawn == null ? null : spawnMob(level, preferredZenitsuId, spawn,
                NPC_PREFIX + "wisteria_zenitsu", null);
        } else {
            teleportEntityTo(zenitsu, entrance.blockPosition());
        }
        pathfindMobTo(zenitsu, path.blockPosition(), 1.0D);

        Entity tanjiro = findEntityByTypeNear(level, terrace.blockPosition(), tanjiroId, 200.0D);
        if (tanjiro == null) {
            tanjiro = spawnMob(level, tanjiroId, terrace.blockPosition(),
                NPC_PREFIX + "wisteria_tanjiro", null);
        } else {
            teleportEntityTo(tanjiro, terrace.blockPosition());
        }
        if (tanjiro instanceof Mob mob) {
            mob.setNoAi(false);
        }
        player.getPersistentData().putBoolean(WISTERIA_SCENE_STARTED, true);
    }

    private static Entity findEntityByTypeNear(ServerLevel level, BlockPos center,
                                               ResourceLocation typeId, double radius) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(typeId);
        if (type == null) {
            return null;
        }
        return level.getEntities((Entity) null, new AABB(center).inflate(radius),
                entity -> entity.isAlive() && entity.getType() == type)
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(center.getX() + 0.5D,
                center.getY() + 0.5D, center.getZ() + 0.5D)))
            .orElse(null);
    }

    private static void teleportEntityTo(Entity entity, BlockPos target) {
        if (entity != null) {
            entity.teleportTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
        }
    }

    private static void pathfindMobTo(Entity entity, BlockPos target, double speed) {
        if (entity instanceof Mob mob && target != null) {
            mob.setNoAi(false);
            mob.setTarget(null);
            mob.getNavigation().moveTo(target.getX() + 0.5D, target.getY(),
                target.getZ() + 0.5D, speed);
        }
    }

    public static void tickKyogaiEncounter(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        enforceKyogaiRoomBounds(player, level);
        spawnKyogai(player, context);
        Entity kyogai = findTaggedEntity((ServerLevel) player.level(), getStoredCenter(player),
            NPC_PREFIX + "kyogai");
        startKyogaiDialogue(player);
        spawnKyogaiInosukeAfterDialogue(player, kyogai);
        tickDoorOpen(level);
        if (kyogai instanceof Mob mob && player.getPersistentData().getBoolean(KYOGAI_COMBAT_STARTED)) {
            if (mob instanceof KyogaiEntity customKyogai) {
                customKyogai.getPersistentData().putBoolean("KnYKyogaiCombatActive", true);
            }
            for (ServerPlayer involved : involvedPlayers(player)) {
                if (involved.isAlive()) {
                    mob.setTarget(involved);
                    break;
                }
            }
        } else if (kyogai instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        if (kyogai instanceof LivingEntity living
            && (living.getHealth() <= living.getMaxHealth() * 0.75F
                || (kyogai instanceof KyogaiEntity customKyogai
                    && customKyogai.hasQuestPhaseThresholdReached()))
            && !player.getPersistentData().getBoolean(KYOGAI_PHASE_TWO)) {
            for (ServerPlayer involved : involvedPlayers(player)) {
                involved.getPersistentData().putBoolean(KYOGAI_PHASE_TWO, true);
            }
            living.setInvulnerable(true);
            removeQuestInosuke(player);
            List<ServerPlayer> involved = involvedPlayers(player);
            for (ServerPlayer participant : involved) {
                participant.level().playSound(null, participant.blockPosition(),
                    ModSounds.DRUM_BACK.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
            }
            teleportPlayersToMarker(involved, "kiyoshi");
        }
    }

    private static void startKyogaiDialogue(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)
            || player.getPersistentData().getBoolean(KYOGAI_DIALOGUE_STARTED)
            || findTaggedEntity(level, getStoredCenter(player), NPC_PREFIX + "kyogai") == null) {
            return;
        }
        player.getPersistentData().putBoolean(KYOGAI_DIALOGUE_STARTED, true);
        long start = player.getPersistentData().getLong(KYOGAI_ENCOUNTER_START);
        if (start <= 0L) {
            start = level.getGameTime();
            player.getPersistentData().putLong(KYOGAI_ENCOUNTER_START, start);
        }
        QuestScenarioActions.sendDelayedMessages(player, List.of(
            net.minecraft.network.chat.Component.literal("<Kyogai> Who dares enter my mansion?"),
            net.minecraft.network.chat.Component.literal("<" + player.getName().getString()
                + "> I do, I'm looking for Kiyoshi."),
            net.minecraft.network.chat.Component.literal("<Kyogai> This mansion is my masterpiece!"),
            net.minecraft.network.chat.Component.literal("<Kyogai> Kiyoshi and his siblings have the rare Marechi blood type. Eating one kid is like eating 100 humans!"),
            net.minecraft.network.chat.Component.literal("<Kyogai> Once I eat all 3 kids, I will regain my place amongst the Kizuki ranks!"),
            net.minecraft.network.chat.Component.literal("<Inosuke> Step aside, I'm COMING THROUGH!")
        ), 20);
    }

    private static void spawnKyogaiInosukeAfterDialogue(ServerPlayer player, Entity kyogai) {
        if (!(player.level() instanceof ServerLevel level)
            || kyogai == null
            || player.getPersistentData().getBoolean(KYOGAI_INOSUKE_SPAWNED)
            || level.getGameTime() < player.getPersistentData().getLong(KYOGAI_ENCOUNTER_START)
                + KYOGAI_INOSUKE_DELAY_TICKS) {
            return;
        }
        StructureMarkerEntity marker = findMarker(level, getStoredCenter(player), "inosuke");
        if (marker == null) {
            return;
        }
         Entity inosuke = spawnMob(level, getInosukeTypeId(),
             marker.blockPosition(), NPC_PREFIX + "inosuke", player);
        if (inosuke instanceof Mob mob && kyogai instanceof LivingEntity target) {
            mob.setNoAi(true);
            mob.setTarget(target);
        }
        if (inosuke != null) {
            player.getPersistentData().putBoolean(KYOGAI_INOSUKE_SPAWNED, true);
            placeDoorOpen(level, player);
        }
    }

    private static void placeDoorOpen(ServerLevel level, ServerPlayer player) {
        StructureMarkerEntity marker = findMarker(level, getStoredCenter(player), "door_open");
        if (marker == null) {
            return;
        }
        level.setBlockAndUpdate(marker.blockPosition(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        player.getPersistentData().putLong(DOOR_OPEN_EXPIRES, level.getGameTime() + 40L);
    }

    private static void tickDoorOpen(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            long expires = player.getPersistentData().getLong(DOOR_OPEN_EXPIRES);
            if (expires <= 0L || level.getGameTime() < expires) {
                continue;
            }
            StructureMarkerEntity marker = findMarker(level, getStoredCenter(player), "door_open");
            if (marker != null) {
                level.setBlockAndUpdate(marker.blockPosition(), Blocks.AIR.defaultBlockState());
            }
            player.getPersistentData().remove(DOOR_OPEN_EXPIRES);
            player.getPersistentData().putBoolean(KYOGAI_COMBAT_STARTED, true);
            Entity kyogai = findTaggedEntity(level, getStoredCenter(player), NPC_PREFIX + "kyogai");
            if (kyogai instanceof LivingEntity living) {
                living.setInvulnerable(false);
                if (living instanceof KyogaiEntity customKyogai) {
                    customKyogai.setQuestDamageProtected(true);
                    customKyogai.getPersistentData().putBoolean("KnYKyogaiCombatActive", true);
                }
                if (living instanceof Mob mob) {
                    mob.setNoAi(false);
                    mob.setTarget(player);
                }
            }
            Entity inosuke = findTaggedEntity(level, getStoredCenter(player), NPC_PREFIX + "inosuke");
            if (inosuke instanceof Mob mob && kyogai instanceof LivingEntity target) {
                mob.setNoAi(false);
                mob.setTarget(target);
            }
        }
    }

    private static void removeQuestInosuke(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Entity inosuke = findTaggedEntity(level, getStoredCenter(player), NPC_PREFIX + "inosuke");
        if (inosuke != null) {
            inosuke.discard();
        }
        player.getPersistentData().putBoolean(KYOGAI_INOSUKE_SPAWNED, false);
    }

    private static boolean allQuestPlayersNearMarker(ServerPlayer source, String markerId, double radius) {
        if (!(source.level() instanceof ServerLevel level)) {
            return false;
        }
        StructureMarkerEntity marker = findMarker(level, getStoredCenter(source), markerId);
        if (marker == null) {
            return false;
        }
        List<ServerPlayer> players = involvedPlayers(source);
        return !players.isEmpty() && players.stream()
            .allMatch(player -> player.distanceToSqr(marker) <= radius * radius);
    }

    /**
     * Gravity effects can push participants through the Kyogai room walls.
     * Keep every involved player inside the rectangular room defined by the
     * two corner markers during both Kyogai combat phases.
     */
    private static void enforceKyogaiRoomBounds(ServerPlayer source, ServerLevel level) {
        BlockPos center = getStoredCenter(source);
        StructureMarkerEntity cornerOne = findMarker(level, center, "corner_1");
        StructureMarkerEntity cornerTwo = findMarker(level, center, "corner_2");
        StructureMarkerEntity returnMarker = findMarker(level, center, "room_return");
        if (cornerOne == null || cornerTwo == null || returnMarker == null) {
            return;
        }

        int minX = Math.min(cornerOne.blockPosition().getX(), cornerTwo.blockPosition().getX());
        int maxX = Math.max(cornerOne.blockPosition().getX(), cornerTwo.blockPosition().getX());
        int minY = Math.min(cornerOne.blockPosition().getY(), cornerTwo.blockPosition().getY());
        int maxY = Math.max(cornerOne.blockPosition().getY(), cornerTwo.blockPosition().getY());
        int minZ = Math.min(cornerOne.blockPosition().getZ(), cornerTwo.blockPosition().getZ());
        int maxZ = Math.max(cornerOne.blockPosition().getZ(), cornerTwo.blockPosition().getZ());

        for (ServerPlayer participant : involvedPlayers(source)) {
            if (!participant.isAlive() || participant.level() != level) {
                continue;
            }
            BlockPos position = participant.blockPosition();
            if (position.getX() >= minX && position.getX() <= maxX
                && position.getY() >= minY && position.getY() <= maxY
                && position.getZ() >= minZ && position.getZ() <= maxZ) {
                continue;
            }

            participant.teleportTo(level, returnMarker.getX(), returnMarker.getY(),
                returnMarker.getZ(), participant.getYRot(), participant.getXRot());
            participant.connection.resetPosition();
            participant.playNotifySound(
                ModSounds.DRUM_BACK.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }

    public static boolean hasKyogaiReachedPhaseTwo(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(KYOGAI_PHASE_TWO);
    }

    public static void startKiyoshiScene(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().putLong(KIYOSHI_SCENE_END, player.level().getGameTime() + 80L);
        player.getPersistentData().putInt(TOP_PATH_INDEX, 0);
        if (player.level() instanceof ServerLevel level) {
            BlockPos center = getStoredCenter(player);
            StructureMarkerEntity marker = findMarker(level, center, "kiyoshi");
            if (marker != null) {
                Entity kiyoshi = findNpcNearMarker(level, marker, NPC_PREFIX + "kiyoshi",
                    id(KimetsunoyaibaMultiplayer.MODID, "kiyoshi"), 200.0D);
                Entity teruko = findNpcNearMarker(level, marker, NPC_PREFIX + "teruko",
                    id(KimetsunoyaibaMultiplayer.MODID, "teruko"), 200.0D);
                BlockPos kiyoshiPos = marker.blockPosition();
                BlockPos terukoPos = kiyoshiPos.offset(1, 0, 0);
                if (kiyoshi == null) {
                    kiyoshi = spawnMob(level, id(KimetsunoyaibaMultiplayer.MODID, "kiyoshi"),
                        kiyoshiPos, NPC_PREFIX + "kiyoshi", null);
                } else {
                    tagAndTeleportNpc(kiyoshi, NPC_PREFIX + "kiyoshi", kiyoshiPos);
                }
                if (teruko == null) {
                    teruko = spawnMob(level, id(KimetsunoyaibaMultiplayer.MODID, "teruko"),
                        terukoPos, NPC_PREFIX + "teruko", null);
                } else {
                    tagAndTeleportNpc(teruko, NPC_PREFIX + "teruko", terukoPos);
                }
            }
            if (!player.getPersistentData().getBoolean(KIYOSHI_DIALOGUE_STARTED)) {
                player.getPersistentData().putBoolean(KIYOSHI_DIALOGUE_STARTED, true);
                QuestScenarioActions.sendDelayedMessages(player, List.of(
                    net.minecraft.network.chat.Component.literal("<Kiyoshi> I found you! You're safe now."),
                    net.minecraft.network.chat.Component.literal("<Teruko> Please kind sir, help us find the exit."),
                    net.minecraft.network.chat.Component.literal("<Kiyoshi> The demons can smell our rare Marechi blood type, they want to eat us!"),
                    net.minecraft.network.chat.Component.literal("<" + player.getName().getString()
                        + "> I will go slay the demon. If a demon approaches, use the drum!")
                ), 20);
            }
        }
    }

    private static Entity findNpcNearMarker(ServerLevel level, StructureMarkerEntity marker,
                                            String questTag, ResourceLocation typeId, double radius) {
        return level.getEntities((Entity) null, marker.getBoundingBox().inflate(radius),
                entity -> entity.isAlive()
                    && (questTag.equals(entity.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG))
                        || typeId.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))))
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(marker)))
            .orElse(null);
    }

    private static void tagAndTeleportNpc(Entity entity, String tag, BlockPos pos) {
        entity.getPersistentData().putString(QuestScenarioActions.QUEST_NPC_ID_TAG, tag);
        entity.getPersistentData().putString(QuestScenarioActions.QUEST_TARGET_ID_TAG, tag);
        entity.teleportTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
    }

    public static void tickKiyoshiScene(ServerPlayer player, QuestRuntimeContext context) {
        // The documented dialogue lasts briefly before the upper-hall route opens.
    }

    public static boolean hasFinishedKiyoshiScene(ServerPlayer player, QuestRuntimeContext context) {
        return player.level().getGameTime() >= player.getPersistentData().getLong(KIYOSHI_SCENE_END);
    }

    public static BlockPos resolveKiyoshiMarker(ServerPlayer player, QuestRuntimeContext context) {
        return resolveMarker(player, "kiyoshi");
    }

    public static void startReturnToKyogai(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().putInt(TOP_PATH_INDEX, 0);
        player.getPersistentData().remove(RETURN_BUTTON_PROMPT_SENT);
        Entity kyogai = findTaggedEntity((ServerLevel) player.level(), getStoredCenter(player),
            NPC_PREFIX + "kyogai");
        if (kyogai instanceof LivingEntity living) {
            living.setInvulnerable(true);
            if (living instanceof KyogaiEntity customKyogai) {
                customKyogai.setQuestDamageProtected(true);
                customKyogai.getPersistentData().putBoolean("KnYKyogaiCombatActive", false);
            }
        }
    }

    public static void tickReturnToKyogai(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        // The party may skip the upper-hall route and return directly to
        // Kyogai's room.
        if (allQuestPlayersNearMarker(player, "room_center", 7.0D)) {
            player.getPersistentData().putInt(TOP_PATH_INDEX, TOP_PATH.length);
            return;
        }

        int index = player.getPersistentData().getInt(TOP_PATH_INDEX);
        if (index >= TOP_PATH.length) {
            return;
        }
        StructureMarkerEntity marker = findMarker(level, getStoredCenter(player),
            TOP_PATH[index]);
        if (marker == null) {
            return;
        }

        double radius = ("top_3".equals(TOP_PATH[index]) || "inosuke".equals(TOP_PATH[index]))
            ? 2.0D : 5.0D;
        if (allQuestPlayersNearMarker(player, TOP_PATH[index], radius)) {
            player.getPersistentData().putInt(TOP_PATH_INDEX, index + 1);
            if (index + 1 >= TOP_PATH.length
                && !player.getPersistentData().getBoolean(RETURN_BUTTON_PROMPT_SENT)) {
                player.getPersistentData().putBoolean(RETURN_BUTTON_PROMPT_SENT, true);
                for (ServerPlayer involved : involvedPlayers(player)) {
                    involved.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§6[Quest] §fPress the button to return to Kyogai's room."));
                }
            }
        }
    }

    public static boolean hasReturnedToKyogai(ServerPlayer player, QuestRuntimeContext context) {
        if (player.level() instanceof ServerLevel level) {
            Entity kyogai = findTaggedEntity(level, getStoredCenter(player), NPC_PREFIX + "kyogai");
            if (kyogai != null && involvedPlayers(player).stream()
                .anyMatch(participant -> participant.isAlive()
                    && participant.distanceToSqr(kyogai) <= 25.0D)) {
                return true;
            }
        }
        return allQuestPlayersNearMarker(player, "room_center", 7.0D);
    }

    public static BlockPos resolveReturnToKyogaiMarker(ServerPlayer player, QuestRuntimeContext context) {
        int index = player.getPersistentData().getInt(TOP_PATH_INDEX);
        if (index >= TOP_PATH.length) {
            return resolveMarker(player, "room_center");
        }
        return resolveMarker(player, TOP_PATH[index]);
    }

    private static void teleportPlayersToMarker(List<ServerPlayer> players, String markerId) {
        for (ServerPlayer player : players) {
            if (!(player.level() instanceof ServerLevel level)) {
                continue;
            }
            StructureMarkerEntity marker = findMarker(level, getStoredCenter(player), markerId);
            if (marker != null) {
                player.teleportTo(level, marker.getX(), marker.getY(), marker.getZ(),
                    player.getYRot(), player.getXRot());
            }
        }
    }

    public static void spawnRoomDemons(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getOrFindCenter(player, level);
        if (center == null) {
            return;
        }

        int foundMarkers = 0;
        for (int room = 0; room < ROOM_COUNT; room++) {
            StructureMarkerEntity marker = findMarker(level, center, "room_" + room);
            if (marker == null) {
                continue;
            }
            foundMarkers++;
            String roomTag = ROOM_PREFIX + room;
            if (findTaggedEntity(level, center, roomTag) != null) {
                continue;
            }

            ResourceLocation entityId = switch (room % 3) {
                case 1 -> DEMON_TONGUE;
                case 2 -> DEMON_HORNED;
                default -> DEMON;
            };
            spawnMob(level, entityId, marker.blockPosition(), roomTag, player);
        }
        if (foundMarkers == ROOM_COUNT) {
            player.getPersistentData().putBoolean(ROOMS_INITIALIZED, true);
        }
    }

    public static boolean areRoomDemonsDefeated(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos center = getStoredCenter(player);
        if (center == null || !player.getPersistentData().getBoolean(ROOMS_INITIALIZED)) {
            return false;
        }
        for (int room = 0; room < ROOM_COUNT; room++) {
            if (findTaggedEntity(level, center, ROOM_PREFIX + room) != null) {
                return false;
            }
        }
        return true;
    }

    public static void spawnKyogai(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getOrFindCenter(player, level);
        if (center == null || !allQuestPlayersNearMarker(player, "room_center", 4.0D)) {
            return;
        }
        StructureMarkerEntity marker = findMarker(level, center, "kyogai");
        if (marker == null) {
            return;
        }

        Entity existing = findTaggedEntity(level, center, NPC_PREFIX + "kyogai");
        if (existing instanceof LivingEntity living) {
            anchorKyogai(level, living, marker, findMarker(level, center, "room_center"), true);
            boolean defeatStep = "defeat_kyogai".equals(context.step().id());
            living.setInvulnerable(!defeatStep);
            if (living instanceof KyogaiEntity customKyogai) {
                customKyogai.setQuestDamageProtected(!defeatStep);
                customKyogai.getPersistentData().putBoolean("KnYKyogaiCombatActive",
                    player.getPersistentData().getBoolean(KYOGAI_COMBAT_STARTED));
            }
            if (player.getPersistentData().getLong(KYOGAI_ENCOUNTER_START) <= 0L) {
                player.getPersistentData().putLong(KYOGAI_ENCOUNTER_START, level.getGameTime());
            }
            return;
        }

        LivingEntity kyogai = spawnMob(level, KYOGAI, marker.blockPosition(),
            NPC_PREFIX + "kyogai", player);
        if (kyogai != null) {
            kyogai.setInvulnerable(true);
            if (kyogai instanceof KyogaiEntity customKyogai) {
                customKyogai.setQuestDamageProtected(true);
                customKyogai.getPersistentData().putBoolean("KnYKyogaiCombatActive", false);
            }
            anchorKyogai(level, kyogai, marker, findMarker(level, center, "room_center"), true);
            player.getPersistentData().putLong(
                KYOGAI_ENCOUNTER_START, level.getGameTime());
        }
    }

    private static void anchorKyogai(ServerLevel level, LivingEntity kyogai,
                                     StructureMarkerEntity marker,
                                     StructureMarkerEntity roomCenter,
                                     boolean faceRoomCenter) {
        if (faceRoomCenter && roomCenter != null) {
            double dx = roomCenter.getX() + 0.5D - kyogai.getX();
            double dz = roomCenter.getZ() + 0.5D - kyogai.getZ();
            float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            kyogai.setYRot(yaw);
            kyogai.yRotO = yaw;
            kyogai.setYHeadRot(yaw);
            kyogai.yHeadRotO = yaw;
            kyogai.setYBodyRot(yaw);
            kyogai.yBodyRotO = yaw;
        }
        if (kyogai.distanceToSqr(marker.getX(), marker.getY(), marker.getZ()) > 1.0D) {
            float yaw = kyogai.getYRot();
            float pitch = kyogai.getXRot();
            kyogai.teleportTo(marker.getX(), marker.getY(), marker.getZ());
            kyogai.setYRot(yaw);
            kyogai.yRotO = yaw;
            kyogai.setYHeadRot(yaw);
            kyogai.yHeadRotO = yaw;
            kyogai.setYBodyRot(yaw);
            kyogai.yBodyRotO = yaw;
        }
    }

    public static void startKyogaiEncounter(ServerPlayer player, QuestRuntimeContext context) {
        Entity existing = findTaggedEntity((ServerLevel) player.level(), getStoredCenter(player),
            NPC_PREFIX + "kyogai");
        if (existing instanceof KyogaiEntity customKyogai) {
            customKyogai.resetQuestPhaseThreshold();
        }
        spawnKyogai(player, context);
        startKyogaiDialogue(player);
    }

    public static boolean isKyogaiDefeated(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos center = getStoredCenter(player);
        if (center == null) {
            return false;
        }
        Entity kyogai = findTaggedEntity(level, center, NPC_PREFIX + "kyogai");
        if (kyogai != null) {
            return false;
        }
        removeKyogaiBossBar(player);
        return true;
    }

    public static void tickKyogaiCombat(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        enforceKyogaiRoomBounds(player, level);
        Entity entity = findTaggedEntity(level, getStoredCenter(player), NPC_PREFIX + "kyogai");
        if (!(entity instanceof Mob kyogai) || !kyogai.isAlive()) {
            removeKyogaiBossBar(player);
            return;
        }

        // Defeat Kyogai is the real boss phase. Do not inherit the first-
        // encounter/return-to-room restrictions if those flags were left on
        // the entity by an earlier quest tick.
        kyogai.setNoAi(false);
        kyogai.setInvulnerable(false);
        kyogai.setTarget(null);
        if (kyogai instanceof KyogaiEntity customKyogai) {
            customKyogai.setQuestDamageProtected(false);
            customKyogai.getPersistentData().putBoolean("KnYKyogaiCombatActive", true);
        }

        StructureMarkerEntity marker = findMarker(level, getStoredCenter(player), "kyogai");
        if (marker != null) {
            // Preserve Kyogai's current combat orientation when enforcing the
            // one-block leash.
            anchorKyogai(level, kyogai, marker, null, false);
        }
        kyogai.setPersistenceRequired();

        ServerPlayer target = involvedPlayers(player).stream()
            .filter(ServerPlayer::isAlive)
            .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(kyogai)))
            .orElse(null);
        if (target != null) {
            kyogai.setTarget(target);
        }
        updateKyogaiBossBar(player, kyogai, involvedPlayers(player));
    }

    private static void updateKyogaiBossBar(ServerPlayer source, Entity entity,
                                            List<ServerPlayer> participants) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        java.util.UUID entityId = entity.getUUID();
        ServerBossEvent bossBar = KYOGAI_BOSS_BARS.computeIfAbsent(entityId, uuid ->
            new ServerBossEvent(Component.literal("Kyogai"),
                BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
        bossBar.setProgress(Mth.clamp(
            living.getHealth() / Math.max(1.0F, living.getMaxHealth()), 0.0F, 1.0F));
        bossBar.removeAllPlayers();
        for (ServerPlayer participant : participants) {
            if (participant.isAlive() && participant.level() == source.level()) {
                bossBar.addPlayer(participant);
            }
        }
        source.getPersistentData().putLong(KYOGAI_BOSS_UUID_MOST, entityId.getMostSignificantBits());
        source.getPersistentData().putLong(KYOGAI_BOSS_UUID_LEAST, entityId.getLeastSignificantBits());
    }

    private static void removeKyogaiBossBar(ServerPlayer player) {
        if (!player.getPersistentData().contains(KYOGAI_BOSS_UUID_MOST)
            || !player.getPersistentData().contains(KYOGAI_BOSS_UUID_LEAST)) {
            return;
        }
        java.util.UUID id = new java.util.UUID(
            player.getPersistentData().getLong(KYOGAI_BOSS_UUID_MOST),
            player.getPersistentData().getLong(KYOGAI_BOSS_UUID_LEAST));
        ServerBossEvent bossBar = KYOGAI_BOSS_BARS.remove(id);
        if (bossBar != null) {
            bossBar.removeAllPlayers();
        }
        player.getPersistentData().remove(KYOGAI_BOSS_UUID_MOST);
        player.getPersistentData().remove(KYOGAI_BOSS_UUID_LEAST);
    }

    public static BlockPos resolveOutsideMarker(ServerPlayer player, QuestRuntimeContext context) {
        return resolveMarker(player, "outside");
    }

    public static BlockPos resolveRoomMarker(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        BlockPos center = getStoredCenter(player);
        if (center == null) {
            return null;
        }
        for (int room = 0; room < ROOM_COUNT; room++) {
            Entity livingDemon = findTaggedEntity(level, center, ROOM_PREFIX + room);
            if (livingDemon != null) {
                return livingDemon.blockPosition();
            }
        }
        for (int room = 0; room < ROOM_COUNT; room++) {
            StructureMarkerEntity marker = findMarker(level, center, "room_" + room);
            if (marker != null) {
                return marker.blockPosition();
            }
        }
        return center;
    }

    public static BlockPos resolveKyogaiMarker(ServerPlayer player, QuestRuntimeContext context) {
        Entity kyogai = findTaggedEntity(player.level() instanceof ServerLevel level ? level : null,
            getStoredCenter(player), NPC_PREFIX + "kyogai");
        return kyogai == null ? resolveMarker(player, "room_center") : kyogai.blockPosition();
    }

    /** Called before a stage restart so only named Tsuzumi NPCs are removed. */
    public static void cleanupForRestart(ServerPlayer player) {
        removeKyogaiBossBar(player);
        player.getPersistentData().remove(KYOGAI_ENCOUNTER_START);
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos center = getStoredCenter(player);
        if (center == null) {
            // Never fall back to findNearestMapStructure here: this method can
            // run during a stage restart on the server thread as well.
            center = findTsuzumiCandidate(level, player.blockPosition());
        }
        if (center == null) {
            return;
        }
        AABB area = new AABB(center).inflate(MARKER_RADIUS);
        for (Entity entity : level.getEntities((Entity) null, area,
                candidate -> isTsuzumiNpc(candidate))) {
            entity.discard();
        }
    }

    /** Fails and restarts the shared stage for every player at the same mansion. */
    public static boolean failForPlayer(ServerPlayer deadPlayer, String reason) {
        if (!isActive(deadPlayer)) {
            return false;
        }
        List<ServerPlayer> involved = involvedPlayers(deadPlayer);
        teleportPlayersOutside(involved);
        QuestProgressionManager.restartCurrentQuestStage(
            deadPlayer, MeditationMenuService.resolveRoleForProgression(deadPlayer));
        for (ServerPlayer player : involved) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "§cQuest Failed: §f" + (reason == null ? "A player died." : reason)
                    + " Restarting Tsuzumi Mansion."));
        }
        return true;
    }

    public static boolean isActive(ServerPlayer player) {
        return player != null
            && "cruel".equals(player.getPersistentData().getString("KnYActiveQuestGroup"))
            && player.getPersistentData().getInt("KnYQuestActiveStageIndex") == 2;
    }

    private static void spawnSupportNpcs(ServerLevel level, BlockPos center,
                                         boolean includeInosuke, boolean rescueChildren) {
        StructureMarkerEntity outside = findMarker(level, center, "outside");
        if (outside == null) {
            return;
        }
        List<ResourceLocation> ids = new ArrayList<>();
        List<String> markerIds = new ArrayList<>();
        if (includeInosuke) {
            ids.add(getInosukeTypeId());
            markerIds.add("outside");
        }
        ids.add(id(KimetsunoyaibaMultiplayer.MODID, "teruko"));
        ids.add(id(KimetsunoyaibaMultiplayer.MODID, "shoichi"));
        ids.add(id(KimetsunoyaibaMultiplayer.MODID, "kiyoshi"));
        markerIds.add("outside");
        markerIds.add("outside");
        markerIds.add(rescueChildren ? "outside" : "kiyoshi");
        List<BlockPos> reservedPositions = new ArrayList<>();
        // Never place a support NPC on the outside marker itself.
        reservedPositions.add(outside.blockPosition());
        for (int i = 0; i < ids.size(); i++) {
            String tag = NPC_PREFIX + npcName(ids.get(i));
            ResourceLocation entityId = ids.get(i);
            StructureMarkerEntity marker = findMarker(level, center, markerIds.get(i));
            Entity existing;
            if (!includeInosuke || i > 0) {
                // Children may already exist at their previous scene marker.
                // Only reuse one if it is within the requested 200-block
                // search radius of the mansion's outside marker.
                existing = marker == null
                    ? null : findNpcNearMarker(level, marker, tag, entityId, 200.0D);
            } else {
                existing = findTaggedEntity(level, center, tag);
            }
            if (includeInosuke && i == 0 && existing != null
                && !entityId.equals(ForgeRegistries.ENTITY_TYPES.getKey(existing.getType()))) {
                // Replace a previously spawned base/old Inosuke when enhanced
                // Beast Breathing is enabled (or when the setting was changed).
                existing.discard();
                existing = null;
            }
            if (existing != null) {
                boolean useMarkerLevel = "kiyoshi".equals(markerIds.get(i));
                BlockPos replacement = marker == null ? null
                    : useMarkerLevel
                        ? findSafeSpawnAtMarkerLevel(level, marker.blockPosition(), 8,
                            reservedPositions, 3.0D)
                        : findSafeSpawnNear(level, marker.blockPosition(), 8,
                            reservedPositions, 3.0D);
                if (replacement != null) {
                    tagAndTeleportNpc(existing, tag, replacement);
                }
                reservedPositions.add(existing.blockPosition());
                continue;
            }
            BlockPos pos = marker == null ? null
                : "kiyoshi".equals(markerIds.get(i))
                    ? findSafeSpawnAtMarkerLevel(level, marker.blockPosition(), 8,
                        reservedPositions, 3.0D)
                    : findSafeSpawnNear(level, marker.blockPosition(), 8,
                        reservedPositions, 3.0D);
            if (pos != null) {
                spawnMob(level, ids.get(i), pos, tag, null);
                reservedPositions.add(pos);
            }
        }
        separateChildren(level, center);
    }

    private static void separateChildren(ServerLevel level, BlockPos center) {
        Entity teruko = findTaggedEntity(level, center, NPC_PREFIX + "teruko");
        Entity shoichi = findTaggedEntity(level, center, NPC_PREFIX + "shoichi");
        if (teruko == null || shoichi == null
            || teruko.distanceToSqr(shoichi) >= 4.0D) {
            return;
        }
        BlockPos preferred = teruko.blockPosition().east(2);
        BlockPos replacement = findSafeSpawnNear(level, preferred, 4,
            List.of(teruko.blockPosition()), 2.0D);
        if (replacement != null) {
            shoichi.teleportTo(replacement.getX() + 0.5D, replacement.getY(), replacement.getZ() + 0.5D);
        }
    }

    private static BlockPos findSafeSpawnNear(ServerLevel level, BlockPos center, int radius) {
        return findSafeSpawnNear(level, center, radius, List.of(), 0.0D);
    }

    private static BlockPos findRandomSafeSpawnNear(ServerLevel level, BlockPos center, int radius) {
        if (level == null || center == null) {
            return null;
        }
        for (int attempt = 0; attempt < Math.max(40, radius * radius); attempt++) {
            int dx = level.random.nextInt(radius * 2 + 1) - radius;
            int dz = level.random.nextInt(radius * 2 + 1) - radius;
            if (dx == 0 && dz == 0) {
                continue;
            }
            if (dx * dx + dz * dz > radius * radius) {
                continue;
            }
            int x = center.getX() + dx;
            int z = center.getZ() + dz;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos candidate = new BlockPos(x, y, z);
            if (isSafeSpawnPosition(level, candidate)) {
                return candidate;
            }
        }
        return findSafeSpawnNear(level, center, radius);
    }

    private static BlockPos findSafeSpawnNear(ServerLevel level, BlockPos center, int radius,
                                               List<BlockPos> reservedPositions, double minimumDistance) {
        for (int distance = 0; distance <= radius; distance++) {
            for (int dx = -distance; dx <= distance; dx++) {
                for (int dz = -distance; dz <= distance; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) {
                        continue;
                    }
                    int x = center.getX() + dx;
                    int z = center.getZ() + dz;
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos candidate = new BlockPos(x, y, z);
                    if (isSafeSpawnPosition(level, candidate)
                        && reservedPositions.stream().noneMatch(reserved ->
                            reserved.distSqr(candidate) < minimumDistance * minimumDistance)) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    /** Finds a safe position around a structure marker without changing its Y level. */
    private static BlockPos findSafeSpawnAtMarkerLevel(ServerLevel level, BlockPos center, int radius,
                                                        List<BlockPos> reservedPositions,
                                                        double minimumDistance) {
        for (int distance = 0; distance <= radius; distance++) {
            for (int dx = -distance; dx <= distance; dx++) {
                for (int dz = -distance; dz <= distance; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) {
                        continue;
                    }
                    BlockPos candidate = new BlockPos(center.getX() + dx, center.getY(),
                        center.getZ() + dz);
                    if (isSafeSpawnPosition(level, candidate)
                        && reservedPositions.stream().noneMatch(reserved ->
                            reserved.distSqr(candidate) < minimumDistance * minimumDistance)) {
                        return candidate;
                    }
                }
            }
        }
        return null;
    }

    private static void faceNearestNearbyPlayer(ServerLevel level, BlockPos center, String npcTag) {
        Entity npc = findTaggedEntity(level, center, npcTag);
        if (npc == null) {
            return;
        }
        ServerPlayer nearest = level.players().stream()
            .filter(player -> player.distanceToSqr(npc) <= 100.0D)
            .min(Comparator.comparingDouble(player -> player.distanceToSqr(npc)))
            .orElse(null);
        if (nearest == null) {
            return;
        }
        double dx = nearest.getX() - npc.getX();
        double dz = nearest.getZ() - npc.getZ();
        float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        npc.setYRot(yaw);
        npc.yRotO = yaw;
        if (npc instanceof LivingEntity living) {
            living.setYHeadRot(yaw);
            living.yHeadRotO = yaw;
        }
    }

    private static boolean isSafeSpawnPosition(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        return level.getBlockState(pos.below()).isSolidRender(level, pos.below())
            && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
            && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
            && !level.getBlockState(pos).is(BlockTags.LEAVES)
            && !level.getBlockState(pos.above()).is(BlockTags.LEAVES)
            && !level.getBlockState(pos.above(2)).is(BlockTags.LEAVES)
            && level.getBlockState(pos).getFluidState().isEmpty()
            && level.getBlockState(pos.above()).getFluidState().isEmpty();
    }

    private static void trySpawnZenitsu(ServerPlayer player, ServerLevel level, BlockPos center) {
        if (player.getPersistentData().getBoolean(ZENITSU_MET)) {
            return;
        }

        StructureMarkerEntity outside = findMarker(level, center, "outside");
        if (outside == null) {
            return;
        }
        Entity zenitsu = findZenitsu(level, outside.blockPosition());
        if (zenitsu == null) {
            EntityType<?> type = getZenitsuType();
            if (type == null) {
                return;
            }
            BlockPos spawnPos = findRandomSafeSpawnNear(level, outside.blockPosition(), 8);
            if (spawnPos == null) {
                spawnPos = outside.blockPosition();
            }
            zenitsu = spawnMob(level, ForgeRegistries.ENTITY_TYPES.getKey(type),
                spawnPos, ZENITSU_TAG, null);
        } else {
            zenitsu.getPersistentData().putString(QuestScenarioActions.QUEST_NPC_ID_TAG, ZENITSU_TAG);
            zenitsu.getPersistentData().putString(QuestScenarioActions.QUEST_TARGET_ID_TAG, ZENITSU_TAG);
        }
        keepZenitsuStationary(zenitsu, level);
        playZenitsuCryingAnimation(zenitsu, level);
        if (!player.getPersistentData().getBoolean(ZENITSU_DIALOGUE_STARTED)
            && player.distanceToSqr(zenitsu) <= 36.0D) {
            player.getPersistentData().putBoolean(ZENITSU_DIALOGUE_STARTED, true);
            player.getPersistentData().putLong(ZENITSU_DIALOGUE_END, level.getGameTime() + 7L * 30L);
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                net.minecraft.network.chat.Component.literal("<Zenitsu> Waaaahhh..."),
                net.minecraft.network.chat.Component.literal("<Zenitsu> She rejected me!"),
                net.minecraft.network.chat.Component.literal("<Zenitsu> I went into financial dept to win her affection, but she left me for another guy!"),
                net.minecraft.network.chat.Component.literal("<Zenitsu> Jigoro-san paid my depts. But I will never be a Demon Slayer! I'm too weak!"),
                net.minecraft.network.chat.Component.literal("<Zenitsu> I hear demons in that house... I'm so scared"),
                net.minecraft.network.chat.Component.literal("<Zenitsu> The kids need my help and I'm too scared and weak!"),
                net.minecraft.network.chat.Component.literal("<" + player.getName().getString()
                    + "> It's okay, I'm here now. I'm strong and fearless, we'll save the kids together!")
            ), 30);
        }
    }

    private static ResourceLocation getZenitsuTypeId() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(MOD_ZENITSU)
            ? MOD_ZENITSU
            : BASE_ZENITSU;
    }

    /**
     * Prefer the enhanced Inosuke supplied by KimetsunoyaibaTweaks when
     * enhanced Beast Breathing is enabled. The registry check keeps the
     * quest compatible when that optional mod is not installed.
     */
    private static ResourceLocation getInosukeTypeId() {
        if (ForgeRegistries.ENTITY_TYPES.containsKey(MOD_INOSUKE)) {
            return MOD_INOSUKE;
        }
        if (EnhancedBreathingConfig.enhancedBeastBreathing
            && ForgeRegistries.ENTITY_TYPES.containsKey(ENHANCED_INOSUKE)) {
            return ENHANCED_INOSUKE;
        }
        return BASE_INOSUKE;
    }

    private static Entity findInosuke(ServerLevel level, BlockPos center, double radius) {
        ResourceLocation preferred = getInosukeTypeId();
        return level.getEntities((Entity) null, new AABB(center).inflate(radius),
                entity -> entity.isAlive()
                    && (preferred.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || BASE_INOSUKE.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || MOD_INOSUKE.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || NPC_PREFIX.concat("inosuke").equals(entity.getPersistentData()
                            .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))))
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D)))
            .orElse(null);
    }

    private static EntityType<?> getZenitsuType() {
        return ForgeRegistries.ENTITY_TYPES.getValue(getZenitsuTypeId());
    }

    private static Entity findZenitsu(ServerLevel level, BlockPos center) {
        return findZenitsu(level, center, 100.0D);
    }

    private static Entity findZenitsu(ServerLevel level, BlockPos center, double radius) {
        if (level == null || center == null) {
            return null;
        }
        ResourceLocation preferredType = getZenitsuTypeId();
        return level.getEntities((Entity) null, new AABB(center).inflate(radius),
                entity -> entity.isAlive()
                    && (preferredType.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || BASE_ZENITSU.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || LEGACY_BASE_ZENITSU.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || MOD_ZENITSU.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                        || ZENITSU_TAG.equals(entity.getPersistentData()
                            .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))
                        || LEGACY_ZENITSU_TAG.equals(entity.getPersistentData()
                            .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))))
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D)))
            .orElse(null);
    }

    private static void keepZenitsuStationary(Entity entity, ServerLevel level) {
        if (!(entity instanceof Mob mob) || !mob.isAlive()) {
            return;
        }
        mob.setNoAi(true);
        mob.setTarget(null);
        mob.setLastHurtByMob(null);
        mob.getNavigation().stop();
        mob.setDeltaMovement(0.0D, 0.0D, 0.0D);
    }

    private static void playZenitsuCryingAnimation(Entity entity, ServerLevel level) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive()
            || living.tickCount % 40 != 0) {
            return;
        }
        if (entity instanceof BreathingSlayerEntity slayer) {
            // The custom Zenitsu renderer is GeckoLib-based, so PlayerAnimator
            // animations do not reach its biped model.
            slayer.playGeckoAnimation("cry", 60);
            return;
        }
        // The custom biped animation is defined as a one-second looping
        // animation. Re-send it periodically so clients that begin tracking
        // Zenitsu later also receive it, while the JSON loop keeps it active
        // for the entire Meet Zenitsu step.
        AnimationHelper.playAnimation(living, "kimetsunoyaibamultiplayer:cry");
    }

    private static void stopZenitsuCrying(Entity entity) {
        if (entity instanceof LivingEntity living) {
            if (entity instanceof BreathingSlayerEntity slayer) {
                slayer.playGeckoAnimation("idle", 1);
            } else {
                AnimationHelper.stopAnimation(living, "kimetsunoyaibamultiplayer:cry");
            }
        }
    }

    private static String npcName(ResourceLocation id) {
        return id.getPath();
    }

    private static LivingEntity spawnMob(ServerLevel level, ResourceLocation entityId, BlockPos pos,
                                         String questTag, ServerPlayer target) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(entityId);
        if (type == null) {
            System.err.println("[Tsuzumi] Missing entity type " + entityId);
            return null;
        }
        Entity entity = type.create(level);
        if (!(entity instanceof LivingEntity living)) {
            return null;
        }
        living.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
            level.random.nextFloat() * 360.0F, 0.0F);
        if (living instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
            mob.setPersistenceRequired();
            if (target == null) {
                mob.setNoAi(true);
            } else {
                mob.setTarget(target);
            }
        }
        living.getPersistentData().putString(QuestScenarioActions.QUEST_NPC_ID_TAG, questTag);
        living.getPersistentData().putString(QuestScenarioActions.QUEST_TARGET_ID_TAG, questTag);
        if (living instanceof com.lerdorf.kimetsunoyaibamultiplayer.entities.InosukeEntity inosuke) {
            inosuke.setProgressionLevel(1);
        }
        level.addFreshEntity(living);
        return living;
    }

    private static boolean hasNearbyMob(ServerLevel level, Entity marker, double radius) {
        return !level.getEntitiesOfClass(Mob.class, marker.getBoundingBox().inflate(radius),
            mob -> mob.isAlive() && !isTsuzumiNpc(mob) && !isRoomDemon(mob)).isEmpty();
    }

    private static Entity findTaggedEntity(ServerLevel level, BlockPos center, String tag) {
        if (level == null || center == null) {
            return null;
        }
        return level.getEntities((Entity) null, new AABB(center).inflate(MARKER_RADIUS),
                entity -> entity.isAlive() && tag.equals(entity.getPersistentData()
                    .getString(QuestScenarioActions.QUEST_NPC_ID_TAG)))
            .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D))).orElse(null);
    }

    private static boolean isTsuzumiNpc(Entity entity) {
        String tag = entity.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG);
        return tag.startsWith(NPC_PREFIX);
    }

    private static boolean isEscapeSupportNpc(Entity entity) {
        String tag = entity.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG);
        return (NPC_PREFIX + "inosuke").equals(tag)
            || (NPC_PREFIX + "teruko").equals(tag)
            || (NPC_PREFIX + "shoichi").equals(tag)
            || (NPC_PREFIX + "kiyoshi").equals(tag);
    }

    private static boolean isRoomDemon(Entity entity) {
        String tag = entity.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG);
        return tag.startsWith(ROOM_PREFIX);
    }

    private static StructureMarkerEntity findMarker(ServerLevel level, BlockPos center, String markerId) {
        if (level == null || center == null) {
            return null;
        }
        return level.getEntitiesOfClass(StructureMarkerEntity.class,
                new AABB(center).inflate(MARKER_RADIUS, 256.0D, MARKER_RADIUS),
                marker -> markerId.equals(marker.getMarkerId()))
            .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D))).orElse(null);
    }

    private static BlockPos resolveMarker(ServerPlayer player, String markerId) {
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        BlockPos center = getStoredCenter(player);
        StructureMarkerEntity marker = findMarker(level, center, markerId);
        return marker == null ? center : marker.blockPosition();
    }

    private static String currentFindDemonMarker(ServerPlayer player) {
        int index = Math.min(player.getPersistentData().getInt(PATH_INDEX), FIND_DEMON_PATH.length - 1);
        return FIND_DEMON_PATH[index];
    }

    private static boolean isNearMarker(ServerPlayer player, String markerId) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        StructureMarkerEntity marker = findMarker(level, getStoredCenter(player), markerId);
        return marker != null && player.distanceToSqr(marker) <= 25.0D;
    }

    private static BlockPos getOrFindCenter(ServerPlayer player, ServerLevel level) {
        BlockPos stored = getStoredCenter(player);
        if (stored != null) {
            return stored;
        }

        String dimension = level.dimension().location().toString();
        List<BlockPos> known = KNOWN_MANSIONS.get(dimension);
        if (known != null) {
            BlockPos cached = known.stream()
                .min(Comparator.comparingDouble(pos -> pos.distSqr(player.blockPosition())))
                .orElse(null);
            if (cached != null) {
                storeCenter(player, cached);
                return cached;
            }
        }

        // Do not repeat an expensive structure scan every server tick if the
        // structure is not found immediately.
        long now = level.getGameTime();
        if (player.getPersistentData().getBoolean(CENTER_SEARCH_ATTEMPTED)
            && now < player.getPersistentData().getLong(CENTER_SEARCH_NEXT_TICK)) {
            return null;
        }
        player.getPersistentData().putBoolean(CENTER_SEARCH_ATTEMPTED, true);
        player.getPersistentData().putLong(CENTER_SEARCH_NEXT_TICK, now + 200L);

        // Resolve the deterministic random-spread candidate directly. Calling
        // findNearestMapStructure here makes the server synchronously scan and
        // generate many chunks, which can freeze the game for a long time.
        BlockPos found = findTsuzumiCandidate(level, player.blockPosition());
        if (found != null) {
            KNOWN_MANSIONS.computeIfAbsent(dimension, ignored -> new ArrayList<>()).add(found);
            storeCenter(player, found);
        }
        return found;
    }

    private static BlockPos findTsuzumiCandidate(ServerLevel level, BlockPos origin) {
        StructureSet set = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)
            .get(STRUCTURE_ID);
        if (set == null || !(set.placement() instanceof RandomSpreadStructurePlacement placement)) {
            return null;
        }

        ChunkPos nearest = TsuzumiMansionCandidates.findNearestPreferred(
            level.getChunkSource().getGenerator(),
            level.getChunkSource().randomState(),
            placement,
            level.getSeed(),
            origin);
        if (nearest == null) {
            return null;
        }
        /*
         * Do not call ServerLevel#getHeight here. If this candidate chunk has
         * not been generated yet, getHeight synchronously generates terrain
         * on the server thread and defeats the purpose of avoiding
         * findNearestMapStructure. The marker search uses a broad vertical
         * range, so the player's current Y is only a temporary anchor until
         * the candidate area is loaded.
         */
        return new BlockPos(nearest.getMiddleBlockX(), origin.getY(), nearest.getMiddleBlockZ());
    }

    private static void storeCenter(ServerPlayer player, BlockPos center) {
        player.getPersistentData().putInt(CENTER_X, center.getX());
        player.getPersistentData().putInt(CENTER_Y, center.getY());
        player.getPersistentData().putInt(CENTER_Z, center.getZ());
        player.getPersistentData().putInt(CENTER_ALGORITHM_VERSION,
            CURRENT_CENTER_ALGORITHM_VERSION);
    }

    private static BlockPos getStoredCenter(ServerPlayer player) {
        if (player == null || !player.getPersistentData().contains(CENTER_X)) {
            return null;
        }
        return new BlockPos(player.getPersistentData().getInt(CENTER_X),
            player.getPersistentData().getInt(CENTER_Y), player.getPersistentData().getInt(CENTER_Z));
    }

    public static List<ServerPlayer> involvedPlayers(ServerPlayer source) {
        List<ServerPlayer> players = new ArrayList<>();
        if (source == null || source.server == null || !(source.level() instanceof ServerLevel level)) {
            return players;
        }
        BlockPos center = getStoredCenter(source);
        for (ServerPlayer candidate : level.players()) {
            if (!isActive(candidate)) {
                continue;
            }
            BlockPos candidateCenter = getStoredCenter(candidate);
            if (candidate == source || (center != null && candidateCenter != null
                && center.distSqr(candidateCenter) <= 128.0D * 128.0D)) {
                players.add(candidate);
            }
        }
        if (!players.contains(source)) {
            players.add(source);
        }
        return players;
    }

    public static void teleportPlayersOutside(List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            teleportOutsideIfInside(player);
        }
    }

    private static void teleportOutsideIfInside(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !isInside(player)) {
            return;
        }
        BlockPos center = getStoredCenter(player);
        BlockPos outside = findMarker(level, center, "outside") == null
            ? center : findMarker(level, center, "outside").blockPosition();
        if (outside != null) {
            player.teleportTo(outside.getX() + 0.5D, outside.getY(), outside.getZ() + 0.5D);
        }
    }

    private static boolean isInside(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }
        return StructureLocationCache.getStructureAt(level, player.blockPosition())
            .map(cached -> STRUCTURE_ID.equals(cached.structureId)).orElse(false);
    }
}
