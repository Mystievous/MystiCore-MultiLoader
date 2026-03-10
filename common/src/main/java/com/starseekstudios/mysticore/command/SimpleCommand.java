package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.impl.*;

import java.util.List;

public interface SimpleCommand {
    <S> LiteralArgumentBuilder<S> create();

    String description();

    static List<SimpleCommand> all() {
        return List.of(
                new BrushCommand(),
                new ChestCommand(),
                new HelloCommand(),
                new MysticoreCommand(),
                new WandCommand(),
                new GuiCommand()
        );
    }

}
