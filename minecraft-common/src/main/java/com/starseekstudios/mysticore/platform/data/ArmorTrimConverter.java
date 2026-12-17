package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.ArmorTrimData;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;

import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

import java.util.function.Supplier;

public class ArmorTrimConverter implements DataConverter<ArmorTrimData, ArmorTrim> {

    private final Supplier<RegistryAccess> registryAccessSupplier;

    public ArmorTrimConverter(Supplier<RegistryAccess> registryAccessSupplier) {
        this.registryAccessSupplier = registryAccessSupplier;
    }

    private static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    private static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    @Override
    public ArmorTrim encode(ArmorTrimData data) {
        var registryAccess = registryAccessSupplier.get();
        var materialRegistry = registryAccess.lookupOrThrow(Registries.TRIM_MATERIAL);
        var patternRegistry = registryAccess.lookupOrThrow(Registries.TRIM_PATTERN);

        ResourceKey<TrimMaterial> materialKey =
                ResourceKey.create(Registries.TRIM_MATERIAL, keyToIdentifier(data.material()));
        ResourceKey<TrimPattern> patternKey =
                ResourceKey.create(Registries.TRIM_PATTERN, keyToIdentifier(data.pattern()));

        Holder.Reference<TrimMaterial> materialHolder = materialRegistry.getOrThrow(materialKey);
        Holder.Reference<TrimPattern> patternHolder = patternRegistry.getOrThrow(patternKey);

        return new ArmorTrim(materialHolder, patternHolder);
    }

    @Override
    public ArmorTrimData decode(ArmorTrim nativeValue) {
        Key material =
                nativeValue
                        .material()
                        .unwrapKey()
                        .map(key -> identifierToKey(key.identifier()))
                        .orElseThrow(() ->
                                new IllegalStateException("TrimMaterial has no registry key"));
        Key pattern =
                nativeValue
                        .pattern()
                        .unwrapKey()
                        .map(key -> identifierToKey(key.identifier()))
                        .orElseThrow(
                                () -> new IllegalStateException("TrimPattern has no registry key"));
        return new ArmorTrimData(material, pattern);
    }
}
