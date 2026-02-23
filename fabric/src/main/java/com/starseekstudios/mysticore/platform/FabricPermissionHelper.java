package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPermissionHelper;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.server.level.ServerPlayer;

public class FabricPermissionHelper implements IPermissionHelper {

    @Override
    public boolean hasPermission(PlayerWrapper playerWrapper, String permission) {
        ServerPlayer player = playerWrapper.getNative();
        return Permissions.check(player, permission);
    }

}
