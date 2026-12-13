package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Synchronizes the Biokineses emergency shredded-body visual. */
public final class BiokinesesEmergencySyncPacket {
    private final UUID playerUUID;
    private final boolean active;
    private final int phase;
    private final long[] destroyedFragments;

    public BiokinesesEmergencySyncPacket(UUID playerUUID, boolean active, int phase,
                                         long[] destroyedFragments) {
        this.playerUUID = playerUUID;
        this.active = active;
        this.phase = phase;
        this.destroyedFragments = destroyedFragments == null
            ? new long[0] : destroyedFragments.clone();
    }

    public BiokinesesEmergencySyncPacket(FriendlyByteBuf buffer) {
        this.playerUUID = buffer.readUUID();
        this.active = buffer.readBoolean();
        this.phase = buffer.readVarInt();
        this.destroyedFragments = new long[buffer.readVarInt()];
        for (int index = 0; index < destroyedFragments.length; index++) {
            destroyedFragments[index] = buffer.readLong();
        }
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerUUID);
        buffer.writeBoolean(active);
        buffer.writeVarInt(phase);
        buffer.writeVarInt(destroyedFragments.length);
        for (long destroyedFragment : destroyedFragments) {
            buffer.writeLong(destroyedFragment);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
            com.lerdorf.kimetsunoyaibamultiplayer.client.PlayerTransformationRenderer
                .setBiokinesesEmergency(playerUUID, active, phase, destroyedFragments)));
        context.setPacketHandled(true);
        return true;
    }
}
