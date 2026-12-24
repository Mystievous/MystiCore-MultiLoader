package com.starseekstudios.mysticore.platform.util;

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

    /** Creates an item with all default components removed, including name, model, and stack size. */
    public static ItemStackWrapper createBlank(Key itemId) throws IllegalArgumentException {
        return create(itemId).clearDefaults();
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

    public ItemStackWrapper remove(Key type) throws IllegalArgumentException {
        Services.ITEM_STACK.removeData(nativeStack, type);
        return this;
    }

    /**
     * Set a data component directly from SNBT.
     *
     * <p>This is useful if it is not directly supported yet by MystiCore.
     */
    public ItemStackWrapper set(Key type, String snbt) throws IllegalArgumentException {
        Services.ITEM_STACK.setData(nativeStack, type, snbt);
        return this;
    }

    /** Removes all default components, including name, model, and stack size. */
    public ItemStackWrapper clearDefaults() {
        Services.ITEM_STACK.clearDefaults(nativeStack);
        return this;
    }

    public ItemStackWrapper hide(ItemDataType<?> type) {
        Services.ITEM_STACK.hideData(nativeStack, type);
        return this;
    }

    // -- Convenience methods --

    public ItemStackWrapper setItemName(Component name) {
        return set(ItemDataType.ITEM_NAME, name);
    }

    public Component getItemName() {
        return get(ItemDataType.ITEM_NAME).orElse(Component.empty());
    }

    public ItemStackWrapper setDisplayName(Component name) {
        return set(ItemDataType.CUSTOM_NAME, name);
    }

    public Optional<Component> getDisplayName() {
        return get(ItemDataType.CUSTOM_NAME);
    }

    public ItemStackWrapper setLore(List<Component> lore) {
        return set(ItemDataType.LORE, lore);
    }

    public ItemStackWrapper setLore(Component... lore) {
        return set(ItemDataType.LORE, Arrays.asList(lore));
    }

    public List<Component> getLore() {
        return get(ItemDataType.LORE).orElse(List.of());
    }

    public ItemStackWrapper setItemModel(Key key) {
        return set(ItemDataType.ITEM_MODEL, key);
    }

    public Optional<Key> getItemModel() {
        return get(ItemDataType.ITEM_MODEL);
    }

    public ItemStackWrapper setCount(int count) {
        Services.ITEM_STACK.setCount(nativeStack, count);
        return this;
    }

    public int getCount() {
        return Services.ITEM_STACK.getCount(nativeStack);
    }

    public ItemStackWrapper setMaxStackSize(int stackSize) {
        return set(ItemDataType.MAX_STACK_SIZE, stackSize);
    }

    public int getMaxStackSize() {
        return get(ItemDataType.MAX_STACK_SIZE, 1);
    }

    public ItemStackWrapper setGlowing(boolean glowing) {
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

    // -- Custom data tags --

    public ItemStackWrapper setBoolean(Key key, boolean value) {
        Services.ITEM_STACK.setBooleanTag(nativeStack, key, value);
        return this;
    }

    public Optional<Boolean> getBoolean(Key key) {
        return Services.ITEM_STACK.getBooleanTag(nativeStack, key);
    }

    public ItemStackWrapper setString(Key key, String value) {
        Services.ITEM_STACK.setStringTag(nativeStack, key, value);
        return this;
    }

    public Optional<String> getString(Key key) {
        return Services.ITEM_STACK.getStringTag(nativeStack, key);
    }

    public ItemStackWrapper setInt(Key key, int value) {
        Services.ITEM_STACK.setIntTag(nativeStack, key, value);
        return this;
    }

    public Optional<Integer> getInt(Key key) {
        return Services.ITEM_STACK.getIntTag(nativeStack, key);
    }

    public ItemStackWrapper setUUID(Key key, UUID value) {
        Services.ITEM_STACK.setStringTag(nativeStack, key, value.toString());
        return this;
    }

    public Optional<UUID> getUUID(Key key) {
        return Services.ITEM_STACK.getStringTag(nativeStack, key).map(UUID::fromString);
    }

    public ItemStackWrapper setKey(Key key, Key value) {
        Services.ITEM_STACK.setStringTag(nativeStack, key, value.toString());
        return this;
    }

    public Optional<Key> getKey(Key key) {
        return Services.ITEM_STACK.getStringTag(nativeStack, key).map(Key::key);
    }

    public boolean hasTag(Key key) {
        return Services.ITEM_STACK.hasTag(nativeStack, key);
    }

    // -- Skull --

    public ItemStackWrapper setPlayerProfile(PlayerWrapper playerWrapper) {
        Services.ITEM_STACK.setPlayerProfile(nativeStack, playerWrapper);
        return this;
    }

    Optional<UUID> getPlayerID() {
        return Services.ITEM_STACK.getPlayerID(nativeStack);
    }

    // -- Native --

    public boolean isType(Key itemId) {
        return Services.ITEM_STACK.isType(nativeStack, itemId.toString());
    }

    public Key itemType() {
        return Key.key(Services.ITEM_STACK.itemType(nativeStack));
    }

    public ItemStackWrapper copy() {
        return new ItemStackWrapper(Services.ITEM_STACK.copy(nativeStack));
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeStack;
    }
}
