package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.gui.Gui;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.gui.widgets.ItemWidget;
import com.starseekstudios.mysticore.gui.widgets.ListWidget;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.joml.Vector2i;

import java.util.function.Function;

public class GuiCommand implements SimpleCommand {

    Function<PlayerWrapper, ItemWidget> toPlayerSkull = skullPlayer -> {
        ItemStackWrapper skull = Icons.playerHead(skullPlayer);
        ItemWidget widget = new ItemWidget(skull);
        widget.addReloadCallback(reloadWidget -> {
            if (reloadWidget instanceof ItemWidget itemWidget) {
                itemWidget.modifyItem(item -> item.setPlayerProfile(skullPlayer));
            }
        });
        widget.setClickAction(event -> {
            PlayerWrapper clickEntity = event.player();
            clickEntity.toAudience().sendMessage(skullPlayer.getName());
        });
        return widget;
    };

    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("mystigui")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    var player = PlayerWrapper.fromCommandSource(ctx.getSource());
                    Gui gui = new Gui(Component.text("Inventory Name!"), 6);
                    gui.putWidget(1, new Vector2i(1, 1), new ItemWidget(ItemStackWrapper.create(Key.key("stick")))
                            .setClickAction(clickContext -> clickContext.player().toAudience().sendMessage(TextUtil.formatText("You clicked it!"))));
                    gui.putWidget(1, new Vector2i(Gui.INVENTORY_WIDTH - 1, 0), new ItemWidget(Icons.exitButton(Component.text("Exit"))).setClickAction(clickContext -> clickContext.player().closeGui()));
                    gui.fillBackground(0);

                    gui.putWidget(1, new Vector2i(2, 2), ListWidget.fromCollection(new Vector2i(5, 3), Services.PLATFORM.getOnlinePlayers(), toPlayerSkull));

                    player.open(gui.renderInventory());
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Says hello world to the user.";
    }
}
