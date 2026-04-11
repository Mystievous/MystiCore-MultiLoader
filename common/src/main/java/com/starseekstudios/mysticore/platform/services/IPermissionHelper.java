package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import java.util.function.Predicate;

public interface IPermissionHelper {

    boolean hasPermission(PlayerWrapper playerWrapper, String permission);

    default <T> Predicate<T> commandPredicate(String permission) {
        if (permission == null) {
            return t -> true;
        }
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
