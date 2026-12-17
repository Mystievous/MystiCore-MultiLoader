package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;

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
    public Component getName(Object nativePlayer) {
        if (nativePlayer instanceof Player player) {
            return player.displayName();
        }
        OfflinePlayer offlinePlayer = (OfflinePlayer) nativePlayer;
        String name = offlinePlayer.getName();
        return Component.text(name != null ? name : "Unknown");
    }

    @Override
    public UUID getUUID(Object nativePlayer) {
        OfflinePlayer offlinePlayer = (OfflinePlayer) nativePlayer;
        return offlinePlayer.getUniqueId();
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
        return fromBukkitGameMode(player.getGameMode());
    }

    @Override
    public void setGameMode(Object nativePlayer, GameMode mode) {
        Player player = (Player) nativePlayer;
        player.setGameMode(toBukkitGameMode(mode));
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
                new LocationWrapper(
                        worldKey,
                        loc.getX(),
                        loc.getY(),
                        loc.getZ(),
                        loc.getYaw(),
                        loc.getPitch()));
    }

    @Override
    public void setRespawnLocation(Object nativePlayer, LocationWrapper location, boolean force) {
        Player player = (Player) nativePlayer;
        if (location == null) {
            player.setRespawnLocation(null, force);
            return;
        }
        NamespacedKey namespacedKey =
                new NamespacedKey(location.worldKey().namespace(), location.worldKey().value());
        World world = Bukkit.getWorld(namespacedKey);
        if (world == null) {
            throw new IllegalArgumentException("Unknown world: " + location.worldKey());
        }
        Location bukkitLoc =
                new Location(
                        world,
                        location.x(),
                        location.y(),
                        location.z(),
                        location.yaw(),
                        location.pitch());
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
        if (nativePlayer instanceof Player player) {
            return player.getName();
        }
        OfflinePlayer offlinePlayer = (OfflinePlayer) nativePlayer;
        String name = offlinePlayer.getName();
        return name != null ? name : "Unknown";
    }

    // --- Utility ---

    private static org.bukkit.GameMode toBukkitGameMode(GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> org.bukkit.GameMode.SURVIVAL;
            case CREATIVE -> org.bukkit.GameMode.CREATIVE;
            case ADVENTURE -> org.bukkit.GameMode.ADVENTURE;
            case SPECTATOR -> org.bukkit.GameMode.SPECTATOR;
        };
    }

    private static GameMode fromBukkitGameMode(org.bukkit.GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> GameMode.SURVIVAL;
            case CREATIVE -> GameMode.CREATIVE;
            case ADVENTURE -> GameMode.ADVENTURE;
            case SPECTATOR -> GameMode.SPECTATOR;
        };
    }
}
