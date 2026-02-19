package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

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
        var server = ServerLifecycleHooks.getCurrentServer();

        if  (server == null) {
            throw new IllegalStateException("Server is null");
        }

        return MinecraftServerAudiences.of(server).players();
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.getCurrent().isProduction();
    }
}