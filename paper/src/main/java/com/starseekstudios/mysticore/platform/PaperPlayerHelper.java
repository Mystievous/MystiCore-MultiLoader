package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class PaperPlayerHelper implements IPlayerHelper {
    @Override
    public Object playerFromCommandSource(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getSender();
    }

    @Override
    public boolean isCommandFromPlayer(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getSender() instanceof Player;
    }

    @Override
    public void giveItemStack(Object nativePlayer, ItemStackWrapper stack) {
        Player player = (Player) nativePlayer;
        player.give((ItemStack) stack.getNative());
    }

    @Override
    public Component getName(Object nativePlayer) {
        Player player = (Player) nativePlayer;
        return player.displayName();
    }

    @Override
    public UUID getUUID(Object nativePlayer) {
        Player player = (Player) nativePlayer;
        return player.getUniqueId();
    }

    @Override
    public Audience toAudience(Object nativePlayer) {
        return (Player) nativePlayer;
    }

    @Override
    public void openMenu(Object nativePlayer, StockMenu menu) {
        Player player = (Player) nativePlayer;
        switch (menu) {
            case CRAFTING -> player.openWorkbench(null, true);
            case ANVIL -> player.openAnvil(null, true);
            case ENCHANTING -> player.openEnchanting(null, true);
            case GRINDSTONE -> player.openGrindstone(null, true);
            case LOOM -> player.openLoom(null, true);
            case SMITHING -> player.openSmithingTable(null, true);
            case STONECUTTER -> player.openStonecutter(null, true);
            case CARTOGRAPHY -> player.openCartographyTable(null, true);
            case ENDER_CHEST -> player.openInventory(player.getEnderChest());
        }
    }
}
