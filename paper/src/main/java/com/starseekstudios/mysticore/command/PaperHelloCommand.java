package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;

public class PaperHelloCommand {
    public static void register(Commands commands) {
        commands.register(
                Commands.literal("hello")
                        .executes(context -> {
                            context.getSource().getSender().sendMessage(
                                    Component.text("Hello World!")
                            );
                            return Command.SINGLE_SUCCESS;
                        })
                        .build(),
                "Sends a Hello World message"
        );
    }
}
