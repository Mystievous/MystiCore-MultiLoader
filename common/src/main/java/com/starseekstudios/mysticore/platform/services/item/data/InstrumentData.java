package com.starseekstudios.mysticore.platform.services.item.data;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

public record InstrumentData(
        SoundEventData soundEvent,
        float useDuration,
        float range,
        int durabilityDamage,
        Component description
) {
    public InstrumentData(
            Key location,
            float useDuration,
            float range,
            int durabilityDamage,
            Component description
    ) {
        this(
                new SoundEventData(location),
                useDuration,
                range,
                durabilityDamage,
                description
        );
    }
}
