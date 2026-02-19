package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.platform.FabricPlatformHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class MystiCore implements ModInitializer {

    @Override
    public void onInitialize() {
        Constants.LOG.info("Hello Fabric world!");
        MinecraftCommonClass.init();

        ServerLifecycleEvents.SERVER_STARTING.register(FabricPlatformHelper::setServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> FabricPlatformHelper.setServer(null));
    }
}
