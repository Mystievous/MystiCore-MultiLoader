package com.starseekstudios.mysticore.platform.util;

import net.kyori.adventure.text.Component;

import java.util.UUID;

public class OfflinePlayerWrapper implements IPlayerIdentity {

    private final UUID uuid;
    private final String name;

    private OfflinePlayerWrapper(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public static OfflinePlayerWrapper of(UUID uuid, String name) {
        return new OfflinePlayerWrapper(uuid, name);
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    @Override
    public Component getName() {
        return Component.text(name);
    }

    @Override
    public String getNameString() {
        return name;
    }

}
