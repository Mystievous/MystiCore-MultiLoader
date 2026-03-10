package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.item.CustomItems;
import com.starseekstudios.mysticore.text.Palette;

public class MysticoreCommon {
    public static void init() {
        Constants.LOG.info("Mysticore initializing!");

        CustomItems.register();
        Palette.reloadColors();
        Icons.reloadConfig();
    }
}
