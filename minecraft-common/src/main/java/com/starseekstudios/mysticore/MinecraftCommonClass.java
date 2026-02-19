package com.starseekstudios.mysticore;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;

public class MinecraftCommonClass {
    public static void init() {
        CommonClass.init();

        Constants.LOG.info("The ID for diamonds is {}", BuiltInRegistries.ITEM.getKey(Items.DIAMOND));
    }
}
