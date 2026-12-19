package com.starseekstudios.mysticore.util;

import com.starseekstudios.mysticore.text.Color;

import net.minecraft.world.item.component.DyedItemColor;

public final class MinecraftColorUtil {

    private MinecraftColorUtil() {}

    public static DyedItemColor toDyedItemColor(Color color) {
        return new DyedItemColor(color.intValue());
    }

    public static Color fromDyedItemColor(DyedItemColor dyedItemColor) {
        return new Color(dyedItemColor.rgb());
    }
}
