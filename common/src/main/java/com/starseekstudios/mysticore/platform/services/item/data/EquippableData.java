package com.starseekstudios.mysticore.platform.services.item.data;

import net.kyori.adventure.key.Key;

import org.jetbrains.annotations.Nullable;

public record EquippableData(
        EquipmentSlot slot,
        @Nullable Key equipSound,
        @Nullable Key assetId,
        @Nullable Key cameraOverlay,
        @Nullable AllowedEntities allowedEntities,
        boolean dispensable,
        boolean swappable,
        boolean damageOnHurt
) {}
