package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.InstrumentData;
import com.starseekstudios.mysticore.platform.services.item.data.SoundEventData;
import com.starseekstudios.mysticore.text.Serialize;
import com.starseekstudios.mysticore.util.MinecraftConversions;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.InstrumentComponent;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class InstrumentConverter implements DataConverter<InstrumentData, InstrumentComponent> {

    private final Supplier<RegistryAccess> registryAccessSupplier;

    public InstrumentConverter(Supplier<RegistryAccess> registryAccessSupplier) {
        this.registryAccessSupplier = registryAccessSupplier;
    }

    @Override
    public InstrumentComponent encode(InstrumentData data) {
        var registryAccess = registryAccessSupplier.get();
        var soundRegistry = registryAccess.lookupOrThrow(Registries.SOUND_EVENT);

        var soundLocation = MinecraftConversions.keyToIdentifier(data.soundEvent().location());
        var fixedRange = data.soundEvent().fixedRange();
        var soundEvent = soundHolder(soundRegistry, soundLocation, fixedRange);

        return new InstrumentComponent(
                Holder.direct(
                        new net.minecraft.world.item.Instrument(
                                soundEvent,
                                data.useDuration(),
                                data.range(),
                                data.durabilityDamage(),
                                Serialize.toMC(data.description())
                        )
                )
        );
    }

    @Override
    public InstrumentData decode(InstrumentComponent nativeValue) {
        var instrument = nativeValue.instrument().value();
        var soundEvent = instrument.soundEvent().value();
        var useDuration = instrument.useDuration();
        var range = instrument.range();
        var durabilityDamage = instrument.durabilityDamage();
        var description = instrument.description();
        return new InstrumentData(
                new SoundEventData(
                        MinecraftConversions.identifierToKey(soundEvent.location()),
                        soundEvent.fixedRange().orElse(null)
                ),
                useDuration,
                range,
                durabilityDamage,
                Serialize.toAdventure(description)
        );
    }

    private static Holder<net.minecraft.sounds.SoundEvent> soundHolder(
            HolderLookup.RegistryLookup<net.minecraft.sounds.SoundEvent> registry,
            Identifier id,
            @Nullable Float fixedRange
    ) {
        if (fixedRange != null) {
            return Holder.direct(net.minecraft.sounds.SoundEvent.createFixedRangeEvent(id, fixedRange));
        }
        var registered = registry.get(ResourceKey.create(Registries.SOUND_EVENT, id));
        if (registered.isPresent()) {
            return registered.get();
        }
        return Holder.direct(net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id));
    }
}
