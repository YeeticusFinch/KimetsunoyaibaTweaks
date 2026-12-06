package com.lerdorf.kimetsunoyaibamultiplayer.commands;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.PlayerTransformationSyncPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Changes only the visual entity used to render a player.
 *
 * <p>The player remains a normal player entity. This is intentional: inventory,
 * movement, abilities, combat, and vanilla player networking must continue to
 * work normally while the client displays the selected biped.</p>
 */
public final class TransformCommand {
    public static final String TRANSFORMATION_TAG =
        KimetsunoyaibaMultiplayer.MODID + ":player_transformation";

    private static final List<String> TRANSFORMATIONS = List.of(
        "kimetsunoyaibamultiplayer:kanroji",
        "kimetsunoyaibamultiplayer:daughter",
        "kimetsunoyaibamultiplayer:demon_ari",
        "kimetsunoyaibamultiplayer:demon_efe",
        "kimetsunoyaibamultiplayer:demon_kai",
        "kimetsunoyaibamultiplayer:demon_makena",
        "kimetsunoyaibamultiplayer:demon_noor",
        "kimetsunoyaibamultiplayer:demon_pillager",
        "kimetsunoyaibamultiplayer:demon_slayer",
        "kimetsunoyaibamultiplayer:demon_slayer_female",
        "kimetsunoyaibamultiplayer:demon_sunny",
        "kimetsunoyaibamultiplayer:demon_villager",
        "kimetsunoyaibamultiplayer:demon_vindicator",
        "kimetsunoyaibamultiplayer:demon_zuri",
        "kimetsunoyaibamultiplayer:kanae",
        "kimetsunoyaibamultiplayer:kanawo",
        "kimetsunoyaibamultiplayer:kazumi",
        "kimetsunoyaibamultiplayer:kiriya",
        "kimetsunoyaibamultiplayer:kiyoshi",
        "kimetsunoyaibamultiplayer:kyogai",
        "kimetsunoyaibamultiplayer:rui",
        "kimetsunoyaibamultiplayer:mother",
        "kimetsunoyaibamultiplayer:rui_father",
        "inosuke",
        "kimetsunoyaiba:inosuke",
        "kimetsunoyaiba:muzan",
        "kimetsunoyaiba:muzan_2",
        "kimetsunoyaiba:akaza",
        "kimetsunoyaiba:doma",
        "kimetsunoyaiba:kokushibo",
        "kimetsunoyaiba:gyutaro",
        "kimetsunoyaiba:tanjiro",
        "kimetsunoyaiba:tanjiro_demon"
    );

    private TransformCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("transform")
            .executes(TransformCommand::clear);

        command.then(Commands.literal("clear").executes(TransformCommand::clear));
        command.then(Commands.argument("entity", StringArgumentType.word())
            .suggests(TransformCommand::suggestTransformations)
            .executes(TransformCommand::transform));

        dispatcher.register(command);
    }

    private static CompletableFuture<Suggestions> suggestTransformations(
        CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return net.minecraft.commands.SharedSuggestionProvider.suggest(TRANSFORMATIONS, builder);
    }

    private static int transform(CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (Exception ignored) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        String input = StringArgumentType.getString(context, "entity");
        ResourceLocation id = ResourceLocation.tryParse(input);
        if (id == null) {
            context.getSource().sendFailure(Component.literal("Invalid entity ID: " + input));
            return 0;
        }

        // Allow the convenient /transform inosuke form as well as the full ID.
        if (!input.contains(":") && input.equals("inosuke")) {
            id = ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "inosuke");
        }

        if (!TRANSFORMATIONS.contains(id.toString())
            || BuiltInRegistries.ENTITY_TYPE.getOptional(id).isEmpty()) {
            context.getSource().sendFailure(Component.literal(
                "That entity is not an available biped transformation: " + id));
            return 0;
        }

        final ResourceLocation transformationId = id;
        player.getPersistentData().putString(TRANSFORMATION_TAG, transformationId.toString());
        ModNetworking.sendToAllClients(
            new PlayerTransformationSyncPacket(player.getUUID(), transformationId));
        context.getSource().sendSuccess(
            () -> Component.literal("Transformed into " + transformationId), true);
        return 1;
    }

    private static int clear(CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (Exception ignored) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        player.getPersistentData().remove(TRANSFORMATION_TAG);
        ModNetworking.sendToAllClients(
            new PlayerTransformationSyncPacket(player.getUUID(), null));
        context.getSource().sendSuccess(() -> Component.literal("Player transformation cleared"), true);
        return 1;
    }
}
