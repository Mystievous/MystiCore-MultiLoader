package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.item.CustomItems;
import com.starseekstudios.mysticore.platform.Services;

public class CommonClass {
    public static void init() {
        Constants.LOG.info("Hello from Common init on {}! We are currently in a {} environment!",
                Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());

        CustomItems.register();
    }
}
