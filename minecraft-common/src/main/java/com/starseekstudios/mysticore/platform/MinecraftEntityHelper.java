package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IEntityHelper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Set;

public class MinecraftEntityHelper implements IEntityHelper {

    private static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    private static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    @SuppressWarnings("resource")
    @Override
    public LocationWrapper getLocation(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        ServerLevel level = (ServerLevel) entity.level();
        Key worldKey = identifierToKey(level.dimension().identifier());
        return new LocationWrapper(worldKey, entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
    }

    @Override
    public void teleport(Object nativeEntity, LocationWrapper location) {
        Entity entity = (Entity) nativeEntity;
        Identifier id = keyToIdentifier(location.worldKey());
        ResourceKey<Level> dimensionKey = ResourceKey.create(Registries.DIMENSION, id);
        ServerLevel targetLevel = MysticoreMinecraft.getServer().getLevel(dimensionKey);
        if (targetLevel == null) {
            throw new IllegalArgumentException("Unknown world: " + location.worldKey());
        }
        entity.teleportTo(targetLevel, location.x(), location.y(), location.z(), Set.of(), location.yaw(), location.pitch(), false);
    }
}
