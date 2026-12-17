package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.LocationWrapper;

import net.kyori.adventure.key.Key;

public interface IBlockHelper {

    Key getBlockType(LocationWrapper location);

    void setBlockType(LocationWrapper location, Key blockType);

    void setBlockType(LocationWrapper location, Key blockType, boolean applyPhysics);
}
