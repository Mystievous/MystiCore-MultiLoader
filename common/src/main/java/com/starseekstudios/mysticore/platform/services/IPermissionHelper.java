package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import java.util.function.Predicate;

public interface IPermissionHelper {

    boolean hasPermission(PlayerWrapper playerWrapper, String permission);

    <T> Predicate<T> commandPredicate(String permission);
}
