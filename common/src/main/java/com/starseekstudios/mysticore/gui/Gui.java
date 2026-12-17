package com.starseekstudios.mysticore.gui;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.gui.widgets.FrameWidget;
import com.starseekstudios.mysticore.gui.widgets.ItemWidget;
import com.starseekstudios.mysticore.gui.widgets.Widget;
import com.starseekstudios.mysticore.gui.widgets.WidgetSlot;
import com.starseekstudios.mysticore.item.UsableItemManager;
import com.starseekstudios.mysticore.item.UsableItemManager.UsableItem;
import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.services.inventory.InventoryHandler;
import com.starseekstudios.mysticore.platform.util.InventoryWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Gui extends FrameWidget {

    public static final Key guiItemKey = Key.key(Constants.MOD_ID, "gui-item");

    private static ItemStackWrapper setAsGuiItem(ItemStackWrapper item) {
        return item.setBoolean(guiItemKey, true);
    }

    public static boolean checkIsGuiItem(ItemStackWrapper item) {
        if (item == null) {
            return false;
        }
        return item.getBoolean(guiItemKey).orElse(false);
    }

    public static final int INVENTORY_WIDTH = 9;

    private final int rows;
    private final int numberOfSlots;
    private final Component initialName;

    private Consumer<ClickContext> miscellaneousClickAction;

    private Consumer<PlayerWrapper> closeAction;

    public Gui(Component initialName, int rows) {
        super(new Vector2i(INVENTORY_WIDTH, rows));

        this.rows = rows;
        this.numberOfSlots = rows * INVENTORY_WIDTH;
        this.initialName = initialName;
    }

    public void setMiscellaneousClickAction(Consumer<ClickContext> clickAction) {
        this.miscellaneousClickAction = clickAction;
    }

    protected Optional<Consumer<ClickContext>> getMiscellaneousClickAction() {
        return Optional.ofNullable(miscellaneousClickAction);
    }

    public void setCloseAction(Consumer<PlayerWrapper> closeAction) {
        this.closeAction = closeAction;
    }

    protected Optional<Consumer<PlayerWrapper>> getCloseAction() {
        return Optional.ofNullable(closeAction);
    }

    public static UsableItem createShortcutItem(
            Key tag, Supplier<ItemStackWrapper> item, Supplier<Gui> getGui) {
        return UsableItemManager.createItem(
                tag, item, player -> player.open(getGui.get().renderInventory()));
    }

    public InventoryWrapper renderInventory() {
        return new GuiHandler().getInventory();
    }

    public class GuiHandler implements InventoryHandler {

        private InventoryWrapper inventory;

        private final Map<Integer, Map<Vector2i, Widget>> guiWidgets = new HashMap<>();
        private final Map<Integer, Map<Vector2i, Widget>> guiWidgetSlots = new HashMap<>();
        private final Map<Key, Widget> labeledWidgets = new HashMap<>();

        private final Map<UUID, Consumer<ClickContext>> clickActions = new HashMap<>();

        private GuiHandler() {
            cacheWidgets();
            this.inventory = InventoryWrapper.create(rows, initialName, this);
            reloadInventory();
        }

        public Optional<Vector2i> getWidgetPosition(Widget widget) {
            for (int layer = guiWidgets.size() - 1; layer >= 0; layer--) {
                var layerWidgets = guiWidgets.get(layer);
                for (Map.Entry<Vector2i, Widget> widgetEntry : layerWidgets.entrySet()) {
                    if (widgetEntry.getValue().equals(widget)) {
                        return Optional.of(widgetEntry.getKey());
                    }
                }
            }
            return Optional.empty();
        }

        public Optional<Widget> getLabeledWidget(Key key) {
            return Optional.ofNullable(labeledWidgets.get(key));
        }

        public <T extends Widget> Optional<? extends T> getLabeledWidget(
                Class<T> widgetClass, Key key) {
            Optional<? extends Widget> labeledWidget = getLabeledWidget(key);
            if (labeledWidget.isEmpty()) {
                return Optional.empty();
            }

            Widget widget = labeledWidget.get();

            if (widgetClass.isInstance(widget)) {
                T classWidget = (T) widget;
                return Optional.of(classWidget);
            }

            return Optional.empty();
        }

        public void setName(Component name) {
            List<PlayerWrapper> viewers = this.inventory.getViewers();
            this.inventory = InventoryWrapper.create(rows, name, this);
            reloadInventory();
            viewers.forEach(viewer -> viewer.open(this.inventory));
        }

        public Optional<WidgetSlot> getWidgetForPosition(Vector2i vector2i) {
            for (int layer = guiWidgetSlots.size() - 1; layer >= 0; layer--) {
                var layerSlots = guiWidgetSlots.get(layer);
                if (layerSlots.containsKey(vector2i)) {
                    Widget widget = layerSlots.get(vector2i);
                    if (widget != null) {
                        return Optional.of(new WidgetSlot(widget, vector2i));
                    }
                }
            }
            return Optional.empty();
        }

        private void cacheWidgets() {
            var layers = new ArrayList<>(widgets.entrySet());
            layers.sort(Comparator.comparingInt(Map.Entry::getKey));
            layers.forEach(layer -> {
                var layerWidgets = guiWidgets.getOrDefault(layer.getKey(), new HashMap<>());
                var layerWidgetSlots = guiWidgetSlots.getOrDefault(layer, new HashMap<>());
                Map<Vector2i, Widget> addSlots = new HashMap<>();
                layer.getValue()
                        .forEach((position, widget) -> {
                            Vector2i widgetSize = widget.getSize();
                            for (int x = position.x(); x < widgetSize.x() + position.x(); x++) {
                                for (int y = position.y(); y < widgetSize.y() + position.y(); y++) {
                                    if (x < 0
                                            || x >= getSize().x()
                                            || y < 0
                                            || y >= getSize().y()) {
                                        return;
                                    }
                                    if (layerWidgetSlots.containsKey(new Vector2i(x, y))) {
                                        return;
                                    }
                                    addSlots.put(new Vector2i(x, y), widget);
                                }
                            }
                            Widget cacheWidget = widget.clone();
                            cacheWidget.setGuiHandler(this);
                            layerWidgets.put(position, cacheWidget);
                            cacheWidget
                                    .getLabel()
                                    .ifPresent(key -> labeledWidgets.put(key, cacheWidget));
                        });
                layerWidgetSlots.putAll(addSlots);
                guiWidgetSlots.put(layer.getKey(), layerWidgetSlots);
                guiWidgets.put(layer.getKey(), layerWidgets);
            });
        }

        public void reloadInventory() {
            ItemStackWrapper[] items = new ItemStackWrapper[inventory.getSize()];
            guiWidgets.values().forEach(widgets -> widgets.values().forEach(Widget::onReload));
            render(guiWidgets)
                    .forEach((vector2i, itemWidget) -> {
                        itemWidget
                                .getClickAction()
                                .ifPresent(clickAction -> {
                                    clickActions.put(clickAction.id(), clickAction.onClick());
                                });
                        items[vectorToIndex(vector2i)] = setAsGuiItem(itemWidget.getItem().copy());
                    });
            this.inventory.setContents(items);
        }

        public void onClick(final ClickContext context) {
            context.setCancelled(true);
            ItemStackWrapper itemStack = context.currentItem();
            Optional<UUID> actionId = ItemWidget.getActionId(itemStack);
            actionId.map(clickActions::get)
                    .ifPresentOrElse(
                            action -> action.accept(context),
                            () -> {
                                if (!checkIsGuiItem(itemStack)) {
                                    getMiscellaneousClickAction()
                                            .ifPresent(miscellaneousClickAction ->
                                                    miscellaneousClickAction.accept(context));
                                }
                            });
        }

        public void onClose(final PlayerWrapper player) {
            getCloseAction().ifPresent(closeAction -> closeAction.accept(player));
        }

        public Vector2i indexToVector(int index) {
            int width = getSize().x();
            int x = index % width;
            int y = index / width;
            return new Vector2i(x, y);
        }

        public int vectorToIndex(Vector2i vector) {
            int x = vector.x();
            int y = vector.y();
            return y * getSize().x() + x;
        }

        public @NotNull InventoryWrapper getInventory() {
            return this.inventory;
        }
    }
}
