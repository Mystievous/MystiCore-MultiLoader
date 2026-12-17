package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.text.TextUtil;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

public class MysticoreCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("mysticore")
                .executes(ctx -> {
                    Audience sender = Services.AUDIENCE.fromCommandSource(ctx.getSource());
                    sender.sendMessage(TextUtil.formatText("--- Mysticore Help ---"));
                    sender.sendMessage(TextUtil.formatText("/mysticore -- Show the help menu."));
                    sender.sendMessage(
                            TextUtil.formatText(
                                    "/mysticore reload -- Reload the mod's config files."));
                    return Command.SINGLE_SUCCESS;
                })
                .then(
                        LiteralArgumentBuilder.<S>literal("reload")
                                .requires(Services.PERMISSION.commandPredicate("mysticore.reload"))
                                .executes(ctx -> {
                                    Audience sender =
                                            Services.AUDIENCE.fromCommandSource(ctx.getSource());
                                    try {
                                        Palette.reloadColors();
                                        Icons.reloadConfig();
                                        sender.sendMessage(
                                                TextUtil.formatText("Reloaded colors and icons."));
                                        sender.sendMessage(
                                                Component.text(
                                                        "- Primary",
                                                        Palette.PRIMARY.toAdventureColor()));
                                        sender.sendMessage(
                                                Component.text(
                                                        "- Secondary",
                                                        Palette.SECONDARY.toAdventureColor()));
                                        sender.sendMessage(
                                                Component.text(
                                                        "- Negative",
                                                        Palette.NEGATIVE.toAdventureColor()));
                                        sender.sendMessage(
                                                Component.text(
                                                        "- Disabled",
                                                        Palette.DISABLED.toAdventureColor()));
                                        return Command.SINGLE_SUCCESS;
                                    } catch (Exception e) {
                                        Constants.LOG.error(
                                                "Error while trying to reload palette!", e);
                                        sender.sendMessage(
                                                TextUtil.errorMessage(
                                                        "Could not reload palette! "
                                                                + e.getMessage()));
                                        return 0;
                                    }
                                }));
    }

    @Override
    public String description() {
        return "Manage configs for MystiCore.";
    }
}
