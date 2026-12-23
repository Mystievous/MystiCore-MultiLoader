package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.IAudienceHelper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;

public class MinecraftAudienceHelper implements IAudienceHelper {

    @Override
    public Audience fromCommandSource(Object commandSourceStack) {
        return (Audience) commandSourceStack;
    }

    @Override
    public Audience server() {
        return MinecraftServerAudiences.of(MysticoreMinecraft.getServer()).all();
    }
}
