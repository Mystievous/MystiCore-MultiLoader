package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.ArmorTrimData;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;

import io.papermc.paper.datacomponent.item.ItemArmorTrim;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

import net.kyori.adventure.key.Key;

import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

@SuppressWarnings("UnstableApiUsage")
public class ArmorTrimConverter implements DataConverter<ArmorTrimData, ItemArmorTrim> {

    @Override
    public ItemArmorTrim encode(ArmorTrimData data) {
        var registryAccess = RegistryAccess.registryAccess();
        TrimMaterial material =
                registryAccess.getRegistry(RegistryKey.TRIM_MATERIAL).get(data.material());
        if (material == null) {
            throw new IllegalArgumentException("Unknown trim material: " + data.material());
        }
        TrimPattern pattern =
                registryAccess.getRegistry(RegistryKey.TRIM_PATTERN).get(data.pattern());
        if (pattern == null) {
            throw new IllegalArgumentException("Unknown trim pattern: " + data.pattern());
        }
        return ItemArmorTrim.itemArmorTrim(new ArmorTrim(material, pattern)).build();
    }

    @Override
    public ArmorTrimData decode(ItemArmorTrim nativeValue) {
        ArmorTrim trim = nativeValue.armorTrim();
        var registryAccess = RegistryAccess.registryAccess();
        Key material =
                registryAccess.getRegistry(RegistryKey.TRIM_MATERIAL).getKey(trim.getMaterial());
        Key pattern =
                registryAccess.getRegistry(RegistryKey.TRIM_PATTERN).getKey(trim.getPattern());
        return new ArmorTrimData(material, pattern);
    }
}
