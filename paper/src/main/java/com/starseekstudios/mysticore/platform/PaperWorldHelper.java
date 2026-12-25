package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IWorldHelper;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

public class PaperWorldHelper implements IWorldHelper {

    @Override
    public Collection<WorldWrapper> getWorlds() {
        Collection<WorldWrapper> worlds = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            worlds.add(WorldWrapper.of(world));
        }
        return worlds;
    }

    @Override
    public Optional<WorldWrapper> getWorld(Key key) {
        NamespacedKey namespacedKey = new NamespacedKey(key.namespace(), key.value());
        World world = Bukkit.getWorld(namespacedKey);
        return Optional.ofNullable(world).map(WorldWrapper::of);
    }

    @Override
    public Key getKey(Object nativeWorld) {
        World world = (World) nativeWorld;
        return world.key();
    }

    @Override
    public String getName(Object nativeWorld) {
        World world = (World) nativeWorld;
        return world.getName();
    }

    @Override
    public int getMinY(Object nativeWorld) {
        World world = (World) nativeWorld;
        return world.getMinHeight();
    }

    @Override
    public int getMaxY(Object nativeWorld) {
        World world = (World) nativeWorld;
        return world.getMaxHeight();
    }

    @Override
    public LocationWrapper getSpawnLocation(Object nativeWorld) {
        World world = (World) nativeWorld;
        Location spawn = world.getSpawnLocation();
        Key worldKey = world.key();
        return new LocationWrapper(
                worldKey,
                spawn.getX(),
                spawn.getY(),
                spawn.getZ(),
                spawn.getYaw(),
                spawn.getPitch()
        );
    }

    @Override
    public Collection<PlayerWrapper> getPlayers(Object nativeWorld) {
        World world = (World) nativeWorld;
        Collection<PlayerWrapper> players = new ArrayList<>();
        for (Player player : world.getPlayers()) {
            players.add(PlayerWrapper.of(player));
        }
        return players;
    }

    @Override
    public Collection<EntityWrapper> getEntitiesInBox(Object nativeWorld, Vector3 from, Vector3 to) {
        World world = (World) nativeWorld;
        var box = BoundingBox.of(
                new Vector(from.x(), from.y(), from.z()),
                new Vector(to.x(), to.y(), to.z())
        );
        return world.getNearbyEntities(box)
                .stream()
                .map(EntityWrapper::of)
                .toList();
    }
}
