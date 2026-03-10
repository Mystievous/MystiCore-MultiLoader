package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.UUID;

public class PlayerWrapper {

    // Setup

    private final Object nativePlayer;

    private PlayerWrapper(Object nativePlayer) {
        this.nativePlayer = nativePlayer;
    }

    public static PlayerWrapper of(Object nativePlayer) {
        return new PlayerWrapper(nativePlayer);
    }

    public static PlayerWrapper fromCommandSource(Object commandSourceStack) {
        return new PlayerWrapper(Services.PLAYER.playerFromCommandSource(commandSourceStack));
    }

    // Methods

    public void giveItemStack(ItemStackWrapper stack) {
        Services.PLAYER.giveItemStack(nativePlayer, stack);
    }

    public Component getName() {
        return Services.PLAYER.getName(nativePlayer);
    }

    public UUID getUUID() {
        return Services.PLAYER.getUUID(nativePlayer);
    }

    public Audience toAudience() {
        return Services.PLAYER.toAudience(nativePlayer);
    }

    public void open(StockMenu menu) {
        Services.PLAYER.openMenu(nativePlayer, menu);
    }

    public void open(InventoryWrapper gui) {
        gui.open(this);
    }

    public void closeGui() {
        Services.INVENTORY.closeInventory(this);
    }

    public LocationWrapper getLocation() {
        return Services.ENTITY.getLocation(nativePlayer);
    }

    public void teleport(LocationWrapper location) {
        Services.ENTITY.teleport(nativePlayer, location);
    }

    @SuppressWarnings("unchecked")
    public <T> T getNative() {
        return (T) nativePlayer;
    }

}
