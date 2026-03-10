package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Collection<PlayerWrapper> getOnlinePlayers() {
        return MysticoreMinecraft.getServer().getPlayerList().getPlayers().stream().map(PlayerWrapper::of).toList();
    }

    @Override
    public Collection<PlayerWrapper> getAllPlayers() {
        return MysticoreMinecraft.getAllRegisteredPlayers();
    }

    @Override
    public Optional<PlayerWrapper> getPlayer(UUID uuid) {
        return MysticoreMinecraft.getPlayerByUUID(uuid);
    }

    @Override
    public Optional<PlayerWrapper> getPlayer(String name) {
        return MysticoreMinecraft.getPlayerByName(name);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(Constants.MOD_ID);
    }
}
