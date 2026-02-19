package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class HelloCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("hello")
                .executes(context -> {
                    context.getSource().sendSuccess(
                            () -> Component.literal("Hello World!"),
                            false
                    );
                    return Command.SINGLE_SUCCESS;
                });
    }
}
