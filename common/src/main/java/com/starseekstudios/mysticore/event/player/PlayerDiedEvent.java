package com.starseekstudios.mysticore.event.player;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.kyori.adventure.text.Component;

/** A player died. */
public record PlayerDiedEvent(PlayerWrapper player, Component deathMessage) {}
