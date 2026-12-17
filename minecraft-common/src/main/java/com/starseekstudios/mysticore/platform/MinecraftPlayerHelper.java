package com.starseekstudios.mysticore.platform;

import static com.starseekstudios.mysticore.text.Serialize.toAdventure;

import com.mojang.authlib.GameProfile;
import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.StockMenu;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;

import java.util.Optional;
import java.util.UUID;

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
            case CRAFTING ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new CraftingMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.crafting")));
            case ANVIL ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new AnvilMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.repair")));
            case ENCHANTING ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new EnchantmentMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.enchant")));
            case GRINDSTONE ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new GrindstoneMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.grindstone_title")));
            case LOOM ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new LoomMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.loom")));
            case SMITHING ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new SmithingMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.upgrade")));
            case STONECUTTER ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new StonecutterMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.stonecutter")));
            case CARTOGRAPHY ->
                    player.openMenu(
                            new SimpleMenuProvider(
                                    (id, inv, p) -> new CartographyTableMenu(id, inv),
                                    net.minecraft.network.chat.Component.translatable(
                                            "container.cartography_table")));
            case ENDER_CHEST -> {
                var enderChest = player.getEnderChestInventory();
                player.openMenu(
                        new SimpleMenuProvider(
                                (id, inv, p) -> ChestMenu.threeRows(id, inv, enderChest),
                                net.minecraft.network.chat.Component.translatable(
                                        "container.enderchest")));
            }
        }
    }

    @Override
    public GameMode getGameMode(Object nativePlayer) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        return fromGameType(player.gameMode.getGameModeForPlayer());
    }

    @Override
    public void setGameMode(Object nativePlayer, GameMode mode) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        player.setGameMode(toGameType(mode));
    }

    @Override
    public Optional<LocationWrapper> getRespawnLocation(Object nativePlayer) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        ServerPlayer.RespawnConfig config = player.getRespawnConfig();
        if (config == null) {
            return Optional.empty();
        }
        var respawnData = config.respawnData();
        BlockPos pos = respawnData.pos();
        Key worldKey = identifierToKey(respawnData.dimension().identifier());
        return Optional.of(
                new LocationWrapper(
                        worldKey,
                        pos.getX() + 0.5,
                        pos.getY(),
                        pos.getZ() + 0.5,
                        respawnData.yaw(),
                        respawnData.pitch()));
    }

    @Override
    public void setRespawnLocation(Object nativePlayer, LocationWrapper location, boolean force) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        if (location == null) {
            player.setRespawnPosition(null, false);
            return;
        }
        Identifier id = keyToIdentifier(location.worldKey());
        ResourceKey<Level> dimensionKey = ResourceKey.create(Registries.DIMENSION, id);
        BlockPos pos =
                new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        var respawnData =
                LevelData.RespawnData.of(dimensionKey, pos, location.yaw(), location.pitch());
        player.setRespawnPosition(new ServerPlayer.RespawnConfig(respawnData, force), false);
    }

    @Override
    public void setSpectatorTarget(Object nativePlayer, Object nativeEntity) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        net.minecraft.world.entity.Entity entity = (net.minecraft.world.entity.Entity) nativeEntity;
        player.setCamera(entity);
    }

    @Override
    public Optional<EntityWrapper> getSpectatorTarget(Object nativePlayer) {
        ServerPlayer player = (ServerPlayer) nativePlayer;
        net.minecraft.world.entity.Entity camera = player.getCamera();
        if (camera == player) {
            return Optional.empty();
        }
        return Optional.of(EntityWrapper.of(camera));
    }

    @Override
    public String getNameString(Object nativePlayer) {
        if (nativePlayer instanceof GameProfile profile) {
            return profile.name();
        }
        ServerPlayer player = (ServerPlayer) nativePlayer;
        return player.getGameProfile().name();
    }

    // --- Utility ---

    private static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    private static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    private static GameType toGameType(GameMode mode) {
        return switch (mode) {
            case SURVIVAL -> GameType.SURVIVAL;
            case CREATIVE -> GameType.CREATIVE;
            case ADVENTURE -> GameType.ADVENTURE;
            case SPECTATOR -> GameType.SPECTATOR;
        };
    }

    private static GameMode fromGameType(GameType type) {
        return switch (type) {
            case SURVIVAL -> GameMode.SURVIVAL;
            case CREATIVE -> GameMode.CREATIVE;
            case ADVENTURE -> GameMode.ADVENTURE;
            case SPECTATOR -> GameMode.SPECTATOR;
        };
    }
}
