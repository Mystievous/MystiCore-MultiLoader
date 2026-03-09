package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

import java.util.UUID;

public interface IPlayerHelper {

    Object playerFromCommandSource(Object commandSourceStack);

    boolean isCommandFromPlayer(Object commandSourceStack);

    void giveItemStack(Object nativePlayer, ItemStackWrapper stack);

    Component getName(Object nativePlayer);

    UUID getUUID(Object nativePlayer);

    Audience toAudience(Object nativePlayer);

    void openMenu(Object nativePlayer, StockMenu menu);

}
