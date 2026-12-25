package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;

import java.util.Collection;

public class WorldWrapper {

    private final Object nativeWorld;

    private WorldWrapper(Object nativeWorld) {
        this.nativeWorld = nativeWorld;
    }

    public static WorldWrapper of(Object nativeWorld) {
        return new WorldWrapper(nativeWorld);
    }

    public Key getKey() {
        return Services.WORLD.getKey(nativeWorld);
    }

    public String getName() {
        return Services.WORLD.getName(nativeWorld);
    }

    public int getMinY() {
        return Services.WORLD.getMinY(nativeWorld);
    }

    public int getMaxY() {
        return Services.WORLD.getMaxY(nativeWorld);
    }

    public LocationWrapper getSpawnLocation() {
        return Services.WORLD.getSpawnLocation(nativeWorld);
    }

    public Collection<PlayerWrapper> getPlayers() {
        return Services.WORLD.getPlayers(nativeWorld);
    }

    /**
     * Gets all entities within two corners of a box.
     * Also see {@link #getEntitiesInBlocks(Vector3, Vector3)} for whole-block precision.
     */
    public Collection<EntityWrapper> getEntitiesInBox(Vector3 from, Vector3 to) {
        return Services.WORLD.getEntitiesInBox(nativeWorld, from, to);
    }

    /**
     * Gets all entities within two corners of a box, including the whole blocks of each corner.
     */
    public Collection<EntityWrapper> getEntitiesInBlocks(Vector3 from, Vector3 to) {
        var min = new Vector3(
                Math.floor(Math.min(from.x(), to.x())),
                Math.floor(Math.min(from.y(), to.y())),
                Math.floor(Math.min(from.z(), to.z()))
        );
        var max = new Vector3(
                Math.floor(Math.max(from.x(), to.x())) + 1,
                Math.floor(Math.max(from.y(), to.y())) + 1,
                Math.floor(Math.max(from.z(), to.z())) + 1
        );
        return Services.WORLD.getEntitiesInBox(nativeWorld, min, max);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeWorld;
    }
}
