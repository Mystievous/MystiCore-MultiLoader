package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.kyori.adventure.text.Component;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class ChestCommand {
    public static <S> LiteralArgumentBuilder<S> create(Predicate<S> isPlayer, Consumer<S> openChest) {
        return LiteralArgumentBuilder.<S>literal("chest")
                .requires(isPlayer)
                .executes(ctx -> {
                    openChest.accept(ctx.getSource());
                    return Command.SINGLE_SUCCESS;
                });
    }
}
