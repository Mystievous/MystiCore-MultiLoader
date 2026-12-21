package com.starseekstudios.mysticore.platform.services;

import java.nio.file.Path;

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
