package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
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
    public Collection<PlayerWrapper> getAllPlayers() {
        return Arrays.stream(Bukkit.getOfflinePlayers()).map(PlayerWrapper::of).toList();
    }

    @Override
    public Optional<PlayerWrapper> getPlayer(UUID uuid) {
        // Check online first
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            return Optional.of(PlayerWrapper.of(online));
        }

        // Try resolving via profile (may call Mojang API)
        var profile = Bukkit.createProfile(uuid);
        if (profile.complete()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
            return Optional.of(PlayerWrapper.of(offlinePlayer));
        }

        return Optional.empty();
    }

    @Override
    public Optional<PlayerWrapper> getPlayer(String name) {
        // Check online first
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(PlayerWrapper.of(online));
        }

        // Fall back to offline lookup (may call Mojang API)
        @SuppressWarnings("deprecation")
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(name);
        if (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()) {
            return Optional.of(PlayerWrapper.of(offlinePlayer));
        }

        // If never played, try profile resolution
        var profile = Bukkit.createProfile(name);
        if (profile.complete() && profile.getId() != null) {
            return Optional.of(PlayerWrapper.of(Bukkit.getOfflinePlayer(profile.getId())));
        }

        return Optional.empty();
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
