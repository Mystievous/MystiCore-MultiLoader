package com.starseekstudios.mysticore.platform.utils;

import com.starseekstudios.mysticore.platform.Services;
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

    // Getters + Setters

    public ItemStackWrapper itemName(Component name) {
        Services.ITEM_STACK.setItemName(nativeStack, name);
        return this;
    }

    public Component itemName() {
        return Services.ITEM_STACK.getItemName(nativeStack);
    }

    public ItemStackWrapper displayName(Component name) {
        Services.ITEM_STACK.setCustomName(nativeStack, name);
        return this;
    }

    public Component displayName() {
        return Services.ITEM_STACK.getCustomName(nativeStack);
    }

    public ItemStackWrapper lore(List<Component> lore) {
        Services.ITEM_STACK.setLore(nativeStack, lore);
        return this;
    }

    public List<Component> lore() {
        return Services.ITEM_STACK.getLore(nativeStack);
    }

    public ItemStackWrapper lore(Component... lore) {
        Services.ITEM_STACK.setLore(nativeStack, Arrays.asList(lore));
        return this;
    }

    public ItemStackWrapper itemModel(Key key) {
        Services.ITEM_STACK.setItemModel(nativeStack, key);
        return this;
    }

    public String itemModel() {
        return Services.ITEM_STACK.getItemModel(nativeStack);
    }

    public ItemStackWrapper count(int count) {
        Services.ITEM_STACK.setCount(nativeStack, count);
        return this;
    }

    public int count() {
        return Services.ITEM_STACK.getCount(nativeStack);
    }

    public ItemStackWrapper withBoolean(Key key, boolean value) {
        Services.ITEM_STACK.setBooleanTag(nativeStack, key, value);
        return this;
    }

    public boolean getBoolean(Key key) {
        return Services.ITEM_STACK.getBooleanTag(nativeStack, key);
    }

    public ItemStackWrapper withString(Key key, String value) {
        Services.ITEM_STACK.setStringTag(nativeStack, key, value);
        return this;
    }

    public String getString(Key key) {
        return Services.ITEM_STACK.getStringTag(nativeStack, key);
    }

    public ItemStackWrapper withInt(Key key, int value) {
        Services.ITEM_STACK.setIntTag(nativeStack, key, value);
        return this;
    }

    public int getInt(Key key) {
        return Services.ITEM_STACK.getIntTag(nativeStack, key);
    }

    public ItemStackWrapper glowing(boolean glowing) {
        Services.ITEM_STACK.setGlowing(nativeStack, glowing);
        return this;
    }

    public boolean hasTag(Key key) {
        return Services.ITEM_STACK.hasTag(nativeStack, key);
    }

    public ItemStackWrapper hideTooltip(boolean hide) {
        Services.ITEM_STACK.setHideTooltip(nativeStack, hide);
        return this;
    }

    public boolean hideTooltip() {
        return Services.ITEM_STACK.getHideTooltip(nativeStack);
    }

    public ItemStackWrapper hideExtraTooltips() {

    }

    public ItemStackWrapper maxStackSize(int stackSize) {
        Services.ITEM_STACK.setMaxStackSize(nativeStack, stackSize);
        return this;
    }

    public void setPlayerProfile(PlayerWrapper playerWrapper) {
        Services.ITEM_STACK.setPlayerProfile(nativeStack, playerWrapper);
    }

    Optional<UUID> getPlayerID() {
        return Services.ITEM_STACK.getPlayerID(nativeStack);
    }

    // Native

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
