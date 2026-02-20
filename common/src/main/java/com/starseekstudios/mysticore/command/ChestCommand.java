package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.platform.Services;

import java.util.function.Consumer;

public class ChestCommand {
    public static <S> LiteralArgumentBuilder<S> create(Consumer<S> openChest) {
        return LiteralArgumentBuilder.<S>literal("chest")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    openChest.accept(ctx.getSource());
                    return Command.SINGLE_SUCCESS;
                });
    }
}
