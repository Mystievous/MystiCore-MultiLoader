package com.starseekstudios.mysticore.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.item.ItemStackWrapper;
import com.starseekstudios.mysticore.item.PlayerWrapper;
import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.text.Component;

public class WandCommand {
    public static <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("wand")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    ItemStackWrapper wand = ItemStackWrapper.create("minecraft:stick")
                            .displayName(Component.text("Magic Wand"))
                            .withBoolean(Constants.WAND_TAG_KEY, true);
                    PlayerWrapper playerWrapper = PlayerWrapper.fromCommandSource(ctx.getSource());
                    playerWrapper.giveItemStack(wand);
                    return Command.SINGLE_SUCCESS;
                });
    }
}
