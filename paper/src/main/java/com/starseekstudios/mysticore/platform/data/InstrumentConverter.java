package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.InstrumentData;
import com.starseekstudios.mysticore.platform.services.item.data.SoundEventData;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.MusicInstrument;

public class InstrumentConverter implements DataConverter<InstrumentData, MusicInstrument> {

    @Override
    public MusicInstrument encode(InstrumentData data) {
        var sound = data.soundEvent();
        var soundKey = RegistryKey.SOUND_EVENT.typedKey(sound.location());
        boolean useRegistered = sound.fixedRange() == null
                && RegistryAccess.registryAccess().getRegistry(RegistryKey.SOUND_EVENT).get(soundKey) != null;
        return MusicInstrument.create(
                factory -> {
                    var builder = factory.empty()
                            .duration(data.useDuration())
                            .range(data.range())
                            .durabilityDamage(data.durabilityDamage())
                            .description(data.description());
                    if (useRegistered) {
                        builder.soundEvent(soundKey);
                    } else {
                        builder.soundEvent(
                                s -> s.empty()
                                        .location(data.soundEvent().location())
                                        .fixedRange(data.soundEvent().fixedRange())
                        );
                    }
                }
        );
    }

    @Override
    public InstrumentData decode(MusicInstrument nativeValue) {
        return new InstrumentData(
                new SoundEventData(nativeValue.getSound().location()),
                nativeValue.getDuration(),
                nativeValue.getRange(),
                0,
                nativeValue.description()
        );
    }
}
