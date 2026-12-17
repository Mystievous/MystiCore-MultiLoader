package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;

import net.kyori.adventure.key.Key;

import java.util.Collection;
import java.util.Optional;

public interface IWorldHelper {

    Collection<WorldWrapper> getWorlds();

    Optional<WorldWrapper> getWorld(Key key);

    Key getKey(Object nativeWorld);

    String getName(Object nativeWorld);

    int getMinY(Object nativeWorld);

    int getMaxY(Object nativeWorld);

    LocationWrapper getSpawnLocation(Object nativeWorld);

    Collection<PlayerWrapper> getPlayers(Object nativeWorld);
}
