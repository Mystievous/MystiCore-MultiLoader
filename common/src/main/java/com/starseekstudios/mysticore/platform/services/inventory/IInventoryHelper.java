package com.starseekstudios.mysticore.platform.services.inventory;

import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import java.util.List;
import net.kyori.adventure.text.Component;

public interface IInventoryHelper {

    Object createInventory(int rows, Component title, InventoryHandler handler);

    void openInventory(PlayerWrapper player, Object inventory);

    void closeInventory(PlayerWrapper player);

    void setContents(Object inventory, ItemStackWrapper[] items);

    void setItem(Object inventory, int slot, ItemStackWrapper item);

    ItemStackWrapper getItem(Object inventory, int slot);

    Object getOpenMenu(PlayerWrapper player);

    int getSize(Object inventory);

    List<PlayerWrapper> getViewers(Object inventory);

    Object updateTitle(Object inventory, Component newTitle);
}
