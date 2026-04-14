package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.CommandRegistry;
import com.starseekstudios.mysticore.command.impl.*;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.item.CustomItems;
import com.starseekstudios.mysticore.text.Palette;

public class MysticoreCommon {
    public static void init() {
        Constants.LOG.info("Mysticore initializing!");

        CommandRegistry.registerCommands(
                new BrushCommand(),
                new ChestCommand(),
                new HelloCommand(),
                new MysticoreCommand(),
                new WandCommand(),
                new GuiCommand()
        );

        CustomItems.register();
        Palette.reloadColors();
        Icons.reloadConfig();
    }
}
