package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IPermissionHelper;

import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;

import java.util.function.Predicate;

public abstract class MinecraftPermissionHelper implements IPermissionHelper {

    @Override
    @SuppressWarnings("unchecked")
    public <T> Predicate<T> commandPredicate(String permission) {
        if (permission == null) {
            return (Predicate<T>) (Predicate<?>) PermissionProviderCheck.ALWAYS_PASS;
        }
        return (Predicate<T>)
                (Predicate<?>)
                        Commands.hasPermission(new PermissionCheck.Require(toAtom(permission)));
    }

    /** "mysticore.wand" -> mysticore:wand */
    public static Permission.Atom toAtom(String permission) {
        int dot = permission.indexOf('.');
        Identifier id =
                dot < 0
                        ? Identifier.fromNamespaceAndPath(Constants.MOD_ID, permission)
                        : Identifier.fromNamespaceAndPath(
                                permission.substring(0, dot), permission.substring(dot + 1));
        return Permission.Atom.create(id);
    }

    /** mysticore:wand -> "mysticore.wand" */
    public static String toPermissionString(Permission.Atom atom) {
        return atom.id().getNamespace() + "." + atom.id().getPath();
    }
}
