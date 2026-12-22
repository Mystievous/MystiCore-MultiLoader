package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IServerHelper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteListEntry;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public class MinecraftServerHelper implements IServerHelper {

    private static NameAndId toNameAndId(IPlayerIdentity player) {
        return new NameAndId(player.getUUID(), player.getNameString());
    }

    @Override
    public Collection<PlayerWrapper> getOnlinePlayers() {
        return MysticoreMinecraft.getServer().getPlayerList().getPlayers().stream().map(PlayerWrapper::of).toList();
    }

    @Override
    public Collection<IPlayerIdentity> getAllPlayers() {
        return MysticoreMinecraft.getAllRegisteredPlayers();
    }

    @Override
    public Optional<IPlayerIdentity> getPlayer(UUID uuid) {
        return MysticoreMinecraft.getPlayerByUUID(uuid);
    }

    @Override
    public Optional<IPlayerIdentity> getPlayer(String name) {
        return MysticoreMinecraft.getPlayerByName(name);
    }

    @Override
    public Optional<PlayerWrapper> getOnlinePlayer(UUID uuid) {
        return MysticoreMinecraft.getOnlinePlayerByUUID(uuid);
    }

    @Override
    public Optional<PlayerWrapper> getOnlinePlayer(String name) {
        return MysticoreMinecraft.getOnlinePlayerByName(name);
    }

    @Override
    public boolean isWhitelistEnabled() {
        return MysticoreMinecraft.getServer().isUsingWhitelist();
    }

    @Override
    public void setWhitelistEnabled(boolean enabled) {
        MysticoreMinecraft.getServer().setUsingWhitelist(enabled);
    }

    @Override
    public Collection<IPlayerIdentity> getWhitelist() {
        return MysticoreMinecraft.getServer()
                .getPlayerList()
                .getWhiteList()
                .getEntries()
                .stream()
                .map(entry -> {
                    var user = entry.getUser();
                    var onlinePlayer = getOnlinePlayer(user.id());
                    if (onlinePlayer.isPresent()) {
                        return onlinePlayer.get();
                    }
                    return OfflinePlayerWrapper.of(user.id(), user.name());
                })
                .toList();
    }

    @Override
    public boolean isWhitelisted(IPlayerIdentity player) {
        return MysticoreMinecraft.getServer()
                .getPlayerList()
                .getWhiteList()
                .isWhiteListed(toNameAndId(player));
    }

    @Override
    public void addToWhitelist(IPlayerIdentity player) {
        MysticoreMinecraft.getServer()
                .getPlayerList()
                .getWhiteList()
                .add(new UserWhiteListEntry(toNameAndId(player)));
    }

    @Override
    public void removeFromWhitelist(IPlayerIdentity player) {
        MysticoreMinecraft.getServer()
                .getPlayerList()
                .getWhiteList()
                .remove(toNameAndId(player));
    }

}
