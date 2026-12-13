package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import com.lerdorf.kimetsunoyaibamultiplayer.injury.BoneStatusManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Synchronizes a player's persistent bone-status NBT to that player's client.
 */
public final class BoneStatusSyncPacket {
    private final UUID playerUuid;
    private final CompoundTag statuses;

    public BoneStatusSyncPacket(UUID playerUuid, CompoundTag statuses) {
        this.playerUuid = playerUuid;
        this.statuses = statuses.copy();
    }

    public BoneStatusSyncPacket(FriendlyByteBuf buf) {
        this.playerUuid = buf.readUUID();
        CompoundTag decoded = buf.readNbt();
        this.statuses = decoded == null ? new CompoundTag() : decoded;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(playerUuid);
        buf.writeNbt(statuses);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
            if (minecraft.level == null) {
                return;
            }
            Player player = minecraft.level.getPlayerByUUID(playerUuid);
            if (player != null) {
                player.getPersistentData().put(BoneStatusManager.BONE_STATUSES_TAG, statuses.copy());
            }
        }));
        context.setPacketHandled(true);
        return true;
    }
}
