package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.inventory.*;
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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PaperInventoryHelper implements IInventoryHelper {

    private static Plugin plugin;

    public static void init(Plugin plugin) {
        PaperInventoryHelper.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(new GuiListener(), plugin);
    }

    // -- Inner classes --

    private static class GuiHolder implements InventoryHolder {
        private final InventoryHandler handler;
        private final Map<UUID, ItemStack[]> cancelledClickSnapshots = new HashMap<>();
        private Inventory inventory;

        GuiHolder(InventoryHandler handler) {
            this.handler = handler;
        }

        @Override
        public Inventory getInventory() {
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

            if (context.isCancelled()) {
                Inventory inv = event.getInventory();
                int size = inv.getSize();
                ItemStack[] snapshot = new ItemStack[size];
                for (int i = 0; i < size; i++) {
                    ItemStack item = inv.getItem(i);
                    snapshot[i] = item != null ? item.clone() : null;
                }
                guiHolder.cancelledClickSnapshots.put(player.getUniqueId(), snapshot);
            } else {
                guiHolder.cancelledClickSnapshots.remove(player.getUniqueId());
            }
        }

        @EventHandler
        public void onClose(InventoryCloseEvent event) {
            if (!(event.getInventory().getHolder() instanceof GuiHolder guiHolder)) return;
            if (!(event.getPlayer() instanceof Player player)) return;

            ItemStack[] snapshot = guiHolder.cancelledClickSnapshots.remove(player.getUniqueId());

            guiHolder.getHandler().onClose(PlayerWrapper.of(player));

            if (snapshot != null) {
                Inventory guiInv = event.getInventory();
                UUID playerId = player.getUniqueId();
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Player onlinePlayer = Bukkit.getPlayer(playerId);
                    if (onlinePlayer == null) return;

                    for (int i = 0; i < snapshot.length; i++) {
                        ItemStack expected = snapshot[i];
                        if (expected == null || expected.getType().isAir()) continue;

                        ItemStack actual = guiInv.getItem(i);
                        int stolenCount;
                        if (actual != null && expected.isSimilar(actual)) {
                            stolenCount = expected.getAmount() - actual.getAmount();
                        } else {
                            stolenCount = expected.getAmount();
                        }

                        if (stolenCount > 0) {
                            ItemStack toRemove = expected.clone();
                            toRemove.setAmount(stolenCount);
                            onlinePlayer.getInventory().removeItem(toRemove);
                        }
                    }
                }, 1L);
            }
        }

        private ClickType convertClickType(org.bukkit.event.inventory.ClickType bukkitType) {
            return switch (bukkitType) {
                case LEFT -> ClickType.LEFT;
                case RIGHT -> ClickType.RIGHT;
                case SHIFT_LEFT -> ClickType.SHIFT_LEFT;
                case SHIFT_RIGHT -> ClickType.SHIFT_RIGHT;
                case MIDDLE -> ClickType.MIDDLE;
                case NUMBER_KEY -> ClickType.NUMBER_KEY;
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

    @Override
    public void scheduleTask(Runnable task, int tickDelay) {
        Bukkit.getScheduler().runTaskLater(plugin, task, tickDelay);
    }
}
