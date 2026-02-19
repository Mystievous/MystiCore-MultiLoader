package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.HelloCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

public class MystiCorePaper extends JavaPlugin {
    @SuppressWarnings("UnstableApiUsage")
    @Override
    public void onEnable() {
        Constants.LOG.info("Hello Paper world!");
        CommonClass.init();

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(
                    HelloCommand.<CommandSourceStack>create(source -> source.getSender()).build(),
                    "Sends a Hello World message"
            );
        });
    }
}
