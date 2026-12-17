package com.starseekstudios.mysticore.gui.widgets;

import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;

import org.joml.Vector2i;

import java.util.Optional;
import java.util.function.Consumer;

public class ButtonWidget extends FrameWidget {

    private Consumer<ClickContext> clickAction;

    public ButtonWidget(Vector2i size, ItemStackWrapper item) {
        super(size);

        ItemWidget itemWidget = new ItemWidget(item);
        itemWidget.setClickAction(
                context -> getClickAction().ifPresent(consumer -> consumer.accept(context)));
        ListWidget itemList = ListWidget.filled(getSize(), itemWidget);
        putWidget(new Vector2i(0, 0), itemList);
    }

    public void setClickAction(Consumer<ClickContext> onClick) {
        clickAction = onClick;
    }

    public Optional<Consumer<ClickContext>> getClickAction() {
        return Optional.ofNullable(clickAction);
    }
}
