package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;

import net.kyori.adventure.key.Key;

public class LivingEntityWrapper extends EntityWrapper {

    protected LivingEntityWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static LivingEntityWrapper of(Object nativeEntity) {
        return new LivingEntityWrapper(nativeEntity);
    }

    // --- Health ---

    public double getHealth() {
        return Services.ENTITY.getHealth(nativeEntity);
    }

    public void setHealth(double health) {
        Services.ENTITY.setHealth(nativeEntity, health);
    }

    public double getMaxHealth() {
        return Services.ENTITY.getMaxHealth(nativeEntity);
    }

    public void heal(double amount) {
        Services.ENTITY.heal(nativeEntity, amount);
    }

    public void damage(double amount) {
        Services.ENTITY.damage(nativeEntity, amount);
    }

    // --- Equipment ---

    public ItemStackWrapper getEquipment(EquipmentSlot slot) {
        return Services.ENTITY.getEquipment(nativeEntity, slot);
    }

    public void setEquipment(EquipmentSlot slot, ItemStackWrapper item) {
        Services.ENTITY.setEquipment(nativeEntity, slot, item);
    }

    // --- Effects ---

    public void addEffect(
            Key effectType,
            int durationTicks,
            int amplifier,
            boolean showParticles,
            boolean showIcon) {
        Services.ENTITY.addEffect(
                nativeEntity, effectType, durationTicks, amplifier, showParticles, showIcon);
    }

    public boolean hasEffect(Key effectType) {
        return Services.ENTITY.hasEffect(nativeEntity, effectType);
    }

    public void removeEffect(Key effectType) {
        Services.ENTITY.removeEffect(nativeEntity, effectType);
    }

    public void clearEffects() {
        Services.ENTITY.clearEffects(nativeEntity);
    }
}
