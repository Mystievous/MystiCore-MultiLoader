package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.AttributeModifierData;
import com.starseekstudios.mysticore.platform.services.item.data.AttributeOperation;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlotGroup;
import com.starseekstudios.mysticore.util.MinecraftConversions;

import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;

public class AttributeModifierConverter
        implements DataConverter<List<AttributeModifierData>, ItemAttributeModifiers> {

    @Override
    public ItemAttributeModifiers encode(List<AttributeModifierData> data) {
        var builder = ItemAttributeModifiers.builder();
        for (AttributeModifierData entry : data) {
            Holder<Attribute> attribute =
                    BuiltInRegistries.ATTRIBUTE
                            .getOptional(MinecraftConversions.keyToIdentifier(entry.attribute()))
                            .map(BuiltInRegistries.ATTRIBUTE::wrapAsHolder)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Unknown attribute: " + entry.attribute()));

            AttributeModifier modifier =
                    new AttributeModifier(
                            MinecraftConversions.keyToIdentifier(entry.id()),
                            entry.amount(),
                            AttributeModifier.Operation.values()[entry.operation().ordinal()]);

            net.minecraft.world.entity.EquipmentSlotGroup slotGroup =
                    net.minecraft.world.entity.EquipmentSlotGroup.valueOf(entry.slot().name());

            builder.add(attribute, modifier, slotGroup);
        }
        return builder.build();
    }

    @Override
    public List<AttributeModifierData> decode(ItemAttributeModifiers nativeValue) {
        return nativeValue.modifiers().stream()
                .map(entry -> {
                    Identifier attrId =
                            BuiltInRegistries.ATTRIBUTE.getKey(entry.attribute().value());
                    Key attribute = MinecraftConversions.identifierToKey(attrId);

                    AttributeModifier modifier = entry.modifier();
                    Key id = MinecraftConversions.identifierToKey(modifier.id());
                    AttributeOperation operation =
                            AttributeOperation.values()[modifier.operation().ordinal()];
                    EquipmentSlotGroup slot =
                            EquipmentSlotGroup.valueOf(entry.slot().name().toUpperCase());

                    return new AttributeModifierData(
                            id, attribute, modifier.amount(), operation, slot);
                })
                .toList();
    }
}
