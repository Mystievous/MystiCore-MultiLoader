package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.item.CustomItems;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import com.starseekstudios.mysticore.platform.Services;

public class WandCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("wand")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .requires(Services.PERMISSION.commandPredicate(CustomItems.wand.getPermission()))
                .executes(ctx -> {
                    PlayerWrapper playerWrapper = PlayerWrapper.fromCommandSource(ctx.getSource());
                    playerWrapper.giveItemStack(CustomItems.wand.getItem());
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Gives the player a magic wand!";
    }
}
