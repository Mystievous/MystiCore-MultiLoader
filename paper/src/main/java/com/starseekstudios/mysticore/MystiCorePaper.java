package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.command.impl.ChestCommand;
import com.starseekstudios.mysticore.item.UsableItemListener;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

@SuppressWarnings("unused")
public class MystiCorePaper extends JavaPlugin {
    @Override
    public void onEnable() {
        Constants.LOG.info("Hello Paper world!");
        CommonClass.init();

        UsableItemListener usableItemListener = new UsableItemListener();
        getServer().getPluginManager().registerEvents(usableItemListener, this);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            for (var command : SimpleCommand.all()) {
                event.registrar().register(command.<CommandSourceStack>create().build(), command.description());
            }

            ChestCommand chestCommand = new ChestCommand();
            event.registrar().register(chestCommand.<CommandSourceStack>create(source -> {
                if (source.getSender() instanceof Player player) {
                    player.openInventory(Bukkit.createInventory(null, 27, Component.text("Trash Can")));
                }
            }).build(), "Opens a chest inventory");
        });
    }
}
