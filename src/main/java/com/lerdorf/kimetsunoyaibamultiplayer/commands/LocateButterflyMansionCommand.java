package com.lerdorf.kimetsunoyaibamultiplayer.commands;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large.LargeTiledStructure;
import com.lerdorf.kimetsunoyaibamultiplayer.worldgen.large.LargeTiledStructurePlacement;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

import java.util.Optional;

/** Locates the nearest custom Butterfly Mansion candidate. */
public final class LocateButterflyMansionCommand {
    private static final int MAX_SEARCH_RINGS = 8;
    private static final ResourceLocation BUTTERFLY_MANSION_ID =
        ResourceLocation.fromNamespaceAndPath(KimetsunoyaibaMultiplayer.MODID, "butterfly_mansion");
    private static final ResourceKey<Structure> BUTTERFLY_MANSION = ResourceKey.create(
        Registries.STRUCTURE, BUTTERFLY_MANSION_ID);
    private static final ResourceKey<StructureSet> BUTTERFLY_MANSION_SET = ResourceKey.create(
        Registries.STRUCTURE_SET, BUTTERFLY_MANSION_ID);

    private LocateButterflyMansionCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("locatebutterflymansion")
            .requires(source -> source.hasPermission(2))
            .executes(context -> locate(context.getSource())));
        dispatcher.register(Commands.literal("locate")
            .then(Commands.literal("structure")
                .then(Commands.literal(KimetsunoyaibaMultiplayer.MODID + ":butterfly_mansion")
                    .requires(source -> source.hasPermission(2))
                    .executes(context -> locate(context.getSource())))));
    }

    private static int locate(CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            source.sendFailure(Component.literal("This command can only be used by a player."));
            return 0;
        }
        if (!Level.OVERWORLD.equals(player.level().dimension())) {
            source.sendFailure(Component.literal("Butterfly Mansion can only be located from the Overworld."));
            return 0;
        }

        var registryAccess = player.server.registryAccess();
        Structure structure = registryAccess.registryOrThrow(Registries.STRUCTURE).get(BUTTERFLY_MANSION);
        StructureSet set = registryAccess.registryOrThrow(Registries.STRUCTURE_SET).get(BUTTERFLY_MANSION_SET);
        if (!(structure instanceof LargeTiledStructure largeTiled)
            || set == null || !(set.placement() instanceof LargeTiledStructurePlacement placement)) {
            source.sendFailure(Component.literal("Butterfly Mansion worldgen is not registered."));
            return 0;
        }

        Optional<ChunkPos> nearest = placement.findNearestOrigin(
            player.server.overworld().getChunkSource().getGeneratorState(),
            new ChunkPos(player.blockPosition()), MAX_SEARCH_RINGS);
        if (nearest.isEmpty()) {
            source.sendFailure(Component.literal("No Butterfly Mansion candidate was found within "
                + MAX_SEARCH_RINGS + " rings."));
            return 0;
        }

        ChunkPos origin = nearest.get();
        int x = origin.getMiddleBlockX();
        int z = origin.getMiddleBlockZ();
        int y = largeTiled.foundationY();
        MutableComponent coordinates = Component.literal("[" + x + ", " + y + ", " + z + "]")
            .withStyle(style -> style
                .withColor(ChatFormatting.GREEN)
                .withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                    "/execute in minecraft:overworld run tp @s " + x + " " + y + " " + z))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    Component.literal("Click to teleport to Butterfly Mansion"))));
        source.sendSuccess(() -> Component.literal("Nearest Butterfly Mansion: ").append(coordinates), false);
        return 1;
    }
}
