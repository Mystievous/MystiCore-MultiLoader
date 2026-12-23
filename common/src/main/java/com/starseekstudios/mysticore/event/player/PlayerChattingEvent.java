package com.starseekstudios.mysticore.event.player;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.kyori.adventure.text.Component;

/**
 * A player is sending a chat message.
 * May run on another thread.
 * Does not include commands like {@code /say}.
 */
public record PlayerChattingEvent(PlayerWrapper player, Component message) {}
