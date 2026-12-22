package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/** Provides helper methods for working with the server's state. */
public interface IServerHelper {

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

    boolean isWhitelistEnabled();

    void setWhitelistEnabled(boolean enabled);

    /** Gets all players in the whitelist. */
    Collection<IPlayerIdentity> getWhitelist();

    /** Checks if a player is whitelisted. */
    boolean isWhitelisted(IPlayerIdentity player);

    /**
     * Adds a player to the whitelist.
     * Does nothing if they are already on it.
     */
    void addToWhitelist(IPlayerIdentity player);

    /**
     * Removes a player from the whitelist.
     * Does nothing if they are not on it.
     */
    void removeFromWhitelist(IPlayerIdentity player);

}
