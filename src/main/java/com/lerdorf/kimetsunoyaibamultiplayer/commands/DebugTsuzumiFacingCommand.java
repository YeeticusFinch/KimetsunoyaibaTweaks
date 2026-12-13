package com.lerdorf.kimetsunoyaibamultiplayer.commands;

import com.lerdorf.kimetsunoyaibamultiplayer.blocks.entity.BlockDoorBlockEntity;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Reports the placed block-door orientation and region for local structure debugging. */
public final class DebugTsuzumiFacingCommand {
    private static final int HORIZONTAL_RADIUS = 48;
    private static final int VERTICAL_RADIUS = 24;

    private DebugTsuzumiFacingCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("debugtsuzumifacing")
            .requires(CommandSourceStack::isPlayer)
            .executes(context -> execute(context.getSource().getPlayerOrException())));
    }

    private static int execute(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            player.sendSystemMessage(Component.literal("This command must be run in a server level."));
            return 0;
        }

        BlockDoorBlockEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        BlockPos origin = player.blockPosition();
        for (int x = origin.getX() - HORIZONTAL_RADIUS; x <= origin.getX() + HORIZONTAL_RADIUS; x++) {
            for (int y = origin.getY() - VERTICAL_RADIUS; y <= origin.getY() + VERTICAL_RADIUS; y++) {
                for (int z = origin.getZ() - HORIZONTAL_RADIUS; z <= origin.getZ() + HORIZONTAL_RADIUS; z++) {
                    BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
                    if (!(blockEntity instanceof BlockDoorBlockEntity door)) {
                        continue;
                    }
                    double distance = door.getBlockPos().distSqr(origin);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = door;
                    }
                }
            }
        }

        if (nearest == null) {
            player.sendSystemMessage(Component.literal(
                "No block_door found within " + HORIZONTAL_RADIUS + " blocks."));
            return 0;
        }

        var box = nearest.getRegionBox();
        player.sendSystemMessage(Component.literal(
            "Tsuzumi block_door at " + nearest.getBlockPos()
                + " facing " + nearest.getFacing().getName()));
        player.sendSystemMessage(Component.literal(
            "Local region: " + nearest.getCornerA() + " to " + nearest.getCornerB()));
        player.sendSystemMessage(Component.literal(
            "World region: [" + box.minX + ", " + box.minY + ", " + box.minZ + "] to ["
                + box.maxX + ", " + box.maxY + ", " + box.maxZ + "]"));
        return 1;
    }
}
