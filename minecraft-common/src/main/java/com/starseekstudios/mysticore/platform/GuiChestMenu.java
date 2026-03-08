package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.services.inventory.ClickType;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class GuiChestMenu extends ChestMenu {

    private final InventoryHandler handler;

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
                clickType
        );

        handler.onClick(context);

        if (!context.isCancelled()) {
            super.clicked(slotId, button, actionType, player);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        handler.onClose(PlayerWrapper.of(player));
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
