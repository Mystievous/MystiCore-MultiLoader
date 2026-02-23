package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;

public interface IPermissionHelper {

    boolean hasPermission(PlayerWrapper playerWrapper, String permission);

}
