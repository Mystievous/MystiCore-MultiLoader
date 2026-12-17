package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public class PaperPlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Paper";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return Bukkit.getPluginManager().getPlugin(modId) != null;
    }

    @Override
    public Collection<PlayerWrapper> getOnlinePlayers() {
        return Bukkit.getOnlinePlayers().stream().map(PlayerWrapper::of).toList();
    }

    @Override
    public Collection<IPlayerIdentity> getAllPlayers() {
        return Arrays.stream(Bukkit.getOfflinePlayers())
                .<IPlayerIdentity>map(offlinePlayer -> {
                    if (offlinePlayer instanceof Player online) {
                        return PlayerWrapper.of(online);
                    }
                    return OfflinePlayerWrapper.of(offlinePlayer);
                })
                .toList();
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
            return Optional.of(OfflinePlayerWrapper.of(offlinePlayer));
        }

        return Optional.empty();
    }

    @Override
    public Optional<IPlayerIdentity> getPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(PlayerWrapper.of(online));
        }

        @SuppressWarnings("deprecation")
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
        if (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()) {
            return Optional.of(OfflinePlayerWrapper.of(offlinePlayer));
        }

        var profile = Bukkit.createProfile(name);
        if (profile.complete() && profile.getId() != null) {
            return Optional.of(OfflinePlayerWrapper.of(Bukkit.getOfflinePlayer(profile.getId())));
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
    public boolean isDevelopmentEnvironment() {
        return false;
    }

    @Override
    public Path getConfigPath() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(Constants.MOD_NAME);
        if (plugin == null) {
            throw new IllegalStateException("Cannot get plugin config path.");
        }

        return plugin.getDataPath();
    }
}
