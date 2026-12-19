package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.PotionData;
import com.starseekstudios.mysticore.util.MinecraftConversions;

import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.List;
import java.util.Optional;

public class PotionDataConverter implements DataConverter<PotionData, PotionContents> {

    @Override
    public PotionContents encode(PotionData data) {
        Optional<Holder<Potion>> potion =
                Optional.ofNullable(data.potionType())
                        .flatMap(key ->
                                BuiltInRegistries.POTION.getOptional(
                                        MinecraftConversions.keyToIdentifier(key)))
                        .map(p -> BuiltInRegistries.POTION.wrapAsHolder(p));

        Optional<Integer> customColor = Optional.ofNullable(data.customColor());

        List<MobEffectInstance> effects =
                data.customEffects().stream()
                        .map(effect -> {
                            MobEffect mobEffect =
                                    BuiltInRegistries.MOB_EFFECT
                                            .getOptional(
                                                    MinecraftConversions.keyToIdentifier(
                                                            effect.effectType()))
                                            .orElseThrow(() ->
                                                    new IllegalArgumentException(
                                                            "Unknown effect type: "
                                                                    + effect.effectType()));
                            return new MobEffectInstance(
                                    BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect),
                                    effect.duration(),
                                    effect.amplifier(),
                                    effect.ambient(),
                                    effect.visible(),
                                    effect.showIcon());
                        })
                        .toList();

        return new PotionContents(potion, customColor, effects, Optional.empty());
    }

    @Override
    public PotionData decode(PotionContents contents) {
        Key potionType =
                contents.potion()
                        .map(holder ->
                                MinecraftConversions.identifierToKey(
                                        BuiltInRegistries.POTION.getKey(holder.value())))
                        .orElse(null);

        Integer customColor = contents.customColor().orElse(null);

        List<PotionData.PotionEffectData> effects =
                contents.customEffects().stream()
                        .map(effect -> {
                            Identifier id =
                                    BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
                            return new PotionData.PotionEffectData(
                                    MinecraftConversions.identifierToKey(id),
                                    effect.getDuration(),
                                    effect.getAmplifier(),
                                    effect.isAmbient(),
                                    effect.isVisible(),
                                    effect.showIcon());
                        })
                        .toList();

        return new PotionData(potionType, customColor, effects);
    }
}
