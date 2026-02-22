package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MystiCoreNeoforge;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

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
    public Audience getAllPlayers() {
        try (MinecraftServerAudiences audiences = MystiCoreNeoforge.adventure()) {
            return audiences.players();
        } catch (Exception e) {
            Constants.LOG.error("Failed to load server Audiences!", e);
            return Audience.empty();
        }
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