package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import com.lerdorf.kimetsunoyaibamultiplayer.client.CrowQuestMarkerHandlerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SetCrowQuestMarkerPacket {
    private final double x;
    private final double y;
    private final double z;
    private final int durationTicks;
    private final int trackedEntityId;
    private final int soundType;

    public static final int SOUND_CROW = 0;
    public static final int SOUND_MEDITATION = 1;
    public static final int SOUND_OROCHI = 2;
    public static final int SOUND_PRINCESS = 3;
    public static final int SOUND_EYE = 4;
    public static final int SOUND_NONE = 5;

    public SetCrowQuestMarkerPacket(Vec3 target, int durationTicks) {
        this(target.x, target.y, target.z, durationTicks, -1, SOUND_NONE);
    }

    public SetCrowQuestMarkerPacket(Vec3 target, int durationTicks, int trackedEntityId) {
        this(target.x, target.y, target.z, durationTicks, trackedEntityId, SOUND_CROW);
    }

    public SetCrowQuestMarkerPacket(Vec3 target, int durationTicks, int trackedEntityId, int soundType) {
        this(target.x, target.y, target.z, durationTicks, trackedEntityId, soundType);
    }

    public SetCrowQuestMarkerPacket(double x, double y, double z, int durationTicks) {
        this(x, y, z, durationTicks, -1, SOUND_NONE);
    }

    public SetCrowQuestMarkerPacket(double x, double y, double z, int durationTicks,
                                    int trackedEntityId) {
        this(x, y, z, durationTicks, trackedEntityId, SOUND_CROW);
    }

    public SetCrowQuestMarkerPacket(double x, double y, double z, int durationTicks,
                                    int trackedEntityId, int soundType) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.durationTicks = durationTicks;
        this.trackedEntityId = trackedEntityId;
        this.soundType = soundType;
    }

    public SetCrowQuestMarkerPacket(FriendlyByteBuf buf) {
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.durationTicks = buf.readVarInt();
        this.trackedEntityId = buf.readVarInt();
        this.soundType = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeVarInt(durationTicks);
        buf.writeVarInt(trackedEntityId);
        buf.writeVarInt(soundType);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.level != null) {
                CrowQuestMarkerHandlerClient.setQuestMarker(
                    minecraft.player.getUUID(),
                    new Vec3(x, y, z),
                    minecraft.level.getGameTime(),
                    durationTicks,
                    trackedEntityId,
                    soundType
                );
            }
        }));
        context.setPacketHandled(true);
        return true;
    }
}
