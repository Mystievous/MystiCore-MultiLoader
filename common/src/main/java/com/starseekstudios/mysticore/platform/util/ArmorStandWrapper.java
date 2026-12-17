package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import net.kyori.adventure.key.Key;

public class ArmorStandWrapper extends LivingEntityWrapper {

    protected ArmorStandWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static ArmorStandWrapper of(Object nativeEntity) {
        return new ArmorStandWrapper(nativeEntity);
    }

    public static ArmorStandWrapper spawn(LocationWrapper location) {
        EntityWrapper entity =
                Services.ENTITY.spawnEntity(location, Key.key("minecraft:armor_stand"));
        return new ArmorStandWrapper(entity.getNative());
    }

    // --- Poses ---

    public float[] getHeadPose() {
        return Services.ENTITY.getArmorStandPose(nativeEntity, "head");
    }

    public void setHeadPose(float x, float y, float z) {
        Services.ENTITY.setArmorStandPose(nativeEntity, "head", x, y, z);
    }

    public float[] getBodyPose() {
        return Services.ENTITY.getArmorStandPose(nativeEntity, "body");
    }

    public void setBodyPose(float x, float y, float z) {
        Services.ENTITY.setArmorStandPose(nativeEntity, "body", x, y, z);
    }

    public float[] getLeftArmPose() {
        return Services.ENTITY.getArmorStandPose(nativeEntity, "left_arm");
    }

    public void setLeftArmPose(float x, float y, float z) {
        Services.ENTITY.setArmorStandPose(nativeEntity, "left_arm", x, y, z);
    }

    public float[] getRightArmPose() {
        return Services.ENTITY.getArmorStandPose(nativeEntity, "right_arm");
    }

    public void setRightArmPose(float x, float y, float z) {
        Services.ENTITY.setArmorStandPose(nativeEntity, "right_arm", x, y, z);
    }

    public float[] getLeftLegPose() {
        return Services.ENTITY.getArmorStandPose(nativeEntity, "left_leg");
    }

    public void setLeftLegPose(float x, float y, float z) {
        Services.ENTITY.setArmorStandPose(nativeEntity, "left_leg", x, y, z);
    }

    public float[] getRightLegPose() {
        return Services.ENTITY.getArmorStandPose(nativeEntity, "right_leg");
    }

    public void setRightLegPose(float x, float y, float z) {
        Services.ENTITY.setArmorStandPose(nativeEntity, "right_leg", x, y, z);
    }

    // --- Properties ---

    public boolean isSmall() {
        return Services.ENTITY.isArmorStandSmall(nativeEntity);
    }

    public void setSmall(boolean small) {
        Services.ENTITY.setArmorStandSmall(nativeEntity, small);
    }

    public boolean hasArms() {
        return Services.ENTITY.armorStandHasArms(nativeEntity);
    }

    public void setArms(boolean arms) {
        Services.ENTITY.setArmorStandArms(nativeEntity, arms);
    }

    public boolean hasBasePlate() {
        return Services.ENTITY.armorStandHasBasePlate(nativeEntity);
    }

    public void setBasePlate(boolean basePlate) {
        Services.ENTITY.setArmorStandBasePlate(nativeEntity, basePlate);
    }
}
