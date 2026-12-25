package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface IEntityHelper {

    // --- Type checking ---

    boolean isLivingEntity(Object nativeEntity);

    boolean isPlayer(Object nativeEntity);

    boolean isItemEntity(Object nativeEntity);

    // --- Base entity ---

    LocationWrapper getLocation(Object nativeEntity);

    void teleport(Object nativeEntity, LocationWrapper location);

    UUID getUUID(Object nativeEntity);

    Key getEntityType(Object nativeEntity);

    Component getCustomName(Object nativeEntity);

    void setCustomName(Object nativeEntity, Component name);

    boolean isAlive(Object nativeEntity);

    void remove(Object nativeEntity);

    void kill(Object nativeEntity);

    Vector3 getVelocity(Object nativeEntity);

    void setVelocity(Object nativeEntity, Vector3 vector);

    boolean isEntityInvisible(Object nativeEntity);

    void setEntityInvisible(Object nativeEntity, boolean invisible);

    void addTag(Object nativeEntity, String tag);

    void removeTag(Object nativeEntity, String tag);

    boolean hasTag(Object nativeEntity, String tag);

    Set<String> getTags(Object nativeEntity);

    // --- Living entity ---

    double getHealth(Object nativeEntity);

    void setHealth(Object nativeEntity, double health);

    double getMaxHealth(Object nativeEntity);

    void heal(Object nativeEntity, double amount);

    void damage(Object nativeEntity, double amount);

    ItemStackWrapper getEquipment(Object nativeEntity, EquipmentSlot slot);

    void setEquipment(Object nativeEntity, EquipmentSlot slot, ItemStackWrapper item);

    void addEffect(
            Object nativeEntity,
            Key effectType,
            int durationTicks,
            int amplifier,
            boolean showParticles,
            boolean showIcon
    );

    boolean hasEffect(Object nativeEntity, Key effectType);

    void removeEffect(Object nativeEntity, Key effectType);

    void clearEffects(Object nativeEntity);

    // --- Spawning & queries ---

    EntityWrapper spawnEntity(LocationWrapper location, Key entityType);

    Collection<EntityWrapper> getNearbyEntities(LocationWrapper center, double radius);

    // --- Armor stand ---

    float[] getArmorStandPose(Object nativeEntity, String part);

    void setArmorStandPose(Object nativeEntity, String part, float x, float y, float z);

    boolean isArmorStandSmall(Object nativeEntity);

    void setArmorStandSmall(Object nativeEntity, boolean small);

    boolean armorStandHasArms(Object nativeEntity);

    void setArmorStandArms(Object nativeEntity, boolean arms);

    boolean armorStandHasBasePlate(Object nativeEntity);

    void setArmorStandBasePlate(Object nativeEntity, boolean basePlate);

    // --- Item entity ---

    ItemStackWrapper getItemEntityStack(Object nativeEntity);

    void setItemEntityStack(Object nativeEntity, ItemStackWrapper item);

    // --- Projectile ---

    Object getProjectileShooter(Object nativeEntity);

    void setProjectileShooter(Object nativeEntity, Object nativeShooter);

    // --- Display (common) ---

    void setDisplayBillboard(Object nativeEntity, Billboard billboard);

    Billboard getDisplayBillboard(Object nativeEntity);

    void setDisplaySize(Object nativeEntity, float width, float height);

    void setDisplayGlowColorOverride(Object nativeEntity, int argb);

    void setDisplayInterpolationDelay(Object nativeEntity, int ticks);

    void setDisplayInterpolationDuration(Object nativeEntity, int ticks);

    // --- Block display ---

    void setBlockDisplayBlock(Object nativeEntity, Key blockType);

    Key getBlockDisplayBlock(Object nativeEntity);

    // --- Item display ---

    void setItemDisplayStack(Object nativeEntity, ItemStackWrapper item);

    ItemStackWrapper getItemDisplayStack(Object nativeEntity);

    // --- Text display ---

    void setTextDisplayText(Object nativeEntity, Component text);

    Component getTextDisplayText(Object nativeEntity);

    void setTextDisplayLineWidth(Object nativeEntity, int width);

    void setTextDisplayBackgroundColor(Object nativeEntity, int argb);

    void setTextDisplayTextOpacity(Object nativeEntity, byte opacity);

    void setTextDisplayShadowed(Object nativeEntity, boolean shadowed);

    void setTextDisplaySeeThrough(Object nativeEntity, boolean seeThrough);

    void setTextDisplayAlignment(Object nativeEntity, TextAlignment alignment);

    // --- Mannequin ---

    void setMannequinProfile(Object nativeEntity, UUID uuid, String name);

    void setMannequinSkinParts(
            Object nativeEntity,
            boolean cape,
            boolean hat,
            boolean jacket,
            boolean leftSleeve,
            boolean rightSleeve,
            boolean leftPants,
            boolean rightPants
    );

    void setMannequinImmovable(Object nativeEntity, boolean immovable);

    void setMannequinMainHand(Object nativeEntity, boolean rightHand);
}
