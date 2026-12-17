package com.starseekstudios.mysticore.platform.services.item.data;

import java.util.List;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

public record PotionData(
        @Nullable Key potionType,
        @Nullable Integer customColor,
        List<PotionEffectData> customEffects) {
    public record PotionEffectData(
            Key effectType,
            int duration,
            int amplifier,
            boolean ambient,
            boolean visible,
            boolean showIcon) {}
}
