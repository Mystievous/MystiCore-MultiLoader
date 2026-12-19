package com.starseekstudios.mysticore.util;

import com.starseekstudios.mysticore.platform.services.GameMode;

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
}
