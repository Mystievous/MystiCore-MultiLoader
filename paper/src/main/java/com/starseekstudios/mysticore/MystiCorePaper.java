package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.ChestCommand;
import com.starseekstudios.mysticore.command.HelloCommand;
import com.starseekstudios.mysticore.command.WandCommand;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

public class MystiCorePaper extends JavaPlugin {
    @Override
    public void onEnable() {
        Constants.LOG.info("Hello Paper world!");
        CommonClass.init();

        WandListener wandListener = new WandListener();
        getServer().getPluginManager().registerEvents(wandListener, this);

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(
                    HelloCommand.<CommandSourceStack>create(source -> source.getSender()).build(),
                    "Sends a Hello World message"
            );
            event.registrar().register(
                    ChestCommand.<CommandSourceStack>create(
                            source -> source.getSender() instanceof Player,
                            source -> {
                                if (source.getSender() instanceof Player player) {
                                    player.openInventory(Bukkit.createInventory(null, 27, Component.text("Chest")));
                                }
                            }
                    ).build(),
                    "Opens a chest inventory"
            );
            event.registrar().register(
                    WandCommand.<CommandSourceStack>create(
                            source -> source.getSender() instanceof Player,
                            source -> {
                                if (source.getSender() instanceof Player player) {
                                    player.getInventory().addItem(WandListener.createWandItem());
                                }
                            }
                    ).build(),
                    "Gives a magic wand"
            );
        });
    }
}
