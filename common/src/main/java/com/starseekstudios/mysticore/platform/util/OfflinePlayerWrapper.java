package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import net.kyori.adventure.text.Component;

import java.util.UUID;

public class OfflinePlayerWrapper implements IPlayerIdentity {

    private final Object nativeOfflinePlayer;

    private OfflinePlayerWrapper(Object nativeOfflinePlayer) {
        this.nativeOfflinePlayer = nativeOfflinePlayer;
    }

    public static OfflinePlayerWrapper of(Object nativeOfflinePlayer) {
        return new OfflinePlayerWrapper(nativeOfflinePlayer);
    }

    @Override
    public UUID getUUID() {
        return Services.PLAYER.getUUID(nativeOfflinePlayer);
    }

    @Override
    public Component getName() {
        return Services.PLAYER.getName(nativeOfflinePlayer);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativeOfflinePlayer;
    }
}
