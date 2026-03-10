package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Returns all online players as an audience
     *
     * @return The audience
     */
    Collection<PlayerWrapper> getOnlinePlayers();

    Collection<PlayerWrapper> getAllPlayers();

    Optional<PlayerWrapper> getPlayer(UUID uuid);

    Optional<PlayerWrapper> getPlayer(String name);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {

        return isDevelopmentEnvironment() ? "development" : "production";
    }

    Path getConfigPath();
}