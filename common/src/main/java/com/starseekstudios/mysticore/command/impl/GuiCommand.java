package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.gui.Gui;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.gui.widgets.ItemWidget;
import com.starseekstudios.mysticore.gui.widgets.ListWidget;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.item.ItemDataType;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Color;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;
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

                    List<ItemWidget> items = new ArrayList<>();
                    for (int i = 0; i < 20; i++) {
                        ItemStackWrapper item = ItemStackWrapper.create(Key.key("leather_horse_armor"));
                        item.set(ItemDataType.DYED_COLOR, new Color(i * 1000));
                        items.add(new ItemWidget(item));
                    }
                    gui.putWidget(1, new Vector2i(2, 2), new ListWidget(new Vector2i(5, 3)).addAll(items));

                    player.open(gui.renderInventory());
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Says hello world to the user.";
    }
}
