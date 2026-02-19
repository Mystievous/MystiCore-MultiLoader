package com.starseekstudios.mysticore;

import org.bukkit.plugin.java.JavaPlugin;

public class MystiCorePaper extends JavaPlugin {
    @Override
    public void onEnable() {
        Constants.LOG.info("Hello Paper world!");
        CommonClass.init();
    }
}
