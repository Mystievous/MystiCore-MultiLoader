package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.item.ItemStackWrapper;
import com.starseekstudios.mysticore.item.PlayerWrapper;
import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.text.Component;

public class BrushCommand {
    public static <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("brush")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    ItemStackWrapper brush = ItemStackWrapper.create("minecraft:brush")
                            .itemModel("mctc:jun2023/rainbow_brush")
                            .itemName(Component.text("Rainbow Brush"));
                    PlayerWrapper playerWrapper = PlayerWrapper.fromCommandSource(ctx.getSource());
                    playerWrapper.giveItemStack(brush);
                    return Command.SINGLE_SUCCESS;
                });
    }
}
