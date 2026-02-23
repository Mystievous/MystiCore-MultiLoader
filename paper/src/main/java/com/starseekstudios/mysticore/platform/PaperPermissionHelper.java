package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPermissionHelper;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import org.bukkit.entity.Player;

public class PaperPermissionHelper implements IPermissionHelper {

    @Override
    public boolean hasPermission(PlayerWrapper playerWrapper, String permission) {
        return playerWrapper.<Player>getNative().hasPermission(permission);
    }

}
