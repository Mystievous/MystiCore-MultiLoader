package com.starseekstudios.mysticore.item;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.text.TextUtil;

import net.kyori.adventure.key.Key;

public class CustomItems {

    public static UsableItemManager.UsableItem wand;

    public static void register() {
        wand =
                UsableItemManager.createItem(
                                Key.key(Constants.MOD_ID, "mysticore_wand"),
                                () ->
                                        ItemStackWrapper.create(Key.key("stick"))
                                                .setItemName(TextUtil.formatText("Magic Wand")))
                        .withPermission("mysticore.wand")
                        .withAction(playerWrapper -> {
                            playerWrapper
                                    .toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Woosh magic spell, have some apples!"));
                            playerWrapper.giveItemStack(
                                    ItemStackWrapper.create(
                                            Key.key("apple"),
                                            (int) Math.floor(Math.random() * 20)));
                            playerWrapper.teleport(playerWrapper.getLocation().add(0, 1, 0));
                        });
    }
}
