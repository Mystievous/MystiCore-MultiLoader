package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IItemStackHelper;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Objects;

public class PaperItemStackHelper implements IItemStackHelper {

    private NamespacedKey key(String name) {
        return new NamespacedKey(Constants.MOD_ID, name);
    }

    @Override
    public Object create(String itemId, int count) {
        Material material = Material.matchMaterial(itemId);
        if (material == null) material = Material.AIR;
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
    public void setItemModel(Object stack, String key) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.setItemModel(NamespacedKey.fromString(key)));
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
    public void setBooleanTag(Object stack, String key, boolean value) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.BOOLEAN, value);
        itemStack.setItemMeta(meta);
    }

    @Override
    public boolean getBooleanTag(Object stack, String key) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return false;
        Boolean value = meta.getPersistentDataContainer().get(key(key), PersistentDataType.BOOLEAN);
        return value != null && value;
    }

    @Override
    public boolean hasTag(Object stack, String key) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(key(key));
    }

    @Override
    public void setStringTag(Object stack, String key, String value) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.STRING, value);
        itemStack.setItemMeta(meta);
    }

    @Override
    public String getStringTag(Object stack, String key) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return "";
        String value = meta.getPersistentDataContainer().get(key(key), PersistentDataType.STRING);
        return value != null ? value : "";
    }

    @Override
    public void setIntTag(Object stack, String key, int value) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.INTEGER, value);
        itemStack.setItemMeta(meta);
    }

    @Override
    public int getIntTag(Object stack, String key) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return 0;
        Integer value = meta.getPersistentDataContainer().get(key(key), PersistentDataType.INTEGER);
        return value != null ? value : 0;
    }

    @Override
    public void setGlowing(Object stack, boolean glowing) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.setEnchantmentGlintOverride(glowing);
        itemStack.setItemMeta(meta);
    }

    @Override
    public void setHideTooltip(Object stack, boolean hide) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;
        meta.setHideTooltip(hide);
        itemStack.setItemMeta(meta);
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
}
