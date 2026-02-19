package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.ChestCommand;
import com.starseekstudios.mysticore.command.ChestCommandHelper;
import com.starseekstudios.mysticore.command.HelloCommand;
import com.starseekstudios.mysticore.platform.FabricPlatformHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.kyori.adventure.audience.Audience;

public class MystiCoreFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Constants.LOG.info("Hello Fabric world!");
        MinecraftCommonClass.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(HelloCommand.create(source -> (Audience) source));
            dispatcher.register(ChestCommand.create(ChestCommandHelper::isPlayer, ChestCommandHelper::openChest));
        });

        ServerLifecycleEvents.SERVER_STARTING.register(FabricPlatformHelper::setServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FabricPlatformHelper.setServer(null));
    }
}
