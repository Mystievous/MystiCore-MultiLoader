package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;

import io.papermc.paper.datacomponent.item.ItemEnchantments;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

import net.kyori.adventure.key.Key;

import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;

import java.util.LinkedHashMap;
import java.util.Map;

public class EnchantmentConverter implements DataConverter<Map<Key, Integer>, ItemEnchantments> {

    private static NamespacedKey keyToNamespacedKey(Key key) {
        return new NamespacedKey(key.namespace(), key.value());
    }

    @Override
    public ItemEnchantments encode(Map<Key, Integer> data) {
        var builder = ItemEnchantments.itemEnchantments();
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        for (var entry : data.entrySet()) {
            Enchantment enchantment = registry.get(keyToNamespacedKey(entry.getKey()));
            if (enchantment == null) {
                throw new IllegalArgumentException("Unknown enchantment: " + entry.getKey());
            }
            builder.add(enchantment, entry.getValue());
        }
        return builder.build();
    }

    @Override
    public Map<Key, Integer> decode(ItemEnchantments nativeValue) {
        Map<Key, Integer> result = new LinkedHashMap<>();
        for (var entry : nativeValue.enchantments().entrySet()) {
            result.put(entry.getKey().getKey(), entry.getValue());
        }
        return result;
    }
}
