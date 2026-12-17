package com.starseekstudios.mysticore.platform.util;

import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

public interface IPlayerIdentity {

    UUID getUUID();

    Component getName();

    default String getNameString() {
        Component name = getName();
        if (name instanceof TextComponent textComponent) {
            return textComponent.content();
        }
        return name.toString();
    }
}
