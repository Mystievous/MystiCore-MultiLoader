package com.starseekstudios.mysticore.gui.widgets;

import com.starseekstudios.mysticore.gui.Gui;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.services.item.ItemDataType;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.text.Palette;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public class ListNavigationWidget extends ItemWidget {

    public static ListNavigationWidget previousPageWidget(Key listWidgetKey) {
        ItemStackWrapper item = Icons.leftArrow(Component.text("Previous Page"), Palette.DISABLED);
        Consumer<ClickContext> onClick = getOnClick(ListWidget::goToPreviousPage, listWidgetKey);
        ListNavigationWidget widget = new ListNavigationWidget(item, listWidgetKey, true);
        widget.setClickAction(onClick);
        return widget;
    }

    public static ListNavigationWidget nextPageWidget(Key listWidgetKey) {
        ItemStackWrapper itemStack =
                Icons.rightArrow(Component.text("Next Page"), Palette.DISABLED);
        Consumer<ClickContext> onClick = getOnClick(ListWidget::goToNextPage, listWidgetKey);
        ListNavigationWidget widget = new ListNavigationWidget(itemStack, listWidgetKey, false);
        widget.setClickAction(onClick);
        return widget;
    }

    private boolean isPrevious;

    private ListNavigationWidget(
            ItemStackWrapper itemStack, Key listWidgetKey, boolean isPrevious) {
        super(itemStack);
        this.isPrevious = isPrevious;
        addReloadCallback(widget -> {
            if (!(widget instanceof ItemWidget itemWidget)) {
                return;
            }
            itemWidget
                    .getGuiHandler()
                    .flatMap(g -> g.getLabeledWidget(listWidgetKey))
                    .filter(ListWidget.class::isInstance)
                    .map(ListWidget.class::cast)
                    .ifPresent(listWidget -> {
                        boolean enabled = isEnabled(listWidget);
                        itemWidget.modifyItem(modItem ->
                                modItem.set(
                                        ItemDataType.DYED_COLOR,
                                        enabled ? Palette.PRIMARY : Palette.DISABLED));
                    });
        });
    }

    private boolean isEnabled(ListWidget listWidget) {
        return (isPrevious && listWidget.hasPreviousPage())
                || (!isPrevious && listWidget.hasNextPage());
    }

    @NotNull
    private static Consumer<ClickContext> getOnClick(
            Function<ListWidget, Boolean> onListClick, Key listWidgetKey) {
        return event -> {
            if (event.getInventoryHandler() instanceof Gui.GuiHandler guiHandler) {
                guiHandler
                        .getLabeledWidget(listWidgetKey)
                        .ifPresent(widget -> {
                            if (widget instanceof ListWidget listWidget) {
                                if (onListClick.apply(listWidget)) {
                                    listWidget.reloadInventory();
                                }
                            }
                        });
            }
        };
    }

    @Override
    public ListNavigationWidget clone() {
        ListNavigationWidget widget = (ListNavigationWidget) super.clone();

        widget.isPrevious = this.isPrevious;

        return widget;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ListNavigationWidget widget = (ListNavigationWidget) o;
        return isPrevious == widget.isPrevious;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isPrevious);
    }
}
