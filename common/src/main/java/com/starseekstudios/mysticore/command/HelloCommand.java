package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.item.PlayerWrapper;
import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;

public class HelloCommand {
    public static <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("hello")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    var player = PlayerWrapper.fromCommandSource(ctx.getSource());
                    player.toAudience().sendMessage(
                            Component.text("Hello World!")
                    );
                    player.toAudience().showTitle(Title.title(Component.text("Hello!"), Component.text("This is something I'm saying...")));
                    return Command.SINGLE_SUCCESS;
                });
    }
}
