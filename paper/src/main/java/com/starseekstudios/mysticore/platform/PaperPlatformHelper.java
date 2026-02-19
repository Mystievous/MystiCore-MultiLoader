package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import net.kyori.adventure.audience.Audience;
import org.bukkit.Bukkit;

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
}
