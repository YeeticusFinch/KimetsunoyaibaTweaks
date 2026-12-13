package com.lerdorf.kimetsunoyaibamultiplayer.injury;

import com.lerdorf.kimetsunoyaibamultiplayer.api.Bone;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneRequirement;
import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.BoneStatusSyncPacket;

import java.util.List;

/**
 * Persistent NBT-backed bone status storage and ability requirement checks.
 */
public final class BoneStatusManager {
    public static final String BONE_STATUSES_TAG = "BoneStatuses";
    private static final String FAILURE_MESSAGE = "you are too injured to use this ability";

    private BoneStatusManager() {
    }

    public static int getStatus(LivingEntity entity, Bone bone) {
        if (entity == null || bone == null) {
            return BoneStatus.HEALTHY.getValue();
        }
        CompoundTag statuses = getStatuses(entity);
        if (!statuses.contains(bone.getNbtKey())) {
            statuses.putInt(bone.getNbtKey(), BoneStatus.HEALTHY.getValue());
        }
        return BoneStatus.fromValue(statuses.getInt(bone.getNbtKey())).getValue();
    }

    public static BoneStatus getBoneStatus(LivingEntity entity, Bone bone) {
        return BoneStatus.fromValue(getStatus(entity, bone));
    }

    public static void setStatus(LivingEntity entity, Bone bone, int status) {
        if (entity == null || bone == null) {
            return;
        }
        getStatuses(entity).putInt(bone.getNbtKey(), BoneStatus.fromValue(status).getValue());
        syncToClient(entity);
    }

    public static void setStatus(LivingEntity entity, Bone bone, BoneStatus status) {
        setStatus(entity, bone, status == null
            ? BoneStatus.HEALTHY.getValue() : status.getValue());
    }

    public static boolean isAtLeast(LivingEntity entity, Bone bone, BoneStatus minimum) {
        return getStatus(entity, bone) >= (minimum == null
            ? BoneStatus.BROKEN.getValue() : minimum.getValue());
    }

    /**
     * Checks all requirements. A missing/empty requirement list uses the
     * default right-arm >= broken requirement.
     */
    public static boolean canUse(LivingEntity entity, List<BoneRequirement> requirements) {
        List<BoneRequirement> effective = requirements == null || requirements.isEmpty()
            ? BoneRequirement.defaults() : requirements;
        for (BoneRequirement requirement : effective) {
            if (getStatus(entity, requirement.bone()) < requirement.minimumStatus()) {
                deny(entity);
                return false;
            }
        }
        return true;
    }

    public static void ensureInitialized(LivingEntity entity) {
        getStatuses(entity);
    }

    /**
     * Converts every dislocated bone to injured when an enhanced Beast form is
     * successfully used.
     */
    public static void healDislocated(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        CompoundTag statuses = getStatuses(entity);
        for (Bone bone : Bone.values()) {
            if (BoneStatus.fromValue(statuses.getInt(bone.getNbtKey())) == BoneStatus.DISLOCATED) {
                statuses.putInt(bone.getNbtKey(), BoneStatus.INJURED.getValue());
            }
        }
        syncToClient(entity);
    }

    public static void syncToClient(LivingEntity entity) {
        if (entity instanceof ServerPlayer player && !entity.level().isClientSide) {
            ModNetworking.sendToPlayer(new BoneStatusSyncPacket(player.getUUID(),
                getStatuses(entity)), player);
        }
    }

    private static CompoundTag getStatuses(LivingEntity entity) {
        CompoundTag persistentData = entity.getPersistentData();
        CompoundTag statuses = persistentData.getCompound(BONE_STATUSES_TAG);
        for (Bone bone : Bone.values()) {
            if (!statuses.contains(bone.getNbtKey())) {
                statuses.putInt(bone.getNbtKey(), BoneStatus.HEALTHY.getValue());
            }
        }
        persistentData.put(BONE_STATUSES_TAG, statuses);
        return statuses;
    }

    private static void deny(LivingEntity entity) {
        if (entity.level() != null) {
            entity.level().playSound(null, entity.blockPosition(), SoundEvents.ITEM_BREAK,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            player.displayClientMessage(Component.literal(FAILURE_MESSAGE), true);
        }
    }
}
