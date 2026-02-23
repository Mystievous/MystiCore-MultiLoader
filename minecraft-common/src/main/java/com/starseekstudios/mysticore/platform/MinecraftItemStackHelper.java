package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IItemStackHelper;
import it.unimi.dsi.fastutil.objects.ReferenceSortedSets;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.starseekstudios.mysticore.text.Serialize.toAdventure;
import static com.starseekstudios.mysticore.text.Serialize.toMC;

public class MinecraftItemStackHelper implements IItemStackHelper {
    private static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null ? customData.copyTag() : new CompoundTag();
    }

    private static void updateCustomTag(ItemStack stack, Consumer<CompoundTag> modifier) {
        CompoundTag tag = getCustomTag(stack);
        modifier.accept(tag);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public Object create(Key itemId, int count) {
        var item = BuiltInRegistries.ITEM.getOptional(keyToIdentifier(itemId));
        if (item.isEmpty()) {
            throw new IllegalArgumentException(itemId + " is not a valid item type.");
        }
        return new ItemStack(item.get(), count);
    }

    @Override
    public Component itemName(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var component = itemStack.get(DataComponents.ITEM_NAME);
        if (component == null) {
            return Component.empty();
        }
        return toAdventure(component);
    }

    @Override
    public void setItemName(Object stack, Component name) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.set(DataComponents.ITEM_NAME, toMC(name));
    }

    @Override
    public Component displayName(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        net.minecraft.network.chat.Component name = itemStack.get(DataComponents.CUSTOM_NAME);
        if (name == null) return Component.empty();
        return toAdventure(name);
    }

    @Override
    public void setDisplayName(Object stack, Component name) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.set(DataComponents.CUSTOM_NAME, toMC(name));
    }

    @Override
    public List<Component> lore(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        ItemLore lore = itemStack.get(DataComponents.LORE);
        if (lore == null) return List.of();
        List<Component> result = new ArrayList<>();
        for (net.minecraft.network.chat.Component line : lore.lines()) {
            result.add(toAdventure(line));
        }
        return result;
    }

    @Override
    public void setLore(Object stack, List<Component> lore) {
        ItemStack itemStack = (ItemStack) stack;
        List<net.minecraft.network.chat.Component> mcLines = new ArrayList<>();
        for (Component line : lore) {
            mcLines.add(toMC(line));
        }
        itemStack.set(DataComponents.LORE, new ItemLore(mcLines));
    }

    @Override
    public String itemModel(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var component = itemStack.get(DataComponents.ITEM_MODEL);
        if (component == null) {
            return null;
        }
        return component.toString();
    }

    @Override
    public void setItemModel(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.set(DataComponents.ITEM_MODEL, keyToIdentifier(key));
    }

    @Override
    public int count(Object stack) {
        return ((ItemStack) stack).getCount();
    }

    @Override
    public void setCount(Object stack, int count) {
        ((ItemStack) stack).setCount(count);
    }

    @Override
    public void setBooleanTag(Object stack, Key key, boolean value) {
        updateCustomTag((ItemStack) stack, tag -> tag.putBoolean(key.asString(), value));
    }

    @Override
    public boolean getBooleanTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).getBoolean(key.asString()).orElse(false);
    }

    @Override
    public boolean hasTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).contains(key.asString());
    }

    @Override
    public void setStringTag(Object stack, Key key, String value) {
        updateCustomTag((ItemStack) stack, tag -> tag.putString(key.asString(), value));
    }

    @Override
    public String getStringTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).getString(key.asString()).orElse("");
    }

    @Override
    public void setIntTag(Object stack, Key key, int value) {
        updateCustomTag((ItemStack) stack, tag -> tag.putInt(key.asString(), value));
    }

    @Override
    public int getIntTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).getInt(key.asString()).orElse(0);
    }

    @Override
    public void setGlowing(Object stack, boolean glowing) {
        ItemStack itemStack = (ItemStack) stack;
        if (glowing) {
            itemStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        } else {
            itemStack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }

    @Override
    public void setHideTooltip(Object stack, boolean hide) {
        ItemStack itemStack = (ItemStack) stack;
        if (hide) {
            itemStack.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, ReferenceSortedSets.emptySet()));
        } else {
            itemStack.remove(DataComponents.TOOLTIP_DISPLAY);
        }
    }

    @Override
    public boolean isType(Object stack, String itemId) {
        return itemType(stack).equals(itemId);
    }

    @Override
    public String itemType(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        Identifier id = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
        return id.toString();
    }

    @Override
    public Object copy(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.copy();
    }
}
