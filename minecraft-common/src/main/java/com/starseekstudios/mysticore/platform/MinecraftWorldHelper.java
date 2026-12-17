package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IWorldHelper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;

import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public class MinecraftWorldHelper implements IWorldHelper {

    private static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    private static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    @Override
    public Collection<WorldWrapper> getWorlds() {
        MinecraftServer server = MysticoreMinecraft.getServer();
        Collection<WorldWrapper> worlds = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            worlds.add(WorldWrapper.of(level));
        }
        return worlds;
    }

    @Override
    public Optional<WorldWrapper> getWorld(Key key) {
        MinecraftServer server = MysticoreMinecraft.getServer();
        Identifier id = keyToIdentifier(key);
        ResourceKey<Level> dimensionKey = ResourceKey.create(Registries.DIMENSION, id);
        ServerLevel level = server.getLevel(dimensionKey);
        return Optional.ofNullable(level).map(WorldWrapper::of);
    }

    @Override
    public Key getKey(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        return identifierToKey(level.dimension().identifier());
    }

    @Override
    public String getName(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        return level.dimension().identifier().getPath();
    }

    @Override
    public int getMinY(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        return level.getMinY();
    }

    @Override
    public int getMaxY(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        return level.getMaxY();
    }

    @Override
    public LocationWrapper getSpawnLocation(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        var respawnData = level.getLevelData().getRespawnData();
        Key worldKey = identifierToKey(level.dimension().identifier());
        var pos = respawnData.pos();
        return new LocationWrapper(
                worldKey,
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                respawnData.yaw(),
                respawnData.pitch());
    }

    @Override
    public Collection<PlayerWrapper> getPlayers(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        Collection<PlayerWrapper> players = new ArrayList<>();
        for (var player : level.players()) {
            players.add(PlayerWrapper.of(player));
        }
        return players;
    }
}
