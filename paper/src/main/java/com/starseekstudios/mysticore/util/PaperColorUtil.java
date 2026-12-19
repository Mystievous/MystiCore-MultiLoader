package com.starseekstudios.mysticore.util;

import com.starseekstudios.mysticore.text.Color;

import io.papermc.paper.datacomponent.item.DyedItemColor;

public final class PaperColorUtil {

    private PaperColorUtil() {}

    public static org.bukkit.Color toBukkitColor(Color color) {
        return org.bukkit.Color.fromRGB(color.intValue());
    }

    public static Color fromBukkitColor(org.bukkit.Color bukkitColor) {
        return new Color(bukkitColor.asRGB());
    }

    public static DyedItemColor toDyedItemColor(Color color) {
        return DyedItemColor.dyedItemColor(toBukkitColor(color));
    }

    public static Color fromDyedItemColor(DyedItemColor dyedItemColor) {
        return fromBukkitColor(dyedItemColor.color());
    }
}
