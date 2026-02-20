package com.starseekstudios.mysticore.item;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.IItemStackHelper;
import net.kyori.adventure.text.Component;

import java.util.Arrays;
import java.util.List;

public class ItemStackWrapper {

    private final Object nativeStack;

    private ItemStackWrapper(Object nativeStack) {
        this.nativeStack = nativeStack;
    }

    public static ItemStackWrapper create(String itemId) {
        return new ItemStackWrapper(Services.ITEM_STACK.create(itemId, 1));
    }

    public static ItemStackWrapper create(String itemId, int count) {
        return new ItemStackWrapper(Services.ITEM_STACK.create(itemId, count));
    }

    public static ItemStackWrapper of(Object nativeStack) {
        return new ItemStackWrapper(nativeStack);
    }

    // Fluent setters

    public ItemStackWrapper itemName(Component name) {
        Services.ITEM_STACK.setItemName(nativeStack, name);
        return this;
    }

    public ItemStackWrapper displayName(Component name) {
        Services.ITEM_STACK.setDisplayName(nativeStack, name);
        return this;
    }

    public ItemStackWrapper lore(List<Component> lore) {
        Services.ITEM_STACK.setLore(nativeStack, lore);
        return this;
    }

    public ItemStackWrapper lore(Component... lore) {
        Services.ITEM_STACK.setLore(nativeStack, Arrays.asList(lore));
        return this;
    }

    public ItemStackWrapper itemModel(String key) {
        Services.ITEM_STACK.setItemModel(nativeStack, key);
        return this;
    }

    public ItemStackWrapper count(int count) {
        Services.ITEM_STACK.setCount(nativeStack, count);
        return this;
    }

    public ItemStackWrapper withBoolean(String key, boolean value) {
        Services.ITEM_STACK.setBooleanTag(nativeStack, key, value);
        return this;
    }

    public ItemStackWrapper withString(String key, String value) {
        Services.ITEM_STACK.setStringTag(nativeStack, key, value);
        return this;
    }

    public ItemStackWrapper withInt(String key, int value) {
        Services.ITEM_STACK.setIntTag(nativeStack, key, value);
        return this;
    }

    public ItemStackWrapper glowing(boolean glowing) {
        Services.ITEM_STACK.setGlowing(nativeStack, glowing);
        return this;
    }

    public ItemStackWrapper hideTooltip(boolean hide) {
        Services.ITEM_STACK.setHideTooltip(nativeStack, hide);
        return this;
    }

    // Getters

    public Component itemName() {
        return Services.ITEM_STACK.itemName(nativeStack);
    }

    public Component displayName() {
        return Services.ITEM_STACK.displayName(nativeStack);
    }

    public List<Component> lore() {
        return Services.ITEM_STACK.lore(nativeStack);
    }

    public String itemModel() {
        return Services.ITEM_STACK.itemModel(nativeStack);
    }

    public int count() {
        return Services.ITEM_STACK.count(nativeStack);
    }

    public boolean getBoolean(String key) {
        return Services.ITEM_STACK.getBooleanTag(nativeStack, key);
    }

    public String getString(String key) {
        return Services.ITEM_STACK.getStringTag(nativeStack, key);
    }

    public int getInt(String key) {
        return Services.ITEM_STACK.getIntTag(nativeStack, key);
    }

    public boolean hasTag(String key) {
        return Services.ITEM_STACK.hasTag(nativeStack, key);
    }

    public boolean isType(String itemId) {
        return Services.ITEM_STACK.isType(nativeStack, itemId);
    }

    public String itemType() {
        return Services.ITEM_STACK.itemType(nativeStack);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeStack;
    }
}
