package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.UUID;

public class PlayerWrapper extends LivingEntityWrapper implements IPlayerIdentity {

    private PlayerWrapper(Object nativePlayer) {
        super(nativePlayer);
    }

    public static PlayerWrapper of(Object nativePlayer) {
        return new PlayerWrapper(nativePlayer);
    }

    public static PlayerWrapper fromCommandSource(Object commandSourceStack) {
        return new PlayerWrapper(Services.PLAYER.playerFromCommandSource(commandSourceStack));
    }

    // --- IPlayerIdentity ---

    @Override
    public Component getName() {
        return Services.PLAYER.getName(nativeEntity);
    }

    @Override
    public UUID getUUID() {
        return Services.PLAYER.getUUID(nativeEntity);
    }

    // --- Player-specific ---

    public void giveItemStack(ItemStackWrapper stack) {
        Services.PLAYER.giveItemStack(nativeEntity, stack);
    }

    public Audience toAudience() {
        return Services.PLAYER.toAudience(nativeEntity);
    }

    public void open(StockMenu menu) {
        Services.PLAYER.openMenu(nativeEntity, menu);
    }

    public void open(InventoryWrapper gui) {
        gui.open(this);
    }

    public void closeGui() {
        Services.INVENTORY.closeInventory(this);
    }
}
