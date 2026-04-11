package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.services.inventory.ClickType;
import com.starseekstudios.mysticore.platform.services.inventory.IInventoryHelper;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Serialize;
import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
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

    // -- Inner classes --

    public static class GuiChestMenu extends ChestMenu {

        private final InventoryHandler handler;
        private ItemStack[] cancelledClickSnapshot;

        public GuiChestMenu(MenuType<?> menuType, int syncId, Inventory playerInventory, Container container, int rows, InventoryHandler handler) {
            super(menuType, syncId, playerInventory, container, rows);
            this.handler = handler;
        }

        @Override
        public void clicked(int slotId, int button, net.minecraft.world.inventory.ClickType actionType, Player player) {
            ClickType clickType = convertClickType(actionType, button);

            ItemStack nativeItem = slotId >= 0 && slotId < slots.size() ? slots.get(slotId).getItem() : ItemStack.EMPTY;
            ItemStackWrapper itemWrapper = nativeItem.isEmpty() ? null : ItemStackWrapper.of(nativeItem);

            ClickContext context = new ClickContext(
                    slotId,
                    PlayerWrapper.of(player),
                    itemWrapper,
                    clickType,
                    handler
            );

            handler.onClick(context);

            if (context.isCancelled()) {
                Container container = getContainer();
                int size = container.getContainerSize();
                cancelledClickSnapshot = new ItemStack[size];
                for (int i = 0; i < size; i++) {
                    cancelledClickSnapshot[i] = container.getItem(i).copy();
                }

                // Resync client to clear ghost items from client-side prediction
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.containerMenu.broadcastFullState();
                }
            } else {
                cancelledClickSnapshot = null;
                super.clicked(slotId, button, actionType, player);
            }
        }

        @Override
        public void removed(Player player) {
            ItemStack[] snapshot = cancelledClickSnapshot;
            cancelledClickSnapshot = null;

            super.removed(player);
            handler.onClose(PlayerWrapper.of(player));

            // Snapshot logic prevents players from "stealing" items
            // by shift-clicking on the same tick they close the inventory.
            if (snapshot != null && player instanceof ServerPlayer serverPlayer) {
                Container container = getContainer();
                MinecraftServer server = serverPlayer.level().getServer();
                server.schedule(new TickTask(server.getTickCount() + 1, () -> {
                    if (serverPlayer.hasDisconnected()) return;

                    for (int i = 0; i < snapshot.length; i++) {
                        ItemStack expected = snapshot[i];
                        if (expected.isEmpty()) continue;

                        ItemStack actual = container.getItem(i);
                        int stolenCount;
                        if (ItemStack.isSameItemSameComponents(expected, actual)) {
                            stolenCount = expected.getCount() - actual.getCount();
                        } else {
                            stolenCount = expected.getCount();
                        }

                        if (stolenCount > 0) {
                            Inventory playerInv = serverPlayer.getInventory();
                            int remaining = stolenCount;
                            for (int j = 0; j < playerInv.getContainerSize() && remaining > 0; j++) {
                                ItemStack invStack = playerInv.getItem(j);
                                if (ItemStack.isSameItemSameComponents(expected, invStack)) {
                                    int removeCount = Math.min(remaining, invStack.getCount());
                                    invStack.shrink(removeCount);
                                    if (invStack.isEmpty()) {
                                        playerInv.setItem(j, ItemStack.EMPTY);
                                    }
                                    remaining -= removeCount;
                                }
                            }
                        }
                    }
                }));
            }
        }

        private static ClickType convertClickType(net.minecraft.world.inventory.ClickType actionType, int button) {
            return switch (actionType) {
                case PICKUP -> button == 0 ? ClickType.LEFT : ClickType.RIGHT;
                case QUICK_MOVE -> button == 0 ? ClickType.SHIFT_LEFT : ClickType.SHIFT_RIGHT;
                case CLONE -> ClickType.MIDDLE;
                case SWAP -> ClickType.NUMBER_KEY;
                case THROW -> ClickType.DROP;
                case PICKUP_ALL -> ClickType.DOUBLE_CLICK;
                default -> ClickType.OTHER;
            };
        }

        public static MenuType<?> menuTypeForRows(int rows) {
            return switch (rows) {
                case 1 -> MenuType.GENERIC_9x1;
                case 2 -> MenuType.GENERIC_9x2;
                case 3 -> MenuType.GENERIC_9x3;
                case 4 -> MenuType.GENERIC_9x4;
                case 5 -> MenuType.GENERIC_9x5;
                case 6 -> MenuType.GENERIC_9x6;
                default -> throw new IllegalArgumentException("Rows must be 1-6, got " + rows);
            };
        }
    }

    private record InventoryData(SimpleContainer container, int rows, Component title, InventoryHandler handler) {
    }

    // -- IInventoryHelper implementation --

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

}
