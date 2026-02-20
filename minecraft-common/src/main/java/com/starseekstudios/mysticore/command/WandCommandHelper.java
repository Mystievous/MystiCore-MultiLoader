package com.starseekstudios.mysticore.command;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.item.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.MinecraftItemStackService;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class WandCommandHelper {

    public static ItemStack createWandItem() {
        return ItemStackWrapper.create("minecraft:stick")
                .displayName(Component.text("Magic Wand"))
                .withBoolean(Constants.WAND_TAG_KEY, true)
                .getNative();
    }

    public static void giveWand(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) return;
        ItemStack wand = createWandItem();
        if (!player.getInventory().add(wand)) {
            player.drop(wand, false);
        }
    }

    public static boolean isWand(ItemStack stack) {
        ItemStackWrapper wrapper = ItemStackWrapper.of(stack);
        return wrapper.isType("minecraft:stick") && wrapper.hasTag(Constants.WAND_TAG_KEY);
    }

    public static void openWandGui(ServerPlayer player) {
        player.sendSystemMessage(MinecraftItemStackService.toMC(Component.text("You are now wand!")));
//        player.openMenu(new SimpleMenuProvider(
//                (syncId, inventory, p) -> ChestMenu.threeRows(syncId, inventory),
//                net.minecraft.network.chat.Component.literal("Wand Menu")
//        ));
    }
}
