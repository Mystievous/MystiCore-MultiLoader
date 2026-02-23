package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IPermissionHelper;
import com.starseekstudios.mysticore.platform.utils.PlayerWrapper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NeoForgePermissionHelper implements IPermissionHelper {

    private static final Permission fallbackPermission = new Permission.HasCommandLevel(PermissionLevel.OWNERS);

    private static boolean defaultResolver(Player player, UUID uuid, PermissionDynamicContext<?>[] permissionDynamicContexts) {
        return player != null && player.permissions().hasPermission(fallbackPermission);
    }

    private final Map<String, PermissionNode<Boolean>> permissions = new HashMap<>();

    public void registerPermission(String permission) {
        if (permissions.containsKey(permission)) {
            permissions.get(permission);
            return;
        }
        PermissionNode<Boolean> permissionNode = new PermissionNode<>(Constants.MOD_ID, permission, PermissionTypes.BOOLEAN, NeoForgePermissionHelper::defaultResolver);
        permissions.put(permission, permissionNode);
    }

    public Collection<PermissionNode<Boolean>> getPermissions() {
        return permissions.values();
    }

    @Override
    public boolean hasPermission(PlayerWrapper playerWrapper, String permission) {
        ServerPlayer player = playerWrapper.getNative();
        if (!permissions.containsKey(permission)) {
            Constants.LOG.warn("Permission '{}' is not registered with NeoForge!", permission);
            return player.permissions().hasPermission(fallbackPermission);
        }
        var permissionNode = permissions.get(permission);
        return PermissionAPI.getPermission(player, permissionNode);
    }
}
