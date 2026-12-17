package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;

import net.kyori.adventure.text.Component;

import java.util.List;

public class InventoryWrapper {

    private Object nativeInventory;

    private InventoryWrapper(Object nativeInventory) {
        this.nativeInventory = nativeInventory;
    }

    public static InventoryWrapper create(int rows, Component title, InventoryHandler handler) {
        return new InventoryWrapper(Services.INVENTORY.createInventory(rows, title, handler));
    }

    public static InventoryWrapper of(Object nativeInventory) {
        return new InventoryWrapper(nativeInventory);
    }

    // -- Contents --

    public InventoryWrapper setContents(ItemStackWrapper[] items) {
        Services.INVENTORY.setContents(nativeInventory, items);
        return this;
    }

    public InventoryWrapper setItem(int slot, ItemStackWrapper item) {
        Services.INVENTORY.setItem(nativeInventory, slot, item);
        return this;
    }

    public ItemStackWrapper getItem(int slot) {
        return Services.INVENTORY.getItem(nativeInventory, slot);
    }

    public int getSize() {
        return Services.INVENTORY.getSize(nativeInventory);
    }

    // -- Player interaction --

    public void open(PlayerWrapper player) {
        Services.INVENTORY.openInventory(player, nativeInventory);
    }

    public List<PlayerWrapper> getViewers() {
        return Services.INVENTORY.getViewers(nativeInventory);
    }

    // -- Title --

    public InventoryWrapper setTitle(Component title) {
        nativeInventory = Services.INVENTORY.updateTitle(nativeInventory, title);
        return this;
    }

    // -- Native --

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeInventory;
    }
}
