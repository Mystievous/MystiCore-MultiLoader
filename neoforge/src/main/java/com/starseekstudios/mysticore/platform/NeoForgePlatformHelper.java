package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Collection<PlayerWrapper> getOnlinePlayers() {
        return MysticoreMinecraft.getServer().getPlayerList().getPlayers().stream()
                .map(PlayerWrapper::of)
                .toList();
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
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @Override
    public Path getConfigPath() {
        return FMLPaths.CONFIGDIR.get().resolve(Constants.MOD_NAME);
    }
}
