package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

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

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeWorld;
    }
}
