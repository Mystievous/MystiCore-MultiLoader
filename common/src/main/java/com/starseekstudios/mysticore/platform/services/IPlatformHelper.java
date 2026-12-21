package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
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

    /** Returns all online players. */
    Collection<PlayerWrapper> getOnlinePlayers();

    /** Returns all players (online and offline). */
    Collection<IPlayerIdentity> getAllPlayers();

    /** Gets a player by UUID (online or offline). */
    Optional<IPlayerIdentity> getPlayer(UUID uuid);

    /** Gets a player by name (online or offline). */
    Optional<IPlayerIdentity> getPlayer(String name);

    /** Gets an online player by UUID. */
    Optional<PlayerWrapper> getOnlinePlayer(UUID uuid);

    /** Gets an online player by name. */
    Optional<PlayerWrapper> getOnlinePlayer(String name);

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

    /**
     * Gets the config folder for a mod. {@code config/[modId]} on Fabric and NeoForge,
     * and the plugin's data folder {@code plugins/[plugin name]} on Paper.
     *
     * @param modId the mod's id, used for the folder name on Fabric and NeoForge.
     * @param owner any class from the mod, used to find the plugin on Paper.
     */
    Path getConfigPath(String modId, Class<?> owner);
}
