package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPermissionHelper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public class NeoForgePermissionHelper implements IPermissionHelper {

    private boolean isLuckPermsLoaded = false;

    public void setLuckPermsLoaded() {
        isLuckPermsLoaded = true;
    }

    @Override
    public boolean hasPermission(PlayerWrapper playerWrapper, String permission) {
        LuckPerms luckPerms = luckPerms();
        if (luckPerms == null) {
            ServerPlayer player = playerWrapper.getNative();
            return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        }
        User user = luckPerms.getUserManager().getUser(playerWrapper.getUUID());
        if (user != null) {
            return user.getCachedData().getPermissionData().checkPermission(permission).asBoolean();
        }
        return false;
    }

    /** The LuckPerms API, or null if it isn't installed or running (doesn't run in singleplayer) */
    private LuckPerms luckPerms() {
        if (!isLuckPermsLoaded) {
            return null;
        }
        try {
            return LuckPermsProvider.get();
        } catch (IllegalStateException e) {
            return null;
        }
    }
}
