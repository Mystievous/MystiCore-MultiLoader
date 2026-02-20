package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.item.ItemStackWrapper;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class WandListener implements Listener {

    public static boolean isWand(ItemStack stack) {
        if (stack == null) return false;
        ItemStackWrapper wrapper = ItemStackWrapper.of(stack);
        return wrapper.isType("minecraft:stick") && wrapper.hasTag(Constants.WAND_TAG_KEY);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!isWand(event.getItem())) return;
        event.setCancelled(true);
        event.getPlayer().openInventory(Bukkit.createInventory(null, 27, Component.text("Wand Menu")));
    }
}
