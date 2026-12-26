package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;
import com.starseekstudios.mysticore.util.PaperConversions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class PaperPlayerHelper implements IPlayerHelper {
    @Override
    public Object playerFromCommandSource(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getSender();
    }

    @Override
    public boolean isCommandFromPlayer(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getSender() instanceof Player;
    }

    @Override
    public void giveItemStack(Object nativePlayer, ItemStackWrapper stack) {
        Player player = (Player) nativePlayer;
        player.give((ItemStack) stack.getNative());
    }

    @Override
    public void putItemStack(Object nativePlayer, int slot, ItemStackWrapper stack) {
        Player player = (Player) nativePlayer;
        player.getInventory().setItem(slot, stack.getNative());
    }

    @Override
    public void putItemStack(Object nativePlayer, EquipmentSlot slot, ItemStackWrapper stack) {
        Player player = (Player) nativePlayer;
        player.getInventory().setItem(PaperConversions.toBukkitSlot(slot), stack.getNative());
    }

    @Override
    public Component getName(Object nativePlayer) {
        return ((Player) nativePlayer).displayName();
    }

    @Override
    public UUID getUUID(Object nativePlayer) {
        return ((Player) nativePlayer).getUniqueId();
    }

    @Override
    public Audience toAudience(Object nativePlayer) {
        return (Player) nativePlayer;
    }

    @Override
    public void openMenu(Object nativePlayer, StockMenu menu) {
        Player player = (Player) nativePlayer;
        switch (menu) {
            case CRAFTING -> player.openInventory(MenuType.CRAFTING.create(player));
            case ANVIL -> player.openInventory(MenuType.ANVIL.create(player));
            case ENCHANTING -> player.openInventory(MenuType.ENCHANTMENT.create(player));
            case GRINDSTONE -> player.openInventory(MenuType.GRINDSTONE.create(player));
            case LOOM -> player.openInventory(MenuType.LOOM.create(player));
            case SMITHING -> player.openInventory(MenuType.SMITHING.create(player));
            case STONECUTTER -> player.openInventory(MenuType.STONECUTTER.create(player));
            case CARTOGRAPHY -> player.openInventory(MenuType.CARTOGRAPHY_TABLE.create(player));
            case ENDER_CHEST -> player.openInventory(player.getEnderChest());
        }
    }

    @Override
    public GameMode getGameMode(Object nativePlayer) {
        Player player = (Player) nativePlayer;
        return PaperConversions.fromBukkitGameMode(player.getGameMode());
    }

    @Override
    public void setGameMode(Object nativePlayer, GameMode mode) {
        Player player = (Player) nativePlayer;
        player.setGameMode(PaperConversions.toBukkitGameMode(mode));
    }

    @Override
    public void kick(Object nativePlayer, @Nullable Component message) {
        ((Player) nativePlayer).kick(message);
    }

    @Override
    public Optional<LocationWrapper> getRespawnLocation(Object nativePlayer) {
        Player player = (Player) nativePlayer;
        Location loc = player.getRespawnLocation();
        if (loc == null || loc.getWorld() == null) {
            return Optional.empty();
        }
        World world = loc.getWorld();
        Key worldKey = Key.key(world.key().namespace(), world.key().value());
        return Optional.of(
                new LocationWrapper(worldKey, loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch())
        );
    }

    @Override
    public void setRespawnLocation(Object nativePlayer, LocationWrapper location, boolean force) {
        Player player = (Player) nativePlayer;
        if (location == null) {
            player.setRespawnLocation(null, force);
            return;
        }
        NamespacedKey namespacedKey = new NamespacedKey(location.worldKey().namespace(), location.worldKey().value());
        World world = Bukkit.getWorld(namespacedKey);
        if (world == null) {
            throw new IllegalArgumentException("Unknown world: " + location.worldKey());
        }
        Location bukkitLoc = new Location(
                world,
                location.x(),
                location.y(),
                location.z(),
                location.yaw(),
                location.pitch()
        );
        player.setRespawnLocation(bukkitLoc, force);
    }

    @Override
    public void setSpectatorTarget(Object nativePlayer, Object nativeEntity) {
        Player player = (Player) nativePlayer;
        Entity entity = (Entity) nativeEntity;
        player.setSpectatorTarget(entity);
    }

    @Override
    public Optional<EntityWrapper> getSpectatorTarget(Object nativePlayer) {
        Player player = (Player) nativePlayer;
        Entity target = player.getSpectatorTarget();
        if (target == null) {
            return Optional.empty();
        }
        return Optional.of(EntityWrapper.of(target));
    }

    @Override
    public String getNameString(Object nativePlayer) {
        return ((Player) nativePlayer).getName();
    }
}
