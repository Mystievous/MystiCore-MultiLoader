package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.Set;
import java.util.UUID;

public class EntityWrapper {

    protected final Object nativeEntity;

    protected EntityWrapper(Object nativeEntity) {
        this.nativeEntity = nativeEntity;
    }

    public static EntityWrapper of(Object nativeEntity) {
        if (Services.ENTITY.isPlayer(nativeEntity)) {
            return PlayerWrapper.of(nativeEntity);
        } else if (Services.ENTITY.isLivingEntity(nativeEntity)) {
            return LivingEntityWrapper.of(nativeEntity);
        } else if (Services.ENTITY.isItemEntity(nativeEntity)) {
            return ItemEntityWrapper.of(nativeEntity);
        }
        return new EntityWrapper(nativeEntity);
    }

    // --- Delegates to Services.ENTITY ---

    public LocationWrapper getLocation() {
        return Services.ENTITY.getLocation(nativeEntity);
    }

    public void teleport(LocationWrapper location) {
        Services.ENTITY.teleport(nativeEntity, location);
    }

    public UUID getUUID() {
        return Services.ENTITY.getUUID(nativeEntity);
    }

    public Key getEntityType() {
        return Services.ENTITY.getEntityType(nativeEntity);
    }

    public Component getCustomName() {
        return Services.ENTITY.getCustomName(nativeEntity);
    }

    public void setCustomName(Component name) {
        Services.ENTITY.setCustomName(nativeEntity, name);
    }

    public boolean isAlive() {
        return Services.ENTITY.isAlive(nativeEntity);
    }

    public void remove() {
        Services.ENTITY.remove(nativeEntity);
    }

    public void kill() {
        Services.ENTITY.kill(nativeEntity);
    }

    public void setVelocity(Vector3 vector) {
        Services.ENTITY.setVelocity(nativeEntity, vector);
    }

    public Vector3 getVelocity() {
        return Services.ENTITY.getVelocity(nativeEntity);
    }

    public boolean isInvisible() {
        return Services.ENTITY.isEntityInvisible(nativeEntity);
    }

    public void setInvisible(boolean invisible) {
        Services.ENTITY.setEntityInvisible(nativeEntity, invisible);
    }

    public void addTag(String tag) {
        Services.ENTITY.addTag(nativeEntity, tag);
    }

    public void removeTag(String tag) {
        Services.ENTITY.removeTag(nativeEntity, tag);
    }

    public boolean hasTag(String tag) {
        return Services.ENTITY.hasTag(nativeEntity, tag);
    }

    public Set<String> getTags() {
        return Services.ENTITY.getTags(nativeEntity);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeEntity;
    }
}
