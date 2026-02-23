package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.utils.ItemStackWrapper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;

public interface IPlayerHelper {

    Object playerFromCommandSource(Object commandSourceStack);

    boolean isCommandFromPlayer(Object commandSourceStack);

    void giveItemStack(Object nativePlayer, ItemStackWrapper stack);

    Component getName(Object nativePlayer);

    Audience toAudience(Object nativePlayer);

}
