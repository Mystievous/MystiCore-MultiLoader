package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IAudienceHelper;

import net.kyori.adventure.audience.Audience;

public class MinecraftAudienceHelper implements IAudienceHelper {

    @Override
    public Audience fromCommandSource(Object commandSourceStack) {
        return (Audience) commandSourceStack;
    }
}
