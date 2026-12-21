package com.starseekstudios.mysticore.gui;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.MysticoreCommon;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.item.ItemDataType;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Color;
import com.starseekstudios.mysticore.util.serializer.KeySerializer;
import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import de.exlll.configlib.YamlConfigurationProperties;
import de.exlll.configlib.YamlConfigurations;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

public class Icons {

    public static ItemStackWrapper blankSlot() {
        return makeIcon(Component.text("Blank Slot"), config.blankSlot).hideTooltip().setMaxStackSize(1);
    }

    public static ItemStackWrapper exitButton(Component name) {
        return makeIcon(name, config.exitButton);
    }

    public static ItemStackWrapper confirmPart(Component name) {
        return makeIcon(name, config.confirmPart);
    }

    public static ItemStackWrapper denyPart(Component name) {
        return makeIcon(name, config.denyPart);
    }

    public static ItemStackWrapper playerHead(PlayerWrapper player) {
        return makeIcon(null, config.playerHead).setPlayerProfile(player);
    }

    public static ItemStackWrapper leftArrow(Component name, Color color) {
        return colorIcon(makeIcon(name, config.leftArrow), color);
    }

    public static ItemStackWrapper rightArrow(Component name, Color color) {
        return colorIcon(makeIcon(name, config.rightArrow), color);
    }

    private static ItemStackWrapper makeIcon(Component name, IconEntry entry) {
        ItemStackWrapper icon = ItemStackWrapper.create(entry.itemType()).hide(ItemDataType.ATTRIBUTE_MODIFIERS);
        if (name != null) {
            icon.setItemName(name);
        }
        if (entry.itemModel() != null) {
            icon.setItemModel(entry.itemModel());
        }
        return icon;
    }

    private static ItemStackWrapper colorIcon(ItemStackWrapper item, Color color) {
        return item.set(ItemDataType.DYED_COLOR, color).hide(ItemDataType.DYED_COLOR);
    }

    private static final Path CONFIG_PATH = Services.PLATFORM.getConfigPath(
            Constants.MOD_ID,
            MysticoreCommon.class
    ).resolve("icons.yml");

    private static final YamlConfigurationProperties properties = YamlConfigurationProperties.newBuilder()
            .addSerializer(Key.class, new KeySerializer())
            .build();

    private static IconConfig config;

    public static void reloadConfig() {
        config = YamlConfigurations.update(CONFIG_PATH, IconConfig.class, properties);
    }

    public record IconEntry(Key itemType, @Nullable Key itemModel) {}

    @Configuration
    private static class IconConfig {

        IconEntry blankSlot = new IconEntry(
                Key.key("white_stained_glass_pane"),
                Key.key("mysticore", "gui/empty_slot")
        );
        IconEntry exitButton = new IconEntry(Key.key("redstone_block"), Key.key("mysticore", "gui/x"));
        IconEntry confirmPart = new IconEntry(Key.key("green_stained_glass_pane"), null);
        IconEntry denyPart = new IconEntry(Key.key("red_stained_glass_pane"), null);

        @Comment("Player Head `material` is discarded as it will always be `PLAYER_HEAD`")
        IconEntry playerHead = new IconEntry(Key.key("player_head"), Key.key("mysticore", "gui/player_head"));

        IconEntry leftArrow = new IconEntry(Key.key("redstone_block"), Key.key("mysticore", "gui/left_arrow"));
        IconEntry rightArrow = new IconEntry(Key.key("emerald_block"), Key.key("mysticore", "gui/right_arrow"));
    }
}
