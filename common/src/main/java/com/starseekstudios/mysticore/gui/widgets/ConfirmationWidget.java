package com.starseekstudios.mysticore.gui.widgets;

import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.platform.services.inventory.ClickContext;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.text.TextUtil;

import org.joml.Vector2i;

import java.util.Optional;
import java.util.function.Consumer;

public class ConfirmationWidget extends FrameWidget {

    private Consumer<ClickContext> confirmClick;
    private Consumer<ClickContext> denyClick;

    public ConfirmationWidget(Vector2i size) {
        super(size);

        int buttonWidth = Math.floorDiv(size.x(), 2);
        int buttonHeight = size.y();
        Vector2i buttonSize = new Vector2i(buttonWidth, buttonHeight);

        int denyButtonX = Math.ceilDiv(size.x(), 2);

        fillBackground(-1);

        ItemStackWrapper confirmItem = Icons.confirmPart(TextUtil.formatText("Confirm"));
        ButtonWidget confirmButton = new ButtonWidget(buttonSize, confirmItem);
        confirmButton.setClickAction(
                context -> getConfirmClick().ifPresent(consumer -> consumer.accept(context)));
        putWidget(new Vector2i(0, 0), confirmButton);

        ItemStackWrapper denyItem = Icons.denyPart(TextUtil.errorMessage("Deny"));
        ButtonWidget denyButton = new ButtonWidget(buttonSize, denyItem);
        denyButton.setClickAction(
                context -> getDenyClick().ifPresent(consumer -> consumer.accept(context)));
        putWidget(new Vector2i(denyButtonX, 0), denyButton);
    }

    public void setConfirmClick(Consumer<ClickContext> confirmClick) {
        this.confirmClick = confirmClick;
    }

    public Optional<Consumer<ClickContext>> getConfirmClick() {
        return Optional.ofNullable(confirmClick);
    }

    public void setDenyClick(Consumer<ClickContext> denyClick) {
        this.denyClick = denyClick;
    }

    public Optional<Consumer<ClickContext>> getDenyClick() {
        return Optional.ofNullable(denyClick);
    }
}
