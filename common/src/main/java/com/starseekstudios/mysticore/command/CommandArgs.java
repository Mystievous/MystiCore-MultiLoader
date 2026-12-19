package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

public final class CommandArgs {

    private CommandArgs() {}

    public static <S> RequiredArgumentBuilder<S, ?> argument(String name, ArgumentType<?> type) {
        return capture(name, type);
    }

    private static <S, T> RequiredArgumentBuilder<S, T> capture(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
}
