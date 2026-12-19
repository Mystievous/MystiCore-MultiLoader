package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.AllowedEntities;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.EquippableData;
import com.starseekstudios.mysticore.util.MinecraftConversions;

import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;
import java.util.Optional;

public class EquippableConverter implements DataConverter<EquippableData, Equippable> {

    private static net.minecraft.world.entity.EquipmentSlot toMcSlot(
            com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot slot) {
        return net.minecraft.world.entity.EquipmentSlot.byName(slot.name().toLowerCase());
    }

    private static com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot
            fromMcSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.valueOf(
                slot.name().toUpperCase());
    }

    @Override
    public Equippable encode(EquippableData data) {
        var builder = Equippable.builder(toMcSlot(data.slot()));

        if (data.equipSound() != null) {
            Identifier id = MinecraftConversions.keyToIdentifier(data.equipSound());
            Holder<SoundEvent> sound =
                    BuiltInRegistries.SOUND_EVENT
                            .getOptional(id)
                            .map(BuiltInRegistries.SOUND_EVENT::wrapAsHolder)
                            .orElseGet(
                                    () -> Holder.direct(SoundEvent.createVariableRangeEvent(id)));
            builder.setEquipSound(sound);
        } else {
            builder.noEquidSound();
        }

        if (data.assetId() != null) {
            ResourceKey<EquipmentAsset> assetKey =
                    ResourceKey.create(
                            EquipmentAssets.ROOT_ID,
                            MinecraftConversions.keyToIdentifier(data.assetId()));
            builder.setAsset(assetKey);
        }

        if (data.cameraOverlay() != null) {
            builder.setCameraOverlay(MinecraftConversions.keyToIdentifier(data.cameraOverlay()));
        }

        if (data.allowedEntities() != null) {
            switch (data.allowedEntities()) {
                case AllowedEntities.Tag tag -> {
                    TagKey<EntityType<?>> tagKey =
                            TagKey.create(
                                    Registries.ENTITY_TYPE,
                                    MinecraftConversions.keyToIdentifier(tag.tagKey()));
                    builder.setAllowedEntities(BuiltInRegistries.ENTITY_TYPE.getOrThrow(tagKey));
                }
                case AllowedEntities.EntityList entityList -> {
                    List<Holder<EntityType<?>>> holders =
                            entityList.entityTypes().stream()
                                    .map(key -> {
                                        EntityType<?> entityType =
                                                BuiltInRegistries.ENTITY_TYPE
                                                        .getOptional(
                                                                MinecraftConversions
                                                                        .keyToIdentifier(key))
                                                        .orElseThrow(() ->
                                                                new IllegalArgumentException(
                                                                        "Unknown entity type: "
                                                                                + key));
                                        return (Holder<EntityType<?>>)
                                                BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(
                                                        entityType);
                                    })
                                    .toList();
                    builder.setAllowedEntities(HolderSet.direct(holders));
                }
            }
        }

        builder.setDispensable(data.dispensable());
        builder.setSwappable(data.swappable());
        builder.setDamageOnHurt(data.damageOnHurt());

        return builder.build();
    }

    @Override
    public EquippableData decode(Equippable nativeValue) {
        com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot slot =
                fromMcSlot(nativeValue.slot());

        Key equipSound =
                nativeValue
                        .equipSound()
                        .map(s -> MinecraftConversions.identifierToKey(s.value().location()))
                        .orElse(null);

        Key assetId =
                nativeValue
                        .assetId()
                        .<Key>map(resourceKey ->
                                MinecraftConversions.identifierToKey(resourceKey.identifier()))
                        .orElse(null);

        Key cameraOverlay =
                nativeValue.cameraOverlay().map(MinecraftConversions::identifierToKey).orElse(null);

        AllowedEntities allowedEntities =
                nativeValue
                        .allowedEntities()
                        .map(holderSet -> {
                            Optional<TagKey<EntityType<?>>> tagKey = holderSet.unwrapKey();
                            if (tagKey.isPresent()) {
                                return (AllowedEntities)
                                        new AllowedEntities.Tag(
                                                MinecraftConversions.identifierToKey(
                                                        tagKey.get().location()));
                            } else {
                                List<Key> entityTypes =
                                        holderSet.stream()
                                                .map(holder -> {
                                                    Identifier id =
                                                            BuiltInRegistries.ENTITY_TYPE.getKey(
                                                                    holder.value());
                                                    return MinecraftConversions.identifierToKey(id);
                                                })
                                                .toList();
                                return (AllowedEntities)
                                        new AllowedEntities.EntityList(entityTypes);
                            }
                        })
                        .orElse(null);

        return new EquippableData(
                slot,
                equipSound,
                assetId,
                cameraOverlay,
                allowedEntities,
                nativeValue.dispensable(),
                nativeValue.swappable(),
                nativeValue.damageOnHurt());
    }
}
