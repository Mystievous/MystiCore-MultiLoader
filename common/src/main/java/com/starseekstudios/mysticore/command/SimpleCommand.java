package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.impl.BrushCommand;
import com.starseekstudios.mysticore.command.impl.HelloCommand;
import com.starseekstudios.mysticore.command.impl.ReloadPaletteCommand;
import com.starseekstudios.mysticore.command.impl.WandCommand;

import java.util.List;

public interface SimpleCommand {
    <S> LiteralArgumentBuilder<S> create();

    String description();

    static List<SimpleCommand> all() {
        return List.of(
                new BrushCommand(),
                new HelloCommand(),
                new ReloadPaletteCommand(),
                new WandCommand()
        );
    }

}
