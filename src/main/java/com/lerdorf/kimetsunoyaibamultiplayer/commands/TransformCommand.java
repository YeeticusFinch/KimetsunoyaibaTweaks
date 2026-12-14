package com.lerdorf.kimetsunoyaibamultiplayer.commands;

import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking;
import com.lerdorf.kimetsunoyaibamultiplayer.network.packets.PlayerTransformationSyncPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Changes only the visual appearance used to render a player.
 *
 * <p>The player remains a normal player entity. This is intentional: inventory,
 * movement, abilities, combat, and vanilla player networking must continue to
 * work normally while the client displays the selected biped.</p>
 */
public final class TransformCommand {
    public static final String TRANSFORMATION_TAG =
        KimetsunoyaibaMultiplayer.MODID + ":player_transformation";
    public static final String SKIN_TAG =
        KimetsunoyaibaMultiplayer.MODID + ":player_transformation_skin";

    private static final List<String> TRANSFORMATIONS = List.of(
        "kimetsunoyaibamultiplayer:kanroji",
        "kimetsunoyaibamultiplayer:muichiro",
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
        "kimetsunoyaibamultiplayer:nezuko",
        "kimetsunoyaibamultiplayer:tamayo",
        "kimetsunoyaibamultiplayer:yushiro",
        "kimetsunoyaibamultiplayer:zenitsu",
        "kimetsunoyaibamultiplayer:inosuke",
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
        command.then(Commands.argument("entity", ResourceLocationArgument.id())
            .suggests(TransformCommand::suggestTransformations)
            .executes(context -> transform(context, 0, false))
            .then(Commands.argument("skin", IntegerArgumentType.integer(1))
                .suggests(TransformCommand::suggestSkins)
                .executes(TransformCommand::transformWithSkin)));

        dispatcher.register(command);
    }

    private static CompletableFuture<Suggestions> suggestTransformations(
        CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return net.minecraft.commands.SharedSuggestionProvider.suggest(TRANSFORMATIONS, builder);
    }

    private static CompletableFuture<Suggestions> suggestSkins(
        CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        ResourceLocation id = resolveId(
            ResourceLocationArgument.getId(context, "entity"));
        int skinCount = getSkinCount(id);
        List<String> skins = new java.util.ArrayList<>();
        for (int skin = 1; skin <= skinCount; skin++) {
            skins.add(Integer.toString(skin));
        }
        return net.minecraft.commands.SharedSuggestionProvider.suggest(skins, builder);
    }

    private static int transformWithSkin(CommandContext<CommandSourceStack> context) {
        return transform(context,
            IntegerArgumentType.getInteger(context, "skin") - 1, true);
    }

    private static int transform(CommandContext<CommandSourceStack> context,
                                 int skinIndex, boolean explicitSkin) {
        ServerPlayer player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (Exception ignored) {
            context.getSource().sendFailure(Component.literal("This command can only be used by players"));
            return 0;
        }

        ResourceLocation id = resolveId(
            ResourceLocationArgument.getId(context, "entity"));
        if (id == null) {
            context.getSource().sendFailure(Component.literal("Invalid entity ID"));
            return 0;
        }

        if (!TRANSFORMATIONS.contains(id.toString())
            || BuiltInRegistries.ENTITY_TYPE.getOptional(id).isEmpty()) {
            context.getSource().sendFailure(Component.literal(
                "That entity is not an available biped transformation: " + id));
            return 0;
        }

        int skinCount = getSkinCount(id);
        if (explicitSkin && (skinIndex < 0 || skinIndex >= skinCount)) {
            context.getSource().sendFailure(Component.literal(
                id + " has " + skinCount + " available skin"
                    + (skinCount == 1 ? "" : "s") + " (choose 1-" + skinCount + ")"));
            return 0;
        }

        final ResourceLocation transformationId = id;
        player.getPersistentData().putString(TRANSFORMATION_TAG, transformationId.toString());
        player.getPersistentData().putInt(SKIN_TAG, skinIndex);
        ModNetworking.sendToAllClients(
            new PlayerTransformationSyncPacket(player.getUUID(), transformationId, skinIndex));
        context.getSource().sendSuccess(
            () -> Component.literal("Transformed into " + transformationId
                + (skinCount > 1 ? " (skin " + (skinIndex + 1) + ")" : "")), true);
        return 1;
    }

    private static ResourceLocation resolveId(ResourceLocation id) {
        if (id != null && "minecraft".equals(id.getNamespace())) {
            if ("inosuke".equals(id.getPath())) {
                return ResourceLocation.fromNamespaceAndPath("kimetsunoyaiba", "inosuke");
            }
            ResourceLocation ownId = ResourceLocation.fromNamespaceAndPath(
                KimetsunoyaibaMultiplayer.MODID, id.getPath());
            if (TRANSFORMATIONS.contains(ownId.toString())) {
                return ownId;
            }
        }
        return id;
    }

    public static int getSkinCount(ResourceLocation id) {
        if (id == null) {
            return 0;
        }
        if (!KimetsunoyaibaMultiplayer.MODID.equals(id.getNamespace())) {
            return 1;
        }
        return switch (id.getPath()) {
            case "demon_slayer" -> 6;
            case "demon_slayer_female" -> 9;
            case "daughter", "kanroji", "kanae", "kanawo", "rui_father" -> 2;
            case "nezuko" -> 3;
            default -> 1;
        };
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
        player.getPersistentData().remove(SKIN_TAG);
        ModNetworking.sendToAllClients(
            new PlayerTransformationSyncPacket(player.getUUID(), null, 0));
        context.getSource().sendSuccess(() -> Component.literal("Player transformation cleared"), true);
        return 1;
    }
}
