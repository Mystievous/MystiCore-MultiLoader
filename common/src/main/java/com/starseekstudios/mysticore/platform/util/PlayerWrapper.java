package com.starseekstudios.mysticore.platform.util;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

public class PlayerWrapper extends LivingEntityWrapper implements IPlayerIdentity, ForwardingAudience.Single {

    private PlayerWrapper(Object nativePlayer) {
        super(nativePlayer);
    }

    public static PlayerWrapper of(Object nativePlayer) {
        return new PlayerWrapper(nativePlayer);
    }

    public static final SimpleCommandExceptionType NOT_A_PLAYER = new SimpleCommandExceptionType(
            new LiteralMessage("This command can only be used by a player.")
    );

    public static PlayerWrapper fromCommandSource(Object commandSourceStack) {
        return new PlayerWrapper(Services.PLAYER.playerFromCommandSource(commandSourceStack));
    }

    public static PlayerWrapper requireFromCommandSource(Object commandSourceStack) throws CommandSyntaxException {
        if (!Services.PLAYER.isCommandFromPlayer(commandSourceStack)) {
            throw NOT_A_PLAYER.create();
        }
        return fromCommandSource(commandSourceStack);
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

    @Override
    public String getNameString() {
        return Services.PLAYER.getNameString(nativeEntity);
    }

    // --- Player-specific ---

    public void giveItemStack(ItemStackWrapper stack) {
        Services.PLAYER.giveItemStack(nativeEntity, stack);
    }

    public void putItemStack(int slot, ItemStackWrapper stack) {
        Services.PLAYER.putItemStack(nativeEntity, slot, stack);
    }

    public void putItemStack(EquipmentSlot slot, ItemStackWrapper stack) {
        Services.PLAYER.putItemStack(nativeEntity, slot, stack);
    }

    @Deprecated
    public Audience toAudience() {
        return audience();
    }

    @Override
    public @NotNull Audience audience() {
        return Services.PLAYER.toAudience(nativeEntity);
    }

    public void open(StockMenu menu) {
        Services.PLAYER.openMenu(nativeEntity, menu);
    }

    public void open(InventoryWrapper gui) {
        gui.open(this);
    }

    public void closeGui() {
        Object openMenu = Services.INVENTORY.getOpenMenu(this);
        Services.SCHEDULER.runLater(() -> {
            if (Services.INVENTORY.getOpenMenu(this).equals(openMenu)) {
                Services.INVENTORY.closeInventory(this);
            }
        }, 1);
    }

    // --- Game mode ---

    public GameMode getGameMode() {
        return Services.PLAYER.getGameMode(nativeEntity);
    }

    public void setGameMode(GameMode mode) {
        Services.PLAYER.setGameMode(nativeEntity, mode);
    }

    // --- Kick ---
    public void kick(Component message) {
        Services.PLAYER.kick(nativeEntity, message);
    }

    // --- Respawn location ---

    public Optional<LocationWrapper> getRespawnLocation() {
        return Services.PLAYER.getRespawnLocation(nativeEntity);
    }

    public void setRespawnLocation(LocationWrapper location) {
        Services.PLAYER.setRespawnLocation(nativeEntity, location, true);
    }

    public void setRespawnLocation(LocationWrapper location, boolean force) {
        Services.PLAYER.setRespawnLocation(nativeEntity, location, force);
    }

    // --- Spectator target ---

    public void setSpectatorTarget(EntityWrapper entity) {
        Services.PLAYER.setSpectatorTarget(nativeEntity, entity.getNative());
    }

    public Optional<EntityWrapper> getSpectatorTarget() {
        return Services.PLAYER.getSpectatorTarget(nativeEntity);
    }
}
