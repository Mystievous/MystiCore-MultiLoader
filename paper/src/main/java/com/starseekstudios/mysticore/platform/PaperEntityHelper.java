package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IEntityHelper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;

public class PaperEntityHelper implements IEntityHelper {

    @Override
    public LocationWrapper getLocation(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        Location loc = entity.getLocation();
        World world = loc.getWorld();
        Key worldKey = Key.key(world.key().namespace(), world.key().value());
        return new LocationWrapper(worldKey, loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
    }

    @Override
    public void teleport(Object nativeEntity, LocationWrapper location) {
        Entity entity = (Entity) nativeEntity;
        NamespacedKey namespacedKey = new NamespacedKey(location.worldKey().namespace(), location.worldKey().value());
        World world = Bukkit.getWorld(namespacedKey);
        if (world == null) {
            throw new IllegalArgumentException("Unknown world: " + location.worldKey());
        }
        Location loc = new Location(world, location.x(), location.y(), location.z(), location.yaw(), location.pitch());
        entity.teleport(loc);
    }
}
