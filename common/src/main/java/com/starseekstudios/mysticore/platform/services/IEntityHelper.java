package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.LocationWrapper;

public interface IEntityHelper {

    LocationWrapper getLocation(Object nativeEntity);
    void teleport(Object nativeEntity, LocationWrapper location);
}
