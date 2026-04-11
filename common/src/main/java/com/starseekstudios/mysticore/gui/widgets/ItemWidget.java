package com.starseekstudios.mysticore.gui.widgets;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public class ItemWidget extends Widget {

    // -- Helpers --

    public record ClickAction(UUID id, Consumer<ClickContext> onClick) {
    }

    public static final Key ACTION_KEY = Key.key(Constants.MOD_ID, "gui-action-id");

    public static void setActionId(ItemStackWrapper item, UUID id) {
        item.setUUID(ACTION_KEY, id);
    }

    public static Optional<UUID> getActionId(ItemStackWrapper item) {
        if (item == null) {
            return Optional.empty();
        }
        return item.getUUID(ACTION_KEY);
    }

    // -- Implementation --

    private ItemStackWrapper item;

    @Nullable
    private ClickAction clickAction;

    public ItemWidget(ItemStackWrapper item) {
        this.item = item;
    }

    public void refreshItemAction() {
        if (clickAction != null && item != null) {
            setActionId(item, clickAction.id());
        }
    }

    public ItemWidget setClickAction(Consumer<ClickContext> onClick) {
        this.clickAction = new ClickAction(UUID.randomUUID(), onClick);
        refreshItemAction();
        return this;
    }

    public Optional<ClickAction> getClickAction() {
        return Optional.ofNullable(clickAction);
    }

    public ItemStackWrapper getItem() {
        return item;
    }

    public ItemWidget setItem(ItemStackWrapper item) {
        this.item = item;
        refreshItemAction();
        return this;
    }

    public ItemWidget modifyItem(Consumer<ItemStackWrapper> consumer) {
        consumer.accept(item);
        return this;
    }

    @Override
    public Map<Vector2i, ItemWidget> render() {
        Map<Vector2i, ItemWidget> output = new HashMap<>();
        output.put(new Vector2i(), this);
        return output;
    }

    @Override
    public ItemWidget clone() {
        ItemWidget widget = (ItemWidget) super.clone();

        widget.item = this.item.copy();
        widget.clickAction = this.clickAction;

        return widget;
    }

}
