package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IItemStackHelper;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Objects;

public class PaperItemStackHelper implements IItemStackHelper {

    private static NamespacedKey keyToNamespacedKey(Key key) {
        return new NamespacedKey(key.namespace(), key.value());
    }

    @Override
    public Object create(Key itemId, int count) {
        Material material = Material.matchMaterial(itemId.asString());
        if (material == null || !material.isItem()) {
            throw new IllegalArgumentException(itemId + " is not a valid item type.");
        }
        return new ItemStack(material, count);
    }

    @Override
    public Component itemName(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getItemMeta().itemName();
    }

    @Override
    public void setItemName(Object stack, Component name) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.itemName(name));
    }

    @Override
    public Component displayName(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return Component.empty();
        Component name = meta.displayName();
        return name != null ? name : Component.empty();
    }

    @Override
    public void setDisplayName(Object stack, Component name) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.displayName(name);
        itemStack.setItemMeta(meta);
    }

    @Override
    public List<Component> lore(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return List.of();
        List<Component> lore = meta.lore();
        return lore != null ? lore : List.of();
    }

    @Override
    public void setLore(Object stack, List<Component> lore) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.lore(lore);
        itemStack.setItemMeta(meta);
    }

    @Override
    public String itemModel(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return Objects.requireNonNull(itemStack.getItemMeta().getItemModel()).toString();
    }

    @Override
    public void setItemModel(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.setItemModel(keyToNamespacedKey(key)));
    }

    @Override
    public int count(Object stack) {
        return ((ItemStack) stack).getAmount();
    }

    @Override
    public void setCount(Object stack, int count) {
        ((ItemStack) stack).setAmount(count);
    }

    @Override
    public void setBooleanTag(Object stack, Key key, boolean value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.getPersistentDataContainer().set(keyToNamespacedKey(key), PersistentDataType.BOOLEAN, value));
    }

    @Override
    public boolean getBooleanTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        Boolean value = itemStack.getItemMeta().getPersistentDataContainer().get(keyToNamespacedKey(key), PersistentDataType.BOOLEAN);
        return value != null && value;
    }

    @Override
    public boolean hasTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getItemMeta().getPersistentDataContainer().has(keyToNamespacedKey(key));
    }

    @Override
    public void setStringTag(Object stack, Key key, String value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.getPersistentDataContainer().set(keyToNamespacedKey(key), PersistentDataType.STRING, value));
    }

    @Override
    public String getStringTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        String value = itemStack.getItemMeta().getPersistentDataContainer().get(keyToNamespacedKey(key), PersistentDataType.STRING);
        return value != null ? value : "";
    }

    @Override
    public void setIntTag(Object stack, Key key, int value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.getPersistentDataContainer().set(keyToNamespacedKey(key), PersistentDataType.INTEGER, value));
    }

    @Override
    public int getIntTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        Integer value = itemStack.getItemMeta().getPersistentDataContainer().get(keyToNamespacedKey(key), PersistentDataType.INTEGER);
        return value != null ? value : 0;
    }

    @Override
    public void setGlowing(Object stack, boolean glowing) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.setEnchantmentGlintOverride(glowing));
    }

    @Override
    public void setHideTooltip(Object stack, boolean hide) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.setHideTooltip(hide));
    }

    @Override
    public boolean isType(Object stack, String itemId) {
        return itemType(stack).equals(itemId);
    }

    @Override
    public String itemType(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getType().getKey().toString();
    }

    @Override
    public Object copy(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.clone();
    }
}
