package com.starseekstudios.mysticore.platform.services.item.data;

import net.kyori.adventure.key.Key;

public record AttributeModifierData(
        Key id,
        Key attribute,
        double amount,
        AttributeOperation operation,
        EquipmentSlotGroup slot
) {}
