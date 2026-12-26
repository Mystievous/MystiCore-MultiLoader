package com.starseekstudios.mysticore.util;

import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.GameType;

/** Conversions between Minecraft types and the ones usable in {@code common} code */
public final class MinecraftConversions {

    private MinecraftConversions() {}

    public static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    public static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    public static GameType toGameType(GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> GameType.SURVIVAL;
            case CREATIVE -> GameType.CREATIVE;
            case ADVENTURE -> GameType.ADVENTURE;
            case SPECTATOR -> GameType.SPECTATOR;
        };
    }

    public static GameMode fromGameType(GameType type) {
        return switch (type) {
            case SURVIVAL -> GameMode.SURVIVAL;
            case CREATIVE -> GameMode.CREATIVE;
            case ADVENTURE -> GameMode.ADVENTURE;
            case SPECTATOR -> GameMode.SPECTATOR;
        };
    }

    public static net.minecraft.world.entity.EquipmentSlot toVanillaSlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;
            case OFFHAND -> net.minecraft.world.entity.EquipmentSlot.OFFHAND;
            case FEET -> net.minecraft.world.entity.EquipmentSlot.FEET;
            case LEGS -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case CHEST -> net.minecraft.world.entity.EquipmentSlot.CHEST;
            case HEAD -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            case BODY -> net.minecraft.world.entity.EquipmentSlot.BODY;
            case SADDLE -> net.minecraft.world.entity.EquipmentSlot.SADDLE;
        };
    }
}
