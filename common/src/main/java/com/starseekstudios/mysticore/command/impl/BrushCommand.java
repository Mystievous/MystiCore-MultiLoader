package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.item.ItemStackWrapper;
import com.starseekstudios.mysticore.item.PlayerWrapper;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.text.Component;

public class BrushCommand implements SimpleCommand {
    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("brush")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    ItemStackWrapper brush = ItemStackWrapper.create("minecraft:brush")
                            .itemModel("mctc:jun2023/rainbow_brush")
                            .itemName(Component.text("Rainbow Brush"))
                            .lore(
                                    Component.text("This is an eviiilll brush >:D", Palette.SECONDARY.toAdventureColor()),
                                    Component.text("It is going to kill everyone.", Palette.SECONDARY.toAdventureColor())
                            );
                    PlayerWrapper playerWrapper = PlayerWrapper.fromCommandSource(ctx.getSource());
                    playerWrapper.giveItemStack(brush);
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Gives the user a rainbow brush.";
    }
}
