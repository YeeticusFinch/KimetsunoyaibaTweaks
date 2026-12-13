package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import com.lerdorf.kimetsunoyaibamultiplayer.api.BoneStatus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Tells the injured player to display the local bone-use impact feedback.
 */
public final class InjuryImpactPacket {
    private final int status;

    public InjuryImpactPacket(BoneStatus status) {
        this.status = status == null
            ? BoneStatus.INJURED.getValue() : status.getValue();
    }

    public InjuryImpactPacket(FriendlyByteBuf buffer) {
        this.status = buffer.readInt();
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeInt(status);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.lerdorf.kimetsunoyaibamultiplayer.client.InjuryImpactClientHandler
                .trigger(BoneStatus.fromValue(status))));
        context.setPacketHandled(true);
    }
}
