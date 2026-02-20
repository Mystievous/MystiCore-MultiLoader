package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.ChestCommand;
import com.starseekstudios.mysticore.command.ChestCommandHelper;
import com.starseekstudios.mysticore.command.HelloCommand;
import com.starseekstudios.mysticore.command.WandCommand;
import com.starseekstudios.mysticore.command.WandCommandHelper;
import com.starseekstudios.mysticore.platform.FabricPlatformHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

public class MystiCoreFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Constants.LOG.info("Hello Fabric world!");
        MinecraftCommonClass.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(HelloCommand.create(source -> source));
            dispatcher.register(ChestCommand.create(ChestCommandHelper::isPlayer, ChestCommandHelper::openChest));
            dispatcher.register(WandCommand.create(ChestCommandHelper::isPlayer, WandCommandHelper::giveWand));
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (WandCommandHelper.isWand(player.getItemInHand(hand)) && player instanceof ServerPlayer serverPlayer) {
                WandCommandHelper.openWandGui(serverPlayer);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        ServerLifecycleEvents.SERVER_STARTING.register(FabricPlatformHelper::setServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FabricPlatformHelper.setServer(null));
    }
}
