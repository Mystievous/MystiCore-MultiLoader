package com.starseekstudios.mysticore;

import com.mojang.authlib.GameProfile;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class MysticoreMinecraft {

    public static volatile MinecraftServer server;

    public static MinecraftServer getServer() {
        if (server == null) {
            throw new IllegalStateException("Fabric mod has not been initialized!");
        }
        return server;
    }

    public static void init() {
        MysticoreCommon.init();
    }

    public static Collection<PlayerWrapper> getAllRegisteredPlayers() {
        MinecraftServer srv = getServer();
        Path playerDataDir = srv.getWorldPath(LevelResource.PLAYER_DATA_DIR);

        if (!Files.isDirectory(playerDataDir)) {
            return List.of();
        }

        List<PlayerWrapper> players = new ArrayList<>();
        ProfileResolver profileResolver = srv.services().profileResolver();

        try (Stream<Path> files = Files.list(playerDataDir)) {
            files.filter(p -> p.toString().endsWith(".dat"))
                    .forEach(path -> {
                        String fileName = path.getFileName().toString();
                        String uuidStr = fileName.substring(0, fileName.length() - 4);
                        try {
                            UUID uuid = UUID.fromString(uuidStr);
                            // Check if this player is online
                            ServerPlayer onlinePlayer = srv.getPlayerList().getPlayer(uuid);
                            if (onlinePlayer != null) {
                                players.add(PlayerWrapper.of(onlinePlayer));
                            } else {
                                profileResolver.fetchById(uuid).ifPresent(profile ->
                                        players.add(PlayerWrapper.of(profile)));
                            }
                        } catch (IllegalArgumentException ignored) {
                            // Not a valid UUID filename, skip
                        }
                    });
        } catch (IOException e) {
            Constants.LOG.error("Failed to read player data directory", e);
        }

        return players;
    }

    public static Optional<PlayerWrapper> getPlayerByUUID(UUID uuid) {
        MinecraftServer srv = getServer();

        // Check online players first
        ServerPlayer onlinePlayer = srv.getPlayerList().getPlayer(uuid);
        if (onlinePlayer != null) {
            return Optional.of(PlayerWrapper.of(onlinePlayer));
        }

        // Fall back to profile resolver (cached, may call Mojang API)
        return srv.services().profileResolver().fetchById(uuid)
                .map(PlayerWrapper::of);
    }

    public static Optional<PlayerWrapper> getPlayerByName(String name) {
        MinecraftServer srv = getServer();

        // Check online players first
        ServerPlayer onlinePlayer = srv.getPlayerList().getPlayerByName(name);
        if (onlinePlayer != null) {
            return Optional.of(PlayerWrapper.of(onlinePlayer));
        }

        // Fall back to profile resolver (cached, may call Mojang API)
        return srv.services().profileResolver().fetchByName(name)
                .map(PlayerWrapper::of);
    }
}
