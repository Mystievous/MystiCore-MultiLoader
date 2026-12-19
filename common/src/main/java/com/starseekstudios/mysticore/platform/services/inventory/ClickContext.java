package com.starseekstudios.mysticore.platform.services.inventory;

import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import org.jetbrains.annotations.Nullable;

public class ClickContext {

    private final int slot;
    private final PlayerWrapper player;
    private final @Nullable ItemStackWrapper currentItem;
    private final ClickType clickType;
    private final InventoryHandler inventoryHandler;
    private boolean cancelled = true;

    public ClickContext(
            int slot,
            PlayerWrapper player,
            @Nullable ItemStackWrapper currentItem,
            ClickType clickType,
            InventoryHandler inventoryHandler
    ) {
        this.slot = slot;
        this.player = player;
        this.currentItem = currentItem;
        this.clickType = clickType;
        this.inventoryHandler = inventoryHandler;
    }

    public int slot() {
        return slot;
    }

    public PlayerWrapper player() {
        return player;
    }

    public @Nullable ItemStackWrapper currentItem() {
        return currentItem;
    }

    public ClickType clickType() {
        return clickType;
    }

    public InventoryHandler getInventoryHandler() {
        return inventoryHandler;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
