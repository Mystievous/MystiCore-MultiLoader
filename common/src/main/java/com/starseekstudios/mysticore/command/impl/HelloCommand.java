package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.text.Component;

public class HelloCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("hello").executes(ctx -> {
            var player = PlayerWrapper.requireFromCommandSource(ctx.getSource());
            player.sendMessage(TextUtil.formatText("Hello World!"));
            player.giveItemStack(Icons.rightArrow(Component.text("Right Arrow"), Palette.PRIMARY));
            return Command.SINGLE_SUCCESS;
        })
                .then(
                        LiteralArgumentBuilder.<S>literal("server").executes(ctx -> {
                            var server = Services.AUDIENCE.server();
                            server.sendMessage(TextUtil.formatText("Hello!"));
                            return Command.SINGLE_SUCCESS;
                        })
                );
    }

    @Override
    public String description() {
        return "Says hello world to the user.";
    }
}
