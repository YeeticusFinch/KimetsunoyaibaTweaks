package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Server-to-client synchronization for a player's visual transformation.
 */
public final class PlayerTransformationSyncPacket {
    private final UUID playerUUID;
    private final ResourceLocation entityType;
    private final int skinIndex;

    public PlayerTransformationSyncPacket(UUID playerUUID, ResourceLocation entityType, int skinIndex) {
        this.playerUUID = playerUUID;
        this.entityType = entityType;
        this.skinIndex = skinIndex;
    }

    public PlayerTransformationSyncPacket(FriendlyByteBuf buf) {
        this.playerUUID = buf.readUUID();
        this.entityType = buf.readBoolean() ? buf.readResourceLocation() : null;
        this.skinIndex = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUUID(playerUUID);
        buf.writeBoolean(entityType != null);
        if (entityType != null) {
            buf.writeResourceLocation(entityType);
        }
        buf.writeVarInt(skinIndex);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getDirection().getReceptionSide().isClient()) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationRenderer
                        .setTransformation(playerUUID, entityType, skinIndex));
            } else {
                // This packet is intentionally server-to-client only.
                ServerPlayer sender = context.getSender();
                if (sender != null) {
                    sender.connection.disconnect(
                        net.minecraft.network.chat.Component.literal("Invalid transformation packet direction"));
                }
            }
        });
        context.setPacketHandled(true);
        return true;
    }
}
