package com.starseekstudios.mysticore.text;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MysticoreCommon;
import com.starseekstudios.mysticore.platform.Services;
import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import de.exlll.configlib.YamlConfigurations;
import net.kyori.adventure.text.format.NamedTextColor;

import java.nio.file.Path;

public class Palette {

    public static Color PRIMARY = new Color(0x44b9ad);
    public static Color SECONDARY = new Color(0x6c8784);
    public static Color NEGATIVE = new Color(NamedTextColor.DARK_RED.value());
    public static Color DISABLED = new Color(0x8e8e8e);

    public static void reloadColors() {

        Path configPath = Services.PLATFORM.getConfigPath(
                Constants.MOD_ID,
                MysticoreCommon.class
        ).resolve("palette.yml");
        PaletteConfiguration config = YamlConfigurations.update(configPath, PaletteConfiguration.class);

        PRIMARY = new Color(config.primary);
        SECONDARY = new Color(config.secondary);
        NEGATIVE = new Color(config.negative);
        DISABLED = new Color(config.disabled);
    }

    @Configuration
    public static class PaletteConfiguration {
        @Comment("Colors are hex strings.")
        public String primary = Integer.toHexString(0x44b9ad);

        public String secondary = Integer.toHexString(0x6c8784);
        public String negative = Integer.toHexString(0xAA0000);

        public String disabled = Integer.toHexString(0x8e8e8e);
    }
}
