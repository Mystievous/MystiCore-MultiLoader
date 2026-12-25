package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;
import com.starseekstudios.mysticore.util.Vector3;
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

    /** Gets all entities within two corners of a box. */
    Collection<EntityWrapper> getEntitiesInBox(Object nativeWorld, Vector3 from, Vector3 to);
}
