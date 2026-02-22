package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.item.PlayerWrapper;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;

public class HelloCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("hello")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    var player = PlayerWrapper.fromCommandSource(ctx.getSource());
                    player.toAudience().sendMessage(
                            TextUtil.formatText("Hello World!")
                    );
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Says hello world to the user.";
    }
}
