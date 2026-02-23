package com.starseekstudios.mysticore.item;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.utils.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import com.starseekstudios.mysticore.text.TextUtil;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class UsableItemListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!event.hasItem()) return;

        PlayerWrapper playerWrapper = PlayerWrapper.of(event.getPlayer());
        ItemStackWrapper itemWrapper = ItemStackWrapper.of(event.getItem());

        var action = UsableItemManager.getAction(itemWrapper);
        if (action.isEmpty()) {
            return;
        }

        event.setCancelled(true);

        var permission = UsableItemManager.getPermission(itemWrapper);
        if (permission.isPresent() && !Services.PERMISSION.hasPermission(playerWrapper, permission.get())) {
            playerWrapper.toAudience().sendMessage(TextUtil.errorMessage("You do not have permission to use this item!"));
            return;
        }

        action.get().accept(playerWrapper);
    }
}
