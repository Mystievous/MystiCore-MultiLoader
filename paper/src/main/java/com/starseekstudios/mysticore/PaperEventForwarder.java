package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.event.player.PlayerJoinedEvent;
import com.starseekstudios.mysticore.event.player.PlayerLeavingEvent;
import com.starseekstudios.mysticore.event.server.ServerStartedEvent;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerLoadEvent;

/** Sends MystiCore the events from Paper */
public class PaperEventForwarder implements Listener {

    // Fires after startup and on "/reload"
    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        MystiEvents.SERVER_STARTED.fire(new ServerStartedEvent());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        MystiEvents.PLAYER_JOINED.fire(new PlayerJoinedEvent(PlayerWrapper.of(event.getPlayer())));
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        MystiEvents.PLAYER_LEAVING.fire(new PlayerLeavingEvent(PlayerWrapper.of(event.getPlayer())));
    }

}
