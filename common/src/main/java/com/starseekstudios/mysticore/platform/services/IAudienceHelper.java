package com.starseekstudios.mysticore.platform.services;

import net.kyori.adventure.audience.Audience;

public interface IAudienceHelper {

    Audience fromCommandSource(Object commandSourceStack);

}
