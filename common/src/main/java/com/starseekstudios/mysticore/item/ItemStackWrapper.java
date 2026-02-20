package com.starseekstudios.mysticore.item;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.IItemStackService;
import net.kyori.adventure.text.Component;

import java.util.Arrays;
import java.util.List;

public class ItemStackWrapper {

    private static final IItemStackService SERVICE = Services.load(IItemStackService.class);
    private final Object nativeStack;

    private ItemStackWrapper(Object nativeStack) {
        this.nativeStack = nativeStack;
    }

    public static ItemStackWrapper create(String itemId) {
        return new ItemStackWrapper(SERVICE.create(itemId, 1));
    }

    public static ItemStackWrapper create(String itemId, int count) {
        return new ItemStackWrapper(SERVICE.create(itemId, count));
    }

    public static ItemStackWrapper of(Object nativeStack) {
        return new ItemStackWrapper(nativeStack);
    }

    // Fluent setters

    public ItemStackWrapper displayName(Component name) {
        SERVICE.setDisplayName(nativeStack, name);
        return this;
    }

    public ItemStackWrapper lore(List<Component> lore) {
        SERVICE.setLore(nativeStack, lore);
        return this;
    }

    public ItemStackWrapper lore(Component... lore) {
        SERVICE.setLore(nativeStack, Arrays.asList(lore));
        return this;
    }

    public ItemStackWrapper count(int count) {
        SERVICE.setCount(nativeStack, count);
        return this;
    }

    public ItemStackWrapper withBoolean(String key, boolean value) {
        SERVICE.setBooleanTag(nativeStack, key, value);
        return this;
    }

    public ItemStackWrapper withString(String key, String value) {
        SERVICE.setStringTag(nativeStack, key, value);
        return this;
    }

    public ItemStackWrapper withInt(String key, int value) {
        SERVICE.setIntTag(nativeStack, key, value);
        return this;
    }

    public ItemStackWrapper glowing(boolean glowing) {
        SERVICE.setGlowing(nativeStack, glowing);
        return this;
    }

    public ItemStackWrapper hideTooltip(boolean hide) {
        SERVICE.setHideTooltip(nativeStack, hide);
        return this;
    }

    // Getters

    public Component displayName() {
        return SERVICE.displayName(nativeStack);
    }

    public List<Component> lore() {
        return SERVICE.lore(nativeStack);
    }

    public int count() {
        return SERVICE.count(nativeStack);
    }

    public boolean getBoolean(String key) {
        return SERVICE.getBooleanTag(nativeStack, key);
    }

    public String getString(String key) {
        return SERVICE.getStringTag(nativeStack, key);
    }

    public int getInt(String key) {
        return SERVICE.getIntTag(nativeStack, key);
    }

    public boolean hasTag(String key) {
        return SERVICE.hasTag(nativeStack, key);
    }

    public boolean isType(String itemId) {
        return SERVICE.isType(nativeStack, itemId);
    }

    public String itemType() {
        return SERVICE.itemType(nativeStack);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeStack;
    }
}
