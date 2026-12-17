package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IPermissionHelper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import org.bukkit.entity.Player;

import java.util.function.Predicate;

public class PaperPermissionHelper implements IPermissionHelper {

    @Override
    public boolean hasPermission(PlayerWrapper playerWrapper, String permission) {
        return playerWrapper.<Player>getNative().hasPermission(permission);
    }

    @Override
    public <T> Predicate<T> commandPredicate(String permission) {
        if (permission == null) {
            return t -> true;
        }
        return (T commandSourceStack) -> {
            try {
                PlayerWrapper player = PlayerWrapper.fromCommandSource(commandSourceStack);
                return hasPermission(player, permission);
            } catch (ClassCastException | IllegalArgumentException | NullPointerException e) {
                return false;
            }
        };
    }
}
