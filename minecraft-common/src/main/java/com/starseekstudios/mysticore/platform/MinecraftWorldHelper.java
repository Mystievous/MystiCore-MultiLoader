package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IWorldHelper;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;
import com.starseekstudios.mysticore.util.MinecraftConversions;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class MinecraftWorldHelper implements IWorldHelper {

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
        Identifier id = MinecraftConversions.keyToIdentifier(key);
        ResourceKey<Level> dimensionKey = ResourceKey.create(Registries.DIMENSION, id);
        ServerLevel level = server.getLevel(dimensionKey);
        return Optional.ofNullable(level).map(WorldWrapper::of);
    }

    @Override
    public Key getKey(Object nativeWorld) {
        ServerLevel level = (ServerLevel) nativeWorld;
        return MinecraftConversions.identifierToKey(level.dimension().identifier());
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
        Key worldKey = MinecraftConversions.identifierToKey(level.dimension().identifier());
        var pos = respawnData.pos();
        return new LocationWrapper(
                worldKey,
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                respawnData.yaw(),
                respawnData.pitch()
        );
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

    @Override
    public Collection<EntityWrapper> getEntitiesInBox(Object nativeWorld, Vector3 from, Vector3 to) {
        ServerLevel level = (ServerLevel) nativeWorld;
        var box = new AABB(
                new Vec3(from.x(), from.y(), from.z()),
                new Vec3(to.x(), to.y(), to.z())
        );

        List<Entity> entities = level.getEntities(null, box);

        return entities.stream()
                .map(EntityWrapper::of)
                .toList();
    }

}
