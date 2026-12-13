package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import com.lerdorf.kimetsunoyaibamultiplayer.meditation.MeditationMenuService;
import com.lerdorf.kimetsunoyaibamultiplayer.quest.QuestProgressionManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RequestMeditationWaypointPacket {
    private final String type;
    private final String id;

    public RequestMeditationWaypointPacket(String type, String id) {
        this.type = type;
        this.id = id;
    }

    public RequestMeditationWaypointPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readUtf();
        this.id = buffer.readUtf();
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeUtf(type);
        buffer.writeUtf(id);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            MeditationMenuService.saveSelection(player, type, id);
            QuestProgressionManager.handleQuestEntityInteract(
                player,
                MeditationMenuService.resolveRoleForProgression(player),
                "Meditation");
        });
        context.setPacketHandled(true);
        return true;
    }
}
