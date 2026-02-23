package com.starseekstudios.mysticore.platform.services;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.List;

public interface IItemStackHelper {

    // Creation
    Object create(Key itemId, int count) throws IllegalArgumentException;

    // Display
    Component itemName(Object stack);

    void setItemName(Object stack, Component name);

    Component displayName(Object stack);

    void setDisplayName(Object stack, Component name);

    List<Component> lore(Object stack);

    void setLore(Object stack, List<Component> lore);

    String itemModel(Object stack);

    void setItemModel(Object stack, Key key);

    // Count
    int count(Object stack);

    void setCount(Object stack, int count);

    // Custom data
    void setBooleanTag(Object stack, Key key, boolean value);

    boolean getBooleanTag(Object stack, Key key);

    boolean hasTag(Object stack, Key key);

    void setStringTag(Object stack, Key key, String value);

    String getStringTag(Object stack, Key key);

    void setIntTag(Object stack, Key key, int value);

    int getIntTag(Object stack, Key key);

    // Visual
    void setGlowing(Object stack, boolean glowing);

    void setHideTooltip(Object stack, boolean hide);

    // Type
    boolean isType(Object stack, String itemId);

    String itemType(Object stack);

    Object copy(Object stack);

}
