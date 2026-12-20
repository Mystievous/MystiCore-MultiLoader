package com.starseekstudios.mysticore.resourcepack;

import java.util.UUID;

/**
 * A resource pack registered with {@link ResourcePacks}, provided to players
 * from stored memory, if enabled in the config. One resource pack per mod.
 *
 * @param id the registering mod's ID, and also the pack's name in logs.
 * @param uuid stable per-pack ID, so clients replace an older version of the pack instead of stacking them.
 * @param sha1 hex SHA-1 hash of the zip. Used by clients to verify and cache the pack version.
 * @param data the zip file itself.
 */
public record RegisteredPack(String id, UUID uuid, String sha1, byte[] data) {}
