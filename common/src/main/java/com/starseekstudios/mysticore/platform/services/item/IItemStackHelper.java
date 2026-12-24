package com.starseekstudios.mysticore.platform.services.item;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.kyori.adventure.key.Key;

import java.util.Optional;
import java.util.UUID;

public interface IItemStackHelper {

    // Creation
    Object create(Key itemId, int count) throws IllegalArgumentException;

    // Generic data component API
    <T> Optional<T> getData(Object stack, ItemDataType<T> type);

    default <T> T getData(Object stack, ItemDataType<T> type, T defaultValue) {
        return getData(stack, type).orElse(defaultValue);
    }

    <T> void setData(Object stack, ItemDataType<T> type, T value);

    void removeData(Object stack, ItemDataType<?> type);

    void removeData(Object stack, Key type);

    /**
     * Sets a data component to the given SNBT value, as written in a command like {@code /give item[key=value]}.
     *
     * @throws IllegalArgumentException if the type is unknown or the SNBT does not parse correctly for the component.
     */
    void setData(Object stack, Key type, String snbt) throws IllegalArgumentException;

    void clearDefaults(Object stack);

    void hideData(Object stack, ItemDataType<?> type);

    void hideTooltip(Object stack);

    // Count
    int getCount(Object stack);

    void setCount(Object stack, int count);

    // Custom data
    void setBooleanTag(Object stack, Key key, boolean value);

    Optional<Boolean> getBooleanTag(Object stack, Key key);

    boolean hasTag(Object stack, Key key);

    void setStringTag(Object stack, Key key, String value);

    Optional<String> getStringTag(Object stack, Key key);

    void setIntTag(Object stack, Key key, int value);

    Optional<Integer> getIntTag(Object stack, Key key);

    // Skull
    void setPlayerProfile(Object stack, PlayerWrapper playerWrapper);

    Optional<UUID> getPlayerID(Object stack);

    // Type
    boolean isType(Object stack, String itemId);

    String itemType(Object stack);

    Object copy(Object stack);
}
