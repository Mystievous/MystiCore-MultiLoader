package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.function.Function;

public class HelloCommand {
    public static <S> LiteralArgumentBuilder<S> create(Function<S, Audience> audienceMapper) {
        return LiteralArgumentBuilder.<S>literal("hello")
                .executes(ctx -> {
                    var audience = audienceMapper.apply(ctx.getSource());
                    audience.sendMessage(
                            Component.text("Hello World!")
                    );
                    return Command.SINGLE_SUCCESS;
                });
    }
}
