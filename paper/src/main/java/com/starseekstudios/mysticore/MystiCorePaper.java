package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.CommandRegistry;
import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.event.server.ServerStoppingEvent;
import com.starseekstudios.mysticore.item.UsableItemListener;
import com.starseekstudios.mysticore.platform.PaperInventoryHelper;
import com.starseekstudios.mysticore.platform.PaperSchedulerHelper;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

public class MystiCorePaper extends JavaPlugin {
    @Override
    public void onEnable() {
        Constants.LOG.info("Hello Paper world!");
        MysticoreCommon.init();
        PaperInventoryHelper.init(this);
        PaperSchedulerHelper.init(this);

        UsableItemListener usableItemListener = new UsableItemListener();
        getServer().getPluginManager().registerEvents(usableItemListener, this);

        getServer().getPluginManager().registerEvents(new PaperEventForwarder(), this);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            for (var command : CommandRegistry.getCommands()) {
                event.registrar().register(command.<CommandSourceStack>create().build(), command.description());
            }
        });
    }

    @Override
    public void onDisable() {
        // No event for server stop, so goes here instead of the events listener.
        MystiEvents.SERVER_STOPPING.fire(new ServerStoppingEvent());
    }

}
