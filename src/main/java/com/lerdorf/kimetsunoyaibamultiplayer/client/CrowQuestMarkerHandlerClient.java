package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.config.EntityConfig;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.CrowQuestMarkerHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.UUID;

/**
 * Client-side quest marker handling - separated to avoid loading client classes on server
 */
@OnlyIn(Dist.CLIENT)
public class CrowQuestMarkerHandlerClient {
    private static final int DEFAULT_QUEST_Y = 70;
    private static final long INVITATION_WAYPOINT_MAX_DURATION_TICKS = 300L; // 15 seconds


    /**
     * Client-only: Set quest marker and play sound
     */
    public static void setQuestMarker(UUID playerId, Vec3 targetLocation, long currentTime, long durationTicks) {
        setQuestMarker(playerId, targetLocation, currentTime, durationTicks, -1);
    }

    public static void setQuestMarker(UUID playerId, Vec3 targetLocation, long currentTime,
                                       long durationTicks, int trackedEntityId) {
        setQuestMarker(playerId, targetLocation, currentTime, durationTicks, trackedEntityId, 0);
    }

    public static void setQuestMarker(UUID playerId, Vec3 targetLocation, long currentTime,
                                       long durationTicks, int trackedEntityId, int soundType) {
        if (!EntityConfig.crowEnhancementsEnabled) {
            return;
        }

        CrowQuestMarkerHandler.QuestMarker marker = new CrowQuestMarkerHandler.QuestMarker(
            playerId, targetLocation, currentTime, durationTicks, trackedEntityId);
        CrowQuestMarkerHandler.addQuestMarker(playerId, marker);

        // Play the sound associated with the source that requested the waypoint.
        Minecraft mc = Minecraft.getInstance();
        if (soundType != 5 && mc.player != null && mc.player.getUUID().equals(playerId)) {
            SoundEvent sound;
            float pitch;
            switch (soundType) {
                case 1 -> {
                    sound = SoundEvents.AMBIENT_CAVE.value();
                    pitch = 2.0F;
                }
                case 2 -> {
                    sound = SoundEvents.CAT_HISS;
                    pitch = 1.2F;
                }
                case 3 -> {
                    sound = SoundEvents.WOLF_AMBIENT;
                    pitch = 1.0F;
                }
                case 4 -> {
                    sound = SoundEvents.ELDER_GUARDIAN_AMBIENT;
                    pitch = 1.1F;
                }
                default -> {
                    sound = ModSounds.CROW1.get();
                    pitch = 1.0F;
                }
            }
            if (sound != null) {
                // Crow waypoints use one of this mod's three crow sounds.
                if (soundType == 0) {
                    SoundEvent[] crowSounds = {
                        ModSounds.CROW1.get(), ModSounds.CROW2.get(), ModSounds.CROW3.get()
                    };
                    sound = crowSounds[mc.player.getRandom().nextInt(crowSounds.length)];
                }
                mc.level.playSound(mc.player, mc.player.blockPosition(),
                    sound, SoundSource.NEUTRAL, 1.0f, pitch);
            }
        }

        if (Config.logDebug) {
            Log.info("Set quest marker for player {} to location {}", playerId, targetLocation);
        }
    }

    /**
     * Client-only: Process chat messages for quest markers
     */
    public static void onChatMessage(String message) {
        if (!EntityConfig.crowEnhancementsEnabled || !EntityConfig.crowAutoDetectQuests) {
            return;
        }
        // Meditation navigation already sends the waypoint packet with its
        // dedicated cave sound. Do not parse its chat confirmation again,
        // because auto-detection would add a default crow caw.
        if (message != null
            && (message.contains("[Meditation]")
                || message.contains("[Orochi]")
                || message.contains("[Eye Familiar]")
                || message.contains("[Princess Poodle]"))) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        CrowQuestMarkerHandler.ParsedCrowQuestMessage parsedQuestLocation = CrowQuestMarkerHandler.parseCrowQuestMessage(message);
        if (parsedQuestLocation != null) {
            Vec3 questLocation = parsedQuestLocation.location();
            if (!parsedQuestLocation.explicitHeight()) {
                // An omitted height means the waypoint should stay level with
                // the player, rather than selecting the roof/surface height
                // at the destination.
                int targetY = (int) Math.floor(mc.player.getY());
                questLocation = new Vec3(questLocation.x, targetY, questLocation.z);
            }

            long currentTime = mc.level.getGameTime();
            long duration = Math.min((long) EntityConfig.crowWaypointDuration, INVITATION_WAYPOINT_MAX_DURATION_TICKS);
            setQuestMarker(mc.player.getUUID(), questLocation, currentTime, duration);
            if (Config.logDebug)
                Log.info("Auto-detected crow quest, set waypoint at {}", questLocation);
        }
    }

    /**
     * Client-only: update quest marker lifetime and completion state.
     * World rendering is handled by CrowQuestMarkerRenderer every frame.
     */
    public static void clientTick() {
        if (!EntityConfig.crowEnhancementsEnabled) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        Player player = mc.player;
        CrowQuestMarkerHandler.QuestMarker marker = CrowQuestMarkerHandler.getQuestMarker(player.getUUID());

        if (marker == null) {
            return;
        }

        if (marker.trackedEntityId >= 0) {
            Entity trackedEntity = mc.level.getEntity(marker.trackedEntityId);
            if (trackedEntity != null && trackedEntity.isAlive()) {
                marker.updateTargetLocation(trackedEntity.position());
            }
        }

        // Check if expired
        if (marker.isExpired(mc.level.getGameTime())) {
            if (Config.logDebug) {
                Log.info("Quest marker expired");
            }
            clearQuestMarker(player.getUUID());
            return;
        }

        // Check if player reached waypoint
        if (!marker.completed && marker.isNearTarget(player.position())) {
            marker.completed = true;
            CrowQuestMarkerHandler.onWaypointReached(player, marker.targetLocation, mc.level);
            CrowQuestMarkerRenderer.showCompletion(marker.targetLocation);
            clearQuestMarker(player.getUUID());
            return;
        }

        marker.tickCounter++;

        // Play subtle ambient sound at waypoint (every 3 seconds).
        if (EntityConfig.crowWaypointEnabled && mc.level.getGameTime() % 60 == 0) {
            mc.level.playSound(mc.player,
                (int) marker.targetLocation.x, (int) marker.targetLocation.y, (int) marker.targetLocation.z,
                SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.3f, 1.2f);
        }
    }

    /**
     * Client-only: Clear all markers
     */
    public static void clearAllMarkers() {
        CrowQuestMarkerHandler.clearAllMarkers();
    }

    /**
     * Client-only: Clear marker for specific player
     */
    public static void clearQuestMarker(UUID playerId) {
        CrowQuestMarkerHandler.clearQuestMarker(playerId);
    }

    private static int resolveQuestTargetY(Minecraft mc, int x, int z) {
        if (mc.level == null) {
            return DEFAULT_QUEST_Y;
        }

        BlockPos probe = new BlockPos(x, DEFAULT_QUEST_Y, z);
        if (!mc.level.hasChunkAt(probe)) {
            return DEFAULT_QUEST_Y;
        }

        int surfaceY = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        int minY = mc.level.getMinBuildHeight();
        int maxY = mc.level.getMaxBuildHeight() - 1;

        if (surfaceY <= minY + 1 || surfaceY > maxY) {
            return DEFAULT_QUEST_Y;
        }

        return surfaceY + 1;
    }
}
