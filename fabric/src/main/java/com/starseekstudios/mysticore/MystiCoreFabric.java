package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.*;
import com.starseekstudios.mysticore.command.impl.BrushCommand;
import com.starseekstudios.mysticore.command.impl.ChestCommand;
import com.starseekstudios.mysticore.command.impl.HelloCommand;
import com.starseekstudios.mysticore.command.impl.WandCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

public class MystiCoreFabric implements ModInitializer {

    private static volatile MinecraftServerAudiences adventure;

    public static MinecraftServerAudiences adventure() {
        if (adventure == null) {
            throw new IllegalStateException("Tried to access Adventure without a running server!");
        }
        return adventure;
    }

    @Override
    public void onInitialize() {
        Constants.LOG.info("Hello Fabric world!");
        MinecraftCommonClass.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            for (var command : SimpleCommand.all()) {
                dispatcher.register(command.create());
            }

            dispatcher.register(new ChestCommand().create(ChestCommandHelper::openChest));
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (WandCommandHelper.isWand(player.getItemInHand(hand)) && player instanceof ServerPlayer serverPlayer) {
                WandCommandHelper.openWandGui(serverPlayer);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerLifecycleEvents.SERVER_STARTING.register(server -> adventure = MinecraftServerAudiences.of(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> adventure = null);
    }
}
