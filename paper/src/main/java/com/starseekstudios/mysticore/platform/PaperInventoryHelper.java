package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.services.inventory.ClickType;
import com.starseekstudios.mysticore.platform.services.inventory.IInventoryHelper;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class PaperInventoryHelper implements IInventoryHelper {

    public static void init(Plugin plugin) {
        Bukkit.getPluginManager().registerEvents(new GuiListener(), plugin);
    }

    // -- Inner classes --

    private static class GuiHolder implements InventoryHolder {
        private final InventoryHandler handler;
        private Inventory inventory;

        GuiHolder(InventoryHandler handler) {
            this.handler = handler;
        }

        @Override
        public @NonNull Inventory getInventory() {
            return inventory;
        }

        void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        InventoryHandler getHandler() {
            return handler;
        }
    }

    private static class GuiListener implements Listener {

        @EventHandler
        public void onClick(InventoryClickEvent event) {
            if (!(event.getInventory().getHolder() instanceof GuiHolder guiHolder)) return;
            if (!(event.getWhoClicked() instanceof Player player)) return;

            ItemStack clickedItem = event.getCurrentItem();
            ItemStackWrapper itemWrapper = clickedItem != null ? ItemStackWrapper.of(clickedItem) : null;

            ClickContext context = new ClickContext(
                    event.getRawSlot(),
                    PlayerWrapper.of(player),
                    itemWrapper,
                    convertClickType(event.getClick()),
                    guiHolder.getHandler()
            );

            guiHolder.getHandler().onClick(context);
            event.setCancelled(context.isCancelled());
        }

        @EventHandler
        public void onDrag(InventoryDragEvent event) {
            if (!(event.getInventory().getHolder() instanceof GuiHolder)) return;
            event.setCancelled(true);
        }

        @EventHandler
        public void onClose(InventoryCloseEvent event) {
            if (!(event.getInventory().getHolder() instanceof GuiHolder guiHolder)) return;
            if (!(event.getPlayer() instanceof Player player)) return;

            guiHolder.getHandler().onClose(PlayerWrapper.of(player));
        }

        private ClickType convertClickType(org.bukkit.event.inventory.ClickType bukkitType) {
            return switch (bukkitType) {
                case LEFT -> ClickType.LEFT;
                case RIGHT -> ClickType.RIGHT;
                case SHIFT_LEFT -> ClickType.SHIFT_LEFT;
                case SHIFT_RIGHT -> ClickType.SHIFT_RIGHT;
                case MIDDLE -> ClickType.MIDDLE;
                case NUMBER_KEY -> ClickType.NUMBER_KEY;
                case SWAP_OFFHAND -> ClickType.SWAP_OFFHAND;
                case DOUBLE_CLICK -> ClickType.DOUBLE_CLICK;
                case DROP, CONTROL_DROP -> ClickType.DROP;
                default -> ClickType.OTHER;
            };
        }
    }

    // -- IInventoryHelper implementation --

    @Override
    public Object createInventory(int rows, Component title, InventoryHandler handler) {
        GuiHolder holder = new GuiHolder(handler);
        Inventory inventory = Bukkit.createInventory(holder, rows * 9, title);
        holder.setInventory(inventory);
        return inventory;
    }

    @Override
    public void openInventory(PlayerWrapper player, Object inventory) {
        Player bukkitPlayer = player.getNative();
        bukkitPlayer.openInventory((Inventory) inventory);
    }

    @Override
    public void closeInventory(PlayerWrapper player) {
        Player bukkitPlayer = player.getNative();
        bukkitPlayer.closeInventory();
    }

    @Override
    public void setContents(Object inventory, ItemStackWrapper[] items) {
        Inventory inv = (Inventory) inventory;
        ItemStack[] contents = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) {
            contents[i] = items[i] != null ? items[i].getNative() : null;
        }
        inv.setContents(contents);
    }

    @Override
    public void setItem(Object inventory, int slot, ItemStackWrapper item) {
        Inventory inv = (Inventory) inventory;
        inv.setItem(slot, item != null ? item.getNative() : null);
    }

    @Override
    public ItemStackWrapper getItem(Object inventory, int slot) {
        Inventory inv = (Inventory) inventory;
        ItemStack item = inv.getItem(slot);
        return item != null ? ItemStackWrapper.of(item) : null;
    }

    @Override
    public Object getOpenMenu(PlayerWrapper player) {
        Player bukkitPlayer = player.getNative();
        return bukkitPlayer.getOpenInventory().getTopInventory();
    }

    @Override
    public int getSize(Object inventory) {
        return ((Inventory) inventory).getSize();
    }

    @Override
    public List<PlayerWrapper> getViewers(Object inventory) {
        Inventory inv = (Inventory) inventory;
        List<PlayerWrapper> viewers = new ArrayList<>();
        for (HumanEntity entity : inv.getViewers()) {
            if (entity instanceof Player player) {
                viewers.add(PlayerWrapper.of(player));
            }
        }
        return viewers;
    }

    @Override
    public Object updateTitle(Object inventory, Component newTitle) {
        Inventory oldInv = (Inventory) inventory;
        GuiHolder holder = (GuiHolder) oldInv.getHolder();
        if (holder == null) return inventory;

        Inventory newInv = Bukkit.createInventory(holder, oldInv.getSize(), newTitle);
        newInv.setContents(oldInv.getContents());
        holder.setInventory(newInv);

        for (HumanEntity viewer : new ArrayList<>(oldInv.getViewers())) {
            if (viewer instanceof Player player) {
                player.openInventory(newInv);
            }
        }

        return newInv;
    }
}
