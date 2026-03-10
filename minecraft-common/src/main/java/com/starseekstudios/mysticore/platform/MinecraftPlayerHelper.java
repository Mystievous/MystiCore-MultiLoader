package com.starseekstudios.mysticore.platform;

import com.mojang.authlib.GameProfile;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.*;

import java.util.UUID;

import static com.starseekstudios.mysticore.text.Serialize.toAdventure;

public class MinecraftPlayerHelper implements IPlayerHelper {

    @Override
    public Object playerFromCommandSource(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getPlayer();
    }

    @Override
    public boolean isCommandFromPlayer(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.isPlayer();
    }

    @Override
    public void giveItemStack(Object nativePlayer, ItemStackWrapper stack) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        player.addItem(stack.getNative());
    }

    @Override
    public Component getName(Object nativePlayer) {
        if (nativePlayer instanceof GameProfile profile) {
            return Component.text(profile.name());
        }
        ServerPlayer player = (ServerPlayer) nativePlayer;
        return toAdventure(player.getDisplayName());
    }

    @Override
    public UUID getUUID(Object nativePlayer) {
        if (nativePlayer instanceof GameProfile profile) {
            return profile.id();
        }
        ServerPlayer player = (ServerPlayer) nativePlayer;
        return player.getUUID();
    }

    @Override
    public Audience toAudience(Object nativePlayer) {
        return (Audience) nativePlayer;
    }

    @Override
    public void openMenu(Object nativePlayer, StockMenu menu) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        switch (menu) {
            case CRAFTING -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new CraftingMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.crafting")));
            case ANVIL -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new AnvilMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.repair")));
            case ENCHANTING -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new EnchantmentMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.enchant")));
            case GRINDSTONE -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new GrindstoneMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.grindstone_title")));
            case LOOM -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new LoomMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.loom")));
            case SMITHING -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new SmithingMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.upgrade")));
            case STONECUTTER -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new StonecutterMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.stonecutter")));
            case CARTOGRAPHY -> player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new CartographyTableMenu(id, inv),
                    net.minecraft.network.chat.Component.translatable("container.cartography_table")));
            case ENDER_CHEST -> {
                var enderChest = player.getEnderChestInventory();
                player.openMenu(new SimpleMenuProvider(
                        (id, inv, p) -> ChestMenu.threeRows(id, inv, enderChest),
                        net.minecraft.network.chat.Component.translatable("container.enderchest")));
            }
        }
    }
}
