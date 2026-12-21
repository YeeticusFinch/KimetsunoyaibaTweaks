package com.lerdorf.kimetsunoyaibamultiplayer.quest;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.EnhancedMountBiomeSource;
import com.lerdorf.kimetsunoyaibamultiplayer.biome.NatagumoPeakSavedData;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.GeckolibCrowEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.InosukeEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.DemonSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.StructureMarkerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.AnimationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.PuppetryHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.effects.ModEffects;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

/** Runtime behavior for the opening of the Cruel quest line's Natagumo stage. */
public final class MountNatagumoScenario {
    public static final ResourceLocation WISTERIA_HOUSE = ResourceLocation.fromNamespaceAndPath(
        KimetsunoyaibaMultiplayer.MODID, "wisteria_house");

    private static final ResourceLocation TANJIRO =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "tanjiro");
    private static final ResourceLocation INOSUKE =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "inosuke");
    private static final ResourceLocation ZENITSU =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "zenitsu");
    private static final ResourceLocation BASE_ZENITSU =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "zenitsu");
    private static final ResourceLocation BASE_INOSUKE =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "inosuke");
    private static final ResourceLocation MURATA =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "murata");
    private static final ResourceLocation GECKOLIB_CROW =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "geckolib_crow");
    private static final String TANJIRO_TAG = "KnYNatagumoTanjiro";
    private static final String INOSUKE_TAG = "KnYNatagumoInosuke";
    private static final String DIALOGUE_STARTED = "KnYNatagumoOpeningDialogueStarted";
    private static final String DIALOGUE_END = "KnYNatagumoOpeningDialogueEnd";
    private static final String HOUSE_X = "KnYNatagumoWisteriaHouseX";
    private static final String HOUSE_Y = "KnYNatagumoWisteriaHouseY";
    private static final String HOUSE_Z = "KnYNatagumoWisteriaHouseZ";
    private static final String CROW_STARTED = "KnYNatagumoOpeningCrowStarted";
    private static final String CROW_START_TICK = "KnYNatagumoOpeningCrowStartTick";
    private static final String CROW_ARRIVED = "KnYNatagumoOpeningCrowArrived";
    private static final String REMAINDER_SENT = "KnYNatagumoOpeningRemainderSent";
    private static final String CLEANUP_TICK = "KnYNatagumoOpeningCleanupTick";
    private static final String CLEANUP_DONE = "KnYNatagumoOpeningCleanupDone";
    private static final String CROW_UUID = "KnYNatagumoOpeningCrowUuid";
    private static final String FIRST_DIALOGUE_END = "KnYNatagumoOpeningFirstDialogueEnd";
    private static final String CROW_CAW_SENT = "KnYNatagumoOpeningCrowCawSent";
    private static final String CROW_NEXT_DIALOGUE = "KnYNatagumoOpeningCrowNextDialogue";
    private static final String MURATA_TAG = "KnYNatagumoMurata";
    private static final String MURATA_DIALOGUE_STARTED = "KnYNatagumoMurataDialogueStarted";
    private static final String MURATA_DIALOGUE_END = "KnYNatagumoMurataDialogueEnd";
    private static final String MURATA_PROTECTED = "KnYNatagumoMurataProtected";
    private static final String HEADLESS_BOSS_TAG = "KnYNatagumoHeadlessPuppet";
    private static final String HEADLESS_BOSS_SPAWNED = "KnYNatagumoHeadlessBossSpawned";
    private static final String HEADLESS_BOSS_DEFEATED = "KnYNatagumoHeadlessBossDefeated";
    private static final String LAST_ALLOWED_X = "KnYNatagumoLastAllowedX";
    private static final String LAST_ALLOWED_Y = "KnYNatagumoLastAllowedY";
    private static final String LAST_ALLOWED_Z = "KnYNatagumoLastAllowedZ";
    private static final String REGION_LOCK_MESSAGE_TICK = "KnYNatagumoRegionLockMessageTick";
    private static final String NATAGUMO_DAY_PAUSED = "KnYNatagumoDayPaused";
    private static final String ACTIVE_BOSS_UUID = "KnYNatagumoActiveBossUuid";
    private static final Map<UUID, ServerBossEvent> HEADLESS_BOSS_BARS = new HashMap<>();
    private static final Map<UUID, ServerBossEvent> MOTHER_BOSS_BARS = new HashMap<>();
    private static final Map<UUID, ServerBossEvent> MINION_BOSS_BARS = new HashMap<>();
    private static final Map<UUID, ServerBossEvent> RUI_BOSS_BARS = new HashMap<>();
    private static int nextRescueBedIndex;
    private static final ResourceLocation DEMON_SLAYER =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "demon_slayer");
    private static final ResourceLocation HEADLESS_DEMON =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "demon_8");
    private static final String UNOWNED_PUPPET_TAG = "KnYNatagumoUnownedPuppet";
    private static final ResourceLocation MOTHER =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "mother");
    private static final String MOTHER_TAG = "KnYNatagumoMother";
    private static final String MOTHER_SPAWNED = "KnYNatagumoMotherSpawned";
    private static final String MOTHER_DEFEATED = "KnYNatagumoMotherDefeated";
    private static final String MOTHER_LAST_PUPPET_TICK = "KnYNatagumoMotherLastPuppetTick";
    private static final String MINION_GATE_OPEN = "KnYNatagumoBossMinionGateOpen";
    private static final String BROTHER_SPAWNED = "KnYNatagumoBrotherSpawned";
    private static final String SISTER_SPAWNED = "KnYNatagumoSisterSpawned";
    private static final String FATHER_SPAWNED = "KnYNatagumoFatherSpawned";
    private static final String BROTHER_DEFEATED = "KnYNatagumoBrotherDefeated";
    private static final String SISTER_DEFEATED = "KnYNatagumoSisterDefeated";
    private static final String FATHER_DEFEATED = "KnYNatagumoFatherDefeated";
    private static final ResourceLocation RUI_BROTHER =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "rui_brother");
    private static final ResourceLocation HOUSE_RUI_BROTHER =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "house_rui_brother");
    private static final ResourceLocation RUI_SISTER =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "rui_sister");
    private static final ResourceLocation RUI_FATHER =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "rui_father");
    private static final ResourceLocation RUI =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "rui");
    private static final String RUI_TAG = "KnYNatagumoRuiBoss";
    private static final String RUI_SPAWNED = "KnYNatagumoRuiSpawned";
    private static final String RUI_DIALOGUE_STARTED = "KnYNatagumoRuiDialogueStarted";
    private static final String RUI_DIALOGUE_END = "KnYNatagumoRuiDialogueEnd";
    private static final String RUI_PROTECTED = "KnYNatagumoRuiProtected";
    private static final String RUI_DEFEATED = "KnYNatagumoRuiDefeated";
    private static final String RUI_PLAYER_DEFEATED = "KnYNatagumoRuiPlayerDefeated";
    private static final String RUI_RESCUE_PENDING = "KnYNatagumoRuiRescuePending";
    private static final String RUI_RESCUE_END_TICK = "KnYNatagumoRuiRescueEndTick";
    private static final String RUI_RESCUE_BED_INDEX = "KnYNatagumoRuiRescueBedIndex";
    private static final String RUI_OUTCOME_DIALOGUE_SENT = "KnYNatagumoRuiOutcomeDialogueSent";
    private static final String RUI_OUTCOME_DIALOGUE_END_TICK = "KnYNatagumoRuiOutcomeDialogueEndTick";
    private static final String RUI_RESCUE_SHINOBU_UUID = "KnYNatagumoRescueShinobuUuid";
    private static final String RUI_HEADQUARTERS_SEQUENCE_STARTED =
        "KnYNatagumoRuiHeadquartersSequenceStarted";
    private static final String RUI_HEADQUARTERS_TELEPORT_TICK =
        "KnYNatagumoRuiHeadquartersTeleportTick";
    private static final String RUI_HEADQUARTERS_DIALOGUE_END_TICK =
        "KnYNatagumoRuiHeadquartersDialogueEndTick";
    private static final String RUI_HEADQUARTERS_UBUYASHIKI_TAG =
        "KnYNatagumoRuiHeadquartersUbuyashiki";
    public static final String SLAYER_KILL_COUNT = "KnYNatagumoDemonSlayerKillCount";
    public static final String TANJIRO_NEZUKO_BOX = "KnYNatagumoTanjiroNezukoBox";

    private MountNatagumoScenario() {
    }

    public static void startOpening(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        player.getPersistentData().remove(DIALOGUE_STARTED);
        player.getPersistentData().remove(DIALOGUE_END);
        player.getPersistentData().remove(CROW_STARTED);
        player.getPersistentData().remove(CROW_START_TICK);
        player.getPersistentData().remove(CROW_ARRIVED);
        player.getPersistentData().remove(REMAINDER_SENT);
        player.getPersistentData().remove(CLEANUP_TICK);
        player.getPersistentData().remove(CLEANUP_DONE);
        player.getPersistentData().remove(CROW_UUID);
        player.getPersistentData().remove(FIRST_DIALOGUE_END);
        player.getPersistentData().remove(CROW_CAW_SENT);
        player.getPersistentData().remove(CROW_NEXT_DIALOGUE);
        player.getPersistentData().putInt(SLAYER_KILL_COUNT, 0);
        BlockPos house = QuestScenarioActions.findNearestStructure(level, player.blockPosition(), WISTERIA_HOUSE);
        if (house == null) {
            return;
        }
        player.getPersistentData().putInt(HOUSE_X, house.getX());
        player.getPersistentData().putInt(HOUSE_Y, house.getY());
        player.getPersistentData().putInt(HOUSE_Z, house.getZ());
        ensureOpeningEntities(player, level, house);
        player.sendSystemMessage(Component.literal("§6Mission No.4 - Mount Natagumo: §fMeet Tanjiro at the Wisteria House."));
    }

    public static void tickOpening(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos house = getHouse(player);
        if (house == null) {
            house = QuestScenarioActions.findNearestStructure(level, player.blockPosition(), WISTERIA_HOUSE);
            if (house == null) {
                return;
            }
            player.getPersistentData().putInt(HOUSE_X, house.getX());
            player.getPersistentData().putInt(HOUSE_Y, house.getY());
            player.getPersistentData().putInt(HOUSE_Z, house.getZ());
        }
        Entity tanjiro = player.getPersistentData().contains(CLEANUP_TICK)
            ? findEntity(level, house, TANJIRO, TANJIRO_TAG, 512.0D)
            : ensureOpeningEntities(player, level, house);
        StructureMarkerEntity path = findMarker(level, house, "path");
        if (tanjiro != null && path != null && !player.getPersistentData().getBoolean(DIALOGUE_STARTED)
            && player.distanceToSqr(path) <= 25.0D) {
            player.getPersistentData().putBoolean(DIALOGUE_STARTED, true);
            player.getPersistentData().putLong(CROW_START_TICK, level.getGameTime() + 80L);
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                Component.literal("§6[Tanjiro] §fI came here to rest and recover from my battles."),
                Component.literal("§6[Tanjiro] §fI am chasing a dangerous demon who goes by the name \"Mukago\"."),
                Component.literal("§6[Inosuke] §fThen I shall come with you, Kampachiro!")
            ), 80);
            player.getPersistentData().putLong(FIRST_DIALOGUE_END, level.getGameTime() + 160L);
        }
        if (!player.getPersistentData().getBoolean(CROW_STARTED)
            && player.getPersistentData().getLong(CROW_START_TICK) > 0L
            && level.getGameTime() >= player.getPersistentData().getLong(CROW_START_TICK)) {
            startDisplayCrow(level, house, player);
        }
        tickDisplayCrow(level, player);
        if (!player.getPersistentData().contains(CLEANUP_TICK)) {
            lookAtNearestPlayer(level, house, TANJIRO, TANJIRO_TAG);
            lookAtNearestPlayer(level, house, INOSUKE, INOSUKE_TAG);
            lookAtNearestPlayer(level, house, ZENITSU, "KnYNatagumoZenitsu");
        }
        long firstDialogueEnd = player.getPersistentData().getLong(FIRST_DIALOGUE_END);
        if (player.getPersistentData().getBoolean(CROW_ARRIVED)
            && !player.getPersistentData().getBoolean(CROW_CAW_SENT)
            && level.getGameTime() >= firstDialogueEnd) {
            player.getPersistentData().putBoolean(CROW_CAW_SENT, true);
            player.getPersistentData().putLong(CROW_NEXT_DIALOGUE, level.getGameTime() + 120L);
            player.sendSystemMessage(Component.literal("§6[Kasugai Crow] §fCAWWWW!"));
            level.playSound(null, player.blockPosition(), ModSounds.CROW1.get(), net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        if (player.getPersistentData().getBoolean(CROW_CAW_SENT)
            && !player.getPersistentData().getBoolean(REMAINDER_SENT)
            && level.getGameTime() >= player.getPersistentData().getLong(CROW_NEXT_DIALOGUE)) {
            player.getPersistentData().putBoolean(REMAINDER_SENT, true);
            String name = player.getName().getString();
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                Component.literal("§6[Zenitsu] §fA Kasugai Crow!"),
                Component.literal("§6[Inosuke] §fLet's eat it!"),
                Component.literal("§6[Kasugai Crow] §fCAWWWW! There's trouble on Mount Natagumo!"),
                Component.literal("§6[Tanjiro] §f" + name + ", you shall go to Mount Natagumo in the meantime.")
            ), 80);
            player.getPersistentData().putLong(DIALOGUE_END, level.getGameTime() + 240L);
        }
        if (player.getPersistentData().getBoolean(REMAINDER_SENT)
            && level.getGameTime() >= player.getPersistentData().getLong(DIALOGUE_END)
            && !player.getPersistentData().contains(CLEANUP_TICK)) {
            player.getPersistentData().putLong(CLEANUP_TICK, level.getGameTime());
        }
        tickCleanup(level, player, house);
    }

    public static boolean hasFinishedOpening(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(REMAINDER_SENT)
            && player.getPersistentData().getBoolean(CLEANUP_DONE)
            && player.level().getGameTime() >= player.getPersistentData().getLong(DIALOGUE_END);
    }

    public static BlockPos resolveTanjiro(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        BlockPos house = getHouse(player);
        if (house == null) {
            house = QuestScenarioActions.findNearestStructure(level, player.blockPosition(), WISTERIA_HOUSE);
        }
        if (house == null) {
            return null;
        }
        Entity tanjiro = findEntity(level, house, TANJIRO, TANJIRO_TAG, 128.0D);
        return tanjiro == null ? house : tanjiro.blockPosition();
    }

    public static BlockPos resolveNatagumo(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel overworld = player.server.overworld();
        NatagumoPeakSavedData.Peak peak = nearestPeak(overworld, player);
        if (peak == null) {
            return null;
        }
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(overworld.getSeed(), peak.x(), peak.z());
        if (region == null) {
            return new BlockPos(peak.x(), peak.y(), peak.z());
        }

        double dx = player.getX() - peak.x();
        double dz = player.getZ() - peak.z();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.001D) {
            dx = 1.0D;
            dz = 0.0D;
            distance = 1.0D;
        }
        double edgeX = peak.x() + dx / distance * region.radius();
        double edgeZ = peak.z() + dz / distance * region.radius();
        int x = (int) Math.round(edgeX);
        int z = (int) Math.round(edgeZ);
        int y = overworld.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        return new BlockPos(x, y, z);
    }

    public static boolean hasReachedNatagumo(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel overworld = player.server.overworld();
        NatagumoPeakSavedData.Peak peak = nearestPeak(overworld, player);
        if (peak == null) {
            return false;
        }
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(overworld.getSeed(), peak.x(), peak.z());
        if (region == null) {
            return false;
        }
        double dx = player.getX() - region.centerX();
        double dz = player.getZ() - region.centerZ();
        return dx * dx + dz * dz <= (region.radius() + 20.0D) * (region.radius() + 20.0D);
    }

    public static void startMurata(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().remove(MURATA_DIALOGUE_STARTED);
        player.getPersistentData().remove(MURATA_DIALOGUE_END);
    }

    public static void tickMurata(ServerPlayer player, QuestRuntimeContext context) {
        if (!hasReachedNatagumo(player, context)) {
            return;
        }
        Entity murata = ensureMurata(player);
        if (murata == null) {
            return;
        }
        if (murata instanceof Mob mob) {
            mob.setNoAi(true);
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        }
        lookAtNearestPlayer(player.serverLevel(), player.blockPosition(), MURATA, MURATA_TAG);
        if (!player.getPersistentData().getBoolean(MURATA_DIALOGUE_STARTED)
            && player.distanceToSqr(murata) <= 100.0D) {
            player.getPersistentData().putBoolean(MURATA_DIALOGUE_STARTED, true);
            player.getPersistentData().putLong(MURATA_DIALOGUE_END,
                player.level().getGameTime() + 8L * 20L);
            String name = player.getName().getString();
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                Component.literal("§6[Murata] §fYou're the backup I called for? I asked for at least 3 Hashiras!"),
                Component.literal("§6[" + name + "] §fWhat is going on?"),
                Component.literal("§6[Murata] §fThis mountain is a NIGHTMARE!"),
                Component.literal("§6[Murata] §fMy squad were all strung up onto webs like puppets, they are killing eachother!"),
                Component.literal("§6[" + name + "] §fSo? Just use Galaxy Breathing"),
                Component.literal("§6[Murata] §f..."),
                Component.literal("§6[Murata] §fMy friends are dying... now is not the time for memes..."),
                Component.literal("§6[Murata] §fThe demon slayers will attack you, but please don't kill them. Don't kill my friends!")
            ), 20);
        }
    }

    public static boolean hasFinishedMurata(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(MURATA_DIALOGUE_STARTED)
            && player.level().getGameTime() >= player.getPersistentData().getLong(MURATA_DIALOGUE_END);
    }

    public static void finishMurata(ServerPlayer player, QuestRuntimeContext context) {
        Entity murata = findEntity(player.serverLevel(), player.blockPosition(), MURATA, MURATA_TAG, 256.0D);
        if (murata != null) {
            murata.getPersistentData().putBoolean(MURATA_PROTECTED, false);
            if (murata instanceof Mob mob) {
                mob.setNoAi(false);
                mob.getNavigation().stop();
            }
        }
    }

    public static BlockPos resolveMurata(ServerPlayer player, QuestRuntimeContext context) {
        if (!hasReachedNatagumo(player, context)) {
            return resolveNatagumo(player, context);
        }
        Entity murata = findEntity(player.serverLevel(), player.blockPosition(), MURATA, MURATA_TAG, 256.0D);
        return murata == null ? null : murata.blockPosition();
    }

    public static boolean isProtectedMurata(LivingEntity entity) {
        return entity.getPersistentData().getBoolean(MURATA_PROTECTED);
    }

    public static BlockPos resolveHeadlessPuppetRing(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel overworld = player.server.overworld();
        NatagumoPeakSavedData.Peak peak = nearestPeak(overworld, player);
        if (peak == null) {
            return null;
        }
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(overworld.getSeed(), peak.x(), peak.z());
        if (region == null) {
            return null;
        }
        double dx = player.getX() - region.centerX();
        double dz = player.getZ() - region.centerZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.001D) {
            dx = 1.0D;
            dz = 0.0D;
            distance = 1.0D;
        }
        double inner = region.radius() * 0.6D;
        double outer = region.radius() * 0.8D;
        double targetDistance = Math.max(inner, Math.min(outer, distance));
        int x = (int) Math.round(region.centerX() + dx / distance * targetDistance);
        int z = (int) Math.round(region.centerZ() + dz / distance * targetDistance);
        return new BlockPos(x, overworld.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
    }

    public static boolean hasReachedHeadlessPuppetRing(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos target = resolveHeadlessPuppetRing(player, context);
        return target != null && player.blockPosition().distSqr(target) <= 20.0D * 20.0D;
    }

    public static void startHeadlessPuppetEncounter(ServerPlayer player, QuestRuntimeContext context) {
        removeActiveBossBar(player);
        player.getPersistentData().remove(HEADLESS_BOSS_DEFEATED);
        player.getPersistentData().remove(HEADLESS_BOSS_SPAWNED);
        player.getPersistentData().remove(LAST_ALLOWED_X);
        player.getPersistentData().remove(LAST_ALLOWED_Y);
        player.getPersistentData().remove(LAST_ALLOWED_Z);
        // Remove leftovers from an interrupted/restarted encounter so the
        // ring can never accumulate multiple headless bosses.
        player.serverLevel().getEntities((Entity) null,
            new AABB(player.blockPosition()).inflate(512.0D),
            entity -> HEADLESS_BOSS_TAG.equals(entity.getPersistentData()
                .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))
                || "KnYNatagumoPuppetSlayer".equals(entity.getPersistentData()
                .getString(QuestScenarioActions.QUEST_NPC_ID_TAG)))
            .forEach(Entity::discard);
    }

    public static void tickHeadlessPuppetEncounter(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel level = player.serverLevel();
        if (pauseNatagumoForDay(player, level)) {
            return;
        }
        removeMothersOutsideMotherRing(level, player.blockPosition());
        Entity boss = findEntity(level, player.blockPosition(), HEADLESS_DEMON, HEADLESS_BOSS_TAG, 512.0D);
        if (boss == null && !player.getPersistentData().getBoolean(HEADLESS_BOSS_SPAWNED)
            && hasReachedHeadlessPuppetRing(player, context)) {
            boss = spawnHeadlessBoss(player);
            if (boss != null) {
                spawnPuppetSlayers(player, (LivingEntity) boss);
            }
        }
        if (boss instanceof LivingEntity living && living.isAlive()) {
            if (living.tickCount % 40 == 0) {
                AnimationHelper.playAnimation(living, "kimetsunoyaibamultiplayer:headless");
            }
            ServerBossEvent bar = HEADLESS_BOSS_BARS.computeIfAbsent(living.getUUID(),
                ignored -> new ServerBossEvent(Component.literal("Headless Puppet"),
                    BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
            player.getPersistentData().putUUID(ACTIVE_BOSS_UUID, living.getUUID());
            bar.setProgress(Math.max(0.0F, living.getHealth() / living.getMaxHealth()));
            bar.addPlayer(player);
            if (living instanceof Mob mob) {
                mob.setTarget(player);
            }
        } else if (player.getPersistentData().getBoolean(HEADLESS_BOSS_SPAWNED)) {
            removeActiveBossBar(player);
            player.getPersistentData().putBoolean(HEADLESS_BOSS_DEFEATED, true);
        }
    }

    public static boolean hasDefeatedHeadlessPuppet(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(HEADLESS_BOSS_DEFEATED);
    }

    public static void startMotherEncounter(ServerPlayer player, QuestRuntimeContext context) {
        removeActiveBossBar(player);
        player.getPersistentData().remove(MOTHER_SPAWNED);
        player.getPersistentData().remove(MOTHER_DEFEATED);
        player.getPersistentData().remove(MOTHER_LAST_PUPPET_TICK);
        player.getPersistentData().remove(LAST_ALLOWED_X);
        player.getPersistentData().remove(LAST_ALLOWED_Y);
        player.getPersistentData().remove(LAST_ALLOWED_Z);
    }

    public static void tickMotherEncounter(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel level = player.serverLevel();
        if (pauseNatagumoForDay(player, level)) {
            return;
        }
        Entity mother = findEntity(level, player.blockPosition(), MOTHER, MOTHER_TAG, 512.0D);
        if (mother == null && !player.getPersistentData().getBoolean(MOTHER_SPAWNED)
            && hasReachedMotherRing(player, context)) {
            mother = spawnMother(player);
            if (mother instanceof LivingEntity living) {
                spawnMotherPuppets(player, living, 6);
                player.getPersistentData().putLong(MOTHER_LAST_PUPPET_TICK, level.getGameTime());
            }
        }
        if (mother instanceof LivingEntity living && living.isAlive()) {
            ServerBossEvent bar = MOTHER_BOSS_BARS.computeIfAbsent(living.getUUID(),
                ignored -> new ServerBossEvent(Component.literal("Spider Demon Mother"),
                    BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS));
            player.getPersistentData().putUUID(ACTIVE_BOSS_UUID, living.getUUID());
            bar.setProgress(Math.max(0.0F, living.getHealth() / living.getMaxHealth()));
            bar.addPlayer(player);
            if (living instanceof Mob mob) {
                mob.setTarget(player);
            }
            long now = level.getGameTime();
            if (now - player.getPersistentData().getLong(MOTHER_LAST_PUPPET_TICK) >= 200L) {
                long alivePuppets = level.getEntities((Entity) null,
                    new AABB(player.blockPosition()).inflate(96.0D),
                    entity -> entity.isAlive()
                        && "KnYNatagumoMotherPuppet".equals(entity.getPersistentData()
                            .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))).size();
                if (alivePuppets < 12L) {
                    spawnMotherPuppets(player, living, 1);
                }
                player.getPersistentData().putLong(MOTHER_LAST_PUPPET_TICK, now);
            }
        } else if (player.getPersistentData().getBoolean(MOTHER_SPAWNED)) {
            removeActiveBossBar(player);
            removeNatagumoPuppetSlayers(level, player.blockPosition());
            player.getPersistentData().putBoolean(MOTHER_DEFEATED, true);
        }
    }

    public static boolean hasDefeatedMother(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(MOTHER_DEFEATED);
    }

    public static void startBossMinionPath(ServerPlayer player, QuestRuntimeContext context) {
        removeActiveBossBar(player);
        removeDuplicateNatagumoBrothers(player);
        removeStrayNatagumoBosses(player.serverLevel(), player.blockPosition());
        player.getPersistentData().remove(MINION_GATE_OPEN);
        player.getPersistentData().remove(BROTHER_SPAWNED);
        player.getPersistentData().remove(SISTER_SPAWNED);
        player.getPersistentData().remove(FATHER_SPAWNED);
        player.getPersistentData().remove(BROTHER_DEFEATED);
        player.getPersistentData().remove(SISTER_DEFEATED);
        player.getPersistentData().remove(FATHER_DEFEATED);
        player.getPersistentData().remove(LAST_ALLOWED_X);
        player.getPersistentData().remove(LAST_ALLOWED_Y);
        player.getPersistentData().remove(LAST_ALLOWED_Z);
    }

    public static void tickBossMinionPath(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel level = player.serverLevel();
        if (pauseNatagumoForDay(player, level)) {
            return;
        }
        String regionName = currentNatagumoRegion(player);
        ResourceLocation bossId = null;
        String bossTag = null;
        String spawnedKey = null;
        String defeatedKey = null;
        if ("Boss Minions Ring - Brother Region".equals(regionName)) {
            bossId = RUI_BROTHER;
            bossTag = "KnYNatagumoRuiBrother";
            spawnedKey = BROTHER_SPAWNED;
            defeatedKey = BROTHER_DEFEATED;
        } else if ("Boss Minions Ring - Sister Region".equals(regionName)) {
            bossId = RUI_SISTER;
            bossTag = "KnYNatagumoRuiSister";
            spawnedKey = SISTER_SPAWNED;
            defeatedKey = SISTER_DEFEATED;
        } else if ("Boss Minions Ring - Father Region".equals(regionName)) {
            bossId = RUI_FATHER;
            bossTag = "KnYNatagumoRuiFather";
            spawnedKey = FATHER_SPAWNED;
            defeatedKey = FATHER_DEFEATED;
        }

        Entity existingBoss = bossId == null ? null
            : findEntity(level, player.blockPosition(), bossId, bossTag, 512.0D);
        if (bossId != null) {
            existingBoss = removeStrayNatagumoBoss(level, player.blockPosition(),
                bossId.getPath(), bossTag, existingBoss);
        }

        if (bossId != null && existingBoss == null
            && !player.getPersistentData().getBoolean(spawnedKey)) {
            BlockPos bossPos = null;
            if (RUI_BROTHER.equals(bossId)) {
                // The Brother encounter belongs to the generated house, not a
                // random point in the surrounding mountain.
                bossPos = QuestScenarioActions.findNearestStructure(
                    level, player.blockPosition(), HOUSE_RUI_BROTHER, 256);
                if (bossPos == null) {
                    return;
                }
            } else {
                bossPos = findLandNear(level, player.blockPosition(), 30);
            }
            Entity boss = spawn(level, bossId,
                bossPos == null ? player.blockPosition() : bossPos, bossTag);
            if (boss instanceof LivingEntity living) {
                if (living instanceof Mob mob) {
                    mob.setNoAi(false);
                    mob.setTarget(player);
                }
                living.setCustomName(Component.literal(bossName(bossId)));
                living.setCustomNameVisible(true);
                player.getPersistentData().putBoolean(spawnedKey, true);
                existingBoss = boss;
            }
        }

        if (bossId != null) {
            Entity boss = existingBoss != null ? existingBoss
                : findEntity(level, player.blockPosition(), bossId, bossTag, 512.0D);
            if (boss instanceof LivingEntity living && living.isAlive()) {
                ResourceLocation activeBossId = bossId;
                ServerBossEvent bar = MINION_BOSS_BARS.computeIfAbsent(living.getUUID(),
                    ignored -> new ServerBossEvent(Component.literal(bossName(activeBossId)),
                        BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
                player.getPersistentData().putUUID(ACTIVE_BOSS_UUID, living.getUUID());
                bar.setProgress(Math.max(0.0F, living.getHealth() / living.getMaxHealth()));
                bar.addPlayer(player);
                if (living instanceof Mob mob) {
                    mob.setTarget(player);
                }
            } else if (player.getPersistentData().getBoolean(spawnedKey)) {
                removeActiveBossBar(player);
                player.getPersistentData().putBoolean(defeatedKey, true);
            }
        }

        if (player.getPersistentData().getBoolean(BROTHER_DEFEATED)
            || player.getPersistentData().getBoolean(SISTER_DEFEATED)
            || player.getPersistentData().getBoolean(FATHER_DEFEATED)) {
            player.getPersistentData().putBoolean(MINION_GATE_OPEN, true);
        }
    }

    public static boolean hasDefeatedBossMinion(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(MINION_GATE_OPEN);
    }

    public static void startRuiSummitEncounter(ServerPlayer player, QuestRuntimeContext context) {
        // The previous minion encounter may have attached its bar to several
        // quest players. Clearing only this player's ACTIVE_BOSS_UUID leaves
        // the Father/Brother/Daughter bar visible for everyone else.
        clearAllNatagumoBossBars();
        player.getPersistentData().remove(RUI_SPAWNED);
        player.getPersistentData().remove(RUI_DIALOGUE_STARTED);
        player.getPersistentData().remove(RUI_DIALOGUE_END);
        player.getPersistentData().remove(RUI_PROTECTED);
        player.getPersistentData().remove(RUI_DEFEATED);
        player.getPersistentData().remove(RUI_PLAYER_DEFEATED);
        player.getPersistentData().remove(RUI_RESCUE_PENDING);
        player.getPersistentData().remove(RUI_RESCUE_END_TICK);
        player.getPersistentData().remove(RUI_RESCUE_BED_INDEX);
        player.getPersistentData().remove(RUI_OUTCOME_DIALOGUE_SENT);
        player.getPersistentData().remove(RUI_OUTCOME_DIALOGUE_END_TICK);
        player.getPersistentData().remove(RUI_RESCUE_SHINOBU_UUID);
        player.getPersistentData().remove(RUI_HEADQUARTERS_SEQUENCE_STARTED);
        player.getPersistentData().remove(RUI_HEADQUARTERS_TELEPORT_TICK);
        player.getPersistentData().remove(RUI_HEADQUARTERS_DIALOGUE_END_TICK);
    }

    public static void tickRuiSummitEncounter(ServerPlayer player, QuestRuntimeContext context) {
        ServerLevel level = player.serverLevel();
        if (pauseNatagumoForDay(player, level)) {
            return;
        }
        Entity rui = findEntity(level, player.blockPosition(), RUI, RUI_TAG, 512.0D);
        if (rui == null && !player.getPersistentData().getBoolean(RUI_SPAWNED)
            && hasReachedSummit(player)) {
            rui = spawnRui(player);
        }
        if (!(rui instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (living instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setTarget(null);
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        }
        lookAtNearestPlayer(level, player.blockPosition(), RUI, RUI_TAG);
        if (!player.getPersistentData().getBoolean(RUI_DIALOGUE_STARTED)) {
            player.getPersistentData().putBoolean(RUI_DIALOGUE_STARTED, true);
            player.getPersistentData().putLong(RUI_DIALOGUE_END, level.getGameTime() + 60L);
            String name = player.getName().getString();
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                Component.literal("§c[Rui] §fYou killed my family"),
                Component.literal("§6[" + name + "] §fThey deserved it..."),
                Component.literal("§c[Rui] §fI sentence you with extinction!")
            ), 20);
        }
    }

    public static boolean hasFinishedRuiSummitDialogue(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(RUI_DIALOGUE_STARTED)
            && player.level().getGameTime() >= player.getPersistentData().getLong(RUI_DIALOGUE_END);
    }

    public static void releaseRui(ServerPlayer player, QuestRuntimeContext context) {
        Entity rui = findEntity(player.serverLevel(), player.blockPosition(), RUI, RUI_TAG, 512.0D);
        if (rui != null) {
            rui.getPersistentData().putBoolean(RUI_PROTECTED, false);
            if (rui instanceof Mob mob) {
                mob.setNoAi(false);
                mob.setTarget(player);
            }
        }
    }

    public static void tickRuiFight(ServerPlayer player, QuestRuntimeContext context) {
        if (pauseNatagumoForDay(player, player.serverLevel())) {
            return;
        }
        tickRescueShinobuDialogue(player);
        if (player.getPersistentData().getBoolean(RUI_RESCUE_PENDING)) {
            if (player.serverLevel().getGameTime()
                    >= player.getPersistentData().getLong(RUI_RESCUE_END_TICK)) {
                completeRuiPlayerRescue(player);
            }
            return;
        }
        Entity rui = findEntity(player.serverLevel(), player.blockPosition(), RUI, RUI_TAG, 512.0D);
        if (rui instanceof LivingEntity living && living.isAlive()) {
            if (living instanceof Mob mob) {
                mob.setNoAi(false);
                mob.setTarget(player);
            }
            ServerBossEvent bar = RUI_BOSS_BARS.computeIfAbsent(living.getUUID(),
                ignored -> new ServerBossEvent(Component.literal("Rui"),
                    BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
            player.getPersistentData().putUUID(ACTIVE_BOSS_UUID, living.getUUID());
            bar.setProgress(Math.max(0.0F, living.getHealth() / living.getMaxHealth()));
            bar.addPlayer(player);
        } else if (player.getPersistentData().getBoolean(RUI_SPAWNED)) {
            removeActiveBossBar(player);
            player.getPersistentData().putBoolean(RUI_DEFEATED, true);
        }
    }

    public static boolean hasDefeatedRui(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean(RUI_DEFEATED)
            || player.getPersistentData().getBoolean(RUI_PLAYER_DEFEATED);
    }

    public static boolean hasFinishedRuiOutcome(ServerPlayer player, QuestRuntimeContext context) {
        if (!hasDefeatedRui(player, context)) {
            return false;
        }

        if (!player.getPersistentData().getBoolean(RUI_OUTCOME_DIALOGUE_SENT)
            && !player.getPersistentData().getBoolean(RUI_PLAYER_DEFEATED)) {
            // Victory dialogue is normally started by onComplete, but the
            // quest must wait for it before onComplete can run.
            finishRuiOutcome(player, context);
        }

        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(RUI_DEFEATED)
            && !data.getBoolean(RUI_HEADQUARTERS_SEQUENCE_STARTED)) {
            long outcomeEnd = data.getLong(RUI_OUTCOME_DIALOGUE_END_TICK);
            if (outcomeEnd <= 0L || player.serverLevel().getGameTime() < outcomeEnd) {
                return false;
            }
            long now = player.serverLevel().getGameTime();
            long teleportTick = data.getLong(RUI_HEADQUARTERS_TELEPORT_TICK);
            if (teleportTick <= 0L) {
                data.putLong(RUI_HEADQUARTERS_TELEPORT_TICK, now + 80L);
                return false;
            }
            if (now < teleportTick) {
                return false;
            }
            startRuiHeadquartersSequence(player);
        }

        long endTick = data.getBoolean(RUI_HEADQUARTERS_SEQUENCE_STARTED)
            ? data.getLong(RUI_HEADQUARTERS_DIALOGUE_END_TICK)
            : data.getLong(RUI_OUTCOME_DIALOGUE_END_TICK);
        boolean finished = player.getPersistentData().getBoolean(RUI_OUTCOME_DIALOGUE_SENT)
            && endTick > 0L
            && player.serverLevel().getGameTime() >= endTick;
        if (finished && player.getPersistentData().getBoolean(RUI_PLAYER_DEFEATED)) {
            releaseRescueShinobu(player);
        }
        return finished;
    }

    public static boolean isRuiFightActive(ServerPlayer player) {
        return "cruel".equals(player.getPersistentData().getString("KnYQuestActiveGroup"))
            && player.getPersistentData().getInt("KnYQuestActiveStageIndex") == 3
            && player.getPersistentData().getInt("KnYQuestActiveStepIndex") == 6
            && player.getPersistentData().getBoolean(RUI_SPAWNED)
            && !player.getPersistentData().getBoolean(RUI_DEFEATED)
            && !player.getPersistentData().getBoolean(RUI_PLAYER_DEFEATED);
    }

    public static void handleRuiPlayerDefeat(ServerPlayer player) {
        if (!isRuiFightActive(player)) {
            return;
        }
        // The player is being removed from the Rui arena. Clear the shared
        // bar immediately so it cannot remain visible during the rescue delay
        // or after the player arrives at the Butterfly Mansion.
        clearAllNatagumoBossBars();
        clearOmenOfMuzanForNatagumoPlayers(player);
        removeAllNatagumoDemons(player);
        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(RUI_RESCUE_PENDING)) {
            return;
        }
        data.putBoolean(RUI_RESCUE_PENDING, true);
        data.putLong(RUI_RESCUE_END_TICK, player.serverLevel().getGameTime() + 200L);
        synchronized (MountNatagumoScenario.class) {
            data.putInt(RUI_RESCUE_BED_INDEX, nextRescueBedIndex);
            nextRescueBedIndex = (nextRescueBedIndex + 1) % 10;
        }
        Entity rui = findEntity(player.serverLevel(), player.blockPosition(), RUI, RUI_TAG, 512.0D);
        if (rui != null) {
            rui.discard();
        }
        player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.25F));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 600, 9, false, false));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 600, 9, false, false));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.BLINDNESS, 600, 0, false, false));
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.WEAKNESS, 600, 0, false, false));
    }

    private static void completeRuiPlayerRescue(ServerPlayer player) {
        if (!isRuiFightActive(player)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        clearAllNatagumoBossBars();
        clearOmenOfMuzanForNatagumoPlayers(player);
        player.getPersistentData().putBoolean(RUI_PLAYER_DEFEATED, true);
        cleanupNatagumoCombatEntities(player.serverLevel(), player.blockPosition());
        Entity rui = findEntity(player.serverLevel(), player.blockPosition(), RUI, RUI_TAG, 512.0D);
        if (rui != null) {
            rui.discard();
        }
        player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.25F));
        ResourceLocation butterflyMansionId = ResourceLocation.fromNamespaceAndPath(
            KimetsunoyaibaMultiplayer.MODID, "butterfly_mansion");
        // Use the same deterministic large-tiled placement lookup as
        // /locatebutterflymansion, including its foundation Y coordinate.
        BlockPos mansion = QuestScenarioActions.findNearestLargeTiledStructure(
            player.server.overworld(), player.blockPosition(), butterflyMansionId, 8);
        if (mansion != null) {
            // Move into the mansion area first so its marker chunks/entities
            // are loaded before resolving the bed and medical-bay markers.
            player.teleportTo(mansion.getX() + 0.5D, mansion.getY(), mansion.getZ() + 0.5D);
            loadButterflyMansionMarkerArea(player.serverLevel(), mansion);
            StructureMarkerEntity bed = findMarker(player.serverLevel(), mansion,
                "bed_" + data.getInt(RUI_RESCUE_BED_INDEX));
            if (bed == null) {
                bed = findMarker(player.serverLevel(), mansion, "bed_0");
            }
            if (bed == null) {
                bed = findMarker(player.serverLevel(), mansion, "bed_1");
            }
            if (bed != null) {
                player.teleportTo(bed.getX(), bed.getY(), bed.getZ());
            }
            StructureMarkerEntity medicalBay = findMarker(player.serverLevel(), mansion, "medical_bay");
            BlockPos shinobuPos = medicalBay == null
                ? player.blockPosition().offset(2, 0, 0) : medicalBay.blockPosition();
            Entity shinobu = spawn(player.serverLevel(),
                ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "kocho"),
                shinobuPos, "KnYNatagumoShinobuRescue");
            if (shinobu instanceof Mob mob) {
                mob.setNoAi(true);
                data.putUUID(RUI_RESCUE_SHINOBU_UUID, shinobu.getUUID());
            }
        }
        clearRescueBlindnessForNatagumoPlayers(player);
        int kills = player.getPersistentData().getInt(SLAYER_KILL_COUNT);
        if (kills < 4) {
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                Component.literal("§5[Shinobu] §fYou're finally awake"),
                Component.literal("§6[" + player.getName().getString() + "] §fWhat happened?"),
                Component.literal("§5[Shinobu] §fYou took quite the fall in Mount Natagumo."),
                Component.literal("§5[Shinobu] §fGiyu and I arrived in time to save you."),
                Component.literal("§6[" + player.getName().getString() + "] §fAnd what about Rui?"),
                Component.literal("§5[Shinobu] §fRui is dead. Kanao, Giyu, and I cleared out that mountain."),
                Component.literal("§5[Shinobu] §fI am now sending you to Rehabilitation Training.")
            ), 30);
        } else {
            QuestScenarioActions.sendDelayedMessages(player, List.of(
                Component.literal("§5[Shinobu] §fOh, you woke up..."),
                Component.literal("§6[" + player.getName().getString() + "] §fWhat happened?"),
                Component.literal("§5[Shinobu] §fGiyu and I cleaned up the mess you made."),
                Component.literal("§6[" + player.getName().getString() + "] §fWhat about Rui?"),
                Component.literal("§5[Shinobu] §fDespite your reckless behavior, Giyu decapitated Rui."),
                Component.literal("§5[Shinobu] §fYou killed " + kills + " demon slayers on Mount Natagumo!"),
                Component.literal("§5[Shinobu] §fNow get up and come to Rehabilitation Training!")
            ), 30);
        }
        player.getPersistentData().putBoolean(RUI_OUTCOME_DIALOGUE_SENT, true);
        player.getPersistentData().putLong(RUI_OUTCOME_DIALOGUE_END_TICK,
            player.serverLevel().getGameTime() + 181L);
        player.getPersistentData().putBoolean("KnYRehabilitationTrainingUnlocked", true);
    }

    private static void releaseRescueShinobu(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.hasUUID(RUI_RESCUE_SHINOBU_UUID)) {
            return;
        }
        Entity entity = player.serverLevel().getEntity(data.getUUID(RUI_RESCUE_SHINOBU_UUID));
        if (entity instanceof Mob mob && mob.isAlive()) {
            mob.setNoAi(false);
            mob.setNoGravity(false);
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        data.remove(RUI_RESCUE_SHINOBU_UUID);
    }

    private static void tickRescueShinobuDialogue(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(RUI_PLAYER_DEFEATED)
            || !data.hasUUID(RUI_RESCUE_SHINOBU_UUID)
            || !data.getBoolean(RUI_OUTCOME_DIALOGUE_SENT)) {
            return;
        }
        long dialogueEnd = data.getLong(RUI_OUTCOME_DIALOGUE_END_TICK);
        if (dialogueEnd <= 0L || player.serverLevel().getGameTime() >= dialogueEnd) {
            return;
        }
        Entity shinobu = player.serverLevel().getEntity(data.getUUID(RUI_RESCUE_SHINOBU_UUID));
        if (shinobu == null || !shinobu.isAlive()) {
            return;
        }
        Entity nearest = player.serverLevel().getNearestPlayer(shinobu, 15.0D);
        if (!(nearest instanceof ServerPlayer)) {
            return;
        }
        double dx = nearest.getX() - shinobu.getX();
        double dz = nearest.getZ() - shinobu.getZ();
        if (dx * dx + dz * dz < 1.0E-6D) {
            return;
        }
        float yRot = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        shinobu.setYRot(yRot);
        shinobu.setYHeadRot(yRot);
        shinobu.yRotO = yRot;
    }

    private static void removeAllNatagumoDemons(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        level.getEntities((Entity) null, new AABB(center).inflate(2048.0D),
            entity -> entity instanceof LivingEntity living
                && Damager.isDemon(living)
                && EnhancedMountBiomeSource.getNatagumoRegion(
                    level.getSeed(), entity.getBlockX(), entity.getBlockZ()) != null)
            .forEach(entity -> {
                removeBossBar(HEADLESS_BOSS_BARS, entity.getUUID());
                removeBossBar(MOTHER_BOSS_BARS, entity.getUUID());
                removeBossBar(MINION_BOSS_BARS, entity.getUUID());
                removeBossBar(RUI_BOSS_BARS, entity.getUUID());
                entity.discard();
            });
    }

    private static void clearRescueBlindnessForNatagumoPlayers(ServerPlayer source) {
        for (ServerPlayer candidate : source.serverLevel().players()) {
            CompoundTag data = candidate.getPersistentData();
            if (candidate == source
                || data.getBoolean(RUI_RESCUE_PENDING)
                || data.getBoolean(RUI_PLAYER_DEFEATED)) {
                candidate.removeEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
            }
        }
    }

    private static void clearOmenOfMuzanForNatagumoPlayers(ServerPlayer source) {
        for (ServerPlayer candidate : source.serverLevel().players()) {
            if (candidate == source
                || candidate.getPersistentData().getBoolean(RUI_RESCUE_PENDING)
                || isRuiFightActive(candidate)) {
                candidate.removeEffect(ModEffects.OMEN_OF_MUZAN.get());
            }
        }
    }

    private static void loadButterflyMansionMarkerArea(ServerLevel level, BlockPos center) {
        int chunkX = center.getX() >> 4;
        int chunkZ = center.getZ() >> 4;
        // The mansion is a 4x4 tile structure (192x192 blocks). Load a small
        // border around it so bed_* and medical_bay marker entities are
        // available before the destination is resolved.
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                level.getChunk(chunkX + x, chunkZ + z, ChunkStatus.FULL, true);
            }
        }
    }

    public static void finishRuiOutcome(ServerPlayer player, QuestRuntimeContext context) {
        clearAllNatagumoBossBars();
        cleanupNatagumoCombatEntities(player.serverLevel(), player.blockPosition());
        if (player.getPersistentData().getBoolean(RUI_PLAYER_DEFEATED)
            && !player.getPersistentData().getBoolean(RUI_DEFEATED)) {
            player.sendSystemMessage(Component.literal("§5Rehabilitation Training unlocked."));
            return;
        }
        if (player.getPersistentData().getBoolean(RUI_DEFEATED)
            && !player.getPersistentData().getBoolean(RUI_OUTCOME_DIALOGUE_SENT)) {
            startRuiVictoryDialogue(player);
        }
    }

    private static void startRuiVictoryDialogue(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(RUI_OUTCOME_DIALOGUE_SENT)) {
            return;
        }

        ServerLevel level = player.serverLevel();
        data.putBoolean(RUI_OUTCOME_DIALOGUE_SENT, true);
        int kills = data.getInt(SLAYER_KILL_COUNT);
        Entity shinobu = spawn(level,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "kocho"),
            player.blockPosition().offset(2, 0, 0), "KnYNatagumoShinobuVictory");
        Entity giyu = spawn(level,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "tomioka"),
            player.blockPosition().offset(-2, 0, 0), "KnYNatagumoGiyuVictory");
        faceEntityAt(shinobu, player);
        faceEntityAt(giyu, player);
        if (shinobu instanceof Mob mob) {
            mob.setNoAi(true);
        }
        if (giyu instanceof Mob mob) {
            mob.setNoAi(true);
        }

        List<Component> messages;
        if (kills >= 4) {
            messages = List.of(
                Component.literal("§5[Shinobu] §fYou defeated a Kizuki demon all on your own?"),
                Component.literal("§3[Giyu] §fVery impressive, especially for a Mizunoe rank"),
                Component.literal("§5[Shinobu] §fYou need to learn some discipline."),
                Component.literal("§5[Shinobu] §fYou killed " + kills
                    + " demon slayers on Mount Natagumo!"),
                Component.literal("§3[Giyu] §fNo accomplishments will erase the blood on your hands"),
                Component.literal("§5[Shinobu] §fWe will clean up the mountain, and then meet you at headquarters.")
            );
        } else {
            messages = List.of(
                Component.literal("§5[Shinobu] §fYou defeated a Kizuki demon all on your own?"),
                Component.literal("§3[Giyu] §fVery impressive, especially for a Mizunoe rank"),
                Component.literal("§5[Shinobu] §fWe will clean up the mountain, and then meet you at headquarters.")
            );
        }
        QuestScenarioActions.sendDelayedMessages(player, messages, 30);
        data.putLong(RUI_OUTCOME_DIALOGUE_END_TICK,
            level.getGameTime() + (messages.size() - 1L) * 30L + 1L);
        player.sendSystemMessage(Component.literal("§6Proceed to the nearest Demon Slayer Headquarters."));
    }

    private static void startRuiHeadquartersSequence(ServerPlayer source) {
        List<ServerPlayer> participants = findRuiQuestPlayers(source);
        if (participants.isEmpty()) {
            participants = List.of(source);
        }

        ServerLevel level = source.serverLevel();
        ResourceLocation headquartersId = ResourceLocation.fromNamespaceAndPath(
            KimetsunoyaibaMultiplayer.MODID, "headquarters");
        BlockPos headquarters = QuestScenarioActions.findNearestLargeTiledStructure(
            source.server.overworld(), source.blockPosition(), headquartersId, 8);
        if (headquarters == null) {
            source.sendSystemMessage(Component.literal(
                "§cThe Demon Slayer Headquarters could not be located."));
            source.getPersistentData().putBoolean(RUI_HEADQUARTERS_SEQUENCE_STARTED, true);
            source.getPersistentData().putLong(RUI_HEADQUARTERS_DIALOGUE_END_TICK,
                level.getGameTime() + 1L);
            return;
        }

        discardRuiVictorySceneEntities(level, source.blockPosition());
        loadHeadquartersMarkerArea(level, headquarters);
        StructureMarkerEntity[] yards = {
            findMarker(level, headquarters, "yard_0"),
            findMarker(level, headquarters, "yard_1"),
            findMarker(level, headquarters, "yard_2")
        };
        StructureMarkerEntity fallbackYard = yards[1] != null ? yards[1]
            : yards[0] != null ? yards[0] : yards[2];

        for (int index = 0; index < participants.size(); index++) {
            ServerPlayer participant = participants.get(index);
            CompoundTag data = participant.getPersistentData();
            if (!data.getBoolean(RUI_OUTCOME_DIALOGUE_SENT)) {
                startRuiVictoryDialogue(participant);
            }
            data.putBoolean(RUI_HEADQUARTERS_SEQUENCE_STARTED, true);
            StructureMarkerEntity yard = yards[index % yards.length];
            if (yard == null) {
                yard = fallbackYard;
            }
            if (yard != null) {
                participant.teleportTo(yard.getX() + 0.5D, yard.getY(), yard.getZ() + 0.5D);
            } else {
                participant.teleportTo(headquarters.getX() + 0.5D, headquarters.getY(),
                    headquarters.getZ() + 0.5D);
            }
            faceEntityAt(participant, findMarker(level, headquarters, "path_1"));
        }

        StructureMarkerEntity ubuyashikiMarker = findMarker(level, headquarters, "ubuyashiki");
        StructureMarkerEntity yard1 = yards[1] != null ? yards[1] : fallbackYard;
        Entity ubuyashiki = findEntity(level, headquarters,
            ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "ubuyashiki"),
            RUI_HEADQUARTERS_UBUYASHIKI_TAG, 256.0D);
        if (ubuyashiki == null && ubuyashikiMarker != null) {
            ubuyashiki = spawn(level,
                ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "ubuyashiki"),
                ubuyashikiMarker.blockPosition(), RUI_HEADQUARTERS_UBUYASHIKI_TAG);
        }
        if (ubuyashiki != null) {
            faceEntityAt(ubuyashiki, yard1);
            if (ubuyashiki instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setNoGravity(true);
            }
        }

        long dialogueEnd = level.getGameTime() + 31L;
        for (ServerPlayer participant : participants) {
            QuestScenarioActions.sendDelayedMessages(participant, List.of(
                Component.literal("§5[Ubuyashiki] §f" + participant.getName().getString()
                    + ", you defeated lower rank 5 demon all on your own, that is very impressive.")
            ), 30);
            participant.getPersistentData().putLong(RUI_HEADQUARTERS_DIALOGUE_END_TICK, dialogueEnd);
        }
    }

    private static List<ServerPlayer> findRuiQuestPlayers(ServerPlayer source) {
        List<ServerPlayer> participants = new java.util.ArrayList<>();
        for (ServerPlayer candidate : source.serverLevel().players()) {
            CompoundTag data = candidate.getPersistentData();
            if (candidate == source
                || ("cruel".equals(data.getString("KnYQuestActiveGroup"))
                    && data.getInt("KnYQuestActiveStageIndex") == 3
                    && data.getInt("KnYQuestActiveStepIndex") == 6
                    && data.getBoolean(RUI_DEFEATED))) {
                participants.add(candidate);
            }
        }
        return participants;
    }

    private static void loadHeadquartersMarkerArea(ServerLevel level, BlockPos center) {
        int chunkX = center.getX() >> 4;
        int chunkZ = center.getZ() >> 4;
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                level.getChunk(chunkX + x, chunkZ + z, ChunkStatus.FULL, true);
            }
        }
    }

    private static void discardRuiVictorySceneEntities(ServerLevel level, BlockPos center) {
        level.getEntities((Entity) null, new AABB(center).inflate(512.0D),
            entity -> {
                String tag = entity.getPersistentData()
                    .getString(QuestScenarioActions.QUEST_NPC_ID_TAG);
                return "KnYNatagumoShinobuVictory".equals(tag)
                    || "KnYNatagumoGiyuVictory".equals(tag);
            }).forEach(Entity::discard);
    }

    private static void faceEntityAt(Entity entity, Entity target) {
        if (entity == null || target == null) {
            return;
        }
        double dx = target.getX() - entity.getX();
        double dz = target.getZ() - entity.getZ();
        if (dx * dx + dz * dz < 1.0E-6D) {
            return;
        }
        float yRot = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        entity.setYRot(yRot);
        entity.setYHeadRot(yRot);
    }

    /**
     * Remove persistent Natagumo combat entities once the Rui outcome ends.
     * Ownerless puppets otherwise continue performing target searches every
     * living tick after the quest has moved on.
     */
    private static boolean pauseNatagumoForDay(ServerPlayer player, ServerLevel level) {
        CompoundTag data = player.getPersistentData();
        if (!level.isDay()) {
            if (data.getBoolean(NATAGUMO_DAY_PAUSED)) {
                data.putBoolean(NATAGUMO_DAY_PAUSED, false);
                player.sendSystemMessage(Component.literal("§7Night has fallen. The Mount Natagumo encounter resumes."));
            }
            return false;
        }

        if (!data.getBoolean(NATAGUMO_DAY_PAUSED)) {
            data.putBoolean(NATAGUMO_DAY_PAUSED, true);
            player.sendSystemMessage(Component.literal("§eThe demons retreat from the daylight. Return at night."));
        }

        // Remove active bosses, puppets, and every associated boss bar. The
        // encounter flags are reset so the normal nighttime tick logic
        // respawns the correct boss instead of treating it as defeated.
        cleanupNatagumoCombatEntities(level, player.blockPosition());
        data.putBoolean(HEADLESS_BOSS_SPAWNED, false);
        data.putBoolean(MOTHER_SPAWNED, false);
        data.putBoolean(BROTHER_SPAWNED, false);
        data.putBoolean(SISTER_SPAWNED, false);
        data.putBoolean(FATHER_SPAWNED, false);
        data.putBoolean(RUI_SPAWNED, false);
        data.remove(ACTIVE_BOSS_UUID);
        return true;
    }

    private static void cleanupNatagumoCombatEntities(ServerLevel level, BlockPos center) {
        AABB searchBox = new AABB(center).inflate(2048.0D);
        level.getEntities((Entity) null, searchBox, entity -> {
            String tag = entity.getPersistentData()
                .getString(QuestScenarioActions.QUEST_NPC_ID_TAG);
            return HEADLESS_BOSS_TAG.equals(tag)
                || "KnYNatagumoPuppetSlayer".equals(tag)
                || MOTHER_TAG.equals(tag)
                || "KnYNatagumoMotherPuppet".equals(tag)
                || "KnYNatagumoRuiBrother".equals(tag)
                || "KnYNatagumoRuiSister".equals(tag)
                || "KnYNatagumoRuiFather".equals(tag)
                || RUI_TAG.equals(tag);
        }).forEach(entity -> {
            removeBossBar(HEADLESS_BOSS_BARS, entity.getUUID());
            removeBossBar(MOTHER_BOSS_BARS, entity.getUUID());
            removeBossBar(MINION_BOSS_BARS, entity.getUUID());
            removeBossBar(RUI_BOSS_BARS, entity.getUUID());
            entity.discard();
        });
    }

    private static void removeNatagumoPuppetSlayers(ServerLevel level, BlockPos center) {
        level.getEntities((Entity) null, new AABB(center).inflate(2048.0D),
            entity -> "KnYNatagumoPuppetSlayer".equals(entity.getPersistentData()
                .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))
                || "KnYNatagumoMotherPuppet".equals(entity.getPersistentData()
                .getString(QuestScenarioActions.QUEST_NPC_ID_TAG)))
            .forEach(Entity::discard);
    }

    private static void removeMothersOutsideMotherRing(ServerLevel level, BlockPos center) {
        level.getEntities((Entity) null, new AABB(center).inflate(2048.0D),
            entity -> {
                String path = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()).getPath();
                if (!"rui_mother".equals(path) && !"mother".equals(path)) {
                    return false;
                }
                EnhancedMountBiomeSource.NatagumoRegion region =
                    EnhancedMountBiomeSource.getNatagumoRegion(
                        level.getSeed(), entity.getBlockX(), entity.getBlockZ());
                return region == null
                    || !"Mother Ring".equals(EnhancedMountBiomeSource.natagumoRegionName(
                        region, entity.getBlockX(), entity.getBlockZ()));
            }).forEach(Entity::discard);
    }

    private static void removeBossBar(Map<UUID, ServerBossEvent> bars, ServerPlayer player) {
        removeBossBar(bars, player.getUUID());
    }

    private static void removeBossBar(Map<UUID, ServerBossEvent> bars, UUID entityUuid) {
        ServerBossEvent bar = bars.remove(entityUuid);
        if (bar != null) {
            bar.removeAllPlayers();
        }
    }

    private static void removeActiveBossBar(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.hasUUID(ACTIVE_BOSS_UUID)) {
            return;
        }
        UUID bossUuid = data.getUUID(ACTIVE_BOSS_UUID);
        removeBossBar(HEADLESS_BOSS_BARS, bossUuid);
        removeBossBar(MOTHER_BOSS_BARS, bossUuid);
        removeBossBar(MINION_BOSS_BARS, bossUuid);
        removeBossBar(RUI_BOSS_BARS, bossUuid);
        data.remove(ACTIVE_BOSS_UUID);
    }

    private static void clearAllNatagumoBossBars() {
        clearBossBarMap(HEADLESS_BOSS_BARS);
        clearBossBarMap(MOTHER_BOSS_BARS);
        clearBossBarMap(MINION_BOSS_BARS);
        clearBossBarMap(RUI_BOSS_BARS);
    }

    private static void clearBossBarMap(Map<UUID, ServerBossEvent> bars) {
        bars.values().forEach(ServerBossEvent::removeAllPlayers);
        bars.clear();
    }

    private static void removeBossBarForBoss(Map<UUID, ServerBossEvent> bars, ServerLevel level,
                                             ResourceLocation bossId, String bossTag,
                                             ServerPlayer player) {
        Entity boss = findEntity(level, player.blockPosition(), bossId, bossTag, 512.0D);
        if (boss != null) {
            removeBossBar(bars, boss.getUUID());
        }
    }

    public static BlockPos resolveRui(ServerPlayer player, QuestRuntimeContext context) {
        Entity rui = findEntity(player.serverLevel(), player.blockPosition(), RUI, RUI_TAG, 512.0D);
        return rui == null ? resolveSummit(player) : rui.blockPosition();
    }

    public static boolean isProtectedRui(LivingEntity entity) {
        return entity.getPersistentData().getBoolean(RUI_PROTECTED);
    }

    private static Entity spawnRui(ServerPlayer player) {
        BlockPos summit = resolveSummit(player);
        if (summit == null) {
            return null;
        }
        int x = summit.getX() + player.serverLevel().random.nextInt(61) - 30;
        int z = summit.getZ() + player.serverLevel().random.nextInt(61) - 30;
        BlockPos spawnPos = new BlockPos(x,
            player.serverLevel().getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
        Entity rui = spawn(player.serverLevel(), RUI, spawnPos, RUI_TAG);
        if (rui instanceof LivingEntity living) {
            if (living instanceof Mob mob) {
                mob.setNoAi(true);
            }
            living.setCustomName(Component.literal("Rui"));
            living.setCustomNameVisible(true);
            living.getPersistentData().putBoolean(RUI_PROTECTED, true);
            player.getPersistentData().putBoolean(RUI_SPAWNED, true);
        }
        return rui;
    }

    private static BlockPos resolveSummit(ServerPlayer player) {
        NatagumoPeakSavedData.Peak peak = nearestPeak(player.server.overworld(), player);
        return peak == null ? null : new BlockPos(peak.x(),
            player.server.overworld().getHeight(Heightmap.Types.WORLD_SURFACE, peak.x(), peak.z()),
            peak.z());
    }

    private static boolean hasReachedSummit(ServerPlayer player) {
        BlockPos summit = resolveSummit(player);
        return summit != null && player.blockPosition().distSqr(summit) <= 15.0D * 15.0D;
    }

    public static BlockPos resolveBossMinionPath(ServerPlayer player, QuestRuntimeContext context) {
        String regionName = currentNatagumoRegion(player);
        ResourceLocation bossId = bossIdForRegion(regionName);
        String bossTag = bossTagForRegion(regionName);
        if (bossId != null) {
            Entity boss = findEntity(player.serverLevel(), player.blockPosition(), bossId, bossTag, 512.0D);
            if (boss != null) {
                return boss.blockPosition();
            }
        }
        if (player.getPersistentData().getBoolean(MINION_GATE_OPEN)) {
            NatagumoPeakSavedData.Peak peak = nearestPeak(player.server.overworld(), player);
            return peak == null ? null : surfacePeakPosition(player.server.overworld(), peak);
        }
        NatagumoPeakSavedData.Peak peak = nearestPeak(player.server.overworld(), player);
        return peak == null ? null : surfacePeakPosition(player.server.overworld(), peak);
    }

    public static String bossMinionMarkerTitle(ServerPlayer player) {
        // Once an encounter has spawned, keep the waypoint focused on that
        // boss rather than recalculating the title from the player's current
        // position inside the mountain's sub-regions.
        if (player.getPersistentData().getBoolean(FATHER_SPAWNED)
            && !player.getPersistentData().getBoolean(FATHER_DEFEATED)) {
            return "Defeat Spider Demon Father";
        }
        if (player.getPersistentData().getBoolean(SISTER_SPAWNED)
            && !player.getPersistentData().getBoolean(SISTER_DEFEATED)) {
            return "Defeat Spider Demon Sister";
        }
        if (player.getPersistentData().getBoolean(BROTHER_SPAWNED)
            && !player.getPersistentData().getBoolean(BROTHER_DEFEATED)) {
            return "Defeat Spider Demon Brother";
        }

        String regionName = currentNatagumoRegion(player);
        if ("Boss Minions Ring - Brother Region".equals(regionName)) {
            return "Defeat Spider Demon Brother";
        }
        if ("Boss Minions Ring - Sister Region".equals(regionName)) {
            return "Defeat Spider Demon Sister";
        }
        if ("Boss Minions Ring - Father Region".equals(regionName)) {
            return "Defeat Spider Demon Father";
        }
        return "Climb Mount Natagumo";
    }

    private static BlockPos surfacePeakPosition(ServerLevel level, NatagumoPeakSavedData.Peak peak) {
        int estimatedSurface = EnhancedMountBiomeSource.estimateNatagumoSurfaceY(
            level.getSeed(), peak.x(), peak.z());
        int generatedSurface = level.getHeight(Heightmap.Types.WORLD_SURFACE, peak.x(), peak.z());
        int surfaceY = generatedSurface > level.getMinBuildHeight()
            ? generatedSurface : estimatedSurface;
        return new BlockPos(peak.x(),
            surfaceY, peak.z());
    }

    public static BlockPos resolveMother(ServerPlayer player, QuestRuntimeContext context) {
        if (!hasReachedMotherRing(player, context)) {
            return resolveMotherRing(player, context);
        }
        Entity mother = findEntity(player.serverLevel(), player.blockPosition(), MOTHER, MOTHER_TAG, 512.0D);
        return mother == null ? resolveMotherRing(player, context) : mother.blockPosition();
    }

    public static BlockPos resolveMotherRing(ServerPlayer player, QuestRuntimeContext context) {
        return resolveRingBoundary(player, 0.4D, 0.6D);
    }

    public static boolean hasReachedMotherRing(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos target = resolveMotherRing(player, context);
        return target != null && player.blockPosition().distSqr(target) <= 20.0D * 20.0D;
    }

    public static BlockPos resolveHeadlessBoss(ServerPlayer player, QuestRuntimeContext context) {
        Entity boss = findEntity(player.serverLevel(), player.blockPosition(), HEADLESS_DEMON,
            HEADLESS_BOSS_TAG, 512.0D);
        return boss == null ? resolveHeadlessPuppetRing(player, context) : boss.blockPosition();
    }

    /** Keeps Step 3 players out of the Mother Ring and all inner regions. */
    public static void enforceStepThreeRegionGate(ServerPlayer player, QuestRuntimeContext context) {
        boolean headlessStep = "reach_headless_puppet_ring".equals(context.step().id());
        boolean motherStep = "fight_spider_demon_mother".equals(context.step().id());
        boolean minionStep = "choose_boss_minion_path".equals(context.step().id());
        if (!headlessStep && !motherStep && !minionStep) {
            return;
        }
        ServerLevel level = player.serverLevel();
        NatagumoPeakSavedData.Peak peak = nearestPeak(level, player);
        if (peak == null) {
            return;
        }
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(level.getSeed(), peak.x(), peak.z());
        if (region == null) {
            return;
        }
        double dx = player.getX() - region.centerX();
        double dz = player.getZ() - region.centerZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (minionStep && player.getPersistentData().getBoolean(MINION_GATE_OPEN)) {
            return;
        }
        double lockedBoundary = region.radius() * (motherStep ? 0.4D : minionStep ? 0.2D : 0.6D);
        if (distance < lockedBoundary) {
            if (player.getPersistentData().contains(LAST_ALLOWED_X)) {
                player.teleportTo(player.getPersistentData().getDouble(LAST_ALLOWED_X),
                    player.getPersistentData().getDouble(LAST_ALLOWED_Y),
                    player.getPersistentData().getDouble(LAST_ALLOWED_Z));
            } else {
                double safeDistance = lockedBoundary + 2.0D;
                double length = Math.max(distance, 0.001D);
                player.teleportTo(region.centerX() + dx / length * safeDistance,
                    player.getY(), region.centerZ() + dz / length * safeDistance);
            }
            player.setDeltaMovement(Vec3.ZERO);
            long gameTime = level.getGameTime();
            CompoundTag data = player.getPersistentData();
            if (!data.contains(REGION_LOCK_MESSAGE_TICK)
                || gameTime - data.getLong(REGION_LOCK_MESSAGE_TICK) >= 20L) {
                player.displayClientMessage(
                    Component.literal("§cThis region hasn't been unlocked yet."), true);
                data.putLong(REGION_LOCK_MESSAGE_TICK, gameTime);
            }
            return;
        }
        player.getPersistentData().putDouble(LAST_ALLOWED_X, player.getX());
        player.getPersistentData().putDouble(LAST_ALLOWED_Y, player.getY());
        player.getPersistentData().putDouble(LAST_ALLOWED_Z, player.getZ());
    }

    private static Entity spawnHeadlessBoss(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos target = resolveHeadlessPuppetRing(player, null);
        if (target == null) {
            return null;
        }
        Entity boss = spawn(level, HEADLESS_DEMON, target, HEADLESS_BOSS_TAG);
        if (boss instanceof LivingEntity living) {
            if (living instanceof Mob mob) {
                mob.setNoAi(false);
            }
            living.setCustomName(Component.literal("Headless Puppet"));
            living.setCustomNameVisible(true);
            living.setMaxUpStep(1.0F);
            living.getPersistentData().putBoolean(HEADLESS_BOSS_SPAWNED, true);
            living.getPersistentData().putBoolean(UNOWNED_PUPPET_TAG, true);
            player.getPersistentData().putBoolean(HEADLESS_BOSS_SPAWNED, true);
            PuppetryHandler.applyPuppetry(living, null, 20 * 60 * 20);
            if (living instanceof Mob mob) {
                mob.setTarget(player);
            }
        }
        return boss;
    }

    private static void spawnPuppetSlayers(ServerPlayer player, LivingEntity owner) {
        ServerLevel level = player.serverLevel();
        NatagumoPeakSavedData.Peak peak = nearestPeak(level, player);
        EnhancedMountBiomeSource.NatagumoRegion region = peak == null ? null
            : EnhancedMountBiomeSource.getNatagumoRegion(level.getSeed(), peak.x(), peak.z());
        if (region == null) {
            return;
        }
        int count = 6;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0D * i) / count;
            double radius = region.radius() * 0.9D;
            int x = (int) Math.round(region.centerX() + Math.cos(angle) * radius);
            int z = (int) Math.round(region.centerZ() + Math.sin(angle) * radius);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
            Entity slayer = spawn(level, DEMON_SLAYER, pos, "KnYNatagumoPuppetSlayer");
            if (slayer instanceof LivingEntity living) {
                setNatagumoPuppetLevel(level, living);
                if (living instanceof Mob mob) {
                    mob.setNoAi(false);
                }
                living.getPersistentData().putBoolean(UNOWNED_PUPPET_TAG, true);
                PuppetryHandler.applyPuppetry(living, null, 20 * 60 * 20);
                if (living instanceof Mob mob) {
                    mob.setTarget(player);
                }
            }
        }
    }

    private static Entity spawnMother(ServerPlayer player) {
        BlockPos target = resolveMotherRing(player, null);
        if (target == null) {
            return null;
        }
        Entity mother = spawn(player.serverLevel(), MOTHER, target, MOTHER_TAG);
        if (mother instanceof LivingEntity living) {
            if (living instanceof Mob mob) {
                mob.setNoAi(false);
                mob.setTarget(player);
            }
            living.setCustomName(Component.literal("Spider Demon Mother"));
            living.setCustomNameVisible(true);
            player.getPersistentData().putBoolean(MOTHER_SPAWNED, true);
        }
        return mother;
    }

    private static void spawnMotherPuppets(ServerPlayer player, LivingEntity mother, int count) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < count; i++) {
            BlockPos pos = player.blockPosition().offset(
                level.random.nextInt(33) - 16, 0, level.random.nextInt(33) - 16);
            pos = new BlockPos(pos.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE,
                pos.getX(), pos.getZ()), pos.getZ());
            Entity slayer = spawn(level, DEMON_SLAYER, pos, "KnYNatagumoMotherPuppet");
            if (slayer instanceof LivingEntity living) {
                setNatagumoPuppetLevel(level, living);
                if (living instanceof Mob mob) {
                    mob.setNoAi(false);
                    mob.setTarget(player);
                }
                PuppetryHandler.applyPuppetry(living, mother, 20 * 60 * 20);
            }
        }
    }

    /**
     * Natagumo's spider-controlled slayers are intentionally weak. Keep the
     * distribution weighted toward level 0 while allowing a few level 1 and
     * very rare level 2 puppets. This is applied after finalizeSpawn so the
     * entity's normal random level cannot override the quest-specific range.
     */
    private static void setNatagumoPuppetLevel(ServerLevel level, LivingEntity entity) {
        if (!(entity instanceof DemonSlayerEntity slayer)) {
            return;
        }
        int roll = level.random.nextInt(20);
        int powerLevel = roll < 15 ? 0 : roll < 19 ? 1 : 2;
        slayer.setPowerLevel(powerLevel);
    }

    private static BlockPos resolveRingBoundary(ServerPlayer player, double innerRatio, double outerRatio) {
        ServerLevel overworld = player.server.overworld();
        NatagumoPeakSavedData.Peak peak = nearestPeak(overworld, player);
        if (peak == null) {
            return null;
        }
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(overworld.getSeed(), peak.x(), peak.z());
        if (region == null) {
            return null;
        }
        double dx = player.getX() - region.centerX();
        double dz = player.getZ() - region.centerZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.001D) {
            dx = 1.0D;
            dz = 0.0D;
            distance = 1.0D;
        }
        double targetDistance = Math.max(region.radius() * innerRatio,
            Math.min(region.radius() * outerRatio, distance));
        int x = (int) Math.round(region.centerX() + dx / distance * targetDistance);
        int z = (int) Math.round(region.centerZ() + dz / distance * targetDistance);
        return new BlockPos(x, overworld.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
    }

    private static String currentNatagumoRegion(ServerPlayer player) {
        NatagumoPeakSavedData.Peak peak = nearestPeak(player.server.overworld(), player);
        if (peak == null) {
            return null;
        }
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(player.server.overworld().getSeed(),
                peak.x(), peak.z());
        return region == null ? null
            : EnhancedMountBiomeSource.natagumoRegionName(region, player.getBlockX(), player.getBlockZ());
    }

    private static ResourceLocation bossIdForRegion(String regionName) {
        if ("Boss Minions Ring - Brother Region".equals(regionName)) {
            return RUI_BROTHER;
        }
        if ("Boss Minions Ring - Sister Region".equals(regionName)) {
            return RUI_SISTER;
        }
        if ("Boss Minions Ring - Father Region".equals(regionName)) {
            return RUI_FATHER;
        }
        return null;
    }

    private static String bossTagForRegion(String regionName) {
        if ("Boss Minions Ring - Brother Region".equals(regionName)) {
            return "KnYNatagumoRuiBrother";
        }
        if ("Boss Minions Ring - Sister Region".equals(regionName)) {
            return "KnYNatagumoRuiSister";
        }
        if ("Boss Minions Ring - Father Region".equals(regionName)) {
            return "KnYNatagumoRuiFather";
        }
        return "";
    }

    private static String bossName(ResourceLocation id) {
        return switch (id.getPath()) {
            case "rui_brother" -> "Spider Demon Brother";
            case "rui_sister" -> "Spider Demon Sister";
            case "rui_father" -> "Spider Demon Father";
            default -> "Spider Demon";
        };
    }

    private static void removeDuplicateNatagumoBrothers(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        level.getEntities((Entity) null, new AABB(player.blockPosition()).inflate(2048.0D),
            entity -> RUI_BROTHER.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                && !bossTagForEntity(entity).equals("KnYNatagumoRuiBrother")
                && isNatagumoBrotherRegion(level, entity.getBlockX(), entity.getBlockZ()))
            .forEach(Entity::discard);
    }

    /**
     * Keep at most one quest-controlled Father and remove every untagged
     * Father in the Natagumo area. The biome may otherwise create a base-mod
     * Father in addition to the quest's custom Father.
     */
    private static void removeStrayNatagumoBosses(ServerLevel level, BlockPos center) {
        removeStrayNatagumoBoss(level, center, "rui_father", "KnYNatagumoRuiFather", null);
        removeStrayNatagumoBoss(level, center, "rui_brother", "KnYNatagumoRuiBrother", null);
        removeStrayNatagumoBoss(level, center, "rui_sister", "KnYNatagumoRuiSister", null);
    }

    private static Entity removeStrayNatagumoBoss(ServerLevel level, BlockPos center,
                                                  String entityPath, String questTag,
                                                  Entity preferred) {
        List<Entity> fathers = level.getEntities((Entity) null,
            new AABB(center).inflate(2048.0D),
            entity -> entityPath.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()).getPath()));

        Entity keep = preferred;
        for (Entity father : fathers) {
            boolean questFather = questTag.equals(
                father.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG));
            if (!questFather) {
                father.discard();
                continue;
            }
            if (keep == null) {
                keep = father;
            } else if (father != keep) {
                father.discard();
            }
        }
        return keep;
    }

    private static String bossTagForEntity(Entity entity) {
        return entity.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG);
    }

    private static boolean isNatagumoBrotherRegion(ServerLevel level, int x, int z) {
        EnhancedMountBiomeSource.NatagumoRegion region =
            EnhancedMountBiomeSource.getNatagumoRegion(level.getSeed(), x, z);
        return region != null
            && "Boss Minions Ring - Brother Region".equals(
                EnhancedMountBiomeSource.natagumoRegionName(region, x, z));
    }

    private static Entity ensureMurata(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Entity murata = findEntity(level, player.blockPosition(), MURATA, MURATA_TAG, 200.0D);
        BlockPos boundary = resolveRingBoundary(player, 1.0D, 1.0D);
        BlockPos landPosition = boundary == null ? null : findLandNear(level, boundary, 64);
        if (murata == null) {
            if (landPosition == null) {
                return null;
            }
            murata = spawn(level, MURATA, landPosition, MURATA_TAG);
        } else if (landPosition != null && !isLandSpawnPosition(level, murata.blockPosition())) {
            // Repair Murata from older quest runs that spawned at the player's
            // position while the player was still over water or an unloaded
            // surface column.
            murata.teleportTo(landPosition.getX() + 0.5D, landPosition.getY(),
                landPosition.getZ() + 0.5D);
        }
        if (murata != null) {
            murata.getPersistentData().putBoolean(MURATA_PROTECTED, true);
        }
        return murata;
    }

    private static BlockPos findLandNear(ServerLevel level, BlockPos origin, int radius) {
        if (isLandSpawnPosition(level, origin)) {
            return origin;
        }
        for (int attempt = 0; attempt < 64; attempt++) {
            int x = origin.getX() + level.random.nextInt(radius * 2 + 1) - radius;
            int z = origin.getZ() + level.random.nextInt(radius * 2 + 1) - radius;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (isLandSpawnPosition(level, pos)) {
                return pos;
            }
        }
        // The boundary can be mostly ocean, so the random samples above may
        // miss a narrow strip of solid terrain. Use a deterministic fallback
        // before giving up rather than ever spawning Murata in mid-air.
        for (int xOffset = -radius; xOffset <= radius; xOffset += 4) {
            for (int zOffset = -radius; zOffset <= radius; zOffset += 4) {
                int x = origin.getX() + xOffset;
                int z = origin.getZ() + zOffset;
                BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
                if (isLandSpawnPosition(level, pos)) {
                    return pos;
                }
            }
        }
        return null;
    }

    private static boolean isLandSpawnPosition(ServerLevel level, BlockPos pos) {
        return level.getFluidState(pos).isEmpty()
            && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
            && !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
    }

    private static NatagumoPeakSavedData.Peak nearestPeak(ServerLevel overworld, ServerPlayer player) {
        return NatagumoPeakSavedData.get(overworld).peaks().stream()
            .min(Comparator.comparingDouble(peak -> {
                EnhancedMountBiomeSource.NatagumoRegion region =
                    EnhancedMountBiomeSource.getNatagumoRegion(overworld.getSeed(), peak.x(), peak.z());
                double radius = region == null ? 0.0D : region.radius();
                double dx = player.getX() - peak.x();
                double dz = player.getZ() - peak.z();
                return Math.max(0.0D, Math.sqrt(dx * dx + dz * dz) - radius);
            })).orElse(null);
    }

    private static BlockPos getHouse(ServerPlayer player) {
        if (!player.getPersistentData().contains(HOUSE_X)) {
            return null;
        }
        return new BlockPos(player.getPersistentData().getInt(HOUSE_X),
            player.getPersistentData().getInt(HOUSE_Y), player.getPersistentData().getInt(HOUSE_Z));
    }

    private static Entity ensureOpeningEntities(ServerPlayer player, ServerLevel level, BlockPos house) {
        BlockPos scenePos = scenePosition(level, house);
        removeDuplicateSceneEntities(level, house, TANJIRO, TANJIRO_TAG);
        Entity tanjiro = findEntity(level, house, TANJIRO, TANJIRO_TAG, 128.0D);
        if (tanjiro == null) {
            tanjiro = spawn(level, TANJIRO, scenePos, TANJIRO_TAG);
        }
        if (tanjiro != null) {
            moveSceneEntityTo(tanjiro, scenePos);
            // This is a hidden quest inventory item, not an equipment slot.
            tanjiro.getPersistentData().putBoolean(TANJIRO_NEZUKO_BOX, true);
            if (tanjiro instanceof Mob mob) {
                mob.setNoAi(true);
                mob.getNavigation().stop();
                mob.setDeltaMovement(0, mob.getDeltaMovement().y, 0);
            }
        }

        removeDuplicateSceneEntities(level, house, INOSUKE, INOSUKE_TAG);
        Entity inosuke = findEntity(level, house, INOSUKE, INOSUKE_TAG, 128.0D);
        Entity baseInosuke = findEntity(level, house, BASE_INOSUKE, "", 128.0D);
        if (inosuke == null && baseInosuke != null) {
            baseInosuke.discard();
        }
        if (inosuke == null) {
            inosuke = spawn(level, INOSUKE, scenePos, INOSUKE_TAG);
        }
        if (inosuke != null) {
            BlockPos inosukePos = scenePos.offset(2, 0, 0);
            moveSceneEntityTo(inosuke, inosukePos);
            if (inosuke instanceof Mob mob) {
                mob.setNoAi(true);
                mob.getNavigation().stop();
                mob.setDeltaMovement(0, mob.getDeltaMovement().y, 0);
            }
        }
        removeDuplicateSceneEntities(level, house, ZENITSU, "KnYNatagumoZenitsu");
        Entity zenitsu = findEntity(level, house, ZENITSU, "KnYNatagumoZenitsu", 128.0D);
        if (zenitsu == null) {
            ResourceLocation zenitsuType = ForgeRegistries.ENTITY_TYPES.containsKey(ZENITSU)
                ? ZENITSU : BASE_ZENITSU;
            zenitsu = spawn(level, zenitsuType, scenePos.offset(-2, 0, 0),
                "KnYNatagumoZenitsu");
            if (zenitsu == null && !BASE_ZENITSU.equals(zenitsuType)) {
                zenitsu = spawn(level, BASE_ZENITSU, scenePos.offset(-2, 0, 0),
                    "KnYNatagumoZenitsu");
            }
        }
        if (zenitsu != null) {
            BlockPos zenitsuPos = scenePos.offset(-2, 0, 0);
            moveSceneEntityTo(zenitsu, zenitsuPos);
            if (zenitsu instanceof Mob mob) {
                mob.setNoAi(true);
                mob.getNavigation().stop();
                mob.setDeltaMovement(0, mob.getDeltaMovement().y, 0);
            }
        }

        return tanjiro;
    }

    private static void removeDuplicateSceneEntities(ServerLevel level, BlockPos center,
                                                     ResourceLocation typeId, String tag) {
        List<Entity> entities = level.getEntities((Entity) null,
            new AABB(center).inflate(128.0D),
            entity -> tag.equals(entity.getPersistentData()
                .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))
                && (typeId.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                    || tag.equals(entity.getPersistentData()
                        .getString(QuestScenarioActions.QUEST_NPC_ID_TAG))));
        if (entities.size() <= 1) {
            return;
        }
        Entity keep = entities.stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(center.getX(), center.getY(), center.getZ())))
            .orElse(null);
        for (Entity entity : entities) {
            if (entity != keep) {
                entity.discard();
            }
        }
    }

    private static BlockPos scenePosition(ServerLevel level, BlockPos house) {
        StructureMarkerEntity marker = findMarker(level, house, "path");
        if (marker == null) {
            return house;
        }
        return marker.blockPosition();
    }

    /**
     * Correct an NPC's horizontal scene position without repeatedly resetting
     * its Y coordinate. This lets a frozen NPC fall naturally onto the ground.
     */
    private static void moveSceneEntityTo(Entity entity, BlockPos target) {
        double targetX = target.getX() + 0.5D;
        double targetZ = target.getZ() + 0.5D;
        double dx = entity.getX() - targetX;
        double dz = entity.getZ() - targetZ;
        if (dx * dx + dz * dz > 1.0D) {
            entity.teleportTo(targetX, target.getY(), targetZ);
        }
    }

    private static StructureMarkerEntity findMarker(ServerLevel level, BlockPos center, String id) {
        return level.getEntitiesOfClass(StructureMarkerEntity.class,
            new AABB(center).inflate(256.0D, 128.0D, 256.0D),
            marker -> id.equals(marker.getMarkerId())).stream()
            .min(Comparator.comparingDouble(marker -> marker.distanceToSqr(center.getX(), center.getY(), center.getZ())))
            .orElse(null);
    }

    private static void startDisplayCrow(ServerLevel level, BlockPos house, ServerPlayer player) {
        if (player.getPersistentData().getBoolean(CROW_STARTED)) {
            return;
        }
        StructureMarkerEntity entrance = findMarker(level, house, "entrance");
        StructureMarkerEntity path = findMarker(level, house, "path");
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(GECKOLIB_CROW);
        if (entrance == null || path == null || !(type.create(level) instanceof GeckolibCrowEntity crow)) {
            return;
        }
        crow.moveTo(entrance.getX(), entrance.getY() + 20.0D, entrance.getZ(), 0.0F, 0.0F);
        crow.setQuestDisplayCrow(true);
        crow.getPersistentData().putInt("KnYNatagumoCrowTargetX", path.getBlockX());
        crow.getPersistentData().putInt("KnYNatagumoCrowTargetY", path.getBlockY());
        crow.getPersistentData().putInt("KnYNatagumoCrowTargetZ", path.getBlockZ());
        level.addFreshEntity(crow);
        player.getPersistentData().putUUID(CROW_UUID, crow.getUUID());
        player.getPersistentData().putBoolean(CROW_STARTED, true);
    }

    private static void tickDisplayCrow(ServerLevel level, ServerPlayer player) {
        if (!player.getPersistentData().hasUUID(CROW_UUID)) {
            return;
        }
        Entity entity = level.getEntity(player.getPersistentData().getUUID(CROW_UUID));
        if (!(entity instanceof GeckolibCrowEntity crow)) {
            return;
        }
        int x = crow.getPersistentData().getInt("KnYNatagumoCrowTargetX");
        int y = crow.getPersistentData().getInt("KnYNatagumoCrowTargetY");
        int z = crow.getPersistentData().getInt("KnYNatagumoCrowTargetZ");
        if (!player.getPersistentData().getBoolean(CROW_ARRIVED)) {
            Vec3 target = new Vec3(x + 0.5D, y + 2.0D, z + 0.5D);
            moveToward(crow, target);
            if (crow.position().distanceToSqr(target) <= 1.0D || crow.tickCount >= 40) {
                crow.teleportTo(target.x, target.y, target.z);
                crow.setDeltaMovement(Vec3.ZERO);
                player.getPersistentData().putBoolean(CROW_ARRIVED, true);
            }
        } else {
            crow.teleportTo(x + 0.5D, y + 2.0D, z + 0.5D);
            crow.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static void lookAtNearestPlayer(ServerLevel level, BlockPos house,
                                            ResourceLocation typeId, String tag) {
        Entity entity = findEntity(level, house, typeId, tag, 128.0D);
        if (entity == null) {
            return;
        }
        Entity nearest = level.getNearestPlayer(entity, 10.0D);
        if (!(nearest instanceof ServerPlayer serverPlayer)) {
            return;
        }
        double dx = serverPlayer.getX() - entity.getX();
        double dz = serverPlayer.getZ() - entity.getZ();
        entity.setYRot((float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F);
        entity.setYHeadRot(entity.getYRot());
    }

    private static void tickCleanup(ServerLevel level, ServerPlayer player, BlockPos house) {
        long cleanupStart = player.getPersistentData().getLong(CLEANUP_TICK);
        if (cleanupStart <= 0L) {
            return;
        }
        StructureMarkerEntity entrance = findMarker(level, house, "entrance");
        if (entrance != null) {
            Entity crow = player.getPersistentData().hasUUID(CROW_UUID)
                ? level.getEntity(player.getPersistentData().getUUID(CROW_UUID)) : null;
            if (crow instanceof GeckolibCrowEntity) {
                crow.getPersistentData().putInt("KnYNatagumoCrowTargetX", entrance.getBlockX());
                crow.getPersistentData().putInt("KnYNatagumoCrowTargetY", entrance.getBlockY() + 20);
                crow.getPersistentData().putInt("KnYNatagumoCrowTargetZ", entrance.getBlockZ());
                moveToward(crow, new Vec3(entrance.getX(), entrance.getY() + 20.0D, entrance.getZ()));
                if (crow.position().distanceToSqr(entrance.getX(), entrance.getY() + 20.0D, entrance.getZ()) <= 1.0D
                    || level.getGameTime() - cleanupStart >= 40L) {
                    crow.discard();
                }
            }
        }
        boolean tanjiroArrived = entrance != null
            && moveSceneEntityTo(level, house, TANJIRO, TANJIRO_TAG, entrance);
        boolean inosukeArrived = entrance != null
            && moveSceneEntityTo(level, house, INOSUKE, INOSUKE_TAG, entrance);
        boolean zenitsuArrived = entrance != null
            && moveSceneEntityTo(level, house, ZENITSU, "KnYNatagumoZenitsu", entrance);
        boolean allArrived = tanjiroArrived && inosukeArrived && zenitsuArrived;
        if (!allArrived && level.getGameTime() - cleanupStart < 400L) {
            return;
        }
        discardSceneEntity(level, house, TANJIRO, TANJIRO_TAG);
        discardSceneEntity(level, house, INOSUKE, INOSUKE_TAG);
        discardSceneEntity(level, house, ZENITSU, "KnYNatagumoZenitsu");
        if (player.getPersistentData().hasUUID(CROW_UUID)) {
            Entity crow = level.getEntity(player.getPersistentData().getUUID(CROW_UUID));
            if (crow != null) {
                crow.discard();
            }
        }
        player.getPersistentData().remove(CLEANUP_TICK);
        player.getPersistentData().putBoolean(CLEANUP_DONE, true);
    }

    private static boolean moveSceneEntityTo(ServerLevel level, BlockPos house, ResourceLocation typeId,
                                            String tag, StructureMarkerEntity entrance) {
        Entity entity = findEntity(level, house, typeId, tag, 512.0D);
        if (entity == null) {
            return true;
        }
        if (entity.distanceToSqr(entrance.getX(), entrance.getY(), entrance.getZ()) <= 9.0D) {
            return true;
        }
        if (entity instanceof Mob mob) {
            mob.setNoAi(false);
            mob.setTarget(null);
            mob.getNavigation().moveTo(entrance.getX(), entrance.getY(), entrance.getZ(), 1.0D);
            faceSceneEntityToward(mob, entrance);
        } else if (entity != null) {
            moveToward(entity, entrance.position());
        }
        return false;
    }

    private static void faceSceneEntityToward(Entity entity, Entity target) {
        double dx = target.getX() - entity.getX();
        double dz = target.getZ() - entity.getZ();
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float yaw = (float) (Math.atan2(-dx, dz) * 180.0D / Math.PI);
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        if (entity instanceof Mob mob) {
            mob.setYBodyRot(yaw);
        }
    }

    private static void releaseSceneEntity(ServerLevel level, BlockPos house,
                                           ResourceLocation typeId, String tag) {
        Entity entity = findEntity(level, house, typeId, tag, 128.0D);
        if (entity instanceof Mob mob) {
            mob.setNoAi(false);
            mob.setTarget(null);
        }
    }

    private static void discardSceneEntity(ServerLevel level, BlockPos house,
                                           ResourceLocation typeId, String tag) {
        Entity entity = findEntity(level, house, typeId, tag, 256.0D);
        if (entity != null) {
            entity.discard();
        }
    }

    private static void moveToward(Entity entity, Vec3 target) {
        Vec3 delta = target.subtract(entity.position());
        if (delta.lengthSqr() > 0.001D) {
            entity.setDeltaMovement(delta.normalize().scale(Math.min(0.75D, delta.length())));
        }
    }

    private static Entity findEntity(ServerLevel level, BlockPos center, ResourceLocation typeId,
                                     String tag, double radius) {
        return level.getEntities((Entity) null, new AABB(center).inflate(radius),
            entity -> entity.isAlive()
                && (typeId.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                    || tag.equals(entity.getPersistentData().getString(QuestScenarioActions.QUEST_NPC_ID_TAG))))
            .stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(center.getX(), center.getY(), center.getZ())))
            .orElse(null);
    }

    private static Entity spawn(ServerLevel level, ResourceLocation id, BlockPos pos, String tag) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
        if (type == null) {
            return null;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        if (entity instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
            mob.setPersistenceRequired();
            mob.setNoAi(true);
            if (mob instanceof InosukeEntity inosuke) {
                inosuke.setProgressionLevel(1);
            }
        }
        entity.getPersistentData().putString(QuestScenarioActions.QUEST_NPC_ID_TAG, tag);
        entity.getPersistentData().putString(QuestScenarioActions.QUEST_TARGET_ID_TAG, tag);
        level.addFreshEntity(entity);
        return entity;
    }
}
