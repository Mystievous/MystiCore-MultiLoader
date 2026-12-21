package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;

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
    public boolean isDevelopmentEnvironment() {
        return Boolean.getBoolean("mysticore.dev");
    }

    @Override
    public Path getConfigPath(String modId, Class<?> owner) {
        return JavaPlugin.getProvidingPlugin(owner).getDataPath();
    }
}
