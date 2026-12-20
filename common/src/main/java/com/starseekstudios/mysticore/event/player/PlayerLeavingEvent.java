package com.starseekstudios.mysticore.event.player;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

/** A player is leaving, but still loaded. */
public record PlayerLeavingEvent(PlayerWrapper player) {}
