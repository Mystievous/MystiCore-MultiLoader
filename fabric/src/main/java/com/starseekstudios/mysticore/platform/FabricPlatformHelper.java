package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MystiCoreFabric;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;

import java.nio.file.Path;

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
    public Audience getAllPlayers() {
        try (MinecraftServerAudiences audiences = MystiCoreFabric.adventure()) {
            return audiences.players();
        } catch (Exception e) {
            Constants.LOG.error("Failed to load server Audiences!", e);
            return Audience.empty();
        }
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
