package com.starseekstudios.mysticore.platform.utils;

import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

public class AudienceWrapper {

    // Setup

    private final Object nativePlayer;

    private AudienceWrapper(Object nativePlayer) {
        this.nativePlayer = nativePlayer;
    }

    public static AudienceWrapper of(Object nativePlayer) {
        return new AudienceWrapper(nativePlayer);
    }

    public static AudienceWrapper fromCommandSource(Object commandSourceStack) {
        return new AudienceWrapper(Services.PLAYER.playerFromCommandSource(commandSourceStack));
    }

    // Methods

    public void giveItemStack(ItemStackWrapper stack) {
        Services.PLAYER.giveItemStack(nativePlayer, stack);
    }

    public Component getName() {
        return Services.PLAYER.getName(nativePlayer);
    }

    public Audience toAudience() {
        return Services.PLAYER.toAudience(nativePlayer);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativePlayer;
    }

}
