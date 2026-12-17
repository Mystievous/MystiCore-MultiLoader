package com.starseekstudios.mysticore.platform.data;

import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.services.item.data.PotionData;

import io.papermc.paper.datacomponent.item.PotionContents;

import net.kyori.adventure.key.Key;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.List;

public class PotionDataConverter implements DataConverter<PotionData, PotionContents> {

    private static NamespacedKey keyToNamespacedKey(Key key) {
        return new NamespacedKey(key.namespace(), key.value());
    }

    @Override
    public PotionContents encode(PotionData data) {
        var builder = PotionContents.potionContents();

        if (data.potionType() != null) {
            PotionType potionType = Registry.POTION.get(keyToNamespacedKey(data.potionType()));
            if (potionType != null) {
                builder.potion(potionType);
            }
        }

        if (data.customColor() != null) {
            builder.customColor(org.bukkit.Color.fromRGB(data.customColor()));
        }

        for (PotionData.PotionEffectData effect : data.customEffects()) {
            PotionEffectType effectType =
                    Registry.EFFECT.get(keyToNamespacedKey(effect.effectType()));
            if (effectType != null) {
                builder.addCustomEffect(
                        new PotionEffect(
                                effectType,
                                effect.duration(),
                                effect.amplifier(),
                                effect.ambient(),
                                effect.visible(),
                                effect.showIcon()));
            }
        }

        return builder.build();
    }

    @Override
    public PotionData decode(PotionContents contents) {
        Key potionType = null;
        var potion = contents.potion();
        if (potion != null) {
            potionType = potion.getKey();
        }

        Integer customColor =
                contents.customColor() != null ? contents.customColor().asRGB() : null;

        List<PotionData.PotionEffectData> effects =
                contents.customEffects().stream()
                        .map(effect ->
                                new PotionData.PotionEffectData(
                                        effect.getType().getKey(),
                                        effect.getDuration(),
                                        effect.getAmplifier(),
                                        effect.isAmbient(),
                                        effect.hasParticles(),
                                        effect.hasIcon()))
                        .toList();

        return new PotionData(potionType, customColor, effects);
    }
}
