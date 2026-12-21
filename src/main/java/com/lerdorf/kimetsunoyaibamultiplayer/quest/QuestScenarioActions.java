package com.lerdorf.kimetsunoyaibamultiplayer.quest;

import java.util.Comparator;
import java.util.List;

import com.lerdorf.kimetsunoyaibamultiplayer.entities.KazumiEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.DemonVillagerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ModEntities;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.MugenDoorEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.OrochiEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.SwampDemonEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.StructureMarkerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.MovementHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.raids.CivilianStructureRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.raids.StructureLocationCache;
import com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large.LargeTiledStructure;
import com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large.LargeTiledStructurePlacement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import java.util.function.Predicate;
import java.util.Optional;

public final class QuestScenarioActions {
    public static final String QUEST_NPC_ID_TAG = "KnYQuestNpcId";
    public static final String QUEST_TARGET_ID_TAG = "KnYQuestTargetId";
    public static final String CURRENT_STRUCTURE_X = "KnYQuestStructureX";
    public static final String CURRENT_STRUCTURE_Y = "KnYQuestStructureY";
    public static final String CURRENT_STRUCTURE_Z = "KnYQuestStructureZ";
    public static final String SLAYERS_BLOOD_DUNGEON_X = "KnYPermanenceSlayersBloodDungeonX";
    public static final String SLAYERS_BLOOD_DUNGEON_Y = "KnYPermanenceSlayersBloodDungeonY";
    public static final String SLAYERS_BLOOD_DUNGEON_Z = "KnYPermanenceSlayersBloodDungeonZ";
    private static final String SLAYERS_BLOOD_DUNGEON_SEARCH_NEXT_TICK = "KnYPermanenceSlayersBloodDungeonSearchNextTick";
    public static final String KIDNAPPERS_BOG_ACTIVE_TAG = "KnYKidnappersBogActive";
    public static final String SWAMP_DOMAIN_ENCOUNTER_STARTED_TAG = "KnYSwampDomainEncounterStarted";
    public static final String KIDNAPPERS_BOG_QUEST_SWAMP_CLONE_TAG = "KnYKidnappersBogSwampClone";
    public static final String TAMAYO_HOUSE_X = "KnYTamayoHouseX";
    public static final String TAMAYO_HOUSE_Y = "KnYTamayoHouseY";
    public static final String TAMAYO_HOUSE_Z = "KnYTamayoHouseZ";
    public static final String TAMAYO_HOUSE_ROTATION = "KnYTamayoHouseRotation";
    private static final String TAMAYO_HOUSE_TEST_ACTIVE = "KnYTamayoHouseTestActive";
    private static final String TAMAYO_HOUSE_TEST_END_TICK = "KnYTamayoHouseTestEndTick";
    private static final String TAMAYO_MEDICINE_DIALOGUE_STARTED = "KnYTamayoMedicineDialogueStarted";
    private static final String TAMAYO_MEDICINE_DIALOGUE_START_TICK = "KnYTamayoMedicineDialogueStartTick";
    private static final String TAMAYO_RECEPTION_DIALOGUE_STARTED = "KnYTamayoReceptionDialogueStarted";
    private static final String TAMAYO_RECEPTION_DIALOGUE_START_TICK = "KnYTamayoReceptionDialogueStartTick";
    private static final String TAMAYO_AMBUSH_PRELUDE_STARTED = "KnYTamayoAmbushPreludeStarted";
    private static final String TAMAYO_AMBUSH_PRELUDE_START_TICK = "KnYTamayoAmbushPreludeStartTick";
    private static final String TAMAYO_RETURN_TRAPDOOR_REACHED = "KnYTamayoReturnTrapdoorReached";
    private static final String TAMAYO_RETURN_WAYPOINT_TRAPDOOR_REACHED =
        "KnYTamayoReturnWaypointTrapdoorReached";
    private static final String TAMAYO_BASEMENT_TRAPDOOR_REACHED = "KnYTamayoBasementTrapdoorReached";
    private static final String TAMAYO_HOUSE_FAILURE_HANDLED = "KnYTamayoHouseFailureHandled";
    private static final long TAMAYO_MEDICINE_DIALOGUE_COMPLETE_TICKS = 55L * 8L + 10L;
    private static final long TAMAYO_RECEPTION_DIALOGUE_COMPLETE_TICKS = 55L * 7L;
    private static final long TAMAYO_AMBUSH_PRELUDE_COMPLETE_TICKS = 45L * 3L;
    private static final String BASE_MOD_NAMESPACE = "kimetsunoyaiba";
    private static final String MOD_NAMESPACE = "kimetsunoyaibamultiplayer";

    private static final ResourceLocation VILLAGE_SWAMP = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "village_swamp");
    private static final ResourceLocation VANILLA_VILLAGE = ResourceLocation.fromNamespaceAndPath("minecraft", "village");
    private static final ResourceLocation MINESHAFT = ResourceLocation.fromNamespaceAndPath("minecraft", "mineshaft");
    private static final ResourceLocation KAMANUE_HIDEOUT =
        ResourceLocation.fromNamespaceAndPath(MOD_NAMESPACE, "kamanue_hideout");
    private static final ResourceLocation KAMANUE_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "kamanue");
    private static final ResourceLocation TAMAYO_HOUSE =
        ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "tamayo_house");
    private static final ResourceLocation TAMAYO_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "tamayo");
    private static final ResourceLocation YUSHIRO_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "yushiro");
    private static final ResourceLocation BASE_TAMAYO_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "tamayo");
    private static final ResourceLocation BASE_YUSHIRO_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "yushiro");
    private static final ResourceLocation SUSAMARU_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "susamaru");
    private static final ResourceLocation YAHABA_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "yahaba");
    private static final double TAMAYO_MARKER_RADIUS = 128.0D;
    private static final ResourceLocation SWAMP_DEMON_ID = ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "swamp_demon");
    private static final ResourceLocation SATOKOS_BOW = ResourceLocation.fromNamespaceAndPath("kimetsunoyaibamultiplayer", "satokos_bow");
    private static final String KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET = "swamp_demon_kidnappers_bog";
    private static final String KIDNAPPERS_BOG_SATOKO_SWAMP_DEMON_TARGET = "swamp_demon_kidnappers_bog_satoko";
    private static final String KIDNAPPERS_BOG_SWAMP_RESISTANCE_TAG = "KnYKidnappersBogSwampResistance10";
    private static final String KIDNAPPERS_BOG_DAYLIGHT_PAUSED_TAG = "KnYKidnappersBogDaylightPaused";
    private static final String KIDNAPPERS_BOG_PAUSED_DEMONS_TAG = "KnYKidnappersBogPausedDemons";
    private static final String KIDNAPPERS_BOG_DAYLIGHT_PAUSE_NOTICE_TICK = "KnYKidnappersBogDaylightPauseNoticeTick";
    private static final int KIDNAPPERS_BOG_SWAMP_RESISTANCE_AMPLIFIER = 9;
    private static final int SATOKOS_BOW_RESISTANCE_CHECK_INTERVAL_TICKS = 100;
    private static final long KIDNAPPERS_BOG_DAYLIGHT_PAUSE_NOTICE_INTERVAL = 20L * 30L;
    private static final double TAMAYO_RESTRAINED_DEMON_MAX_RADIUS = 10.0D;
    private static final int SMALL_STRUCTURE_ANCHOR_MAX_DISTANCE = 96;
    private static final int MEDIUM_STRUCTURE_ANCHOR_MAX_DISTANCE = 160;
    private static final int LARGE_STRUCTURE_ANCHOR_MAX_DISTANCE = 512;
    private static final int DEFAULT_STRUCTURE_ANCHOR_MAX_DISTANCE = 256;
    private static final int SLAYERS_BLOOD_DUNGEON_SEARCH_CHUNK_RADIUS = 32;
    private static final long SLAYERS_BLOOD_DUNGEON_RETRY_DELAY_TICKS = 20L * 60L;
    private static final double KAMANUE_FACE_PLAYER_RADIUS = 10.0D;
    private static final double KAZUMI_DUPLICATE_RADIUS = 50.0D;
    private static final double KAZUMI_QUEST_REUSE_RADIUS = 400.0D;
    private static final String KAMANUE_DIALOGUE_STARTED = "KnYPermanenceKamanueDialogueStarted";
    private static final String KAMANUE_DIALOGUE_START_TICK = "KnYPermanenceKamanueDialogueStartTick";
    private static final String KAMANUE_HOSTILE = "KnYPermanenceKamanueHostile";
    private static final String KAMANUE_DUNGEON_X = "KnYPermanenceKamanueDungeonX";
    private static final String KAMANUE_DUNGEON_Y = "KnYPermanenceKamanueDungeonY";
    private static final String KAMANUE_DUNGEON_Z = "KnYPermanenceKamanueDungeonZ";
    private static final long KAMANUE_DIALOGUE_COMPLETE_TICKS = 30L * 7L + 10L;

    private QuestScenarioActions() {
    }

    public static void storeCurrentStructureCenter(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        StructureLocationCache.getStructureAt(serverLevel, player.blockPosition()).ifPresent(cached -> {
            player.getPersistentData().putInt(CURRENT_STRUCTURE_X, cached.center.getX());
            player.getPersistentData().putInt(CURRENT_STRUCTURE_Y, cached.center.getY());
            player.getPersistentData().putInt(CURRENT_STRUCTURE_Z, cached.center.getZ());
        });
    }

    public static BlockPos getStoredStructureCenter(ServerPlayer player) {
        if (!player.getPersistentData().contains(CURRENT_STRUCTURE_X)) {
            return null;
        }
        return new BlockPos(
            player.getPersistentData().getInt(CURRENT_STRUCTURE_X),
            player.getPersistentData().getInt(CURRENT_STRUCTURE_Y),
            player.getPersistentData().getInt(CURRENT_STRUCTURE_Z)
        );
    }

    public static BlockPos findNearestVanillaVillage(ServerLevel level, BlockPos origin) {
        return findNearestStructure(level, origin, VANILLA_VILLAGE);
    }

    public static boolean isNearVanillaVillage(ServerPlayer player, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockPos village = findNearestVanillaVillage(serverLevel, player.blockPosition());
        return village != null && player.blockPosition().distSqr(village) <= radius * radius;
    }

    public static BlockPos findNearestSlayersBloodDungeon(ServerLevel level, BlockPos origin) {
        return level.findNearestMapStructure(
            QuestStructureTags.tagFor(KAMANUE_HIDEOUT),
            origin,
            SLAYERS_BLOOD_DUNGEON_SEARCH_CHUNK_RADIUS,
            false);
    }

    public static BlockPos getOrStoreSlayersBloodDungeon(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        if (player.getPersistentData().contains(SLAYERS_BLOOD_DUNGEON_X)) {
            return new BlockPos(
                player.getPersistentData().getInt(SLAYERS_BLOOD_DUNGEON_X),
                player.getPersistentData().getInt(SLAYERS_BLOOD_DUNGEON_Y),
                player.getPersistentData().getInt(SLAYERS_BLOOD_DUNGEON_Z)
            );
        }
        long now = serverLevel.getGameTime();
        if (player.getPersistentData().getLong(SLAYERS_BLOOD_DUNGEON_SEARCH_NEXT_TICK) > now) {
            return null;
        }
        BlockPos dungeon = findNearestSlayersBloodDungeon(serverLevel, player.blockPosition());
        if (dungeon == null) {
            player.getPersistentData().putLong(
                SLAYERS_BLOOD_DUNGEON_SEARCH_NEXT_TICK,
                now + SLAYERS_BLOOD_DUNGEON_RETRY_DELAY_TICKS);
            return null;
        }
        player.getPersistentData().remove(SLAYERS_BLOOD_DUNGEON_SEARCH_NEXT_TICK);
        player.getPersistentData().putInt(SLAYERS_BLOOD_DUNGEON_X, dungeon.getX());
        player.getPersistentData().putInt(SLAYERS_BLOOD_DUNGEON_Y, dungeon.getY());
        player.getPersistentData().putInt(SLAYERS_BLOOD_DUNGEON_Z, dungeon.getZ());
        return dungeon;
    }

    public static BlockPos getStoredSlayersBloodDungeon(ServerPlayer player) {
        if (player == null || !player.getPersistentData().contains(SLAYERS_BLOOD_DUNGEON_X)) {
            return null;
        }
        return new BlockPos(
            player.getPersistentData().getInt(SLAYERS_BLOOD_DUNGEON_X),
            player.getPersistentData().getInt(SLAYERS_BLOOD_DUNGEON_Y),
            player.getPersistentData().getInt(SLAYERS_BLOOD_DUNGEON_Z)
        );
    }

    public static boolean isInSlayersBloodDungeonCave(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockPos dungeon = getOrStoreSlayersBloodDungeon(player);
        if (dungeon == null) {
            return false;
        }
        int surfaceY = serverLevel.getHeight(Heightmap.Types.WORLD_SURFACE, player.getBlockX(), player.getBlockZ());
        double dx = player.getX() - (dungeon.getX() + 0.5D);
        double dz = player.getZ() - (dungeon.getZ() + 0.5D);
        return (dx * dx + dz * dz) <= 96.0D * 96.0D && player.getY() <= surfaceY - 10.0D;
    }

    public static void ensureKamanueSpawned(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos dungeon = getOrStoreSlayersBloodDungeon(player);
        if (dungeon == null) {
            return;
        }
        Entity existing = findKamanueNearDungeon(serverLevel, dungeon, 100.0D);
        if (existing == null) {
            existing = findKamanue(player, 192.0D);
        }
        if (existing != null) {
            claimKamanueForQuest(existing, dungeon);
            return;
        }
        BlockPos spawnPos = findKamanueMarker(serverLevel, dungeon, "kamanue_center");
        if (spawnPos == null) {
            return;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(KAMANUE_ID).orElse(null);
        if (entityType == null) {
            return;
        }
        Entity entity = entityType.create(serverLevel);
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        claimKamanueForQuest(entity, dungeon);
        entity.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        makePersistent(entity);
        living.setHealth(living.getMaxHealth());
        applyKamanueResistance(living);
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setTarget(null);
            mob.setLastHurtByMob(null);
        }
        serverLevel.addFreshEntity(entity);
    }

    public static BlockPos findKamanuePosition(ServerPlayer player) {
        Entity kamanue = findKamanueForPlayer(player, 256.0D);
        return kamanue == null ? null : kamanue.blockPosition();
    }

    public static BlockPos resolveSlayersBloodDungeonMarker(ServerPlayer player) {
        BlockPos dungeon = getOrStoreSlayersBloodDungeon(player);
        if (dungeon == null) {
            return null;
        }
        BlockPos entrance = findKamanueMarker((ServerLevel) player.level(), dungeon, "kamanue_entrance");
        if (entrance != null && player.distanceToSqr(entrance.getX(), entrance.getY(), entrance.getZ())
                > 12.0D * 12.0D) {
            return entrance;
        }
        return findKamanuePosition(player);
    }

    /** Handles natural Kamanue spawns so each hideout has at most one. */
    public static boolean handleNaturalKamanueSpawn(Mob entity, ServerLevel level, BlockPos pos) {
        BlockPos dungeon = findNearestSlayersBloodDungeon(level, pos);
        if (dungeon == null || entity.blockPosition().distSqr(dungeon) > 128.0D * 128.0D) {
            return false;
        }
        // Natural Kamanue spawning is suppressed while a player is inside or
        // near the hideout. Quest-controlled spawning is handled separately.
        if (level.players().stream().anyMatch(player ->
                player.distanceToSqr(dungeon.getX() + 0.5D, dungeon.getY() + 0.5D,
                    dungeon.getZ() + 0.5D) < 128.0D * 128.0D)) {
            return true;
        }
        if (findKamanueNearDungeon(level, dungeon, 100.0D) != null) {
            return true;
        }
        BlockPos center = findKamanueMarker(level, dungeon, "kamanue_center");
        if (center == null) {
            return true;
        }
        entity.moveTo(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D,
            entity.getYRot(), entity.getXRot());
        claimKamanueForQuest(entity, dungeon);
        return false;
    }

    public static void setKamanueHeldItem(ServerPlayer player, ItemStack stack) {
        Entity kamanue = findKamanueForPlayer(player, 256.0D);
        if (!(kamanue instanceof LivingEntity living)) {
            return;
        }
        living.setItemSlot(EquipmentSlot.MAINHAND, stack == null ? ItemStack.EMPTY : stack.copy());
        if (living instanceof Mob mob) {
            mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
    }

    public static void clearKamanueHeldItem(ServerPlayer player) {
        setKamanueHeldItem(player, ItemStack.EMPTY);
    }

    public static void ensureOrochiCompanion(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        OrochiEntity existing = OrochiEntity.findOwnedOrochi(player);
        if (existing != null) {
            existing.setOrderedToSit(false);
            existing.setPersistenceRequired();
            return;
        }

        OrochiEntity orochi = ModEntities.OROCHI.get().create(serverLevel);
        if (orochi == null) {
            return;
        }
        orochi.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        orochi.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(player.blockPosition()),
            MobSpawnType.MOB_SUMMONED, null, null);
        orochi.tame(player);
        orochi.setOrderedToSit(false);
        orochi.setPersistenceRequired();
        orochi.setHealth(orochi.getMaxHealth());
        serverLevel.addFreshEntity(orochi);
    }

    public static boolean startKamanueDialogue(ServerPlayer player) {
        if (player.getPersistentData().getBoolean(KAMANUE_DIALOGUE_STARTED)) {
            return true;
        }
        Entity kamanue = findKamanueForPlayer(player, 12.0D);
        if (kamanue == null) {
            return false;
        }
        if (kamanue instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setTarget(null);
        }
        List<Component> messages = List.of(
            Component.literal("§c[Kamanue] §fAh... another demon..."),
            Component.literal("§c[Kamanue] §fYou haven't fought many Demon Slayers yet, have you?"),
            Component.literal("§c[Kamanue] §fHumans are weak. Demon Slayers are different."),
            Component.literal("§c[Kamanue] §fI want you to bring one here."),
            Component.literal("§6[" + player.getName().getString() + "] §fDead?"),
            Component.literal("§c[Kamanue] §fYes. I wish to study their dying breath."),
            Component.literal("§c[Kamanue] §fBring me a slayer and I'll teach you something useful.")
        );
        long now = player.level().getGameTime();
        for (ServerPlayer involved : QuestProgressionManager.getPlayersSharingSlayersBlood(player, 128.0D)) {
            involved.getPersistentData().putBoolean(KAMANUE_DIALOGUE_STARTED, true);
            involved.getPersistentData().putLong(KAMANUE_DIALOGUE_START_TICK, now);
            sendDelayedMessages(involved, messages, 30);
        }
        return true;
    }

    public static boolean isKamanueDialogueComplete(ServerPlayer player, QuestRuntimeContext context) {
        if (!player.getPersistentData().getBoolean(KAMANUE_DIALOGUE_STARTED)) {
            return false;
        }
        return player.level().getGameTime() >= player.getPersistentData().getLong(KAMANUE_DIALOGUE_START_TICK)
            + KAMANUE_DIALOGUE_COMPLETE_TICKS;
    }

    public static void completeKamanueDialogue(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().remove(KAMANUE_DIALOGUE_STARTED);
        player.getPersistentData().remove(KAMANUE_DIALOGUE_START_TICK);
        player.sendSystemMessage(Component.literal("§aQuest Update: §fKill a Demon Slayer and return their remains to Kamanue."));
    }

    public static void resetSlayersBloodDialogueState(ServerPlayer player) {
        player.getPersistentData().remove(KAMANUE_DIALOGUE_STARTED);
        player.getPersistentData().remove(KAMANUE_DIALOGUE_START_TICK);
    }

    public static void resetSlayersBloodKamanueState(ServerPlayer player) {
        resetSlayersBloodDialogueState(player);
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos dungeon = getStoredSlayersBloodDungeon(player);
        Entity kamanue = findKamanueNearDungeon(serverLevel, dungeon, 100.0D);
        if (!(kamanue instanceof Mob mob)) {
            return;
        }
        kamanue.getPersistentData().putBoolean(KAMANUE_HOSTILE, false);
        kamanue.getPersistentData().putString(QUEST_TARGET_ID_TAG, "kamanue");
        mob.setNoAi(true);
        mob.setTarget(null);
        mob.setLastHurtByMob(null);
        mob.getNavigation().stop();
    }

    public static void despawnKamanueWithMugenDoor(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Entity kamanue = findKamanueForPlayer(player, 256.0D);
        if (!(kamanue instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }

        BlockPos position = living.blockPosition();
        serverLevel.addFreshEntity(MugenDoorEntity.createForcedTeleportation(serverLevel, position));
        kamanue.discard();
    }

    public static void tickKamanueNeutrality(ServerPlayer player, QuestRuntimeContext context) {
        Entity kamanue = findKamanueForPlayer(player, 256.0D);
        if (!(kamanue instanceof Mob mob) || kamanue.getPersistentData().getBoolean(KAMANUE_HOSTILE)) {
            return;
        }
        mob.setTarget(null);
        mob.setLastHurtByMob(null);
        mob.getNavigation().stop();
        mob.setNoAi(true);

        if (!(mob.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Player nearestPlayer = serverLevel.getEntitiesOfClass(
                Player.class,
                new AABB(mob.blockPosition()).inflate(KAMANUE_FACE_PLAYER_RADIUS),
                candidate -> candidate.isAlive())
            .stream()
            .min(Comparator.comparingDouble((Player candidate) -> candidate.distanceToSqr(mob)))
            .orElse(null);
        if (nearestPlayer != null) {
            MovementHelper.lookAt(mob, nearestPlayer.getEyePosition());
        }
    }

    public static boolean isQuestKamanue(Entity entity) {
        return entity != null
            && "kamanue".equals(entity.getPersistentData().getString(QUEST_NPC_ID_TAG))
            && KAMANUE_ID.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
    }

    public static boolean isQuestKamanueHostile(Entity entity) {
        return isQuestKamanue(entity) && entity.getPersistentData().getBoolean(KAMANUE_HOSTILE);
    }

    public static void makeKamanueHostile(ServerPlayer player, LivingEntity kamanue) {
        if (kamanue == null) {
            return;
        }
        kamanue.getPersistentData().putBoolean(KAMANUE_HOSTILE, true);
        kamanue.getPersistentData().putString(QUEST_TARGET_ID_TAG, "hostile_kamanue");
        player.sendSystemMessage(Component.literal("§c[Kamanue] §fYou will die for this"));
        if (kamanue instanceof Mob mob) {
            mob.setNoAi(false);
            mob.setTarget(player);
            mob.setLastHurtByMob(player);
        }
    }

    public static void ensureKazumiSpawned(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos center = getStoredStructureCenter(player);
        if (center == null) {
            center = findNearestStructure(serverLevel, player.blockPosition(), VILLAGE_SWAMP);
        }
        if (center == null) {
            center = player.blockPosition();
        }

        KazumiEntity existing = findNearestKazumi(serverLevel, center, KAZUMI_QUEST_REUSE_RADIUS);
        if (existing == null) {
            existing = findNearestKazumi(serverLevel, player.blockPosition(), KAZUMI_QUEST_REUSE_RADIUS);
        }
        if (existing != null) {
            claimKazumiForQuest(existing);
            return;
        }

        BlockPos spawnPos = findRandomSurfacePosition(serverLevel, center, 24, 12);
        existing = findNearestKazumi(serverLevel, spawnPos, KAZUMI_DUPLICATE_RADIUS);
        if (existing != null) {
            claimKazumiForQuest(existing);
            return;
        }

        KazumiEntity kazumi = ModEntities.KAZUMI.get().create(serverLevel);
        if (kazumi == null) {
            return;
        }

        claimKazumiForQuest(kazumi);
        kazumi.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        serverLevel.addFreshEntity(kazumi);
    }

    public static void makeKazumiLookAtPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        KazumiEntity kazumi = findNearestKazumi(serverLevel, player);
        if (kazumi == null) {
            return;
        }
        // Stop AI so Kazumi stands still, but keep the entity alive and responsive
        kazumi.setNoAi(true);
        // Make Kazumi face the player
        kazumi.getLookControl().setLookAt(player);
        kazumi.yHeadRot = kazumi.getYRot();
        kazumi.yBodyRot = kazumi.getYRot();
    }

    public static void makeKazumiWalkToRandomSpot(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        KazumiEntity kazumi = findNearestKazumi(serverLevel, player);
        if (kazumi == null) {
            return;
        }

        // Enable AI again
        kazumi.setNoAi(false);

        // Pick a random spot in the swamp village
        BlockPos center = getStoredStructureCenter(player);
        if (center == null) {
            center = findNearestStructure(serverLevel, player.blockPosition(), VILLAGE_SWAMP);
        }
        if (center == null) {
            return;
        }

        BlockPos targetPos = findRandomSurfacePosition(serverLevel, center, 30, 20);
        kazumi.getPersistentData().putInt("KnYKazumiTargetX", targetPos.getX());
        kazumi.getPersistentData().putInt("KnYKazumiTargetY", targetPos.getY());
        kazumi.getPersistentData().putInt("KnYKazumiTargetZ", targetPos.getZ());
        kazumi.getPersistentData().putBoolean("KnYKazumiWalking", true);
    }

    /**
     * Continuously updates Kazumi's pathfinding toward his target spot.
     * Also teleports Kazumi to the target if the player reaches it first.
     * Should be called every tick during the talk_to_kazumi step after dialog ends.
     */
    public static void tickKazumiPathing(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        KazumiEntity kazumi = findNearestKazumi(serverLevel, player);
        if (kazumi == null) {
            return;
        }

        int tx = kazumi.getPersistentData().getInt("KnYKazumiTargetX");
        int ty = kazumi.getPersistentData().getInt("KnYKazumiTargetY");
        int tz = kazumi.getPersistentData().getInt("KnYKazumiTargetZ");
        if (tx == 0 && ty == 0 && tz == 0) {
            return; // No target set
        }

        BlockPos targetPos = new BlockPos(tx, ty, tz);

        // Check if player reached the target location first
        if (player.blockPosition().distSqr(targetPos) <= 100.0D) {
            // Teleport Kazumi to the target if he's not already close
            if (kazumi.blockPosition().distSqr(targetPos) > 100.0D) {
                kazumi.teleportToWithTicket(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D);
            }
            resetKazumiSpeed(kazumi);
            kazumi.getPersistentData().putBoolean("KnYKazumiWalking", false);
            return;
        }

        // Continuously give Kazumi the pathfinding goal
        if (kazumi.getNavigation().isDone() || kazumi.getNavigation().isStuck()) {
            // Increase speed temporarily so he actually moves
            kazumi.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.45D);
            kazumi.getNavigation().moveTo(targetPos.getX() + 0.5D, targetPos.getY(), targetPos.getZ() + 0.5D, 1.2D);
        }
    }

    /**
     * Resets Kazumi's movement speed to normal. Should be called when he reaches the destination.
     */
    public static void resetKazumiSpeed(KazumiEntity kazumi) {
        if (kazumi != null && kazumi.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            kazumi.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.22D);
        }
    }

    /**
     * Returns the coordinates where Kazumi is walking to, formatted as "X ~ Z".
     * Returns null if no target is set.
     */
    public static String getKazumiTargetCoordinates(ServerPlayer player) {
        KazumiEntity kazumi = findNearestKazumi((ServerLevel) player.level(), player);
        if (kazumi == null) {
            return null;
        }
        int tx = kazumi.getPersistentData().getInt("KnYKazumiTargetX");
        int ty = kazumi.getPersistentData().getInt("KnYKazumiTargetY");
        int tz = kazumi.getPersistentData().getInt("KnYKazumiTargetZ");
        if (tx == 0 && ty == 0 && tz == 0) {
            return null;
        }
        return tx + " ~ " + tz;
    }

    public static boolean isKazumiWalking(ServerPlayer player) {
        KazumiEntity kazumi = findNearestKazumi((ServerLevel) player.level(), player);
        return kazumi != null && kazumi.getPersistentData().getBoolean("KnYKazumiWalking");
    }

    public static boolean isKazumiNearTarget(ServerPlayer player, double maxDistance) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        KazumiEntity kazumi = findNearestKazumi(serverLevel, player);
        if (kazumi == null) {
            return false;
        }
        int tx = kazumi.getPersistentData().getInt("KnYKazumiTargetX");
        int ty = kazumi.getPersistentData().getInt("KnYKazumiTargetY");
        int tz = kazumi.getPersistentData().getInt("KnYKazumiTargetZ");
        if (tx == 0 && ty == 0 && tz == 0) {
            return false;
        }
        BlockPos target = new BlockPos(tx, ty, tz);
        boolean isNear = player.blockPosition().distSqr(target) <= (maxDistance * maxDistance);
        if (isNear) {
            resetKazumiSpeed(kazumi);
            kazumi.getPersistentData().putBoolean("KnYKazumiWalking", false);
        }
        return isNear;
    }

    public static boolean isKazumiAlive(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        KazumiEntity kazumi = findNearestKazumi(serverLevel, player);
        return kazumi != null && kazumi.isAlive();
    }

    private static KazumiEntity findNearestKazumi(ServerLevel serverLevel, ServerPlayer player) {
        KazumiEntity kazumi = findNearestKazumi(serverLevel, player.blockPosition(), KAZUMI_QUEST_REUSE_RADIUS);
        if (kazumi != null) {
            claimKazumiForQuest(kazumi);
        }
        return kazumi;
    }

    private static KazumiEntity findNearestKazumi(ServerLevel serverLevel, BlockPos origin, double radius) {
        List<KazumiEntity> kazumis = serverLevel.getEntitiesOfClass(KazumiEntity.class,
            new AABB(origin).inflate(radius),
            entity -> entity.isAlive() && !entity.isRemoved());
        if (kazumis.isEmpty()) {
            return null;
        }
        return kazumis.stream()
            .min(java.util.Comparator.comparingDouble(entity -> entity.blockPosition().distSqr(origin)))
            .orElse(null);
    }

    private static Entity findKamanue(ServerPlayer player, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.getEntities((Entity) null,
                new AABB(player.blockPosition()).inflate(radius),
                entity -> isQuestKamanue(entity) && entity.isAlive())
            .stream()
            .min(Comparator.comparingDouble(player::distanceToSqr))
            .orElse(null);
    }

    private static Entity findKamanueForPlayer(ServerPlayer player, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        BlockPos dungeon = getOrStoreSlayersBloodDungeon(player);
        Entity byDungeon = findKamanueNearDungeon(serverLevel, dungeon, 100.0D);
        if (byDungeon != null && player.distanceToSqr(byDungeon) <= radius * radius) {
            claimKamanueForQuest(byDungeon, dungeon);
            return byDungeon;
        }
        return findKamanue(player, radius);
    }

    private static Entity findKamanueNearDungeon(ServerLevel serverLevel, BlockPos dungeon, double radius) {
        if (dungeon == null) {
            return null;
        }
        return serverLevel.getEntities((Entity) null,
                new AABB(dungeon).inflate(radius),
                entity -> isQuestKamanue(entity) && entity.isAlive())
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.blockPosition().distSqr(dungeon)))
            .orElse(null);
    }

    private static void claimKamanueForQuest(Entity entity, BlockPos dungeon) {
        entity.getPersistentData().putString(QUEST_NPC_ID_TAG, "kamanue");
        entity.setInvulnerable(true);
        if (!entity.getPersistentData().contains(KAMANUE_HOSTILE)) {
            entity.getPersistentData().putBoolean(KAMANUE_HOSTILE, false);
        }
        if (dungeon != null) {
            entity.getPersistentData().putInt(KAMANUE_DUNGEON_X, dungeon.getX());
            entity.getPersistentData().putInt(KAMANUE_DUNGEON_Y, dungeon.getY());
            entity.getPersistentData().putInt(KAMANUE_DUNGEON_Z, dungeon.getZ());
        }
        entity.setCustomName(Component.literal("Kamanue"));
        entity.setCustomNameVisible(true);
        if (entity instanceof LivingEntity living) {
            applyKamanueResistance(living);
        }
        makePersistent(entity);
    }

    private static void applyKamanueResistance(LivingEntity living) {
        if (living == null) {
            return;
        }
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 2, false, false, false));
    }

    private static BlockPos findUndergroundSpawnNear(ServerLevel level, BlockPos center, int horizontalRadius, int verticalRadius) {
        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, center.getX(), center.getZ());
        int minY = Math.max(level.getMinBuildHeight() + 2, center.getY() - verticalRadius);
        int maxY = Math.min(surfaceY - 8, center.getY() + verticalRadius);
        if (maxY < minY) {
            maxY = surfaceY - 8;
            minY = Math.max(level.getMinBuildHeight() + 2, maxY - verticalRadius * 2);
        }

        for (int radius = 0; radius <= horizontalRadius; radius += 4) {
            for (int dx = -radius; dx <= radius; dx += 4) {
                for (int dz = -radius; dz <= radius; dz += 4) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    int x = center.getX() + dx;
                    int z = center.getZ() + dz;
                    for (int y = maxY; y >= minY; y--) {
                        BlockPos candidate = new BlockPos(x, y, z);
                        if (isUndergroundSpawnSpace(level, candidate)) {
                            return candidate;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean isUndergroundSpawnSpace(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        return level.getBlockState(pos.below()).isSolidRender(level, pos.below())
            && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
            && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
            && !level.canSeeSky(pos);
    }

    private static void claimKazumiForQuest(KazumiEntity kazumi) {
        kazumi.getPersistentData().putString(QUEST_NPC_ID_TAG, "kazumi");
        if (kazumi.getCustomName() == null) {
            kazumi.setCustomName(Component.literal("Kazumi"));
        }
        kazumi.setCustomNameVisible(true);
    }

    /**
     * Queues delayed messages for a player. The messages will be delivered by the quest tick handler.
     * Format: stores message index and target tick in persistent data.
     */
    public static void sendDelayedMessages(ServerPlayer player, List<Component> messages, int delayTicks) {
        if (messages.isEmpty()) return;
        
        // Store messages as NBT
        net.minecraft.nbt.ListTag messagesTag = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < messages.size(); i++) {
            net.minecraft.nbt.CompoundTag msgTag = new net.minecraft.nbt.CompoundTag();
            msgTag.putString("text", Component.Serializer.toJson(messages.get(i)));
            msgTag.putLong("deliverAt", ((ServerLevel) player.level()).getGameTime() + (long) i * delayTicks);
            messagesTag.add(msgTag);
        }
        player.getPersistentData().put("KnYDelayedMessages", messagesTag);
        player.getPersistentData().putInt("KnYDelayedMessageIndex", 0);
        player.getPersistentData().putLong("KnYKazumiDialogStartTick", ((ServerLevel) player.level()).getGameTime());
    }

    /**
     * Processes any queued delayed messages for the player. Should be called from onTick.
     */
    public static void processDelayedMessages(ServerPlayer player) {
        if (!player.getPersistentData().contains("KnYDelayedMessages")) {
            return;
        }
        
        net.minecraft.nbt.ListTag messagesTag = player.getPersistentData().getList("KnYDelayedMessages", net.minecraft.nbt.Tag.TAG_COMPOUND);
        int index = player.getPersistentData().getInt("KnYDelayedMessageIndex");
        long currentTick = ((ServerLevel) player.level()).getGameTime();
        
        while (index < messagesTag.size()) {
            net.minecraft.nbt.CompoundTag msgTag = messagesTag.getCompound(index);
            long deliverAt = msgTag.getLong("deliverAt");
            if (currentTick >= deliverAt) {
                String json = msgTag.getString("text");
                Component msg = Component.Serializer.fromJson(json);
                if (msg != null) {
                    player.sendSystemMessage(msg);
                }
                index++;
            } else {
                break;
            }
        }
        
        player.getPersistentData().putInt("KnYDelayedMessageIndex", index);
        
        // Clean up if all messages delivered
        if (index >= messagesTag.size()) {
            player.getPersistentData().remove("KnYDelayedMessages");
            player.getPersistentData().remove("KnYDelayedMessageIndex");
        }
    }

    public static void ensureSwampDemonSpawned(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel) || !serverLevel.isNight()) {
            return;
        }

        BlockPos center = getStoredStructureCenter(player);
        if (center == null) {
            center = findNearestStructure(serverLevel, player.blockPosition(), VILLAGE_SWAMP);
        }
        if (center == null) {
            return;
        }

        List<Entity> existing = serverLevel.getEntities((Entity) null,
            new net.minecraft.world.phys.AABB(center).inflate(128.0D),
            entity -> KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG)));
        if (!existing.isEmpty()) {
            if (hasSatokosBow(player, context)) {
                removeKidnappersBogSwampDemonResistanceNear(player, 256.0D);
            } else {
                existing.stream()
                    .filter(LivingEntity.class::isInstance)
                    .map(LivingEntity.class::cast)
                    .forEach(QuestScenarioActions::applyKidnappersBogSwampDemonResistance);
            }
            return;
        }

        SwampDemonEntity entity = ModEntities.SWAMP_DEMON.get().create(serverLevel);
        if (entity == null) {
            return;
        }

        BlockPos spawnPos = findRandomSurfacePosition(serverLevel, center, 28, 16);
        entity.getPersistentData().putString(QUEST_TARGET_ID_TAG, KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET);
        entity.setCustomName(Component.literal("Swamp Demon"));
        entity.setCustomNameVisible(true);
        entity.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        applyKidnappersBogSwampDemonResistance(entity);
        serverLevel.addFreshEntity(entity);
    }

    /**
     * Spawns the main quest-targeted swamp demon (Numa) near the player for the encounter step.
     * The Satoko's Bow target is spawned separately inside the swamp domain.
     */
    public static void spawnSwampDemonEncounter(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Check if already spawned
        List<Entity> existing = serverLevel.getEntities((Entity) null,
            new net.minecraft.world.phys.AABB(player.blockPosition()).inflate(100.0D),
            entity -> KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG)));
        if (!existing.isEmpty()) {
            if (hasSatokosBow(player, context)) {
                removeKidnappersBogSwampDemonResistanceNear(player, 256.0D);
            } else {
                existing.stream()
                    .filter(LivingEntity.class::isInstance)
                    .map(LivingEntity.class::cast)
                    .forEach(QuestScenarioActions::applyKidnappersBogSwampDemonResistance);
            }
            return;
        }

        SwampDemonEntity demon = ModEntities.SWAMP_DEMON.get().create(serverLevel);
        if (demon == null) {
            return;
        }

        // Spawn within 50 blocks of the player
        BlockPos spawnPos = findRandomSurfacePosition(serverLevel, player.blockPosition(), 50, 16);
        demon.getPersistentData().putString(QUEST_TARGET_ID_TAG, KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET);
        //demon.setCustomName(Component.literal("Numa, the Swamp Demon"));
        //demon.setCustomNameVisible(true);
        demon.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        demon.setPersistenceRequired();
        demon.setTarget(player);
        demon.setHealth(demon.getMaxHealth());
        applyKidnappersBogSwampDemonResistance(demon);
        serverLevel.addFreshEntity(demon);
    }

    public static boolean pauseKidnappersBogSwampDemonsForDaylight(ServerPlayer player, QuestRuntimeContext context,
                                                                   List<ServerPlayer> involvedPlayers) {
        if (player == null || player.server == null || context == null || hasSatokosBowInGroup(involvedPlayers)) {
            return false;
        }
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null || !overworld.isDay()) {
            return false;
        }

        List<SwampDemonEntity> demons = findKidnappersBogOverworldSwampDemons(player, overworld, 320.0D);
        ListTag savedDemons = new ListTag();
        for (SwampDemonEntity demon : demons) {
            savedDemons.add(savePausedKidnappersBogDemon(demon));
        }

        List<ServerPlayer> players = involvedPlayers == null || involvedPlayers.isEmpty()
            ? List.of(player)
            : involvedPlayers;
        for (ServerPlayer involved : players) {
            involved.getPersistentData().putBoolean(KIDNAPPERS_BOG_DAYLIGHT_PAUSED_TAG, true);
            involved.getPersistentData().put(KIDNAPPERS_BOG_PAUSED_DEMONS_TAG, savedDemons.copy());
            maybeSendKidnappersBogDaylightPauseMessage(involved);
        }
        for (SwampDemonEntity demon : demons) {
            demon.discard();
        }
        return true;
    }

    public static boolean isKidnappersBogPausedForDaylight(ServerPlayer player) {
        return player != null && player.getPersistentData().getBoolean(KIDNAPPERS_BOG_DAYLIGHT_PAUSED_TAG);
    }

    public static boolean resumeKidnappersBogSwampDemonsAfterDaylight(ServerPlayer player, QuestRuntimeContext context) {
        if (player == null || player.server == null || context == null || !isKidnappersBogPausedForDaylight(player)) {
            return false;
        }
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null || !overworld.isNight()) {
            return false;
        }

        ListTag savedDemons = player.getPersistentData().getList(KIDNAPPERS_BOG_PAUSED_DEMONS_TAG, Tag.TAG_COMPOUND);
        boolean restoredAny = false;
        for (int i = 0; i < savedDemons.size(); i++) {
            if (restorePausedKidnappersBogDemon(player, overworld, savedDemons.getCompound(i))) {
                restoredAny = true;
            }
        }
        clearKidnappersBogDaylightPause(player);
        if (!restoredAny) {
            spawnSwampDemonEncounter(player, context);
        }
        player.sendSystemMessage(Component.literal("§7Night falls. The swamp demon resurfaces."));
        return true;
    }

    public static void clearKidnappersBogDaylightPause(ServerPlayer player) {
        if (player == null) {
            return;
        }
        player.getPersistentData().remove(KIDNAPPERS_BOG_DAYLIGHT_PAUSED_TAG);
        player.getPersistentData().remove(KIDNAPPERS_BOG_PAUSED_DEMONS_TAG);
        player.getPersistentData().remove(KIDNAPPERS_BOG_DAYLIGHT_PAUSE_NOTICE_TICK);
    }

    public static void cleanupQuestStageEntities(ServerPlayer player, String groupId, String stageId) {
        if (player == null || player.server == null || groupId == null || stageId == null) {
            return;
        }
        if ("cruel".equals(groupId) && "kidnappers_bog".equals(stageId)) {
            cleanupKidnappersBogEntities(player);
        } else if ("cruel".equals(groupId) && "asakusa".equals(stageId)) {
            cleanupAsakusaEntities(player);
        } else if ("permanence".equals(groupId) && "slayers_blood".equals(stageId)) {
            cleanupSlayersBloodEntities(player);
        } else if ("cruel".equals(groupId) && "tsuzumi_mansion".equals(stageId)) {
            TsuzumiMansionScenario.cleanupForRestart(player);
        }
    }

    private static boolean hasSatokosBowInGroup(List<ServerPlayer> players) {
        if (players == null) {
            return false;
        }
        return players.stream().anyMatch(candidate -> hasSatokosBow(candidate, null));
    }

    private static void maybeSendKidnappersBogDaylightPauseMessage(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        long now = serverLevel.getGameTime();
        long lastNotice = player.getPersistentData().getLong(KIDNAPPERS_BOG_DAYLIGHT_PAUSE_NOTICE_TICK);
        if (now - lastNotice < KIDNAPPERS_BOG_DAYLIGHT_PAUSE_NOTICE_INTERVAL) {
            return;
        }
        player.getPersistentData().putLong(KIDNAPPERS_BOG_DAYLIGHT_PAUSE_NOTICE_TICK, now);
        player.sendSystemMessage(Component.literal("§7Daylight forces the swamp demon beneath the bog. The mission will resume at night."));
    }

    private static List<SwampDemonEntity> findKidnappersBogOverworldSwampDemons(ServerPlayer player, ServerLevel overworld,
                                                                                double radius) {
        BlockPos center = getStoredStructureCenter(player);
        if (center == null) {
            center = player.blockPosition();
        }
        AABB searchArea = new AABB(center).inflate(radius);
        List<SwampDemonEntity> mainDemons = overworld.getEntitiesOfClass(
            SwampDemonEntity.class,
            searchArea,
            demon -> demon.isAlive() && isKidnappersBogQuestSwampDemon(demon)
        );
        return overworld.getEntitiesOfClass(
            SwampDemonEntity.class,
            searchArea,
            demon -> demon.isAlive()
                && (isKidnappersBogQuestSwampDemon(demon)
                || isNearbyKidnappersBogClone(demon, mainDemons, 64.0D))
        );
    }

    private static boolean isNearbyKidnappersBogClone(SwampDemonEntity demon, List<SwampDemonEntity> mainDemons,
                                                      double radius) {
        if (demon == null || mainDemons == null || mainDemons.isEmpty()) {
            return false;
        }
        if (!demon.isSplitClone() && !demon.getPersistentData().getBoolean(KIDNAPPERS_BOG_QUEST_SWAMP_CLONE_TAG)) {
            return false;
        }
        double radiusSqr = radius * radius;
        return mainDemons.stream().anyMatch(main -> main != demon && main.distanceToSqr(demon) <= radiusSqr);
    }

    private static CompoundTag savePausedKidnappersBogDemon(SwampDemonEntity demon) {
        CompoundTag tag = new CompoundTag();
        String targetKey = demon.getPersistentData().getString(QUEST_TARGET_ID_TAG);
        tag.putString("TargetKey", targetKey == null || targetKey.isBlank()
            ? KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET
            : targetKey);
        tag.putFloat("Health", Math.max(1.0F, demon.getHealth()));
        tag.putBoolean("SplitClone", demon.isSplitClone());
        tag.putInt("TextureVariant", demon.getTextureVariant());
        tag.putDouble("X", demon.getX());
        tag.putDouble("Y", demon.getY());
        tag.putDouble("Z", demon.getZ());
        tag.putFloat("Yaw", demon.getYRot());
        tag.putFloat("Pitch", demon.getXRot());
        return tag;
    }

    private static boolean restorePausedKidnappersBogDemon(ServerPlayer player, ServerLevel overworld, CompoundTag tag) {
        if (tag == null) {
            return false;
        }
        SwampDemonEntity demon = ModEntities.SWAMP_DEMON.get().create(overworld);
        if (demon == null) {
            return false;
        }
        double x = tag.getDouble("X");
        double y = tag.getDouble("Y");
        double z = tag.getDouble("Z");
        if (x == 0.0D && y == 0.0D && z == 0.0D) {
            BlockPos center = getStoredStructureCenter(player);
            if (center == null) {
                center = player.blockPosition();
            }
            BlockPos spawnPos = findRandomSurfacePosition(overworld, center, 28, 16);
            x = spawnPos.getX() + 0.5D;
            y = spawnPos.getY();
            z = spawnPos.getZ() + 0.5D;
        }
        demon.moveTo(x, y, z, tag.getFloat("Yaw"), tag.getFloat("Pitch"));
        demon.getPersistentData().putString(QUEST_TARGET_ID_TAG, tag.getString("TargetKey"));
        demon.getPersistentData().putBoolean(KIDNAPPERS_BOG_QUEST_SWAMP_CLONE_TAG, tag.getBoolean("SplitClone"));
        demon.setSplitClone(tag.getBoolean("SplitClone"));
        demon.setTextureVariant(tag.getInt("TextureVariant"));
        demon.setPersistenceRequired();
        demon.setTarget(player);
        demon.setHealth(Math.min(Math.max(1.0F, tag.getFloat("Health")), demon.getMaxHealth()));
        applyKidnappersBogSwampDemonResistance(demon);
        return overworld.addFreshEntity(demon);
    }

    public static void applyKidnappersBogSwampDemonResistance(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        entity.addEffect(new MobEffectInstance(
            MobEffects.DAMAGE_RESISTANCE,
            Integer.MAX_VALUE,
            KIDNAPPERS_BOG_SWAMP_RESISTANCE_AMPLIFIER,
            false,
            false,
            false
        ));
        entity.getPersistentData().putBoolean(KIDNAPPERS_BOG_SWAMP_RESISTANCE_TAG, true);
    }

    public static void tickSatokosBowSwampDemonResistanceRemoval(ServerPlayer player) {
        if (player == null || player.level().isClientSide() || player.tickCount % SATOKOS_BOW_RESISTANCE_CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        if (!hasSatokosBow(player, null)) {
            return;
        }
        removeKidnappersBogSwampDemonResistanceNear(player, 256.0D);
    }

    public static void removeKidnappersBogSwampDemonResistanceNear(ServerPlayer player, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        AABB searchArea = new AABB(player.blockPosition()).inflate(radius);
        List<SwampDemonEntity> demons = serverLevel.getEntitiesOfClass(
            SwampDemonEntity.class,
            searchArea,
            demon -> demon.isAlive() && isKidnappersBogMainSwampDemon(demon)
        );
        for (SwampDemonEntity demon : demons) {
            removeKidnappersBogSwampDemonResistance(demon);
        }
    }

    private static void removeKidnappersBogSwampDemonResistance(LivingEntity entity) {
        if (entity == null || !entity.getPersistentData().getBoolean(KIDNAPPERS_BOG_SWAMP_RESISTANCE_TAG)) {
            return;
        }
        MobEffectInstance resistance = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (resistance != null && resistance.getAmplifier() == KIDNAPPERS_BOG_SWAMP_RESISTANCE_AMPLIFIER) {
            entity.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        }
        entity.getPersistentData().remove(KIDNAPPERS_BOG_SWAMP_RESISTANCE_TAG);
    }

    public static boolean isKidnappersBogMainSwampDemon(Entity entity) {
        return entity != null
            && KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG));
    }

    public static boolean isKidnappersBogSatokoSwampDemon(Entity entity) {
        return entity != null
            && KIDNAPPERS_BOG_SATOKO_SWAMP_DEMON_TARGET.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG));
    }

    public static boolean shouldPropagateQuestTargetToSwampDemonClone(String targetKey) {
        return KIDNAPPERS_BOG_MAIN_SWAMP_DEMON_TARGET.equals(targetKey);
    }

    public static boolean isKidnappersBogMainSwampDemonAliveNear(ServerPlayer player, Entity center, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel) || center == null) {
            return false;
        }
        AABB searchArea = new AABB(center.blockPosition()).inflate(radius);
        List<SwampDemonEntity> demons = serverLevel.getEntitiesOfClass(
            SwampDemonEntity.class,
            searchArea,
            demon -> demon.isAlive() && isKidnappersBogMainSwampDemon(demon)
        );
        return !demons.isEmpty();
    }

    private static boolean isKidnappersBogQuestSwampDemon(Entity entity) {
        return isKidnappersBogMainSwampDemon(entity)
            || isKidnappersBogSatokoSwampDemon(entity)
            || (entity != null && entity.getPersistentData().getBoolean(KIDNAPPERS_BOG_QUEST_SWAMP_CLONE_TAG));
    }

    private static void cleanupKidnappersBogEntities(ServerPlayer player) {
        clearKidnappersBogDaylightPause(player);
        for (ServerLevel level : player.server.getAllLevels()) {
            BlockPos center = level.dimension().equals(Level.OVERWORLD)
                ? getStoredStructureCenter(player)
                : player.blockPosition();
            if (center == null) {
                center = player.blockPosition();
            }
            AABB searchArea = new AABB(center).inflate(512.0D);
            List<Entity> entities = level.getEntities((Entity) null, searchArea,
                entity -> isKidnappersBogQuestEntity(entity));
            for (Entity entity : entities) {
                entity.discard();
            }
        }
    }

    private static boolean isKidnappersBogQuestEntity(Entity entity) {
        if (entity == null) {
            return false;
        }
        return isKidnappersBogQuestSwampDemon(entity)
            || "kazumi".equals(entity.getPersistentData().getString(QUEST_NPC_ID_TAG));
    }

    private static void cleanupAsakusaEntities(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = player.blockPosition();
        }
        List<Entity> entities = serverLevel.getEntities((Entity) null,
            new AABB(anchor).inflate(256.0D),
            entity -> isAsakusaQuestEntity(entity));
        for (Entity entity : entities) {
            entity.discard();
        }
    }

    private static boolean isAsakusaQuestEntity(Entity entity) {
        if (entity == null) {
            return false;
        }
        String npcKey = entity.getPersistentData().getString(QUEST_NPC_ID_TAG);
        String targetKey = entity.getPersistentData().getString(QUEST_TARGET_ID_TAG);
        return "tamayo".equals(npcKey)
            || "yushiro".equals(npcKey)
            || "tamayo_restrained_demon".equals(npcKey)
            || "susamaru_asakusa".equals(targetKey)
            || "yahaba_asakusa".equals(targetKey);
    }

    private static void cleanupSlayersBloodEntities(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos center = getStoredSlayersBloodDungeon(player);
        if (center == null) {
            center = player.blockPosition();
        }
        List<Entity> entities = serverLevel.getEntities((Entity) null,
            new AABB(center).inflate(512.0D),
            entity -> isSlayersBloodQuestEntity(entity));
        for (Entity entity : entities) {
            entity.discard();
        }
    }

    private static boolean isSlayersBloodQuestEntity(Entity entity) {
        if (entity == null) {
            return false;
        }
        String npcKey = entity.getPersistentData().getString(QUEST_NPC_ID_TAG);
        String targetKey = entity.getPersistentData().getString(QUEST_TARGET_ID_TAG);
        return "kamanue".equals(npcKey)
            || "kamanue".equals(targetKey)
            || "hostile_kamanue".equals(targetKey)
            || "slayers_blood_slayer".equals(targetKey)
            || "slayers_blood_final_slayer".equals(targetKey);
    }

    public static void giveSatokosBowReward(ServerPlayer player) {
        if (player == null || hasSatokosBow(player, null)) {
            return;
        }
        net.minecraft.world.item.Item bowItem = ForgeRegistries.ITEMS.getValue(SATOKOS_BOW);
        if (bowItem != null) {
            QuestItemHelper.addQuestItem(player, new ItemStack(bowItem));
        }
    }

    public static BlockPos findNearestQuestEntity(ServerPlayer player, String targetKey, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }

        if ("kazumi".equals(targetKey)) {
            KazumiEntity kazumi = findNearestKazumi(serverLevel, player.blockPosition(), radius);
            if (kazumi != null) {
                claimKazumiForQuest(kazumi);
                return kazumi.blockPosition();
            }
        }

        return serverLevel.getEntities((Entity) null,
                new AABB(player.blockPosition()).inflate(radius),
                entity -> targetKey.equals(entity.getPersistentData().getString(QUEST_NPC_ID_TAG)) ||
                    targetKey.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG)))
            .stream()
            .min(Comparator.comparingDouble(player::distanceToSqr))
            .map(Entity::blockPosition)
            .orElse(null);
    }

    public static Vec3 findNearestQuestEntityCenter(ServerPlayer player, String targetKey, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }

        if ("kazumi".equals(targetKey)) {
            KazumiEntity kazumi = findNearestKazumi(serverLevel, player.blockPosition(), radius);
            if (kazumi != null) {
                claimKazumiForQuest(kazumi);
                return kazumi.getBoundingBox().getCenter();
            }
        }

        return serverLevel.getEntities((Entity) null,
                new AABB(player.blockPosition()).inflate(radius),
                entity -> targetKey.equals(entity.getPersistentData().getString(QUEST_NPC_ID_TAG)) ||
                    targetKey.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG)))
            .stream()
            .min(Comparator.comparingDouble(player::distanceToSqr))
            .map(entity -> entity.getBoundingBox().getCenter())
            .orElse(null);
    }

    public static BlockPos findNearestStructure(ServerLevel level, BlockPos origin, ResourceLocation structureId) {
        return findNearestStructure(level, origin, structureId, 100);
    }

    /**
     * Finds a large tiled structure using the same deterministic placement
     * lookup as the locate structure commands.
     */
    public static BlockPos findNearestLargeTiledStructure(ServerLevel level, BlockPos origin,
                                                          ResourceLocation structureId, int maxRing) {
        ResourceKey<Structure> structureKey = ResourceKey.create(Registries.STRUCTURE, structureId);
        ResourceKey<StructureSet> structureSetKey = ResourceKey.create(
            Registries.STRUCTURE_SET, structureId);
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(structureKey);
        StructureSet structureSet = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)
            .get(structureSetKey);
        if (!(structure instanceof LargeTiledStructure largeTiled)
            || !(structureSet != null
                && structureSet.placement() instanceof LargeTiledStructurePlacement placement)) {
            return null;
        }

        Optional<ChunkPos> nearest = placement.findNearestOrigin(
            level.getChunkSource().getGeneratorState(), new ChunkPos(origin), maxRing);
        if (!nearest.isEmpty()) {
            ChunkPos originChunk = nearest.get();
            return new BlockPos(originChunk.getMiddleBlockX(), largeTiled.foundationY(),
                originChunk.getMiddleBlockZ());
        }

        // Fallback for worlds where the custom placement cache has not yet
        // populated a ring candidate but vanilla structure lookup can see a
        // generated mansion.
        BlockPos generatedStructure = level.findNearestMapStructure(
            QuestStructureTags.tagFor(structureId), origin, 512, false);
        return generatedStructure == null ? null
            : new BlockPos(generatedStructure.getX(), largeTiled.foundationY(),
                generatedStructure.getZ());
    }

    private static BlockPos findKamanueMarker(ServerLevel level, BlockPos center, String markerId) {
        return level.getEntitiesOfClass(StructureMarkerEntity.class,
                new AABB(center).inflate(128.0D, 128.0D, 128.0D),
                marker -> marker.isAlive() && markerId.equals(marker.getMarkerId()))
            .stream()
            .min(Comparator.comparingDouble(marker -> marker.distanceToSqr(center.getX(), center.getY(), center.getZ())))
            .map(StructureMarkerEntity::blockPosition)
            .orElse(null);
    }

    public static BlockPos findNearestStructure(ServerLevel level, BlockPos origin,
                                                ResourceLocation structureId, int chunkRadius) {
        BlockPos nearest = level.findNearestMapStructure(
            QuestStructureTags.tagFor(structureId), origin, chunkRadius, false);
        if (nearest == null) {
            return null;
        }
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, nearest.getX(), nearest.getZ());
        // An unloaded structure chunk can report the dimension minimum
        // (-64) instead of a real surface height. Keep the waypoint usable
        // without exposing that placeholder as a destination height.
        if (y <= level.getMinBuildHeight()) {
            y = origin.getY();
        }
        return new BlockPos(nearest.getX(), y, nearest.getZ());
    }

    public static BlockPos findNearestBiome(ServerLevel level, BlockPos origin, ResourceLocation biomeId) {
        ResourceKey<Biome> biomeKey = ResourceKey.create(Registries.BIOME, biomeId);
        Registry<Biome> biomeRegistry = level.registryAccess().registryOrThrow(Registries.BIOME);
        // Optional: Use the direct holder reference for the predicate if registry is guaranteed same
        Holder<Biome> targetBiomeHolder = biomeRegistry.getHolderOrThrow(biomeKey);
        Predicate<Holder<Biome>> biomePredicate = holder -> holder == targetBiomeHolder;

        // 1. Capture the Pair result
        var result = level.findClosestBiome3d(biomePredicate, origin, 5000, 100, 100);

        // 2. Check if result is null (no biome found)
        if (result == null) {
            return null;
        }

        // 3. Extract the BlockPos from the First element of the Pair
        BlockPos nearestBiomePos = result.getFirst();

        // 4. Adjust Y to surface
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, nearestBiomePos.getX(), nearestBiomePos.getZ());
        return new BlockPos(nearestBiomePos.getX(), y, nearestBiomePos.getZ());
    }

    public static void sendKazumiDialogue(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§6[Kazumi] §fSatoko disappeared last night... please help me find her."));
        player.sendSystemMessage(Component.literal("§6[Kazumi] §fStay close. I will show you where she vanished."));
    }

    public static void sendSwampDemonEncounterDialogue(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§c[Numa] §fHeh... another one has come to be devoured..."));
        player.sendSystemMessage(Component.literal("§c[Numa] §fYou Demon Slayers are always so predictable..."));
    }

    public static void sendSwampDomainDialogue(ServerPlayer player) {
        String playerName = player.getName().getString();
        sendDelayedMessages(player, List.of(
            Component.literal("§6[" + playerName + "] §fHey! You're wearing Satoko's bow in your hair!"),
            Component.literal("§c[Numa] §fA trophy from my last meal!"),
            Component.literal("§6[" + playerName + "] §fWhere is Satoko?"),
            Component.literal("§c[Numa] §fYou're too late! I've already eaten her!"),
            Component.literal("§c[Numa] §fI keep artifacts from all my victims! I think I'll keep your sword!"),
            Component.literal("§6[" + playerName + "] §fNot if I kill you first!"),
            Component.literal("§c[Numa] §fYou think you can defeat me in MY domain?!"),
            Component.literal("§c[Numa] §fI'll drag you into the swamp just like the others!")
        ), 50);
    }

    public static void sendSwampDemonLowHealthDialogue(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§c[Numa] §fImpossible... how can a human... be this strong...?!"));
    }

    public static void sendKazumiReturnDialogue(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§6[Kazumi] §fYou're back...! Did you find her?!"));
    }

    public static void markKidnappersBogActive(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().putBoolean(KIDNAPPERS_BOG_ACTIVE_TAG, true);
        player.getPersistentData().putBoolean(SWAMP_DOMAIN_ENCOUNTER_STARTED_TAG, false);
    }

    public static void markSwampDomainEncounterStarted(ServerPlayer player, QuestRuntimeContext context) {
        if (!player.getPersistentData().getBoolean(SWAMP_DOMAIN_ENCOUNTER_STARTED_TAG)) {
            player.getPersistentData().putBoolean(SWAMP_DOMAIN_ENCOUNTER_STARTED_TAG, true);
            sendSwampDomainDialogue(player);
        }
    }

    public static void clearKidnappersBogFlags(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().remove(KIDNAPPERS_BOG_ACTIVE_TAG);
        player.getPersistentData().remove(SWAMP_DOMAIN_ENCOUNTER_STARTED_TAG);
    }

    public static boolean hasSatokosBow(ServerPlayer player, QuestRuntimeContext context) {
        net.minecraft.world.item.Item bowItem = ForgeRegistries.ITEMS.getValue(SATOKOS_BOW);
        if (bowItem == null) {
            return false;
        }
        for (net.minecraft.world.item.ItemStack stack : player.getInventory().items) {
            if (stack.is(bowItem)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSatokosBow(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        net.minecraft.world.item.Item bowItem = ForgeRegistries.ITEMS.getValue(SATOKOS_BOW);
        return bowItem != null && stack.is(bowItem);
    }

    public static boolean isSwampDemonAliveNear(ServerPlayer player, Entity center, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel) || center == null) {
            return false;
        }
        net.minecraft.world.phys.AABB searchArea = new net.minecraft.world.phys.AABB(center.blockPosition()).inflate(radius);
        List<Entity> demons = serverLevel.getEntities((Entity) null, searchArea,
            entity -> entity instanceof SwampDemonEntity && entity.isAlive());
        return !demons.isEmpty();
    }

    public static void giveSatokosBowToKazumi(ServerPlayer player, QuestRuntimeContext context) {
        net.minecraft.world.item.Item bowItem = ForgeRegistries.ITEMS.getValue(SATOKOS_BOW);
        if (bowItem == null) {
            return;
        }
        // Remove one Satoko's Bow from player inventory
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(bowItem)) {
                stack.shrink(1);
                player.getInventory().setChanged();
                break;
            }
        }
        player.sendSystemMessage(Component.literal("§6[Kazumi] §f...That's... Satoko's..."));
        player.sendSystemMessage(Component.literal("§6[Kazumi] §f...She's gone... isn't she...?"));
        player.sendSystemMessage(Component.literal("§6[Kazumi] §fThank you... for finding the truth..."));
    }

    public static void storeTamayoHouseContext(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos anchor = findTamayoHouseAnchor(serverLevel, player.blockPosition());
        if (anchor == null) {
            return;
        }

        player.getPersistentData().putInt(TAMAYO_HOUSE_X, anchor.getX());
        player.getPersistentData().putInt(TAMAYO_HOUSE_Y, anchor.getY());
        player.getPersistentData().putInt(TAMAYO_HOUSE_Z, anchor.getZ());
        player.getPersistentData().putInt(TAMAYO_HOUSE_ROTATION, inferTamayoHouseRotation(serverLevel, anchor));
    }

    public static boolean repairStoredTamayoHouse(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            return false;
        }
        int rotation = player.getPersistentData().getInt(TAMAYO_HOUSE_ROTATION);
        return placeTamayoHouse(serverLevel, anchor, rotation);
    }

    public static boolean repairNearestTamayoHouse(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockPos anchor = findTamayoHouseAnchor(serverLevel, player.blockPosition());
        if (anchor == null) {
            return false;
        }

        int rotation = inferTamayoHouseRotation(serverLevel, anchor);
        player.getPersistentData().putInt(TAMAYO_HOUSE_X, anchor.getX());
        player.getPersistentData().putInt(TAMAYO_HOUSE_Y, anchor.getY());
        player.getPersistentData().putInt(TAMAYO_HOUSE_Z, anchor.getZ());
        player.getPersistentData().putInt(TAMAYO_HOUSE_ROTATION, rotation);
        return placeTamayoHouse(serverLevel, anchor, rotation);
    }

    public static void ensureTamayoAndYushiroAtReception(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos target = findTamayoHouseMarker(player, "living_room");
        ensureTamayoAndYushiroAt(player, target);
        spaceTamayoAndYushiro(player, target);
        holdTamayoHouseNpcAtReception(player, "tamayo", target);
        holdTamayoHouseNpcAtReception(player, "yushiro", target);
        tickAsakusaNpcPeace(player, context);
    }

    private static void spaceTamayoAndYushiro(ServerPlayer player, BlockPos target) {
        if (!(player.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        Entity tamayo = findNearestQuestNpc(serverLevel, target, "tamayo", 100.0D);
        Entity yushiro = findNearestQuestNpc(serverLevel, target, "yushiro", 100.0D);
        if (tamayo == null || yushiro == null
            || tamayo.distanceToSqr(yushiro) >= 1.0D) {
            return;
        }

        // Keep both reception NPCs close to the marker, but never stacked on
        // the same block. Their AI is disabled for this scene, so fixed
        // offsets are preferable to letting them pathfind into one another.
        tamayo.teleportTo(target.getX() - 0.75D, target.getY(), target.getZ() + 0.5D);
        yushiro.teleportTo(target.getX() + 1.75D, target.getY(), target.getZ() + 0.5D);
    }

    private static void holdTamayoHouseNpcAtReception(ServerPlayer player, String npcKey, BlockPos target) {
        if (!(player.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        Entity npc = findNearestQuestNpc(serverLevel, target, npcKey, 100.0D);
        if (npc == null) {
            return;
        }

        // Reception NPCs are stationary scene actors. Do not let their normal
        // AI choose a path away from the living-room marker.
        if (npc.distanceToSqr(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D) > 36.0D) {
            npc.teleportTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
        }
        if (npc instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setTarget(null);
            mob.setNoAi(true);
            mob.setDeltaMovement(Vec3.ZERO);
        }

        ServerPlayer nearest = serverLevel.players().stream()
            .filter(candidate -> candidate.distanceToSqr(npc) <= 36.0D)
            .min(java.util.Comparator.comparingDouble(candidate -> candidate.distanceToSqr(npc)))
            .orElse(null);
        if (nearest != null) {
            double dx = nearest.getX() - npc.getX();
            double dz = nearest.getZ() - npc.getZ();
            float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            npc.setYRot(yaw);
            npc.yRotO = yaw;
            if (npc instanceof LivingEntity living) {
                living.setYHeadRot(yaw);
                living.yHeadRotO = yaw;
                living.setYBodyRot(yaw);
                living.yBodyRotO = yaw;
            }
        }
    }

    public static void resetTamayoReceptionDialogue(ServerPlayer player) {
        player.getPersistentData().remove(TAMAYO_RECEPTION_DIALOGUE_STARTED);
        player.getPersistentData().remove(TAMAYO_RECEPTION_DIALOGUE_START_TICK);
        player.getPersistentData().remove("KnYDelayedMessages");
        player.getPersistentData().remove("KnYDelayedMessageIndex");
    }

    private static void ensureTamayoAndYushiroAt(ServerPlayer player, BlockPos target) {
        ensureTamayoHouseNpc(player, "tamayo", TAMAYO_ID, target);
        ensureTamayoHouseNpc(player, "yushiro", YUSHIRO_ID, target);
    }

    public static boolean isTamayoReceptionReady(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos target = findTamayoHouseMarker(player, "living_room");
        if (target == null || !isPlayerNear(player, target, 6.0D)) {
            return false;
        }
        for (ServerPlayer involved : QuestProgressionManager.getPlayersSharingAsakusa(player, 256.0D)) {
            if (!isPlayerNear(involved, target, 6.0D)) {
                return false;
            }
        }
        boolean npcsReady = isQuestNpcNear(player, "tamayo", target, 6.0D)
            && isQuestNpcNear(player, "yushiro", target, 6.0D);
        if (!npcsReady) {
            return false;
        }

        if (!player.getPersistentData().getBoolean(TAMAYO_RECEPTION_DIALOGUE_STARTED)) {
            startTamayoReceptionDialogue(player);
            return false;
        }
        return isTamayoReceptionDialogueComplete(player);
    }

    public static void sendTamayoReceptionDialogue(ServerPlayer player, QuestRuntimeContext context) {
        if (!player.getPersistentData().getBoolean(TAMAYO_RECEPTION_DIALOGUE_STARTED)) {
            startTamayoReceptionDialogue(player);
        }
    }

    public static void startTamayoReceptionDialogue(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || player.getPersistentData().getBoolean(TAMAYO_RECEPTION_DIALOGUE_STARTED)) {
            return;
        }
        player.getPersistentData().putBoolean(TAMAYO_RECEPTION_DIALOGUE_STARTED, true);
        player.getPersistentData().putLong(TAMAYO_RECEPTION_DIALOGUE_START_TICK, serverLevel.getGameTime());
        sendDelayedMessages(player, List.of(
            Component.literal("§5[Yushiro] §f...A Demon Slayer?"),
            Component.literal("§5[Yushiro] §fWhy did Lady Tamayo allow someone like you here?"),
            Component.literal("§5[Yushiro] §fIf you try anything suspicious, I'll kill you myself."),
            Component.literal("§d[Tamayo] §fPlease forgive Yushiro. He is... overly protective."),
            Component.literal("§d[Tamayo] §fWelcome. I am Tamayo."),
            Component.literal("§d[Tamayo] §fYou are likely confused to see a demon who does not attack humans."),
            Component.literal("§d[Tamayo] §fCome see my work in the basement.")
        ), 55);
    }

    private static boolean isTamayoReceptionDialogueComplete(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || !player.getPersistentData().getBoolean(TAMAYO_RECEPTION_DIALOGUE_STARTED)) {
            return false;
        }
        long startedAt = player.getPersistentData().getLong(TAMAYO_RECEPTION_DIALOGUE_START_TICK);
        return startedAt > 0L && serverLevel.getGameTime() >= startedAt + TAMAYO_RECEPTION_DIALOGUE_COMPLETE_TICKS;
    }

    public static void tickTamayoBasementBriefing(ServerPlayer player, QuestRuntimeContext context) {
        ensureRestrainedDemonVillager(player, context);
        boolean trapdoorReached = player.getPersistentData()
            .getBoolean(TAMAYO_BASEMENT_TRAPDOOR_REACHED);
        BlockPos target = tamayoBasementTarget(player);
        if (target != null && !trapdoorReached) {
            openTamayoTrapdoor(player);
        }
        ensureTamayoAndYushiroAt(player, target);
        if (!trapdoorReached) {
            moveTamayoHouseNpcSmooth(player, "tamayo", target, "KnYTamayoBasementStartTick");
            moveTamayoHouseNpcSmooth(player, "yushiro", target, "KnYYushiroBasementStartTick");
        } else {
            // The trapdoor is only an intermediate waypoint. Once both NPCs
            // arrive there, send them to the actual basement marker instead
            // of holding them at the trapdoor.
            BlockPos basement = findTamayoHouseMarker(player, "basement");
            moveTamayoHouseNpcSmooth(player, "tamayo", basement,
                "KnYTamayoBasementDestinationTick", 200L);
            moveTamayoHouseNpcSmooth(player, "yushiro", basement,
                "KnYYushiroBasementDestinationTick", 200L);
        }
        BlockPos trapdoor = findTamayoHouseMarker(player, "trapdoor");
        if (trapdoor != null
            && isQuestNpcNear(player, "tamayo", trapdoor, 1.5D)
            && isQuestNpcNear(player, "yushiro", trapdoor, 1.5D)) {
            player.getPersistentData().putBoolean(TAMAYO_BASEMENT_TRAPDOOR_REACHED, true);
            player.getPersistentData().remove("KnYTamayoBasementDestinationTick");
            player.getPersistentData().remove("KnYYushiroBasementDestinationTick");
        }
        tickAsakusaNpcPeace(player, context);
    }

    public static void beginTamayoBasementVisit(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().remove(TAMAYO_BASEMENT_TRAPDOOR_REACHED);
        player.getPersistentData().remove("KnYTamayoBasementStartTick");
        player.getPersistentData().remove("KnYYushiroBasementStartTick");
        player.getPersistentData().remove("KnYTamayoBasementDestinationTick");
        player.getPersistentData().remove("KnYYushiroBasementDestinationTick");
        tickTamayoBasementBriefing(player, context);
    }

    public static boolean isTamayoBasementReady(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos target = findTamayoHouseMarker(player, "basement");
        if (target == null
            || !isPlayerNear(player, target, 3.0D)
            || !isQuestNpcNear(player, "tamayo", target, 3.0D)
            || !isQuestNpcNear(player, "yushiro", target, 3.0D)) {
            return false;
        }
        for (ServerPlayer involved : QuestProgressionManager.getPlayersSharingAsakusa(player, 256.0D)) {
            if (!isPlayerNear(involved, target, 3.0D)) {
                return false;
            }
        }
        return true;
    }

    public static void sendTamayoBasementDialogue(ServerPlayer player, QuestRuntimeContext context) {
        startTamayoMedicineDialogue(player, context);
    }

    public static void startTamayoMedicineDialogue(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || player.getPersistentData().getBoolean(TAMAYO_MEDICINE_DIALOGUE_STARTED)) {
            return;
        }
        player.getPersistentData().putBoolean(TAMAYO_MEDICINE_DIALOGUE_STARTED, true);
        player.getPersistentData().putLong(TAMAYO_MEDICINE_DIALOGUE_START_TICK, serverLevel.getGameTime());
        sendDelayedMessages(player, List.of(
            Component.literal("§d[Tamayo] §fNot all demons desire violence."),
            Component.literal("§d[Tamayo] §fSome of us struggle endlessly against Muzan Kibutsuji's influence."),
            Component.literal("§d[Tamayo] §fI have devoted myself to studying demon blood."),
            Component.literal("§d[Tamayo] §fIf a cure exists... it may be possible to save both humans and demons alike."),
            Component.literal("§5[Yushiro] §fLady Tamayo has spent centuries researching this."),
            Component.literal("§5[Yushiro] §fUnlike the Demon Slayers, she actually seeks a permanent solution."),
            Component.literal("§d[Tamayo] §fHowever... ordinary demon blood is not enough."),
            Component.literal("§d[Tamayo] §fThe Twelve Kizuki possess blood far closer to Muzan's own."),
            Component.literal("§d[Tamayo] §fIf samples from the Kizuki can be obtained... my research may finally progress.")
        ), 55);
    }

    public static boolean isTamayoMedicineDialogueComplete(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || !player.getPersistentData().getBoolean(TAMAYO_MEDICINE_DIALOGUE_STARTED)) {
            return false;
        }
        long startedAt = player.getPersistentData().getLong(TAMAYO_MEDICINE_DIALOGUE_START_TICK);
        return startedAt > 0L && serverLevel.getGameTime() >= startedAt + TAMAYO_MEDICINE_DIALOGUE_COMPLETE_TICKS;
    }

    public static void completeTamayoMedicineDialogue(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().putBoolean("KnYDoctorsRequestUnlocked", true);
        player.getPersistentData().remove(TAMAYO_MEDICINE_DIALOGUE_STARTED);
        player.getPersistentData().remove(TAMAYO_MEDICINE_DIALOGUE_START_TICK);
        player.getPersistentData().remove(TAMAYO_RETURN_TRAPDOOR_REACHED);
        player.getPersistentData().remove(TAMAYO_RETURN_WAYPOINT_TRAPDOOR_REACHED);
        player.getPersistentData().remove("KnYTamayoReturnStartTick");
        player.getPersistentData().remove("KnYYushiroReturnStartTick");
        player.sendSystemMessage(Component.literal("§bSide Quest Unlocked: §fDoctor's Request"));
        sendTamayoAmbushPrelude(player, context);
    }

    public static void sendTamayoAmbushPrelude(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        player.getPersistentData().putBoolean(TAMAYO_AMBUSH_PRELUDE_STARTED, true);
        player.getPersistentData().putLong(TAMAYO_AMBUSH_PRELUDE_START_TICK, serverLevel.getGameTime());
        sendDelayedMessages(player, List.of(
            Component.literal("§d[Tamayo] §f...Wait."),
            Component.literal("§5[Yushiro] §f...Someone's here."),
            Component.literal("§4A sinister presence approaches...")
        ), 45);
    }

    public static void tickTamayoReturnToReception(ServerPlayer player, QuestRuntimeContext context) {
        if (!isTamayoAmbushPreludeComplete(player)) {
            tickAsakusaNpcPeace(player, context);
            return;
        }
        BlockPos target = tamayoReturnTarget(player);
        ensureTamayoAndYushiroAt(player, target);
        moveTamayoHouseNpcSmooth(player, "tamayo", target, "KnYTamayoReturnStartTick", 200L);
        moveTamayoHouseNpcSmooth(player, "yushiro", target, "KnYYushiroReturnStartTick", 200L);
        BlockPos trapdoor = findTamayoHouseMarker(player, "trapdoor");
        if (trapdoor != null
            && QuestProgressionManager.getPlayersSharingAsakusa(player, 256.0D).stream()
                .allMatch(involved -> isPlayerNear(involved, trapdoor, 2.0D))) {
            player.getPersistentData().putBoolean(TAMAYO_RETURN_WAYPOINT_TRAPDOOR_REACHED, true);
        }
        BlockPos livingRoom = findTamayoHouseMarker(player, "living_room");
        if (livingRoom != null
            && QuestProgressionManager.getPlayersSharingAsakusa(player, 256.0D).stream()
                .allMatch(involved -> isPlayerNear(involved, livingRoom, 2.0D))) {
            player.getPersistentData().putBoolean(TAMAYO_RETURN_WAYPOINT_TRAPDOOR_REACHED, true);
            player.getPersistentData().putBoolean(TAMAYO_RETURN_TRAPDOOR_REACHED, true);
        }
        if (!player.getPersistentData().getBoolean(TAMAYO_RETURN_TRAPDOOR_REACHED)
            && trapdoor != null
            && isQuestNpcNear(player, "tamayo", trapdoor, 1.5D)
            && isQuestNpcNear(player, "yushiro", trapdoor, 1.5D)) {
            player.getPersistentData().putBoolean(TAMAYO_RETURN_TRAPDOOR_REACHED, true);
            player.getPersistentData().remove("KnYTamayoReturnStartTick");
            player.getPersistentData().remove("KnYYushiroReturnStartTick");
        }
        tickAsakusaNpcPeace(player, context);
    }

    public static boolean isTamayoReturnReady(ServerPlayer player, QuestRuntimeContext context) {
        if (!isTamayoAmbushPreludeComplete(player)) {
            return false;
        }
        BlockPos livingRoom = findTamayoHouseMarker(player, "living_room");
        if (livingRoom == null) {
            return false;
        }
        for (ServerPlayer involved : QuestProgressionManager.getPlayersSharingAsakusa(player, 256.0D)) {
            if (!isPlayerNear(involved, livingRoom, 2.0D)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isTamayoAmbushPreludeComplete(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || !player.getPersistentData().getBoolean(TAMAYO_AMBUSH_PRELUDE_STARTED)) {
            return false;
        }
        long startedAt = player.getPersistentData().getLong(TAMAYO_AMBUSH_PRELUDE_START_TICK);
        return startedAt > 0L && serverLevel.getGameTime() >= startedAt + TAMAYO_AMBUSH_PRELUDE_COMPLETE_TICKS;
    }

    public static void startSusamaruYahabaAttack(ServerPlayer player, QuestRuntimeContext context) {
        ensureTamayoAndYushiroAtReception(player, context);
        player.getPersistentData().putBoolean("KnYSusamaruKilled", false);
        player.getPersistentData().putBoolean("KnYYahabaKilled", false);
        spawnSusamaruAndYahaba(player, context);
        createTamayoHouseExplosion(player);
        sendDelayedMessages(player, List.of(
            Component.literal("§c[Susamaru] §fFound yooou!"),
            Component.literal("§c[Susamaru] §fMuzan-sama said there was a traitor hiding here!"),
            Component.literal("§c[Susamaru] §fCan I rip them apart now?!"),
            Component.literal("§d[Tamayo] §f...So Muzan has found us after all.")
        ), 45);
    }

    public static void tickSusamaruYahabaAttack(ServerPlayer player, QuestRuntimeContext context) {
        if (!isTamayoAliveNearHouse(player)) {
            QuestProgressionManager.failAsakusaQuest(player, "Tamayo was slain.");
            return;
        }

        ensureTamayoAndYushiroAtReception(player, context);
        spawnSusamaruAndYahaba(player, context);
        guideSusamaruAndYahaba(player);
    }

    public static void markTamayoHouseTargetKilled(ServerPlayer player, LivingEntity victim) {
        String targetKey = victim.getPersistentData().getString(QUEST_TARGET_ID_TAG);
        if ("susamaru_asakusa".equals(targetKey)) {
            player.getPersistentData().putBoolean("KnYSusamaruKilled", true);
        } else if ("yahaba_asakusa".equals(targetKey)) {
            player.getPersistentData().putBoolean("KnYYahabaKilled", true);
        }
    }

    public static boolean areSusamaruAndYahabaDefeated(ServerPlayer player, QuestRuntimeContext context) {
        return player.getPersistentData().getBoolean("KnYSusamaruKilled")
            && player.getPersistentData().getBoolean("KnYYahabaKilled");
    }

    public static void sendTamayoHouseVictoryDialogue(ServerPlayer player, QuestRuntimeContext context) {
        player.getPersistentData().remove("KnYSusamaruKilled");
        player.getPersistentData().remove("KnYYahabaKilled");
        sendDelayedMessages(player, List.of(
            Component.literal("§d[Tamayo] §fYour strength may prove vital in the battles to come."),
            Component.literal("§5[Yushiro] §fAt least you weren't completely useless."),
            Component.literal("§d[Tamayo] §fPlease remember what you learned here today."),
            Component.literal("§d[Tamayo] §fAnd if my research succeeds... perhaps this endless tragedy can finally end.")
        ), 55);
    }

    public static boolean startTamayoHouseTest(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }

        BlockPos anchor = findTamayoHouseAnchor(serverLevel, player.blockPosition());
        if (anchor == null) {
            return false;
        }

        int rotation = inferTamayoHouseRotation(serverLevel, anchor);
        player.getPersistentData().putInt(TAMAYO_HOUSE_X, anchor.getX());
        player.getPersistentData().putInt(TAMAYO_HOUSE_Y, anchor.getY());
        player.getPersistentData().putInt(TAMAYO_HOUSE_Z, anchor.getZ());
        player.getPersistentData().putInt(TAMAYO_HOUSE_ROTATION, rotation);
        player.getPersistentData().putBoolean(TAMAYO_HOUSE_TEST_ACTIVE, true);
        player.getPersistentData().putLong(TAMAYO_HOUSE_TEST_END_TICK, serverLevel.getGameTime() + 45L * 20L);
        return true;
    }

    public static void tickTamayoHouseTest(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!player.getPersistentData().getBoolean(TAMAYO_HOUSE_TEST_ACTIVE)) {
            return;
        }

        long endTick = player.getPersistentData().getLong(TAMAYO_HOUSE_TEST_END_TICK);
        if (serverLevel.getGameTime() > endTick) {
            stopTamayoHouseTest(player);
            return;
        }

        BlockPos[] points = new BlockPos[] {
            findTamayoHouseMarker(player, "entrance"),
            findTamayoHouseMarker(player, "front_door"),
            findTamayoHouseMarker(player, "living_room"),
            findTamayoHouseMarker(player, "trapdoor"),
            findTamayoHouseMarker(player, "basement"),
            findTamayoHouseMarker(player, "cage"),
            findTamayoHouseMarker(player, "window"),
            findTamayoHouseMarker(player, "front_steps")
        };

        for (BlockPos point : points) {
            if (point == null) {
                continue;
            }
            serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                point.getX() + 0.5D,
                point.getY() + 0.25D,
                point.getZ() + 0.5D,
                8,
                0.12D,
                0.12D,
                0.12D,
                0.01D
            );
        }
    }

    public static void stopTamayoHouseTest(ServerPlayer player) {
        player.getPersistentData().remove(TAMAYO_HOUSE_TEST_ACTIVE);
        player.getPersistentData().remove(TAMAYO_HOUSE_TEST_END_TICK);
    }

    public static BlockPos getCurrentStructureLocalPosition(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return null;
        }

        StructureLocalContext context = findCurrentStructureLocalContext(serverLevel, player.blockPosition());
        if (context == null) {
            return null;
        }

        BlockPos worldPos = player.blockPosition();
        int relX = worldPos.getX() - context.anchor.getX();
        int relY = worldPos.getY() - context.anchor.getY();
        int relZ = worldPos.getZ() - context.anchor.getZ();
        int[] local = inverseRotateOffset(relX, relZ, context.rotation);
        return new BlockPos(local[0], relY, local[1]);
    }

    public static BlockPos findNearestTamayoHouseEnemy(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos susamaru = findNearestQuestEntity(player, "susamaru_asakusa", 256.0D);
        BlockPos yahaba = findNearestQuestEntity(player, "yahaba_asakusa", 256.0D);
        if (susamaru == null) {
            return yahaba;
        }
        if (yahaba == null) {
            return susamaru;
        }
        return player.blockPosition().distSqr(susamaru) <= player.blockPosition().distSqr(yahaba) ? susamaru : yahaba;
    }

    public static void resetTamayoHouseFailure(ServerPlayer player) {
        if (player == null) {
            return;
        }

        stopAsakusaCompanions(player);
        player.getPersistentData().remove("KnYSusamaruKilled");
        player.getPersistentData().remove("KnYYahabaKilled");
        player.getPersistentData().remove("KnYTamayoReceptionStartTick");
        player.getPersistentData().remove("KnYYushiroReceptionStartTick");
        player.getPersistentData().remove("KnYTamayoBasementStartTick");
        player.getPersistentData().remove("KnYYushiroBasementStartTick");
        player.getPersistentData().remove("KnYTamayoBasementDestinationTick");
        player.getPersistentData().remove("KnYYushiroBasementDestinationTick");
        player.getPersistentData().remove("KnYTamayoReturnStartTick");
        player.getPersistentData().remove("KnYYushiroReturnStartTick");
        player.getPersistentData().remove(TAMAYO_RECEPTION_DIALOGUE_STARTED);
        player.getPersistentData().remove(TAMAYO_RECEPTION_DIALOGUE_START_TICK);
        player.getPersistentData().remove(TAMAYO_AMBUSH_PRELUDE_STARTED);
        player.getPersistentData().remove(TAMAYO_AMBUSH_PRELUDE_START_TICK);
        player.getPersistentData().remove(TAMAYO_RETURN_TRAPDOOR_REACHED);
        player.getPersistentData().remove(TAMAYO_RETURN_WAYPOINT_TRAPDOOR_REACHED);
        player.getPersistentData().remove(TAMAYO_BASEMENT_TRAPDOOR_REACHED);
        player.getPersistentData().remove("KnYTamayoHouseExplosionDone");
        clearAsakusaAttackers(player);
    }

    public static boolean isTamayoHouseFailureHandled(ServerPlayer player) {
        return player != null && player.getPersistentData().getBoolean(TAMAYO_HOUSE_FAILURE_HANDLED);
    }

    public static void markTamayoHouseFailureHandled(ServerPlayer player) {
        if (player != null) {
            player.getPersistentData().putBoolean(TAMAYO_HOUSE_FAILURE_HANDLED, true);
        }
    }

    private static void stopAsakusaCompanions(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = player.blockPosition();
        }
        BlockPos searchCenter = anchor;
        List<Mob> companions = serverLevel.getEntitiesOfClass(
            Mob.class,
            new AABB(searchCenter).inflate(256.0D),
            mob -> mob.isAlive() && isAsakusaCompanionNpc(mob)
        );
        for (Mob companion : companions) {
            clearMobTargeting(companion, null);
            companion.getNavigation().stop();
            companion.setDeltaMovement(companion.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
        }
    }

    public static BlockPos findTamayoHouseMarker(ServerPlayer player, String markerId) {
        if (!(player.level() instanceof ServerLevel serverLevel) || markerId == null) {
            return null;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = findTamayoHouseAnchor(serverLevel, player.blockPosition());
        }
        if (anchor == null) {
            return null;
        }
        BlockPos searchCenter = anchor;
        StructureMarkerEntity marker = serverLevel.getEntitiesOfClass(
                StructureMarkerEntity.class,
                new AABB(searchCenter).inflate(TAMAYO_MARKER_RADIUS, 256.0D, TAMAYO_MARKER_RADIUS),
                candidate -> candidate.isAlive() && markerId.equals(candidate.getMarkerId()))
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(
                searchCenter.getX() + 0.5D, searchCenter.getY() + 0.5D, searchCenter.getZ() + 0.5D)))
            .orElse(null);
        if (marker != null) {
            return marker.blockPosition();
        }

        /*
         * The Tamayo house structure was authored with fixed local points
         * rather than StructureMarkerEntity instances. Keep supporting real
         * markers when a world has them, but use the documented local points
         * for generated/older copies of the structure that do not.
         */
        return fallbackTamayoHouseMarker(serverLevel, searchCenter, markerId);
    }

    public static BlockPos resolveTamayoTravelMarker(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos entrance = findTamayoHouseMarker(player, "entrance");
        if (entrance != null && !hasReachedTamayoEntrance(player, context)) {
            return entrance;
        }
        return findTamayoHouseMarker(player, "front_door");
    }

    public static boolean hasReachedTamayoEntrance(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos entrance = findTamayoHouseMarker(player, "entrance");
        if (entrance == null) {
            return false;
        }
        boolean reachedEntrance = isPlayerNear(player, entrance, 6.0D)
            || StructureLocationCache.getStructureAt((ServerLevel) player.level(), player.blockPosition())
                .map(cached -> TAMAYO_HOUSE.equals(cached.structureId)).orElse(false);
        return reachedEntrance;
    }

    public static BlockPos tamayoBasementMarker(ServerPlayer player) {
        return tamayoBasementTarget(player);
    }

    public static BlockPos tamayoReturnMarker(ServerPlayer player) {
        return tamayoReturnWaypointTarget(player);
    }

    private static BlockPos tamayoBasementTarget(ServerPlayer player) {
        BlockPos trapdoor = findTamayoHouseMarker(player, "trapdoor");
        if (player.getPersistentData().getBoolean(TAMAYO_BASEMENT_TRAPDOOR_REACHED)) {
            return findTamayoHouseMarker(player, "basement");
        }
        boolean reached = trapdoor != null
            && isQuestNpcNear(player, "tamayo", trapdoor, 1.5D)
            && isQuestNpcNear(player, "yushiro", trapdoor, 1.5D);
        return reached
            ? findTamayoHouseMarker(player, "basement")
            : trapdoor;
    }

    private static BlockPos tamayoReturnTarget(ServerPlayer player) {
        BlockPos trapdoor = findTamayoHouseMarker(player, "trapdoor");
        return trapdoor != null && !player.getPersistentData().getBoolean(TAMAYO_RETURN_TRAPDOOR_REACHED)
            ? trapdoor
            : findTamayoHouseMarker(player, "living_room");
    }

    private static BlockPos tamayoReturnWaypointTarget(ServerPlayer player) {
        if (!player.getPersistentData().getBoolean(TAMAYO_RETURN_WAYPOINT_TRAPDOOR_REACHED)) {
            return findTamayoHouseMarker(player, "trapdoor");
        }
        return findTamayoHouseMarker(player, "living_room");
    }

    private static BlockPos getStoredTamayoHouseAnchor(ServerPlayer player) {
        if (!player.getPersistentData().contains(TAMAYO_HOUSE_X)) {
            return null;
        }
        return new BlockPos(
            player.getPersistentData().getInt(TAMAYO_HOUSE_X),
            player.getPersistentData().getInt(TAMAYO_HOUSE_Y),
            player.getPersistentData().getInt(TAMAYO_HOUSE_Z)
        );
    }

    private static BlockPos fallbackTamayoHouseMarker(ServerLevel serverLevel, BlockPos anchor, String markerId) {
        int localX;
        int localY;
        int localZ;
        switch (markerId) {
            case "entrance", "front_door", "living_room", "front_steps" -> {
                localX = -16;
                localY = 1;
                localZ = -16;
            }
            case "trapdoor" -> {
                localX = -11;
                localY = 1;
                localZ = -20;
            }
            case "basement" -> {
                localX = -14;
                localY = -4;
                localZ = -17;
            }
            case "cage" -> {
                localX = -17;
                localY = -4;
                localZ = -17;
            }
            case "window" -> {
                localX = -22;
                localY = 2;
                localZ = -12;
            }
            default -> {
                return null;
            }
        }

        int rotation = inferTamayoHouseRotation(serverLevel, anchor);
        int[] rotated = rotateOffset(localX, localZ, rotation);
        return anchor.offset(rotated[0], localY, rotated[1]);
    }

    private static BlockPos findTamayoHouseAnchor(ServerLevel serverLevel, BlockPos origin) {
        StructureLocalContext current = findCurrentStructureLocalContext(serverLevel, origin);
        if (current != null && TAMAYO_HOUSE.equals(current.structureId)) {
            return current.anchor;
        }

        StructureLocalContext context = StructureLocationCache.getStructureAt(serverLevel, origin)
            .filter(cached -> TAMAYO_HOUSE.equals(cached.structureId))
            .map(cached -> new StructureLocalContext(
                cached.structureId,
                findStructurePlacementAnchor(serverLevel, origin, cached.structureId, cached.corner),
                rotationToIndex(cached.rotation)
            ))
            .orElse(null);
        if (context != null) {
            return context.anchor;
        }

        BlockPos structurePos = findNearestStructureCorner(serverLevel, origin, TAMAYO_HOUSE);
        if (structurePos == null) {
            return null;
        }

        BlockPos resolved = resolveTamayoHouseCorner(serverLevel, structurePos);
        return resolved != null ? resolved : structurePos;
    }

    private static BlockPos resolveTamayoHouseCorner(ServerLevel serverLevel, BlockPos origin) {
        return StructureLocationCache.getStructureAt(serverLevel, origin)
            .filter(cached -> TAMAYO_HOUSE.equals(cached.structureId))
            .map(cached -> findStructurePlacementAnchor(serverLevel, origin, cached.structureId, cached.corner))
            .orElse(null);
    }

    private static StructureLocalContext findCurrentStructureLocalContext(ServerLevel serverLevel, BlockPos origin) {
        StructureLocalContext best = null;
        long bestVolume = Long.MAX_VALUE;

        var structureManager = serverLevel.structureManager();
        for (Holder<Structure> structureHolder : serverLevel.registryAccess()
            .registryOrThrow(Registries.STRUCTURE)
            .holders().toList()) {
            ResourceLocation structureId = structureHolder.unwrapKey()
                .map(key -> key.location())
                .orElse(null);
            if (!isLocalPositionStructure(structureId)) {
                continue;
            }

            StructureStart structureStart = structureManager.getStructureAt(origin, structureHolder.value());
            if (structureStart == null || !structureStart.isValid()) {
                continue;
            }

            BoundingBox box = structureStart.getBoundingBox();
            long volume = (long) (box.maxX() - box.minX() + 1)
                * (long) (box.maxY() - box.minY() + 1)
                * (long) (box.maxZ() - box.minZ() + 1);
            if (best != null && volume >= bestVolume) {
                continue;
            }

            BlockPos corner = new BlockPos(box.minX(), box.minY(), box.minZ());
            int rotation = findStructureRotation(structureStart);
            BlockPos anchor = findStructurePlacementAnchor(serverLevel, origin, structureId, corner);
            best = new StructureLocalContext(structureId, anchor, rotation);
            bestVolume = volume;
        }

        return best;
    }

    private static boolean isLocalPositionStructure(ResourceLocation structureId) {
        if (structureId == null) {
            return false;
        }
        return BASE_MOD_NAMESPACE.equals(structureId.getNamespace())
            || MOD_NAMESPACE.equals(structureId.getNamespace());
    }

    private static BlockPos findStructurePlacementAnchor(ServerLevel serverLevel, BlockPos origin,
                                                         ResourceLocation structureId, BlockPos fallbackCorner) {
        BlockPos structurePos = serverLevel.findNearestMapStructure(QuestStructureTags.tagFor(structureId), origin, 100, false);
        if (structurePos == null) {
            return fallbackCorner;
        }
        int maxDistance = getStructureAnchorMaxDistance(structureId);
        if (Math.abs(structurePos.getX() - origin.getX()) > maxDistance
            || Math.abs(structurePos.getZ() - origin.getZ()) > maxDistance) {
            return fallbackCorner;
        }
        return new BlockPos(structurePos.getX(), fallbackCorner.getY(), structurePos.getZ());
    }

    private static int getStructureAnchorMaxDistance(ResourceLocation structureId) {
        CivilianStructureRegistry.StructureSize size = CivilianStructureRegistry.getStructureSize(structureId);
        if (size == null) {
            return DEFAULT_STRUCTURE_ANCHOR_MAX_DISTANCE;
        }
        return switch (size) {
            case SMALL -> SMALL_STRUCTURE_ANCHOR_MAX_DISTANCE;
            case MEDIUM -> MEDIUM_STRUCTURE_ANCHOR_MAX_DISTANCE;
            case LARGE -> LARGE_STRUCTURE_ANCHOR_MAX_DISTANCE;
        };
    }

    private static int findStructureRotation(StructureStart structureStart) {
        for (StructurePiece piece : structureStart.getPieces()) {
            Rotation rotation = piece.getRotation();
            if (rotation != null) {
                return rotationToIndex(rotation);
            }
        }
        return 0;
    }

    private static int rotationToIndex(Rotation rotation) {
        if (rotation == null) {
            return 0;
        }
        return switch (rotation) {
            case CLOCKWISE_90 -> 1;
            case CLOCKWISE_180 -> 2;
            case COUNTERCLOCKWISE_90 -> 3;
            default -> 0;
        };
    }

    private static final class StructureLocalContext {
        private final ResourceLocation structureId;
        private final BlockPos anchor;
        private final int rotation;

        private StructureLocalContext(ResourceLocation structureId, BlockPos anchor, int rotation) {
            this.structureId = structureId;
            this.anchor = anchor;
            this.rotation = rotation;
        }
    }

    private static void ensureTamayoHouseNpc(ServerPlayer player, String npcKey, ResourceLocation entityTypeId, BlockPos fallbackPos) {
        if (!(player.level() instanceof ServerLevel serverLevel) || fallbackPos == null) {
            return;
        }

        Entity existing = findNearestEntityByQuestKeyOrType(
            serverLevel, fallbackPos, npcKey, entityTypeId, 100.0D);
        if (existing != null) {
            existing.getPersistentData().putString(QUEST_NPC_ID_TAG, npcKey);
            makePersistent(existing);
            pacifyTamayoHouseNpc(existing);
            return;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityTypeId).orElse(null);
        if (entityType == null) {
            return;
        }
        Entity entity = entityType.create(serverLevel);
        if (entity == null) {
            return;
        }

        entity.getPersistentData().putString(QUEST_NPC_ID_TAG, npcKey);
        entity.setPos(fallbackPos.getX() + 0.5D, fallbackPos.getY(), fallbackPos.getZ() + 0.5D);
        makePersistent(entity);
        pacifyTamayoHouseNpc(entity);
        serverLevel.addFreshEntity(entity);
    }

    private static void ensureRestrainedDemonVillager(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = findTamayoHouseMarker(player, "cage");
        if (pos == null) {
            return;
        }
        List<DemonVillagerEntity> existing = serverLevel.getEntitiesOfClass(
            DemonVillagerEntity.class,
            new net.minecraft.world.phys.AABB(pos).inflate(TAMAYO_RESTRAINED_DEMON_MAX_RADIUS),
            LivingEntity::isAlive);
        if (!existing.isEmpty()) {
            return;
        }

        Entity entity = ModEntities.DEMON_VILLAGER.get().create(serverLevel);
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        entity.getPersistentData().putString(QUEST_NPC_ID_TAG, "tamayo_restrained_demon");
        entity.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        makePersistent(entity);
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Integer.MAX_VALUE, 9, false, false, false));
        living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, Integer.MAX_VALUE, 9, false, false, false));
        if (living instanceof Mob mob) {
            mob.setTarget(null);
        }
        serverLevel.addFreshEntity(entity);
    }

    private static void moveTamayoHouseNpc(ServerPlayer player, String npcKey, BlockPos target, String startTickKey, double teleportDistance) {
        if (!(player.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        Entity npc = findNearestQuestNpc(serverLevel, player.blockPosition(), npcKey, 160.0D);
        if (npc == null) {
            return;
        }
        pacifyTamayoHouseNpc(npc);

        if (!player.getPersistentData().contains(startTickKey)) {
            player.getPersistentData().putLong(startTickKey, serverLevel.getGameTime());
        }

        double arrivalDistance = Math.min(teleportDistance, 1.5D);
        if (npc.blockPosition().distSqr(target) <= arrivalDistance * arrivalDistance) {
            return;
        }

        long startedAt = player.getPersistentData().getLong(startTickKey);
        if (serverLevel.getGameTime() >= startedAt + 300L) {
            npc.teleportTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
            return;
        }

        if (npc instanceof Mob mob) {
            mob.setNoAi(false);
            mob.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 1.15D);
        }
    }

    private static void moveTamayoHouseNpcSmooth(ServerPlayer player, String npcKey, BlockPos target,
                                                  String startTickKey) {
        moveTamayoHouseNpcSmooth(player, npcKey, target, startTickKey, Long.MAX_VALUE);
    }

    private static void moveTamayoHouseNpcSmooth(ServerPlayer player, String npcKey, BlockPos target,
                                                  String startTickKey, long timeoutTicks) {
        if (!(player.level() instanceof ServerLevel serverLevel) || target == null) {
            return;
        }
        Entity npc = findNearestQuestNpc(serverLevel, target, npcKey, 160.0D);
        if (!(npc instanceof Mob mob)) {
            return;
        }
        pacifyTamayoHouseNpc(npc);
        if (!player.getPersistentData().contains(startTickKey)) {
            player.getPersistentData().putLong(startTickKey, serverLevel.getGameTime());
        }
        if (npc.blockPosition().distSqr(target) <= 2.25D) {
            mob.getNavigation().stop();
            return;
        }
        long startedAt = player.getPersistentData().getLong(startTickKey);
        if (timeoutTicks != Long.MAX_VALUE
            && serverLevel.getGameTime() >= startedAt + timeoutTicks) {
            mob.teleportTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
            mob.getNavigation().stop();
            return;
        }
        mob.setNoAi(false);
        mob.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 1.0D);
    }

    private static void openTamayoTrapdoor(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos marker = findTamayoHouseMarker(player, "trapdoor");
        if (marker == null) {
            return;
        }
        BlockPos[] candidates = {marker, marker.below()};
        for (BlockPos pos : candidates) {
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof TrapDoorBlock
                && !state.getValue(TrapDoorBlock.OPEN)) {
                level.setBlock(pos, state.setValue(TrapDoorBlock.OPEN, true), 3);
                level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_OPEN,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
                return;
            }
        }
    }

    public static void tickAsakusaNpcPeace(ServerPlayer player, QuestRuntimeContext context) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = player.blockPosition();
        }
        List<Mob> companions = serverLevel.getEntitiesOfClass(
            Mob.class,
            new AABB(anchor).inflate(160.0D),
            mob -> mob.isAlive() && isAsakusaCompanionNpc(mob)
        );
        for (Mob companion : companions) {
            ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(companion.getType());
            if (TAMAYO_ID.equals(typeId) || BASE_TAMAYO_ID.equals(typeId)) {
                companion.getPersistentData().putString(QUEST_NPC_ID_TAG, "tamayo");
            } else if (YUSHIRO_ID.equals(typeId) || BASE_YUSHIRO_ID.equals(typeId)) {
                companion.getPersistentData().putString(QUEST_NPC_ID_TAG, "yushiro");
            }
            clearMobTargeting(companion, null);
        }
    }

    public static boolean isAsakusaCompanionNpc(Entity entity) {
        if (entity == null) {
            return false;
        }
        String npcKey = entity.getPersistentData().getString(QUEST_NPC_ID_TAG);
        ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return "tamayo".equals(npcKey)
            || "yushiro".equals(npcKey)
            || TAMAYO_ID.equals(typeId)
            || BASE_TAMAYO_ID.equals(typeId)
            || YUSHIRO_ID.equals(typeId)
            || BASE_YUSHIRO_ID.equals(typeId);
    }

    public static void clearMobTargeting(Mob mob, LivingEntity target) {
        if (mob == null) {
            return;
        }
        LivingEntity currentTarget = mob.getTarget();
        if (target == null || currentTarget == null || currentTarget.is(target)) {
            mob.setTarget(null);
        }
        LivingEntity lastHurtBy = mob.getLastHurtByMob();
        if (target == null || lastHurtBy == null || lastHurtBy.is(target)) {
            mob.setLastHurtByMob(null);
        }
        mob.setAggressive(false);
    }

    private static void pacifyTamayoHouseNpc(Entity entity) {
        if (entity instanceof Mob mob) {
            clearMobTargeting(mob, null);
        }
    }

    private static boolean isQuestNpcNear(ServerPlayer player, String npcKey, BlockPos target, double radius) {
        if (!(player.level() instanceof ServerLevel serverLevel) || target == null) {
            return false;
        }
        Entity npc = findNearestQuestNpc(serverLevel, target, npcKey, radius);
        return npc != null && npc.isAlive();
    }

    private static boolean isPlayerNear(ServerPlayer player, BlockPos target, double radius) {
        return target != null && player.blockPosition().distSqr(target) <= radius * radius;
    }

    private static Entity findNearestQuestNpc(ServerLevel serverLevel, BlockPos origin, String npcKey, double radius) {
        return serverLevel.getEntities((Entity) null,
                new net.minecraft.world.phys.AABB(origin).inflate(radius),
                entity -> npcKey.equals(entity.getPersistentData().getString(QUEST_NPC_ID_TAG)))
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.blockPosition().distSqr(origin)))
            .orElse(null);
    }

    private static Entity findNearestEntityByQuestKeyOrType(ServerLevel serverLevel, BlockPos origin, String npcKey,
                                                            ResourceLocation entityTypeId, double radius) {
        return serverLevel.getEntities((Entity) null,
                new net.minecraft.world.phys.AABB(origin).inflate(radius),
                entity -> entity.isAlive()
                    && (npcKey.equals(entity.getPersistentData().getString(QUEST_NPC_ID_TAG))
                    || entityTypeId.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))
                    || ("tamayo".equals(npcKey)
                        && BASE_TAMAYO_ID.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType())))
                    || ("yushiro".equals(npcKey)
                        && BASE_YUSHIRO_ID.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))))
                )
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.blockPosition().distSqr(origin)))
            .orElse(null);
    }

    private static void makePersistent(Entity entity) {
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
    }

    private static void spawnSusamaruAndYahaba(ServerPlayer player, QuestRuntimeContext context) {
        BlockPos spawnPos = findTamayoHouseMarker(player, "entrance");
        if (!(player.level() instanceof ServerLevel serverLevel) || spawnPos == null) {
            return;
        }
        if (!player.getPersistentData().getBoolean("KnYSusamaruKilled")) {
            spawnQuestEnemy(serverLevel, player, SUSAMARU_ID, "susamaru_asakusa", spawnPos);
        }
        if (!player.getPersistentData().getBoolean("KnYYahabaKilled")) {
            spawnQuestEnemy(serverLevel, player, YAHABA_ID, "yahaba_asakusa", spawnPos.offset(2, 0, 2));
        }
    }

    private static void spawnQuestEnemy(ServerLevel serverLevel, ServerPlayer player, ResourceLocation entityTypeId,
                                        String targetKey, BlockPos spawnPos) {
        if (findNearestQuestTarget(serverLevel, spawnPos, targetKey, 128.0D) != null) {
            return;
        }

        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityTypeId).orElse(null);
        if (entityType == null) {
            return;
        }
        Entity entity = entityType.create(serverLevel);
        if (entity == null) {
            return;
        }

        entity.getPersistentData().putString(QUEST_TARGET_ID_TAG, targetKey);
        entity.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);
        makePersistent(entity);
        if (entity instanceof Mob mob) {
            mob.setTarget(player);
        }
        serverLevel.addFreshEntity(entity);
        BlockPos window = findTamayoHouseMarker(player, "window");
        if (window != null && entity instanceof Mob mob) {
            MovementHelper.lookAt(mob, Vec3.atCenterOf(window));
        }
    }

    private static void guideSusamaruAndYahaba(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = player.blockPosition();
        }
        List<Mob> attackers = serverLevel.getEntitiesOfClass(
            Mob.class,
            new AABB(anchor).inflate(160.0D),
            mob -> "susamaru_asakusa".equals(mob.getPersistentData().getString(QUEST_TARGET_ID_TAG))
                || "yahaba_asakusa".equals(mob.getPersistentData().getString(QUEST_TARGET_ID_TAG)));
        for (Mob attacker : attackers) {
            attacker.setTarget(player);
            boolean pathingFailed = attacker.getNavigation().isStuck();
            if (!pathingFailed && attacker.distanceToSqr(player) > 4.0D) {
                pathingFailed = !attacker.getNavigation().moveTo(player, 1.1D);
            }
            if (pathingFailed) {
                BlockPos fallback = findTamayoHouseMarker(player, "window");
                if (fallback == null) {
                    fallback = findTamayoHouseMarker(player, "front_steps");
                }
                if (fallback != null) {
                    attacker.getNavigation().moveTo(
                        fallback.getX() + 0.5D, fallback.getY(), fallback.getZ() + 0.5D, 1.1D);
                }
            }
        }
    }

    private static Entity findNearestQuestTarget(ServerLevel serverLevel, BlockPos origin, String targetKey, double radius) {
        return serverLevel.getEntities((Entity) null,
                new net.minecraft.world.phys.AABB(origin).inflate(radius),
                entity -> targetKey.equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG)) && entity.isAlive())
            .stream()
            .min(Comparator.comparingDouble(entity -> entity.blockPosition().distSqr(origin)))
            .orElse(null);
    }

    private static void createTamayoHouseExplosion(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)
            || player.getPersistentData().getBoolean("KnYTamayoHouseExplosionDone")) {
            return;
        }
        BlockPos pos = findTamayoHouseMarker(player, "window");
        if (pos == null) {
            return;
        }
        player.getPersistentData().putBoolean("KnYTamayoHouseExplosionDone", true);
        serverLevel.explode(null, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 3.0F, Level.ExplosionInteraction.TNT);
    }

    private static boolean isTamayoAliveNearHouse(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = player.blockPosition();
        }
        Entity tamayo = findNearestEntityByQuestKeyOrType(serverLevel, anchor, "tamayo", TAMAYO_ID, 160.0D);
        return tamayo != null && tamayo.isAlive();
    }

    private static void clearAsakusaAttackers(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos anchor = getStoredTamayoHouseAnchor(player);
        if (anchor == null) {
            anchor = player.blockPosition();
        }
        List<Entity> attackers = serverLevel.getEntities((Entity) null,
            new net.minecraft.world.phys.AABB(anchor).inflate(200.0D),
            entity -> "susamaru_asakusa".equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG))
                || "yahaba_asakusa".equals(entity.getPersistentData().getString(QUEST_TARGET_ID_TAG)));
        for (Entity attacker : attackers) {
            attacker.discard();
        }
    }

    private static BlockPos findNearestStructureCorner(ServerLevel level, BlockPos origin, ResourceLocation structureId) {
        return level.findNearestMapStructure(QuestStructureTags.tagFor(structureId), origin, 100, false);
    }

    private static int inferTamayoHouseRotation(ServerLevel serverLevel, BlockPos center) {
        StructureLocalContext current = findCurrentStructureLocalContext(serverLevel, center);
        if (current != null && TAMAYO_HOUSE.equals(current.structureId)) {
            return current.rotation;
        }
        return StructureLocationCache.getStructureAt(serverLevel, center)
            .filter(cached -> TAMAYO_HOUSE.equals(cached.structureId))
            .map(cached -> rotationToIndex(cached.rotation))
            .orElse(0);
    }

    private static boolean placeTamayoHouse(ServerLevel level, BlockPos center, int rotation) {
        CommandSourceStack source = level.getServer()
            .createCommandSourceStack()
            .withPermission(4)
            .withSuppressedOutput();
        String rotationArg = switch (Math.floorMod(rotation, 4)) {
            case 1 -> "clockwise_90";
            case 2 -> "clockwise_180";
            case 3 -> "counterclockwise_90";
            default -> "none";
        };
        String cmd = "place structure " + TAMAYO_HOUSE + " "
            + center.getX() + " " + center.getY() + " " + center.getZ()
            + " " + rotationArg;
        int result = level.getServer().getCommands().performPrefixedCommand(source, cmd);
        return result > 0;
    }

    private static int[] rotateOffset(int x, int z, int rotation) {
        return switch (Math.floorMod(rotation, 4)) {
            case 1 -> new int[] { -z, x };
            case 2 -> new int[] { -x, -z };
            case 3 -> new int[] { z, -x };
            default -> new int[] { x, z };
        };
    }

    private static int[] inverseRotateOffset(int x, int z, int rotation) {
        return switch (Math.floorMod(rotation, 4)) {
            case 1 -> new int[] { z, -x };
            case 2 -> new int[] { -x, -z };
            case 3 -> new int[] { -z, x };
            default -> new int[] { x, z };
        };
    }

    private static BlockPos findRandomSurfacePosition(ServerLevel level, BlockPos center, int radius, int attempts) {
        BlockPos fallback = center;
        for (int i = 0; i < attempts; i++) {
            int x = center.getX() + level.random.nextInt(radius * 2 + 1) - radius;
            int z = center.getZ() + level.random.nextInt(radius * 2 + 1) - radius;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos.below()).isSolid() && level.getBlockState(pos).isAir()) {
                return pos;
            }
            fallback = pos;
        }
        return fallback;
    }
}
