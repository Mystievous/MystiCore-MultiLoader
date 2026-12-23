package com.starseekstudios.mysticore.event;

import com.starseekstudios.mysticore.event.player.PlayerChattingEvent;
import com.starseekstudios.mysticore.event.player.PlayerDiedEvent;
import com.starseekstudios.mysticore.event.player.PlayerJoinedEvent;
import com.starseekstudios.mysticore.event.player.PlayerLeavingEvent;
import com.starseekstudios.mysticore.event.server.ServerStartedEvent;
import com.starseekstudios.mysticore.event.server.ServerStoppingEvent;

/**
 * Lifecycle events, identical across platforms. Register in mod init.
 * Listeners run on the server's main thread, so they can safely use the world, players, etc.
 *
 * <p>For example:
 * <pre>{@code
 * MystiEvents.PLAYER_JOINED.register(event -> event.player().toAudience().sendMessage(Component.text("Hello!")));
 * }</pre>
 */
public final class MystiEvents {

    /** The server finished starting, with everything loaded. */
    public static final Event<ServerStartedEvent> SERVER_STARTED = new Event<>("SERVER_STARTED");

    /** The server is about to stop, with everything still loaded. */
    public static final Event<ServerStoppingEvent> SERVER_STOPPING = new Event<>("SERVER_STOPPING");

    /** A player joined and is in the world. */
    public static final Event<PlayerJoinedEvent> PLAYER_JOINED = new Event<>("PLAYER_JOINED");

    /** A player is leaving, but still loaded. */
    public static final Event<PlayerLeavingEvent> PLAYER_LEAVING = new Event<>("PLAYER_LEAVING");

    /**
     * A player is sending a chat message.
     * May run on another thread.
     * Does not include commands like {@code /say}.
     */
    public static final Event<PlayerChattingEvent> PLAYER_CHATTING = new Event<>("PLAYER_CHATTING");

    /** A player died. */
    public static final Event<PlayerDiedEvent> PLAYER_DIED = new Event<>("PLAYER_DIED");

    private MystiEvents() {}
}
