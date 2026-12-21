package com.starseekstudios.mysticore.resourcepack;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MysticoreCommon;
import com.starseekstudios.mysticore.platform.Services;
import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import de.exlll.configlib.YamlConfigurations;

import java.nio.file.Path;

public final class ResourcePackConfig {

    private static final Path CONFIG_PATH = Services.PLATFORM.getConfigPath(
            Constants.MOD_ID,
            MysticoreCommon.class
    ).resolve("resource-packs.yml");

    private static Settings settings = new Settings();

    private ResourcePackConfig() {}

    public static void reloadConfig() {
        settings = YamlConfigurations.update(CONFIG_PATH, Settings.class);
    }

    public static Settings get() {
        return settings;
    }

    @Configuration
    public static class Settings {
        @Comment("Serve the resource packs of MystiCore and any mods using it to every player who joins.")
        public boolean enabled = false;

        @Comment(
            {
                    "Address and port the built-in web server listens on. 0.0.0.0 listens on every network interface.",
                    "The port must be reachable by players (opened in your firewall, etc.).",
                    "Only do this if you know what you are doing!"
            }
        )
        public String bindAddress = "0.0.0.0";
        public int port = 25580;

        @Comment(
            {
                    "The address players download the packs from, for example http://play.example.com:25580",
                    "Leave empty in development to use http://localhost:<port>."
            }
        )
        public String publicUrl = "";

        @Comment("Kick players who decline the resource packs.")
        public boolean required = true;

        @Comment("Custom message shown in the resource pack prompt, using MiniMessage. Leave empty for the default.")
        public String prompt = "";
    }
}
