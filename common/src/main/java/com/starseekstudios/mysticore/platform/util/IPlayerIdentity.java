package com.starseekstudios.mysticore.platform.util;

import net.kyori.adventure.text.Component;

import java.util.UUID;

public interface IPlayerIdentity {

    UUID getUUID();

    Component getName();
}
