package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import net.kyori.adventure.audience.Audience;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.nio.file.Path;

public class PaperPlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() { return "Paper"; }

    @Override
    public boolean isModLoaded(String modId) {
        return Bukkit.getPluginManager().getPlugin(modId) != null;
    }

    @Override
    public Audience getAllPlayers() {
        return Audience.audience(Bukkit.getOnlinePlayers());
    }

    @Override
    public boolean isDevelopmentEnvironment() { return false; }

    @Override
    public Path getConfigPath() {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(Constants.MOD_NAME);
        if  (plugin == null) {
            throw new IllegalStateException("Cannot get plugin config path.");
        }

        return plugin.getDataPath();
    }
}
