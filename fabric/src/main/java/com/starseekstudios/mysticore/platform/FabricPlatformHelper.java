package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.minecraft.server.MinecraftServer;

public class FabricPlatformHelper implements IPlatformHelper {

    private static MinecraftServer server;

    public static void setServer(MinecraftServer server) {
        FabricPlatformHelper.server = server;
    }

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
        return MinecraftServerAudiences.of(server).players();
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }
}
