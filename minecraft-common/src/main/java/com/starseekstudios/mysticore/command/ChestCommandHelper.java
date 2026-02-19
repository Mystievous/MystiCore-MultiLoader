package com.starseekstudios.mysticore.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;

public class ChestCommandHelper {
    public static void openChest(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return;
        player.openMenu(new SimpleMenuProvider(
                (syncId, inventory, p) -> ChestMenu.threeRows(syncId, inventory),
                Component.literal("Trash Can")
        ));
    }

    public static boolean isPlayer(CommandSourceStack source) {
        return source.isPlayer();
    }
}
