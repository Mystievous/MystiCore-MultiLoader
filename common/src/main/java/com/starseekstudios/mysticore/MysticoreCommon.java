package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.CommandRegistry;
import com.starseekstudios.mysticore.command.impl.ArgTestCommand;
import com.starseekstudios.mysticore.command.impl.BrushCommand;
import com.starseekstudios.mysticore.command.impl.ChestCommand;
import com.starseekstudios.mysticore.command.impl.GuiCommand;
import com.starseekstudios.mysticore.command.impl.HelloCommand;
import com.starseekstudios.mysticore.command.impl.MysticoreCommand;
import com.starseekstudios.mysticore.command.impl.TimerCommand;
import com.starseekstudios.mysticore.command.impl.WandCommand;
import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.item.CustomItems;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.resourcepack.ResourcePackConfig;
import com.starseekstudios.mysticore.resourcepack.ResourcePackSender;
import com.starseekstudios.mysticore.resourcepack.ResourcePackServer;
import com.starseekstudios.mysticore.resourcepack.ResourcePacks;
import com.starseekstudios.mysticore.text.Palette;
import com.starseekstudios.mysticore.timer.Timers;
import net.kyori.adventure.text.Component;

public class MysticoreCommon {
    public static void init() {
        Constants.LOG.info("Mysticore initializing!");

        Palette.reloadColors();
        Icons.reloadConfig();

        ResourcePackConfig.reloadConfig();
        ResourcePacks.register(Constants.MOD_ID, MysticoreCommon.class, Constants.MOD_ID + "-resourcepack.zip");
        MystiEvents.SERVER_STARTED.register(event -> ResourcePackServer.start());
        MystiEvents.SERVER_STOPPING.register(event -> ResourcePackServer.stop());
        MystiEvents.PLAYER_JOINED.register(ResourcePackSender::onJoin);

        MystiEvents.PLAYER_DIED.register(event -> {
            Services.AUDIENCE.server()
                    .sendMessage(
                            Component.text("PLAYER ")
                                    .append(event.player().getName())
                                    .append(Component.text(" DIED: "))
                                    .append(event.deathMessage())
                    );
        });

        MystiEvents.PLAYER_CHATTING.register(event -> {
            Services.AUDIENCE.server()
                    .sendMessage(
                            Component.text("PLAYER ")
                                    .append(event.player().getName())
                                    .append(Component.text(" SENT MESSAGE: "))
                                    .append(event.message())
                    );
        });

        Timers.init();

        CommandRegistry.registerCommands(new MysticoreCommand());

        if (Services.PLATFORM.isDevelopmentEnvironment()) {
            Constants.LOG.info("Development environment: registering test commands and items");
            CommandRegistry.registerCommands(
                    new BrushCommand(),
                    new ChestCommand(),
                    new HelloCommand(),
                    new WandCommand(),
                    new GuiCommand(),
                    new TimerCommand(),
                    new ArgTestCommand()
            );
            CustomItems.register();
        }

    }
}
