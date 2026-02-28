package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IItemStackHelper;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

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
    public Component getItemName(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getData(DataComponentTypes.ITEM_NAME);
    }

    @Override
    public void setItemName(Object stack, Component name) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.setData(DataComponentTypes.ITEM_NAME, name);
    }

    @Override
    public Optional<Component> getCustomName(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return Optional.ofNullable(itemStack.getData(DataComponentTypes.CUSTOM_NAME));
    }

    @Override
    public void setCustomName(Object stack, Component name) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.setData(DataComponentTypes.CUSTOM_NAME, name);
    }

    @Override
    public List<Component> getLore(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var lore = itemStack.getData(DataComponentTypes.LORE);
        if (lore == null) {
            return Collections.emptyList();
        }
        return lore.lines();
    }

    @Override
    public void setLore(Object stack, List<Component> lore) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
    }

    @Override
    public Optional<Key> getItemModel(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return Optional.ofNullable(itemStack.getData(DataComponentTypes.ITEM_MODEL));
    }

    @Override
    public void setItemModel(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.setData(DataComponentTypes.ITEM_MODEL, key);
    }

    @Override
    public int getCount(Object stack) {
        return ((ItemStack) stack).getAmount();
    }

    @Override
    public void setCount(Object stack, int count) {
        ((ItemStack) stack).setAmount(count);
    }

    @Override
    public int getMaxStackSize(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getData(DataComponentTypes.MAX_STACK_SIZE);
    }

    @Override
    public void setMaxStackSize(Object stack, int stackSize) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.setData(DataComponentTypes.MAX_STACK_SIZE, stackSize);
    }

    @Override
    public void setBooleanTag(Object stack, Key key, boolean value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editPersistentDataContainer(data -> data.set(keyToNamespacedKey(key), PersistentDataType.BOOLEAN, value));
    }

    @Override
    public boolean getBooleanTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        Boolean value = itemStack.getPersistentDataContainer().get(keyToNamespacedKey(key), PersistentDataType.BOOLEAN);
        return value != null && value;
    }

    @Override
    public boolean hasTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getPersistentDataContainer().has(keyToNamespacedKey(key));
    }

    @Override
    public void setStringTag(Object stack, Key key, String value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editPersistentDataContainer(data -> data.set(keyToNamespacedKey(key), PersistentDataType.STRING, value));
    }

    @Override
    public Optional<String> getStringTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return Optional.ofNullable(itemStack.getPersistentDataContainer().get(keyToNamespacedKey(key), PersistentDataType.STRING));
    }

    @Override
    public void setIntTag(Object stack, Key key, int value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editPersistentDataContainer(data -> data.set(keyToNamespacedKey(key), PersistentDataType.INTEGER, value));
    }

    @Override
    public int getIntTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getPersistentDataContainer().getOrDefault(keyToNamespacedKey(key), PersistentDataType.INTEGER, 0);
    }

    @Override
    public boolean getGlowing(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getDataOrDefault(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, false);
    }

    @Override
    public void setGlowing(Object stack, boolean glowing) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, glowing);
    }

    @Override
    public boolean getHideTooltip(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.getDataOrDefault()
        return itemStack.getItemMeta().isHideTooltip();
    }

    @Override
    public void setHideTooltip(Object stack, boolean hide) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> meta.setHideTooltip(hide));
    }

    @Override
    public void hideExtraTooltip(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editMeta(meta -> {
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP, ItemFlag.HIDE_DYE, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ARMOR_TRIM, ItemFlag.HIDE_DESTROYS, ItemFlag.HIDE_PLACED_ON, ItemFlag.HIDE_STORED_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
        });
    }

    @Override
    public void setPlayerProfile(Object stack, PlayerWrapper playerWrapper) {
        ItemStack itemStack = (ItemStack) stack;
        if (!(itemStack.getItemMeta() instanceof SkullMeta)) {
            return;
        }
        itemStack.editMeta(SkullMeta.class, meta -> {
            OfflinePlayer player = playerWrapper.getNative();
            meta.setPlayerProfile(player.getPlayerProfile());
        });
    }

    @Override
    public Optional<UUID> getPlayerID(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        ItemMeta meta = itemStack.getItemMeta();
        if (!(meta instanceof SkullMeta)) {
            return Optional.empty();
        }

        var playerProfile = ((SkullMeta) meta).getPlayerProfile();
        if (playerProfile == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(playerProfile.getId());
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
