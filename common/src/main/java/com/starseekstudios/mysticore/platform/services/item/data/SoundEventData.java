package com.starseekstudios.mysticore.platform.services.item.data;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

public record SoundEventData(Key location, @Nullable Float fixedRange) {
    public SoundEventData(Key location) {
        this(location, null);
    }
}
