package com.starseekstudios.mysticore;

import net.minecraft.server.MinecraftServer;

public class MysticoreMinecraft {

    public static volatile MinecraftServer server;

    public static MinecraftServer getServer() {
        if (server == null) {
            throw new IllegalStateException("Fabric mod has not been initialized!");
        }
        return server;
    }

    public static void init() {
        MysticoreCommon.init();
    }
}
