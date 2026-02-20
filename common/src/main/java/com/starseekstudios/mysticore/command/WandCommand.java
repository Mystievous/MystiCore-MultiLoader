package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class WandCommand {
    public static <S> LiteralArgumentBuilder<S> create(Predicate<S> isPlayer, Consumer<S> giveWand) {
        return LiteralArgumentBuilder.<S>literal("wand")
                .requires(isPlayer)
                .executes(ctx -> {
                    giveWand.accept(ctx.getSource());
                    return Command.SINGLE_SUCCESS;
                });
    }
}
