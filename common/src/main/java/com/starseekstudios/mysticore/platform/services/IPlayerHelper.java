package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public interface IPlayerHelper {

    Object playerFromCommandSource(Object commandSourceStack);

    boolean isCommandFromPlayer(Object commandSourceStack);

    void giveItemStack(Object nativePlayer, ItemStackWrapper stack);

    void putItemStack(Object nativePlayer, int slot, ItemStackWrapper stack);

    void putItemStack(Object nativePlayer, EquipmentSlot slot, ItemStackWrapper stack);

    Component getName(Object nativePlayer);

    UUID getUUID(Object nativePlayer);

    Audience toAudience(Object nativePlayer);

    void openMenu(Object nativePlayer, StockMenu menu);

    GameMode getGameMode(Object nativePlayer);

    void setGameMode(Object nativePlayer, GameMode mode);

    void kick(Object nativePlayer, @Nullable Component message);

    Optional<LocationWrapper> getRespawnLocation(Object nativePlayer);

    void setRespawnLocation(Object nativePlayer, LocationWrapper location, boolean force);

    void setSpectatorTarget(Object nativePlayer, Object nativeEntity);

    Optional<EntityWrapper> getSpectatorTarget(Object nativePlayer);

    String getNameString(Object nativePlayer);
}
