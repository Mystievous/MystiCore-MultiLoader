package com.starseekstudios.mysticore.platform.utils;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.item.ItemDataType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ItemStackWrapper {

    private final Object nativeStack;

    protected ItemStackWrapper(Object nativeStack) {
        this.nativeStack = nativeStack;
    }

    public static ItemStackWrapper create(Key itemId, int count) throws IllegalArgumentException {
        return new ItemStackWrapper(Services.ITEM_STACK.create(itemId, count));
    }

    public static ItemStackWrapper create(Key itemId) throws IllegalArgumentException {
        return new ItemStackWrapper(Services.ITEM_STACK.create(itemId, 1));
    }

    public static ItemStackWrapper of(Object nativeStack) {
        return new ItemStackWrapper(nativeStack);
    }

    // -- Generic data component API --

    public <T> Optional<T> get(ItemDataType<T> type) {
        return Services.ITEM_STACK.getData(nativeStack, type);
    }

    public <T> T get(ItemDataType<T> type, T defaultValue) {
        return Services.ITEM_STACK.getData(nativeStack, type, defaultValue);
    }

    public <T> ItemStackWrapper set(ItemDataType<T> type, T value) {
        Services.ITEM_STACK.setData(nativeStack, type, value);
        return this;
    }

    public ItemStackWrapper remove(ItemDataType<?> type) {
        Services.ITEM_STACK.removeData(nativeStack, type);
        return this;
    }

    public ItemStackWrapper hide(ItemDataType<?> type) {
        Services.ITEM_STACK.hideData(nativeStack, type);
        return this;
    }

    // -- Convenience methods --

    public ItemStackWrapper itemName(Component name) {
        return set(ItemDataType.ITEM_NAME, name);
    }

    public Component itemName() {
        return get(ItemDataType.ITEM_NAME).orElse(Component.empty());
    }

    public ItemStackWrapper displayName(Component name) {
        return set(ItemDataType.CUSTOM_NAME, name);
    }

    public Optional<Component> displayName() {
        return get(ItemDataType.CUSTOM_NAME);
    }

    public ItemStackWrapper lore(List<Component> lore) {
        return set(ItemDataType.LORE, lore);
    }

    public List<Component> lore() {
        return get(ItemDataType.LORE).orElse(List.of());
    }

    public ItemStackWrapper lore(Component... lore) {
        return set(ItemDataType.LORE, Arrays.asList(lore));
    }

    public ItemStackWrapper itemModel(Key key) {
        return set(ItemDataType.ITEM_MODEL, key);
    }

    public Optional<Key> itemModel() {
        return get(ItemDataType.ITEM_MODEL);
    }

    public ItemStackWrapper count(int count) {
        Services.ITEM_STACK.setCount(nativeStack, count);
        return this;
    }

    public int count() {
        return Services.ITEM_STACK.getCount(nativeStack);
    }

    public ItemStackWrapper maxStackSize(int stackSize) {
        return set(ItemDataType.MAX_STACK_SIZE, stackSize);
    }

    public int maxStackSize() {
        return get(ItemDataType.MAX_STACK_SIZE, 64);
    }

    public ItemStackWrapper glowing(boolean glowing) {
        if (glowing) {
            return set(ItemDataType.ENCHANTMENT_GLINT_OVERRIDE, true);
        } else {
            return remove(ItemDataType.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }

    public ItemStackWrapper hideTooltip() {
        Services.ITEM_STACK.hideTooltip(nativeStack);
        return this;
    }

    public ItemStackWrapper hideExtraTooltips() {
        hide(ItemDataType.ATTRIBUTE_MODIFIERS);
        hide(ItemDataType.DYED_COLOR);
        hide(ItemDataType.ENCHANTMENTS);
        hide(ItemDataType.TRIM);
        hide(ItemDataType.CAN_BREAK);
        hide(ItemDataType.CAN_PLACE_ON);
        hide(ItemDataType.STORED_ENCHANTMENTS);
        hide(ItemDataType.UNBREAKABLE);
        return this;
    }

    // -- Custom data tags --

    public ItemStackWrapper withBoolean(Key key, boolean value) {
        Services.ITEM_STACK.setBooleanTag(nativeStack, key, value);
        return this;
    }

    public Optional<Boolean> getBoolean(Key key) {
        return Services.ITEM_STACK.getBooleanTag(nativeStack, key);
    }

    public ItemStackWrapper withString(Key key, String value) {
        Services.ITEM_STACK.setStringTag(nativeStack, key, value);
        return this;
    }

    public Optional<String> getString(Key key) {
        return Services.ITEM_STACK.getStringTag(nativeStack, key);
    }

    public ItemStackWrapper withInt(Key key, int value) {
        Services.ITEM_STACK.setIntTag(nativeStack, key, value);
        return this;
    }

    public Optional<Integer> getInt(Key key) {
        return Services.ITEM_STACK.getIntTag(nativeStack, key);
    }

    public boolean hasTag(Key key) {
        return Services.ITEM_STACK.hasTag(nativeStack, key);
    }

    // -- Skull --

    public void setPlayerProfile(PlayerWrapper playerWrapper) {
        Services.ITEM_STACK.setPlayerProfile(nativeStack, playerWrapper);
    }

    Optional<UUID> getPlayerID() {
        return Services.ITEM_STACK.getPlayerID(nativeStack);
    }

    // -- Native --

    public boolean isType(String itemId) {
        return Services.ITEM_STACK.isType(nativeStack, itemId);
    }

    public String itemType() {
        return Services.ITEM_STACK.itemType(nativeStack);
    }

    public ItemStackWrapper copy() {
        return new ItemStackWrapper(Services.ITEM_STACK.copy(nativeStack));
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeStack;
    }
}
