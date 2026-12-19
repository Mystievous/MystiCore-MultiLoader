package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.CommandArgs;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.TextUtil;

import net.kyori.adventure.audience.Audience;

import java.util.Collection;
import java.util.UUID;

public class ArgTestCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("mystiargtest")
                .then(player())
                .then(players())
                .then(entity())
                .then(entities())
                .then(gameMode())
                .then(world())
                .then(key())
                .then(blockPos())
                .then(uuid())
                .then(intArg());
    }

    @Override
    public String description() {
        return "Test command arguments in MystiCore.";
    }

    private static <S> LiteralArgumentBuilder<S> player() {
        return LiteralArgumentBuilder.<S>literal("player")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.player())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    PlayerWrapper player =
                                            Services.COMMAND_ARGS.getPlayer(ctx, "value");

                                    sender.sendMessage(
                                            TextUtil.formatText(
                                                    "Player: "
                                                            + player.getNameString()
                                                            + " ("
                                                            + player.getUUID()
                                                            + ")"));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> players() {
        return LiteralArgumentBuilder.<S>literal("players")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.players())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    Collection<PlayerWrapper> players =
                                            Services.COMMAND_ARGS.getPlayers(ctx, "value");
                                    sender.sendMessage(
                                            TextUtil.formatText(
                                                    "Players: "
                                                            + players.stream()
                                                                    .map(p -> p.getNameString())
                                                                    .reduce((l, r) -> l + ", " + r)
                                                                    .orElse("none")));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> entity() {
        return LiteralArgumentBuilder.<S>literal("entity")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.entity())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    EntityWrapper entity =
                                            Services.COMMAND_ARGS.getEntity(ctx, "value");

                                    sender.sendMessage(
                                            TextUtil.formatText(
                                                    "Entity: "
                                                            + entity.getEntityType().asString()
                                                            + " ("
                                                            + entity.getUUID()
                                                            + ")"));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> entities() {
        return LiteralArgumentBuilder.<S>literal("entities")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.entities())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    Collection<EntityWrapper> entities =
                                            Services.COMMAND_ARGS.getEntities(ctx, "value");
                                    sender.sendMessage(
                                            TextUtil.formatText(
                                                    "Entities: "
                                                            + entities.stream()
                                                                    .map(p ->
                                                                            p.getEntityType()
                                                                                    .asString())
                                                                    .reduce((l, r) -> l + ", " + r)
                                                                    .orElse("none")));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> gameMode() {
        return LiteralArgumentBuilder.<S>literal("gamemode")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.gameMode())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    var value = Services.COMMAND_ARGS.getGameMode(ctx, "value");

                                    sender.sendMessage(
                                            TextUtil.formatText(
                                                    "GameMode: " + value.name().toLowerCase()));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> world() {
        return LiteralArgumentBuilder.<S>literal("world")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.world())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    var value = Services.COMMAND_ARGS.getWorld(ctx, "value");

                                    sender.sendMessage(
                                            TextUtil.formatText("World: " + value.getName()));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> key() {
        return LiteralArgumentBuilder.<S>literal("key")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.key())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    var value = Services.COMMAND_ARGS.getKey(ctx, "value");

                                    sender.sendMessage(
                                            TextUtil.formatText("Key: " + value.asString()));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> blockPos() {
        return LiteralArgumentBuilder.<S>literal("blockPos")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.blockPosition())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    var value =
                                            Services.COMMAND_ARGS.getBlockPosition(ctx, "value");

                                    sender.sendMessage(
                                            TextUtil.formatText("Block: " + value.getBlockType()));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> uuid() {
        return LiteralArgumentBuilder.<S>literal("uuid")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.uuid())
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    var value = ctx.getArgument("value", UUID.class);

                                    sender.sendMessage(TextUtil.formatText("UUID: " + value));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }

    private static <S> LiteralArgumentBuilder<S> intArg() {
        return LiteralArgumentBuilder.<S>literal("int")
                .then(
                        CommandArgs.<S>argument("value", Services.COMMAND_ARGS.integer(0, 10))
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    var value = ctx.getArgument("value", Integer.class);

                                    sender.sendMessage(TextUtil.formatText("Integer: " + value));
                                    return Command.SINGLE_SUCCESS;
                                }));
    }
}
