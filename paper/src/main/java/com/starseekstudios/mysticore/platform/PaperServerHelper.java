package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IServerHelper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.util.PaperConversions;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public class PaperServerHelper implements IServerHelper {

    @Override
    public Collection<PlayerWrapper> getOnlinePlayers() {
        return Bukkit.getOnlinePlayers().stream().map(PlayerWrapper::of).toList();
    }

    @Override
    public Collection<IPlayerIdentity> getAllPlayers() {
        return Arrays.stream(Bukkit.getOfflinePlayers()).<IPlayerIdentity>map(offlinePlayer -> {
            if (offlinePlayer instanceof Player online) {
                return PlayerWrapper.of(online);
            }
            return PaperConversions.toOfflinePlayerWrapper(offlinePlayer);
        }).toList();
    }

    @Override
    public Optional<IPlayerIdentity> getPlayer(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return Optional.of(PlayerWrapper.of(online));
        }

        var profile = Bukkit.createProfile(uuid);
        if (profile.complete()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
            return Optional.of(PaperConversions.toOfflinePlayerWrapper(offlinePlayer));
        }

        return Optional.empty();
    }

    @Override
    public Optional<IPlayerIdentity> getPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(PlayerWrapper.of(online));
        }

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
        if (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()) {
            return Optional.of(PaperConversions.toOfflinePlayerWrapper(offlinePlayer));
        }

        var profile = Bukkit.createProfile(name);
        if (profile.complete() && profile.getId() != null) {
            return Optional.of(PaperConversions.toOfflinePlayerWrapper(Bukkit.getOfflinePlayer(profile.getId())));
        }

        return Optional.empty();
    }

    @Override
    public Optional<PlayerWrapper> getOnlinePlayer(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        return online != null ? Optional.of(PlayerWrapper.of(online)) : Optional.empty();
    }

    @Override
    public Optional<PlayerWrapper> getOnlinePlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        return online != null ? Optional.of(PlayerWrapper.of(online)) : Optional.empty();
    }

    @Override
    public Collection<IPlayerIdentity> getWhitelist() {
        return Bukkit.getWhitelistedPlayers()
                .stream()
                .map(offlinePlayer -> {
                    var player = offlinePlayer.getPlayer();
                    return player != null
                            ? PlayerWrapper.of(player)
                            : PaperConversions.toOfflinePlayerWrapper(offlinePlayer);
                })
                .toList();
    }

    @Override
    public boolean isWhitelistEnabled() {
        return Bukkit.hasWhitelist();
    }

    @Override
    public void setWhitelistEnabled(boolean enabled) {
        Bukkit.setWhitelist(enabled);
    }

    @Override
    public boolean isWhitelisted(IPlayerIdentity player) {
        return Bukkit.getOfflinePlayer(player.getUUID()).isWhitelisted();
    }

    @Override
    public void addToWhitelist(IPlayerIdentity player) {
        var offlinePlayer = Bukkit.getOfflinePlayerIfCached(player.getNameString());
        if (offlinePlayer == null || !offlinePlayer.getUniqueId().equals(player.getUUID())) {
            offlinePlayer = Bukkit.getOfflinePlayer(player.getUUID());
        }
        offlinePlayer.setWhitelisted(true);
    }

    @Override
    public void removeFromWhitelist(IPlayerIdentity player) {
        Bukkit.getOfflinePlayer(player.getUUID()).setWhitelisted(false);
    }

}
