package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.AttributeModifierData;
import com.starseekstudios.mysticore.platform.services.item.data.AttributeOperation;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlotGroup;

import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;

import net.kyori.adventure.key.Key;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;

import java.util.List;

public class AttributeModifierConverter
        implements DataConverter<List<AttributeModifierData>, ItemAttributeModifiers> {

    private static NamespacedKey keyToNamespacedKey(Key key) {
        return new NamespacedKey(key.namespace(), key.value());
    }

    @Override
    public ItemAttributeModifiers encode(List<AttributeModifierData> data) {
        var builder = ItemAttributeModifiers.itemAttributes();
        for (AttributeModifierData entry : data) {
            Attribute attribute = Registry.ATTRIBUTE.get(keyToNamespacedKey(entry.attribute()));
            if (attribute == null) {
                throw new IllegalArgumentException("Unknown attribute: " + entry.attribute());
            }

            AttributeModifier.Operation operation =
                    AttributeModifier.Operation.values()[entry.operation().ordinal()];

            AttributeModifier modifier =
                    new AttributeModifier(
                            keyToNamespacedKey(entry.id()),
                            entry.amount(),
                            operation,
                            org.bukkit.inventory.EquipmentSlotGroup.getByName(
                                    entry.slot().name().toLowerCase()));

            builder.addModifier(attribute, modifier);
        }
        return builder.build();
    }

    @Override
    public List<AttributeModifierData> decode(ItemAttributeModifiers nativeValue) {
        return nativeValue.modifiers().stream()
                .map(entry -> {
                    Key attribute = entry.attribute().getKey();
                    Key id = entry.modifier().getKey();
                    double amount = entry.modifier().getAmount();
                    AttributeOperation operation =
                            AttributeOperation.values()[entry.modifier().getOperation().ordinal()];

                    org.bukkit.inventory.EquipmentSlotGroup slotGroup = entry.getGroup();
                    EquipmentSlotGroup slot =
                            EquipmentSlotGroup.valueOf(slotGroup.toString().toUpperCase());

                    return new AttributeModifierData(id, attribute, amount, operation, slot);
                })
                .toList();
    }
}
