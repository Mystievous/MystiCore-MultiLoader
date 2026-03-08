package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.ArmorTrimData;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import io.papermc.paper.datacomponent.item.ItemArmorTrim;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

public class ArmorTrimConverter implements DataConverter<ArmorTrimData, ItemArmorTrim> {

    private static NamespacedKey keyToNamespacedKey(Key key) {
        return new NamespacedKey(key.namespace(), key.value());
    }

    @Override
    public ItemArmorTrim encode(ArmorTrimData data) {
        TrimMaterial material = Registry.TRIM_MATERIAL.get(keyToNamespacedKey(data.material()));
        if (material == null) {
            throw new IllegalArgumentException("Unknown trim material: " + data.material());
        }
        TrimPattern pattern = Registry.TRIM_PATTERN.get(keyToNamespacedKey(data.pattern()));
        if (pattern == null) {
            throw new IllegalArgumentException("Unknown trim pattern: " + data.pattern());
        }
        return ItemArmorTrim.itemArmorTrim(new ArmorTrim(material, pattern)).build();
    }

    @Override
    public ArmorTrimData decode(ItemArmorTrim nativeValue) {
        ArmorTrim trim = nativeValue.armorTrim();
        Key material = trim.getMaterial().getKey();
        Key pattern = trim.getPattern().getKey();
        return new ArmorTrimData(material, pattern);
    }
}
