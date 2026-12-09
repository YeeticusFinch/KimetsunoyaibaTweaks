package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Synchronizes the client-side smoke-clearing zone for Tenth Fang. */
public class TenthFangSmokeClearPacket {
    private final UUID entityId;
    private final boolean active;

    public TenthFangSmokeClearPacket(UUID entityId, boolean active) {
        this.entityId = entityId;
        this.active = active;
    }

    public TenthFangSmokeClearPacket(FriendlyByteBuf buffer) {
        this.entityId = buffer.readUUID();
        this.active = buffer.readBoolean();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(entityId);
        buffer.writeBoolean(active);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> com.lerdorf.kimetsunoyaibamultiplayer.client.TenthFangSmokeClearance
                    .setActive(entityId, active));
        });
        context.setPacketHandled(true);
        return true;
    }
}
