package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.AllowedEntities;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.EquippableData;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;

import java.util.List;

public class EquippableConverter implements DataConverter<EquippableData, Equippable> {

    private static org.bukkit.inventory.EquipmentSlot toPaperSlot(
            com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot slot
    ) {
        return switch (slot) {
            case MAINHAND -> org.bukkit.inventory.EquipmentSlot.HAND;
            case OFFHAND -> org.bukkit.inventory.EquipmentSlot.OFF_HAND;
            case FEET -> org.bukkit.inventory.EquipmentSlot.FEET;
            case LEGS -> org.bukkit.inventory.EquipmentSlot.LEGS;
            case CHEST -> org.bukkit.inventory.EquipmentSlot.CHEST;
            case HEAD -> org.bukkit.inventory.EquipmentSlot.HEAD;
            case BODY -> org.bukkit.inventory.EquipmentSlot.BODY;
            case SADDLE -> org.bukkit.inventory.EquipmentSlot.SADDLE;
        };
    }

    private static com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot fromPaperSlot(
            org.bukkit.inventory.EquipmentSlot slot
    ) {
        return switch (slot) {
            case HAND -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.MAINHAND;
            case OFF_HAND -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.OFFHAND;
            case FEET -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.FEET;
            case LEGS -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.LEGS;
            case CHEST -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.CHEST;
            case HEAD -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.HEAD;
            case BODY -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.BODY;
            case SADDLE -> com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot.SADDLE;
        };
    }

    @Override
    public Equippable encode(EquippableData data) {
        var builder = Equippable.equippable(toPaperSlot(data.slot()));

        Key soundKey = data.equipSound();
        if (soundKey == null) {
            builder.equipSound(null);
        } else {
            Sound sound = RegistryAccess.registryAccess()
                    .getRegistry(RegistryKey.SOUND_EVENT)
                    .get(soundKey);
            builder.equipSound(sound != null ? sound : Sound.create(soundKey, null));
        }

        if (data.assetId() != null) {
            builder.assetId(data.assetId());
        }

        if (data.cameraOverlay() != null) {
            builder.cameraOverlay(data.cameraOverlay());
        }

        if (data.allowedEntities() != null) {
            switch (data.allowedEntities()) {
                case AllowedEntities.Tag tag -> {
                    Registry<EntityType> registry = RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.ENTITY_TYPE);
                    builder.allowedEntities(registry.getTag(TagKey.create(RegistryKey.ENTITY_TYPE, tag.tagKey())));
                }
                case AllowedEntities.EntityList entityList -> {
                    @SuppressWarnings("unchecked")
                    TypedKey<EntityType>[] keys = entityList.entityTypes()
                            .stream()
                            .map(key -> TypedKey.create(RegistryKey.ENTITY_TYPE, key))
                            .toArray(TypedKey[]::new);
                    builder.allowedEntities(RegistrySet.keySet(RegistryKey.ENTITY_TYPE, keys));
                }
            }
        }

        builder.dispensable(data.dispensable());
        builder.swappable(data.swappable());
        builder.damageOnHurt(data.damageOnHurt());

        return builder.build();
    }

    @Override
    public EquippableData decode(Equippable nativeValue) {
        com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot slot = fromPaperSlot(
                nativeValue.slot()
        );

        Sound sound = nativeValue.equipSound();
        Key equipSound = sound != null ? sound.location() : null;
        Key assetId = nativeValue.assetId();
        Key cameraOverlay = nativeValue.cameraOverlay();

        AllowedEntities allowedEntities = null;
        RegistryKeySet<EntityType> entities = nativeValue.allowedEntities();
        if (entities instanceof Tag<EntityType> tag) {
            allowedEntities = new AllowedEntities.Tag(tag.tagKey().key());
        } else if (entities != null) {
            List<Key> entityKeys = entities.values().stream().map(TypedKey::key).toList();
            allowedEntities = new AllowedEntities.EntityList(entityKeys);
        }

        return new EquippableData(
                slot,
                equipSound,
                assetId,
                cameraOverlay,
                allowedEntities,
                nativeValue.dispensable(),
                nativeValue.swappable(),
                nativeValue.damageOnHurt()
        );
    }
}
