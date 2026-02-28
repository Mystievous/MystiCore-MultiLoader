package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

public class ReloadPaletteCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("palette")
                .executes(ctx -> {
                    Audience sender = Services.AUDIENCE.fromCommandSource(ctx.getSource());
                    sender.sendMessage(TextUtil.formatText("--- Palette Help ---"));
                    sender.sendMessage(TextUtil.formatText("/palette -- Show the help menu."));
                    sender.sendMessage(TextUtil.formatText("/palette reload -- Reload palette from the config file."));
                    return Command.SINGLE_SUCCESS;
                })
                .then(LiteralArgumentBuilder.<S>literal("reload")
                        .requires(Services.PERMISSION.commandPredicate("mysticore.palette.reload"))
                        .executes(ctx -> {
                            Audience sender = Services.AUDIENCE.fromCommandSource(ctx.getSource());
                            try {
                                Palette.reloadColors();
                                sender.sendMessage(TextUtil.formatText("Reloaded plugin colors."));
                                sender.sendMessage(Component.text("- Primary", Palette.PRIMARY.toAdventureColor()));
                                sender.sendMessage(Component.text("- Secondary", Palette.SECONDARY.toAdventureColor()));
                                sender.sendMessage(Component.text("- Negative", Palette.NEGATIVE.toAdventureColor()));
                                sender.sendMessage(Component.text("- Disabled", Palette.DISABLED.toAdventureColor()));
                                return Command.SINGLE_SUCCESS;
                            } catch (Exception e) {
                                Constants.LOG.error("Error while trying to reload palette!", e);
                                sender.sendMessage(TextUtil.errorMessage("Could not reload palette! " + e.getMessage()));
                                return 0;
                            }
                        })
                );
    }

    @Override
    public String description() {
        return "Manage palette colors for MystiCore dependent plugins.";
    }
}
