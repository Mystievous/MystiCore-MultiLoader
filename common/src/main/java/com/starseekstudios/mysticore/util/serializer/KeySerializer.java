package com.starseekstudios.mysticore.util.serializer;

import de.exlll.configlib.Serializer;

import net.kyori.adventure.key.Key;

public final class KeySerializer implements Serializer<Key, String> {
    @Override
    public String serialize(Key element) {
        return element.asString();
    }

    @Override
    public Key deserialize(String element) {
        return Key.key(element);
    }
}
