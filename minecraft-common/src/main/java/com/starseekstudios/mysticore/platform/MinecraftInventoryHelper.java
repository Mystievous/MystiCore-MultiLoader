package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.inventory.IInventoryHelper;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Serialize;
import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class MinecraftInventoryHelper implements IInventoryHelper {

    private static volatile MinecraftServer server;

    public static void setServer(MinecraftServer server) {
        MinecraftInventoryHelper.server = server;
    }

    private static MinecraftServer getServer() {
        MinecraftServer s = server;
        if (s == null) throw new IllegalStateException("Server not available yet");
        return s;
    }

    private record InventoryData(SimpleContainer container, int rows, Component title, InventoryHandler handler) {}

    @Override
    public Object createInventory(int rows, Component title, InventoryHandler handler) {
        SimpleContainer container = new SimpleContainer(rows * 9);
        return new InventoryData(container, rows, title, handler);
    }

    @Override
    public void openInventory(PlayerWrapper player, Object inventory) {
        InventoryData data = (InventoryData) inventory;
        ServerPlayer serverPlayer = player.getNative();
        net.minecraft.network.chat.Component mcTitle = Serialize.toMC(data.title());

        serverPlayer.openMenu(new SimpleMenuProvider(
                (syncId, playerInventory, p) -> new GuiChestMenu(
                        GuiChestMenu.menuTypeForRows(data.rows()),
                        syncId,
                        playerInventory,
                        data.container(),
                        data.rows(),
                        data.handler()
                ),
                mcTitle
        ));
    }

    @Override
    public void closeInventory(PlayerWrapper player) {
        ServerPlayer serverPlayer = player.getNative();
        serverPlayer.closeContainer();
    }

    @Override
    public void setContents(Object inventory, ItemStackWrapper[] items) {
        InventoryData data = (InventoryData) inventory;
        for (int i = 0; i < items.length && i < data.container().getContainerSize(); i++) {
            data.container().setItem(i, items[i] != null ? items[i].getNative() : ItemStack.EMPTY);
        }
    }

    @Override
    public void setItem(Object inventory, int slot, ItemStackWrapper item) {
        InventoryData data = (InventoryData) inventory;
        data.container().setItem(slot, item != null ? item.getNative() : ItemStack.EMPTY);
    }

    @Override
    public ItemStackWrapper getItem(Object inventory, int slot) {
        InventoryData data = (InventoryData) inventory;
        ItemStack stack = data.container().getItem(slot);
        return stack.isEmpty() ? null : ItemStackWrapper.of(stack);
    }

    @Override
    public int getSize(Object inventory) {
        InventoryData data = (InventoryData) inventory;
        return data.container().getContainerSize();
    }

    @Override
    public List<PlayerWrapper> getViewers(Object inventory) {
        InventoryData data = (InventoryData) inventory;
        List<PlayerWrapper> viewers = new ArrayList<>();
        for (ServerPlayer player : getServer().getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof GuiChestMenu guiMenu) {
                if (guiMenu.getContainer() == data.container()) {
                    viewers.add(PlayerWrapper.of(player));
                }
            }
        }
        return viewers;
    }

    @Override
    public Object updateTitle(Object inventory, Component newTitle) {
        InventoryData data = (InventoryData) inventory;
        InventoryData newData = new InventoryData(data.container(), data.rows(), newTitle, data.handler());

        // Reopen for all current viewers with the new title
        for (PlayerWrapper viewer : getViewers(inventory)) {
            openInventory(viewer, newData);
        }

        return newData;
    }

    @Override
    public void scheduleTask(Runnable task, int tickDelay) {
        MinecraftServer s = getServer();
        s.schedule(new TickTask(s.getTickCount() + tickDelay, task));
    }
}
