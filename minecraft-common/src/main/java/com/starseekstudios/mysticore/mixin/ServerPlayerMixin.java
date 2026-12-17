package com.starseekstudios.mysticore.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.starseekstudios.mysticore.platform.MystiCorePermissionSet;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @ModifyReturnValue(method = "permissions", at = @At("RETURN"))
    private PermissionSet mysticore$withAtoms(PermissionSet original) {
        return original.union(new MystiCorePermissionSet((ServerPlayer) (Object) this));
    }
}
