package com.lerdorf.kimetsunoyaibamultiplayer.commands;

import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.Biokineses;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Starts the Biokineses emergency shredded-body sequence for renderer testing. */
public final class TestEmergencyFormCommand {
    private TestEmergencyFormCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("testemergencyform")
            .requires(source -> source.hasPermission(2))
            .executes(context -> execute(context.getSource())));
    }

    private static int execute(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command must be run by a player."));
            return 0;
        }

        if (!Biokineses.triggerEmergencyForTest(player)) {
            source.sendFailure(Component.literal(
                "The Biokineses emergency form is already active or the player is not alive."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
            "Started the Biokineses emergency form test."), true);
        return 1;
    }
}
