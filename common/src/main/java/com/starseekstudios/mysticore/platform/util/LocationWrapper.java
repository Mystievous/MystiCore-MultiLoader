package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import net.kyori.adventure.key.Key;

import java.util.Objects;
import java.util.Optional;

public final class LocationWrapper {

    private final Key worldKey;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;

    public LocationWrapper(Key worldKey, double x, double y, double z, float yaw, float pitch) {
        this.worldKey = worldKey;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public LocationWrapper(Key worldKey, double x, double y, double z) {
        this(worldKey, x, y, z, 0f, 0f);
    }

    public Key worldKey() {
        return worldKey;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double z() {
        return z;
    }

    public float yaw() {
        return yaw;
    }

    public float pitch() {
        return pitch;
    }

    public int getBlockX() {
        return (int) Math.floor(x);
    }

    public int getBlockY() {
        return (int) Math.floor(y);
    }

    public int getBlockZ() {
        return (int) Math.floor(z);
    }

    public Optional<WorldWrapper> getWorld() {
        return Services.WORLD.getWorld(worldKey);
    }

    public Key getBlockType() {
        return Services.BLOCK.getBlockType(this);
    }

    public void setBlockType(Key blockType) {
        Services.BLOCK.setBlockType(this, blockType);
    }

    public void setBlockType(Key blockType, boolean applyPhysics) {
        Services.BLOCK.setBlockType(this, blockType, applyPhysics);
    }

    public LocationWrapper add(double dx, double dy, double dz) {
        return new LocationWrapper(worldKey, x + dx, y + dy, z + dz, yaw, pitch);
    }

    public LocationWrapper withRotation(float yaw, float pitch) {
        return new LocationWrapper(worldKey, x, y, z, yaw, pitch);
    }

    public LocationWrapper withWorld(Key worldKey) {
        return new LocationWrapper(worldKey, x, y, z, yaw, pitch);
    }

    public double distanceSquared(LocationWrapper other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        double dz = this.z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distance(LocationWrapper other) {
        return Math.sqrt(distanceSquared(other));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LocationWrapper that)) return false;
        return Double.compare(x, that.x) == 0
                && Double.compare(y, that.y) == 0
                && Double.compare(z, that.z) == 0
                && Float.compare(yaw, that.yaw) == 0
                && Float.compare(pitch, that.pitch) == 0
                && Objects.equals(worldKey, that.worldKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldKey, x, y, z, yaw, pitch);
    }

    @Override
    public String toString() {
        return "LocationWrapper{world="
                + worldKey
                + ", x="
                + x
                + ", y="
                + y
                + ", z="
                + z
                + ", yaw="
                + yaw
                + ", pitch="
                + pitch
                + "}";
    }
}
