package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.event.player.PlayerChattingEvent;
import com.starseekstudios.mysticore.event.player.PlayerDiedEvent;
import com.starseekstudios.mysticore.event.player.PlayerJoinedEvent;
import com.starseekstudios.mysticore.event.player.PlayerLeavingEvent;
import com.starseekstudios.mysticore.event.server.ServerStartedEvent;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerLoadEvent;

/** Sends MystiCore the events from Paper */
public class PaperEventForwarder implements Listener {

    // Fires after startup and on "/reload"
    @EventHandler(priority = EventPriority.MONITOR)
    public void onServerLoad(ServerLoadEvent event) {
        MystiEvents.SERVER_STARTED.fire(new ServerStartedEvent());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        MystiEvents.PLAYER_JOINED.fire(new PlayerJoinedEvent(PlayerWrapper.of(event.getPlayer())));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLeave(PlayerQuitEvent event) {
        MystiEvents.PLAYER_LEAVING.fire(new PlayerLeavingEvent(PlayerWrapper.of(event.getPlayer())));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncChatEvent event) {
        MystiEvents.PLAYER_CHATTING.fire(new PlayerChattingEvent(PlayerWrapper.of(event.getPlayer()), event.message()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Component message = event.deathMessage() != null
                ? event.deathMessage()
                : Component.translatable("death.attack.generic", event.getPlayer().displayName());
        MystiEvents.PLAYER_DIED.fire(new PlayerDiedEvent(PlayerWrapper.of(event.getPlayer()), message));
    }

}
