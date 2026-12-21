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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

import java.util.Optional;

/** Locates the nearest headquarters candidate using the custom ring placement. */
public final class LocateHeadquartersCommand {
    private static final int MAX_SEARCH_RINGS = 8;
    private static final ResourceKey<Structure> HEADQUARTERS = ResourceKey.create(
        Registries.STRUCTURE, new ResourceLocation(KimetsunoyaibaMultiplayer.MODID, "headquarters"));
    private static final ResourceKey<StructureSet> HEADQUARTERS_SET = ResourceKey.create(
        Registries.STRUCTURE_SET, new ResourceLocation(KimetsunoyaibaMultiplayer.MODID, "headquarters"));

    private LocateHeadquartersCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("locateheadquarters")
            .requires(source -> source.hasPermission(2))
            .executes(context -> locate(context.getSource())));
        dispatcher.register(Commands.literal("locate")
            .then(Commands.literal("structure")
                .then(Commands.literal(KimetsunoyaibaMultiplayer.MODID + ":headquarters")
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
            source.sendFailure(Component.literal("Headquarters can only be located from the Overworld."));
            return 0;
        }

        var registryAccess = player.server.registryAccess();
        Structure structure = registryAccess.registryOrThrow(Registries.STRUCTURE).get(HEADQUARTERS);
        StructureSet set = registryAccess.registryOrThrow(Registries.STRUCTURE_SET).get(HEADQUARTERS_SET);
        if (!(structure instanceof LargeTiledStructure largeTiled)
            || set == null || !(set.placement() instanceof LargeTiledStructurePlacement placement)) {
            source.sendFailure(Component.literal("Headquarters worldgen is not registered."));
            return 0;
        }

        Optional<ChunkPos> nearest = placement.findNearestOrigin(
            player.server.overworld().getChunkSource().getGeneratorState(),
            new ChunkPos(player.blockPosition()), MAX_SEARCH_RINGS);
        if (nearest.isEmpty()) {
            source.sendFailure(Component.literal("No headquarters candidate was found within "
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
                    Component.literal("Click to teleport to headquarters"))));
        source.sendSuccess(() -> Component.literal("Nearest headquarters: ").append(coordinates), false);
        return 1;
    }
}
