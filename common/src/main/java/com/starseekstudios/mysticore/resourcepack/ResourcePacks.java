package com.starseekstudios.mysticore.resourcepack;

import com.starseekstudios.mysticore.Constants;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Resource packs served to any players that join, in order of registration after MystiCore's pack (late packs take priority)
 */
public final class ResourcePacks {

    // All registered at startup, read by web server later for serving
    // Using CopyOnWriteArrayList to prevent concurrent modification
    private static final List<RegisteredPack> PACKS = new CopyOnWriteArrayList<>();

    private ResourcePacks() {}

    /**
     * Registers a resource pack zip bundled in a jar.
     *
     * @param id the mod's ID
     * @param owner a class from the same jar, used to find the zip
     * @param resourcePath the zip's path in the jar, i.e. {@code "mymod-resourcepack.zip"}
     */
    public static void register(String id, Class<?> owner, String resourcePath) {
        byte[] data;
        try (InputStream in = owner.getResourceAsStream("/" + resourcePath)) {
            if (in == null) {
                Constants.LOG.warn("Resource pack {} not found at {}", id, resourcePath);
                return;
            }
            data = in.readAllBytes();
        } catch (IOException e) {
            Constants.LOG.error("Could not read resource pack {}", id, e);
            return;
        }

        if (!hasAssets(data)) {
            Constants.LOG.debug("Resource pack {} has no assets, skipping...", id);
            return;
        }

        UUID uuid = UUID.nameUUIDFromBytes(("mysticore:resourcepack:" + id).getBytes(StandardCharsets.UTF_8));
        RegisteredPack pack = new RegisteredPack(id, uuid, sha1(data), data);
        PACKS.removeIf(p -> p.id().equals(id));
        if (id.equals(Constants.MOD_ID)) {
            // Always add MystiCore's pack to the front, so any mod overrides it
            PACKS.add(0, pack);
        } else {
            PACKS.add(pack);
        }
        Constants.LOG.info("Registered resource pack {} ({} bytes, sha1 {})", id, data.length, pack.sha1());
    }

    private static boolean hasAssets(byte[] zip) {
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip))) {
            for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                if (!entry.isDirectory() && entry.getName().startsWith("assets/")) {
                    return true;
                }
            }
        } catch (IOException e) {
            Constants.LOG.error("Could not read resource pack zip", e);
        }
        return false;
    }

    public static List<RegisteredPack> all() {
        return List.copyOf(PACKS);
    }

    private static String sha1(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(data));
        } catch (NoSuchAlgorithmException e) {
            // SHA-1 is always supported in Java
            throw new IllegalStateException(e);
        }
    }

}
