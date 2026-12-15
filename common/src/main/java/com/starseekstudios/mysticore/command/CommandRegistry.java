package com.starseekstudios.mysticore.command;

import java.util.ArrayList;
import java.util.List;

public class CommandRegistry {

    private static final List<SimpleCommand> commands = new ArrayList<>();

    public static void registerCommands(SimpleCommand... command) {
        commands.addAll(List.of(command));
    }

    public static List<SimpleCommand> getCommands() {
        return commands;
    }

}
