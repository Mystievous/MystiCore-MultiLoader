package com.starseekstudios.mysticore.util;

import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;

/** Conversions between Paper/Bukkit types and the ones usable in {@code common} code */
public final class PaperConversions {

    private PaperConversions() {}

    public static OfflinePlayerWrapper toOfflinePlayerWrapper(OfflinePlayer player) {
        String name = player.getName();
        return OfflinePlayerWrapper.of(player.getUniqueId(), name != null ? name : "Unknown");
    }

    public static NamespacedKey toNamespacedKey(Key key) {
        return new NamespacedKey(key.namespace(), key.value());
    }

    public static Key fromNamespacedKey(NamespacedKey key) {
        return Key.key(key.namespace(), key.value());
    }

    public static org.bukkit.GameMode toBukkitGameMode(GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> org.bukkit.GameMode.SURVIVAL;
            case CREATIVE -> org.bukkit.GameMode.CREATIVE;
            case ADVENTURE -> org.bukkit.GameMode.ADVENTURE;
            case SPECTATOR -> org.bukkit.GameMode.SPECTATOR;
        };
    }

    public static GameMode fromBukkitGameMode(org.bukkit.GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> GameMode.SURVIVAL;
            case CREATIVE -> GameMode.CREATIVE;
            case ADVENTURE -> GameMode.ADVENTURE;
            case SPECTATOR -> GameMode.SPECTATOR;
        };
    }

    public static org.bukkit.inventory.EquipmentSlot toBukkitSlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> org.bukkit.inventory.EquipmentSlot.HAND;
            case OFFHAND -> org.bukkit.inventory.EquipmentSlot.OFF_HAND;
            case FEET -> org.bukkit.inventory.EquipmentSlot.FEET;
            case LEGS -> org.bukkit.inventory.EquipmentSlot.LEGS;
            case CHEST -> org.bukkit.inventory.EquipmentSlot.CHEST;
            case HEAD -> org.bukkit.inventory.EquipmentSlot.HEAD;
            case BODY -> org.bukkit.inventory.EquipmentSlot.BODY;
            case SADDLE -> throw new UnsupportedOperationException("SADDLE equipment slot is not supported on Paper");
        };
    }

}
