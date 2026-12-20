package com.starseekstudios.mysticore.event.player;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

/** A player joined and is in the world. */
public record PlayerJoinedEvent(PlayerWrapper player) {}
