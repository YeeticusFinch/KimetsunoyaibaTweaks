package com.lerdorf.kimetsunoyaibamultiplayer.client;

import com.lerdorf.kimetsunoyaibamultiplayer.api.Bone;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import net.minecraft.world.entity.LivingEntity;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

/**
 * Scope used while the Health tab renders its player preview.
 */
public final class BoneStatusPreviewState {
    private static UUID playerUuid;
    private static Map<Bone, BoneStatus> statuses;

    private BoneStatusPreviewState() {
    }

    public static void begin(LivingEntity entity) {
        begin(entity, entity);
    }

    public static void begin(LivingEntity source, LivingEntity renderedEntity) {
        playerUuid = renderedEntity.getUUID();
        statuses = new EnumMap<>(Bone.class);
        for (Bone bone : Bone.values()) {
            statuses.put(bone, BoneStatusManager.getBoneStatus(source, bone));
        }
    }

    public static void end() {
        playerUuid = null;
        statuses = null;
    }

    public static boolean isActiveFor(LivingEntity entity) {
        return playerUuid != null && playerUuid.equals(entity.getUUID()) && statuses != null;
    }

    public static boolean isSevered(Bone bone) {
        return statuses != null && statuses.getOrDefault(bone, BoneStatus.HEALTHY) == BoneStatus.SEVERED;
    }
}
