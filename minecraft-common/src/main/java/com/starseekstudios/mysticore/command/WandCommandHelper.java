package com.starseekstudios.mysticore.command;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.item.ItemStackWrapper;
import net.kyori.adventure.text.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;

import static com.starseekstudios.mysticore.text.Serialize.toMC;

public class WandCommandHelper {

    public static boolean isWand(ItemStack stack) {
        ItemStackWrapper wrapper = ItemStackWrapper.of(stack);
        return wrapper.isType("minecraft:stick") && wrapper.hasTag(Constants.WAND_TAG_KEY);
    }

    public static void openWandGui(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (syncId, inventory, p) -> ChestMenu.threeRows(syncId, inventory),
                toMC(Component.text("Trash Can"))
        ));
    }
}
