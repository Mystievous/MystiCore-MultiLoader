package com.starseekstudios.mysticore.platform.services.item.data;

import java.util.List;
import net.kyori.adventure.key.Key;

public sealed interface AllowedEntities {
    record Tag(Key tagKey) implements AllowedEntities {}

    record EntityList(List<Key> entityTypes) implements AllowedEntities {}
}
