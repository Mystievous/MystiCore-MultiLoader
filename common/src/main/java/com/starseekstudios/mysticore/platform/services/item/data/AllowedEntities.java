package com.starseekstudios.mysticore.platform.services.item.data;

import net.kyori.adventure.key.Key;

import java.util.List;

public sealed interface AllowedEntities {
    record Tag(Key tagKey) implements AllowedEntities {}

    record EntityList(List<Key> entityTypes) implements AllowedEntities {}
}
