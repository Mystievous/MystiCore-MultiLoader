package com.starseekstudios.mysticore.platform.services;

import net.kyori.adventure.text.Component;

import java.util.List;

public interface IItemStackService {

    // Creation
    Object create(String itemId, int count);

    // Display
    Component displayName(Object stack);
    void setDisplayName(Object stack, Component name);
    List<Component> lore(Object stack);
    void setLore(Object stack, List<Component> lore);

    // Count
    int count(Object stack);
    void setCount(Object stack, int count);

    // Custom data
    void setBooleanTag(Object stack, String key, boolean value);
    boolean getBooleanTag(Object stack, String key);
    boolean hasTag(Object stack, String key);
    void setStringTag(Object stack, String key, String value);
    String getStringTag(Object stack, String key);
    void setIntTag(Object stack, String key, int value);
    int getIntTag(Object stack, String key);

    // Visual
    void setGlowing(Object stack, boolean glowing);
    void setHideTooltip(Object stack, boolean hide);

    // Type
    boolean isType(Object stack, String itemId);
    String itemType(Object stack);
}
