package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;

import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class EnchantmentConverter implements DataConverter<Map<Key, Integer>, ItemEnchantments> {

    private final Supplier<RegistryAccess> registryAccessSupplier;

    public EnchantmentConverter(Supplier<RegistryAccess> registryAccessSupplier) {
        this.registryAccessSupplier = registryAccessSupplier;
    }

    private static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    @Override
    public ItemEnchantments encode(Map<Key, Integer> data) {
        var registry = registryAccessSupplier.get().lookupOrThrow(Registries.ENCHANTMENT);
        var mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (var entry : data.entrySet()) {
            Key key = entry.getKey();
            ResourceKey<Enchantment> resourceKey =
                    ResourceKey.create(
                            Registries.ENCHANTMENT,
                            Identifier.fromNamespaceAndPath(key.namespace(), key.value()));
            Holder.Reference<Enchantment> holder = registry.getOrThrow(resourceKey);
            mutable.set(holder, entry.getValue());
        }
        return mutable.toImmutable();
    }

    @Override
    public Map<Key, Integer> decode(ItemEnchantments nativeValue) {
        Map<Key, Integer> result = new LinkedHashMap<>();
        for (var entry : nativeValue.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            holder.unwrapKey()
                    .ifPresent(resourceKey -> {
                        Key key = identifierToKey(resourceKey.identifier());
                        result.put(key, entry.getIntValue());
                    });
        }
        return result;
    }
}
