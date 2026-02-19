package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.PaperHelloCommand;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

public class MystiCorePaper extends JavaPlugin {
    @Override
    public void onEnable() {
        Constants.LOG.info("Hello Paper world!");
        CommonClass.init();

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            PaperHelloCommand.register(event.registrar());
        });
    }
}
