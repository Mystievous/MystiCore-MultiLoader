package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IItemStackHelper {

    // Creation
    Object create(Key itemId, int count) throws IllegalArgumentException;

    // Display
    Component getItemName(Object stack);

    void setItemName(Object stack, Component name);

    Optional<Component> getCustomName(Object stack);

    void setCustomName(Object stack, Component name);

    List<Component> getLore(Object stack);

    void setLore(Object stack, List<Component> lore);

    Optional<Key> getItemModel(Object stack);

    void setItemModel(Object stack, Key key);

    // Count
    int getCount(Object stack);

    void setCount(Object stack, int count);

    int getMaxStackSize(Object stack);

    void setMaxStackSize(Object stack, int stackSize);

    // Custom data
    void setBooleanTag(Object stack, Key key, boolean value);

    boolean getBooleanTag(Object stack, Key key);

    boolean hasTag(Object stack, Key key);

    void setStringTag(Object stack, Key key, String value);

    Optional<String> getStringTag(Object stack, Key key);

    void setIntTag(Object stack, Key key, int value);

    int getIntTag(Object stack, Key key);

    // Visual
    void setGlowing(Object stack, boolean glowing);

    boolean getGlowing(Object stack);

    void setHideTooltip(Object stack, boolean hide);

    boolean getHideTooltip(Object stack);

    void hideExtraTooltip(Object stack);

    // Skull

    void setPlayerProfile(Object stack, PlayerWrapper playerWrapper);

    Optional<UUID> getPlayerID(Object stack);

    // Type
    boolean isType(Object stack, String itemId);

    String itemType(Object stack);

    Object copy(Object stack);

}
