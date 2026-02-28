package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.utils.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

import static com.starseekstudios.mysticore.text.Serialize.toAdventure;

public class MinecraftPlayerHelper implements IPlayerHelper {

    @Override
    public Object playerFromCommandSource(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getPlayer();
    }

    @Override
    public boolean isCommandFromPlayer(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.isPlayer();
    }

    @Override
    public void giveItemStack(Object nativePlayer, ItemStackWrapper stack) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        player.addItem(stack.getNative());
    }

    @Override
    public Component getName(Object nativePlayer) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        return toAdventure(player.getDisplayName());
    }

    @Override
    public UUID getUUID(Object nativePlayer) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        return player.getUUID();
    }

    @Override
    public Audience toAudience(Object nativePlayer) {
        return (Audience) nativePlayer;
    }
}
