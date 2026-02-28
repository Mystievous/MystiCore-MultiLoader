package com.starseekstudios.mysticore.gui;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.utils.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import com.starseekstudios.mysticore.text.Color;
import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import de.exlll.configlib.YamlConfigurations;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

public class Icons {

    public static ItemStackWrapper blankSlot() {
        ItemStackWrapper item = makeIcon(null, config.blankSlot);
        item.hideTooltip(true);
        item.maxStackSize(1);
        return makeIcon(item);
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
        ItemStackWrapper skull = makeIcon(null, config.playerHead);
        skull.setPlayerProfile(player);
        return skull;
    }

    public static ItemStackWrapper leftArrow(Component name, Color color) {
        return colorIcon(makeIcon(name, config.leftArrow), color);
    }

    public static ItemStackWrapper rightArrow(Component name, Color color) {
        return colorIcon(makeIcon(name, config.rightArrow), color);
    }

    private static ItemStackWrapper makeIcon(Component name, IconEntry entry) {
        ItemStackWrapper icon = ItemStackWrapper.create(entry.itemType())
                .displayName(name)
                .itemModel(entry.itemModel());
        item.editMeta(ItemUtil::hideExtraTooltip);
        return item;
    }

    private static ItemStackWrapper makeIcon(ItemStack itemStack) {
        ItemStack item = itemStack.clone();
        item.editMeta(ItemUtil::hideExtraTooltip);
        return item;
    }

    private static ItemStack colorIcon(ItemStack item, Color color) {
        item.editMeta(LeatherArmorMeta.class, leatherArmorMeta -> {
            leatherArmorMeta.setColor(color.toBukkitColor());
            ItemUtil.hideExtraTooltip(leatherArmorMeta);
        });
        return item;
    }

    private static final Path CONFIG_PATH = Services.PLATFORM.getConfigPath().resolve("icons.yml");
    private static IconConfig config;

    public static void reloadConfig() {
        config = YamlConfigurations.update(CONFIG_PATH, IconConfig.class);
    }

    public record IconEntry(Key itemType, @Nullable Key itemModel) {
    }

    @Configuration
    private static class IconConfig {

        IconEntry blankSlot = new IconEntry(Key.key("white_stained_glass_pane"), null);
        IconEntry exitButton = new IconEntry(Key.key("redstone_block"), null);
        IconEntry confirmPart = new IconEntry(Key.key("green_stained_glass_pane"), null);
        IconEntry denyPart = new IconEntry(Key.key("red_stained_glass_pane"), null);

        @Comment("Player Head `material` is discarded as it will always be `PLAYER_HEAD`")
        IconEntry playerHead = new IconEntry(Key.key("player_head"), null);

        @Comment("Arrows will only have color if they are a type of leather armor.")
        IconEntry leftArrow = new IconEntry(Key.key("redstone_block"), null);
        IconEntry rightArrow = new IconEntry(Key.key("emerald_block"), null);

    }

}
