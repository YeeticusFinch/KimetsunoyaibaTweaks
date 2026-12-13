package com.lerdorf.kimetsunoyaibamultiplayer.network.packets;

import com.lerdorf.kimetsunoyaibamultiplayer.events.CushionSeatHandler;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.CushionSeatEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.meditation.MeditationMenuService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FinishMeditationPacket {
    private final BlockPos position;
    private final boolean openMenu;

    public FinishMeditationPacket(BlockPos position, boolean openMenu) {
        this.position = position;
        this.openMenu = openMenu;
    }

    public FinishMeditationPacket(FriendlyByteBuf buffer) {
        this.position = buffer.readBlockPos();
        this.openMenu = buffer.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(position);
        buffer.writeBoolean(openMenu);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            boolean alreadySeated = player != null
                && player.getVehicle() instanceof CushionSeatEntity seat
                && seat.matchesSeat(position);
            if (player == null || !player.isAlive() || player.isShiftKeyDown()
                || (player.isPassenger() && !alreadySeated)
                || (!alreadySeated && player.distanceToSqr(position.getX() + 0.5D,
                    player.getY(), position.getZ() + 0.5D) > 36.0D)) {
                return;
            }
            BlockState state = player.level().getBlockState(position);
            if (!CushionSeatHandler.isCushionBlock(state)) {
                return;
            }
            if (!alreadySeated) {
                CushionSeatHandler.seatPlayer(player.level(), position, player);
            }
            if (openMenu) {
                MeditationMenuService.openFor(player);
            }
        });
        context.setPacketHandled(true);
        return true;
    }
}
