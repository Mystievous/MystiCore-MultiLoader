package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;
import com.starseekstudios.mysticore.platform.util.InventoryWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.UUID;

public class ChestCommand implements SimpleCommand {

    private static final Key uuidKey = Key.key(Constants.MOD_ID, "gui_uuid");

    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("chest")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    PlayerWrapper playerWrapper = PlayerWrapper.fromCommandSource(ctx.getSource());
                    InventoryWrapper inventory =
                            InventoryWrapper.create(
                                            6,
                                            Component.text("Woah it's an inventory!"),
                                            new InventoryHandler() {
                                                @Override
                                                public void onClick(ClickContext context) {
                                                    var item = context.currentItem();
                                                    if (item == null) {
                                                        return;
                                                    }
                                                    context.player()
                                                            .toAudience()
                                                            .sendMessage(
                                                                    item.getDisplayName()
                                                                            .orElse(
                                                                                    item
                                                                                            .getItemName())
                                                                            .appendSpace()
                                                                            .append(
                                                                                    Component.text(
                                                                                            item.getString(
                                                                                                            uuidKey)
                                                                                                    .orElse(
                                                                                                            "No UUID."))));
                                                }

                                                @Override
                                                public void onClose(PlayerWrapper player) {
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    Component.text(
                                                                            "You closed the inventory!"));
                                                }
                                            })
                                    .setContents(
                                            new ItemStackWrapper[] {
                                                ItemStackWrapper.create(Key.key("stick"))
                                                        .setString(
                                                                uuidKey,
                                                                UUID.randomUUID().toString()),
                                                ItemStackWrapper.create(Key.key("diamond"))
                                                        .setString(
                                                                uuidKey,
                                                                UUID.randomUUID().toString()),
                                                ItemStackWrapper.create(Key.key("glass"))
                                                        .setString(
                                                                uuidKey,
                                                                UUID.randomUUID().toString()),
                                                null,
                                                ItemStackWrapper.create(Key.key("pumpkin"))
                                                        .setString(
                                                                uuidKey,
                                                                UUID.randomUUID().toString()),
                                            });
                    inventory.open(playerWrapper);
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Opens a chest inventory for the player.";
    }
}
