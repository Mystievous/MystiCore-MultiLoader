package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionSet;

/** Answers custom permission IDs (Permission.Atom) through the platform permission helper */
public record MystiCorePermissionSet(ServerPlayer player) implements PermissionSet {

    @Override
    public boolean hasPermission(Permission permission) {
        if (permission instanceof Permission.Atom atom
                && !atom.id().getNamespace().equals("minecraft")) {
            String node = MinecraftPermissionHelper.toPermissionString(atom);
            try {
                return Services.PERMISSION.hasPermission(PlayerWrapper.of(player), node);
            } catch (RuntimeException e) {
                // Checked while building the player's command tree on login
                // Any exception here would kick them from the server, so we deny instead.
                Constants.LOG.error("Permission check for '{}' failed", node, e);
                return false;
            }
        }

        // Return false for anything that's vanilla. Vanilla handles its own permissions,
        // like op levels.
        return false;
    }
}
