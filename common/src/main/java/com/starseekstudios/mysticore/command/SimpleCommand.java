package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

public interface SimpleCommand {
    <S> LiteralArgumentBuilder<S> create();

    String description();
}
