package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;

import java.util.function.Predicate;

public interface IPermissionHelper {

    boolean hasPermission(PlayerWrapper playerWrapper, String permission);

    default <T> Predicate<T> commandPredicate(String permission) {
        return (T commandSourceStack) -> {
            try {
                PlayerWrapper player = PlayerWrapper.fromCommandSource(commandSourceStack);
                return Services.PERMISSION.hasPermission(player, permission);
            } catch (ClassCastException | IllegalArgumentException | NullPointerException e) {
                return false;
            }
        };
    }

}
