package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class MysticoreMinecraft {

    public static volatile MinecraftServer server;

    public static MinecraftServer getServer() {
        if (server == null) {
            throw new IllegalStateException("Mod has not been initialized!");
        }
        return server;
    }

    public static void init() {
        MysticoreCommon.init();
    }

    public static Collection<IPlayerIdentity> getAllRegisteredPlayers() {
        MinecraftServer srv = getServer();
        Path playerDataDir = srv.getWorldPath(LevelResource.PLAYER_DATA_DIR);

        if (!Files.isDirectory(playerDataDir)) {
            return List.of();
        }

        List<IPlayerIdentity> players = new ArrayList<>();
        ProfileResolver profileResolver = srv.services().profileResolver();

        try (Stream<Path> files = Files.list(playerDataDir)) {
            files.filter(p -> p.toString().endsWith(".dat")).forEach(path -> {
                String fileName = path.getFileName().toString();
                String uuidStr = fileName.substring(0, fileName.length() - 4);
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    ServerPlayer onlinePlayer = srv.getPlayerList().getPlayer(uuid);
                    if (onlinePlayer != null) {
                        players.add(PlayerWrapper.of(onlinePlayer));
                    } else {
                        profileResolver.fetchById(uuid)
                                .ifPresent(
                                        profile -> players.add(OfflinePlayerWrapper.of(profile.id(), profile.name()))
                                );
                    }
                } catch (IllegalArgumentException ignored) {
                }
            });
        } catch (IOException e) {
            Constants.LOG.error("Failed to read player data directory", e);
        }

        return players;
    }

    public static Optional<IPlayerIdentity> getPlayerByUUID(UUID uuid) {
        MinecraftServer srv = getServer();

        ServerPlayer onlinePlayer = srv.getPlayerList().getPlayer(uuid);
        if (onlinePlayer != null) {
            return Optional.of(PlayerWrapper.of(onlinePlayer));
        }

        return srv.services()
                .profileResolver()
                .fetchById(uuid)
                .map(profile -> OfflinePlayerWrapper.of(profile.id(), profile.name()));
    }

    public static Optional<IPlayerIdentity> getPlayerByName(String name) {
        MinecraftServer srv = getServer();

        ServerPlayer onlinePlayer = srv.getPlayerList().getPlayerByName(name);
        if (onlinePlayer != null) {
            return Optional.of(PlayerWrapper.of(onlinePlayer));
        }

        return srv.services()
                .profileResolver()
                .fetchByName(name)
                .map(profile -> OfflinePlayerWrapper.of(profile.id(), profile.name()));
    }

    public static Optional<PlayerWrapper> getOnlinePlayerByUUID(UUID uuid) {
        MinecraftServer srv = getServer();
        ServerPlayer onlinePlayer = srv.getPlayerList().getPlayer(uuid);
        return onlinePlayer != null ? Optional.of(PlayerWrapper.of(onlinePlayer)) : Optional.empty();
    }

    public static Optional<PlayerWrapper> getOnlinePlayerByName(String name) {
        MinecraftServer srv = getServer();
        ServerPlayer onlinePlayer = srv.getPlayerList().getPlayerByName(name);
        return onlinePlayer != null ? Optional.of(PlayerWrapper.of(onlinePlayer)) : Optional.empty();
    }
}
