package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.Billboard;
import com.starseekstudios.mysticore.platform.services.IEntityHelper;
import com.starseekstudios.mysticore.platform.services.TextAlignment;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.util.PaperConversions;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public class PaperEntityHelper implements IEntityHelper {

    private static org.bukkit.inventory.EquipmentSlot toBukkitSlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> org.bukkit.inventory.EquipmentSlot.HAND;
            case OFFHAND -> org.bukkit.inventory.EquipmentSlot.OFF_HAND;
            case FEET -> org.bukkit.inventory.EquipmentSlot.FEET;
            case LEGS -> org.bukkit.inventory.EquipmentSlot.LEGS;
            case CHEST -> org.bukkit.inventory.EquipmentSlot.CHEST;
            case HEAD -> org.bukkit.inventory.EquipmentSlot.HEAD;
            case BODY -> org.bukkit.inventory.EquipmentSlot.BODY;
            case SADDLE -> throw new UnsupportedOperationException("SADDLE equipment slot is not supported on Paper");
        };
    }

    private Location toLocation(LocationWrapper location) {
        return new Location(
                location.requireWorld().getNative(),
                location.x(),
                location.y(),
                location.z(),
                location.yaw(),
                location.pitch()
        );
    }

    // --- Type checking ---

    @Override
    public boolean isLivingEntity(Object nativeEntity) {
        return nativeEntity instanceof LivingEntity;
    }

    @Override
    public boolean isPlayer(Object nativeEntity) {
        return nativeEntity instanceof Player;
    }

    @Override
    public boolean isItemEntity(Object nativeEntity) {
        return nativeEntity instanceof Item;
    }

    // --- Base entity ---

    @Override
    public LocationWrapper getLocation(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        Location loc = entity.getLocation();
        World world = loc.getWorld();
        Key worldKey = Key.key(world.key().namespace(), world.key().value());
        return new LocationWrapper(worldKey, loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
    }

    @Override
    public void teleport(Object nativeEntity, LocationWrapper location) {
        Entity entity = (Entity) nativeEntity;
        entity.teleport(toLocation(location));
    }

    @Override
    public UUID getUUID(Object nativeEntity) {
        return ((Entity) nativeEntity).getUniqueId();
    }

    @Override
    public Key getEntityType(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        return Key.key(entity.getType().key().namespace(), entity.getType().key().value());
    }

    @Override
    public Component getCustomName(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        Component name = entity.customName();
        return name != null ? name : Component.empty();
    }

    @Override
    public void setCustomName(Object nativeEntity, Component name) {
        Entity entity = (Entity) nativeEntity;
        entity.customName(name);
    }

    @Override
    public boolean isAlive(Object nativeEntity) {
        return !((Entity) nativeEntity).isDead();
    }

    @Override
    public void remove(Object nativeEntity) {
        ((Entity) nativeEntity).remove();
    }

    @Override
    public void kill(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        if (entity instanceof LivingEntity living) {
            living.setHealth(0);
        } else {
            entity.remove();
        }
    }

    @Override
    public Vector3 getVelocity(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        Vector v = entity.getVelocity();
        return new Vector3(v.getX(), v.getY(), v.getZ());
    }

    @Override
    public void setVelocity(Object nativeEntity, Vector3 vector) {
        Entity entity = (Entity) nativeEntity;
        entity.setVelocity(new Vector(vector.x(), vector.y(), vector.z()));
    }

    @Override
    public boolean isEntityInvisible(Object nativeEntity) {
        return ((Entity) nativeEntity).isInvisible();
    }

    @Override
    public void setEntityInvisible(Object nativeEntity, boolean invisible) {
        ((Entity) nativeEntity).setInvisible(invisible);
    }

    @Override
    public void addTag(Object nativeEntity, String tag) {
        ((Entity) nativeEntity).addScoreboardTag(tag);
    }

    @Override
    public void removeTag(Object nativeEntity, String tag) {
        ((Entity) nativeEntity).removeScoreboardTag(tag);
    }

    @Override
    public boolean hasTag(Object nativeEntity, String tag) {
        return ((Entity) nativeEntity).getScoreboardTags().contains(tag);
    }

    @Override
    public Set<String> getTags(Object nativeEntity) {
        return Set.copyOf(((Entity) nativeEntity).getScoreboardTags());
    }

    // --- Living entity ---

    @Override
    public double getHealth(Object nativeEntity) {
        return ((LivingEntity) nativeEntity).getHealth();
    }

    @Override
    public void setHealth(Object nativeEntity, double health) {
        ((LivingEntity) nativeEntity).setHealth(health);
    }

    @Override
    public double getMaxHealth(Object nativeEntity) {
        return ((LivingEntity) nativeEntity).getAttribute(Attribute.MAX_HEALTH).getValue();
    }

    @Override
    public void heal(Object nativeEntity, double amount) {
        LivingEntity living = (LivingEntity) nativeEntity;
        double newHealth = Math.min(living.getHealth() + amount, getMaxHealth(living));
        living.setHealth(newHealth);
    }

    @Override
    public void damage(Object nativeEntity, double amount) {
        ((LivingEntity) nativeEntity).damage(amount);
    }

    @Override
    public ItemStackWrapper getEquipment(Object nativeEntity, EquipmentSlot slot) {
        LivingEntity living = (LivingEntity) nativeEntity;
        EntityEquipment equipment = living.getEquipment();
        if (equipment == null) {
            return ItemStackWrapper.create(Key.key("minecraft:air"));
        }
        ItemStack item = equipment.getItem(toBukkitSlot(slot));
        return ItemStackWrapper.of(item);
    }

    @Override
    public void setEquipment(Object nativeEntity, EquipmentSlot slot, ItemStackWrapper item) {
        LivingEntity living = (LivingEntity) nativeEntity;
        EntityEquipment equipment = living.getEquipment();
        if (equipment == null) return;
        equipment.setItem(toBukkitSlot(slot), item.getNative());
    }

    @Override
    public void addEffect(
            Object nativeEntity,
            Key effectType,
            int durationTicks,
            int amplifier,
            boolean showParticles,
            boolean showIcon
    ) {
        LivingEntity living = (LivingEntity) nativeEntity;
        NamespacedKey effectKey = PaperConversions.toNamespacedKey(effectType);
        PotionEffectType type = Registry.EFFECT.get(effectKey);
        if (type == null) {
            throw new IllegalArgumentException("Unknown effect: " + effectType);
        }
        living.addPotionEffect(new PotionEffect(type, durationTicks, amplifier, false, showParticles, showIcon));
    }

    @Override
    public boolean hasEffect(Object nativeEntity, Key effectType) {
        LivingEntity living = (LivingEntity) nativeEntity;
        NamespacedKey effectKey = PaperConversions.toNamespacedKey(effectType);
        PotionEffectType type = Registry.EFFECT.get(effectKey);
        return type != null && living.hasPotionEffect(type);
    }

    @Override
    public void removeEffect(Object nativeEntity, Key effectType) {
        LivingEntity living = (LivingEntity) nativeEntity;
        NamespacedKey effectKey = PaperConversions.toNamespacedKey(effectType);
        PotionEffectType type = Registry.EFFECT.get(effectKey);
        if (type != null) {
            living.removePotionEffect(type);
        }
    }

    @Override
    public void clearEffects(Object nativeEntity) {
        LivingEntity living = (LivingEntity) nativeEntity;
        for (PotionEffect effect : living.getActivePotionEffects()) {
            living.removePotionEffect(effect.getType());
        }
    }

    // --- Spawning & queries ---

    @Override
    public EntityWrapper spawnEntity(LocationWrapper location, Key entityType) {
        Location loc = toLocation(location);
        NamespacedKey typeKey = PaperConversions.toNamespacedKey(entityType);
        org.bukkit.entity.EntityType type = Registry.ENTITY_TYPE.get(typeKey);
        if (type == null) {
            throw new IllegalArgumentException("Unknown entity type: " + entityType);
        }
        Entity entity = loc.getWorld().spawnEntity(loc, type);
        return EntityWrapper.of(entity);
    }

    @Override
    public Collection<EntityWrapper> getNearbyEntities(LocationWrapper center, double radius) {
        Location loc = toLocation(center);
        double radiusSq = radius * radius;
        Collection<EntityWrapper> result = new ArrayList<>();
        for (Entity entity : loc.getWorld()
                .getNearbyEntities(
                        loc,
                        radius,
                        radius,
                        radius,
                        e -> e.getLocation().distanceSquared(loc) <= radiusSq
                )) {
            result.add(EntityWrapper.of(entity));
        }
        return result;
    }

    // --- Armor stand ---

    @Override
    public float[] getArmorStandPose(Object nativeEntity, String part) {
        ArmorStand stand = (ArmorStand) nativeEntity;
        EulerAngle angle = switch (part) {
            case "head" -> stand.getHeadPose();
            case "body" -> stand.getBodyPose();
            case "left_arm" -> stand.getLeftArmPose();
            case "right_arm" -> stand.getRightArmPose();
            case "left_leg" -> stand.getLeftLegPose();
            case "right_leg" -> stand.getRightLegPose();
            default -> throw new IllegalArgumentException("Unknown pose part: " + part);
        };
        return new float[]{
                (float) Math.toDegrees(angle.getX()),
                (float) Math.toDegrees(angle.getY()),
                (float) Math.toDegrees(angle.getZ())
        };
    }

    @Override
    public void setArmorStandPose(Object nativeEntity, String part, float x, float y, float z) {
        ArmorStand stand = (ArmorStand) nativeEntity;
        EulerAngle angle = new EulerAngle(Math.toRadians(x), Math.toRadians(y), Math.toRadians(z));
        switch (part) {
            case "head" -> stand.setHeadPose(angle);
            case "body" -> stand.setBodyPose(angle);
            case "left_arm" -> stand.setLeftArmPose(angle);
            case "right_arm" -> stand.setRightArmPose(angle);
            case "left_leg" -> stand.setLeftLegPose(angle);
            case "right_leg" -> stand.setRightLegPose(angle);
            default -> throw new IllegalArgumentException("Unknown pose part: " + part);
        }
    }

    @Override
    public boolean isArmorStandSmall(Object nativeEntity) {
        return ((ArmorStand) nativeEntity).isSmall();
    }

    @Override
    public void setArmorStandSmall(Object nativeEntity, boolean small) {
        ((ArmorStand) nativeEntity).setSmall(small);
    }

    @Override
    public boolean armorStandHasArms(Object nativeEntity) {
        return ((ArmorStand) nativeEntity).hasArms();
    }

    @Override
    public void setArmorStandArms(Object nativeEntity, boolean arms) {
        ((ArmorStand) nativeEntity).setArms(arms);
    }

    @Override
    public boolean armorStandHasBasePlate(Object nativeEntity) {
        return ((ArmorStand) nativeEntity).hasBasePlate();
    }

    @Override
    public void setArmorStandBasePlate(Object nativeEntity, boolean basePlate) {
        ((ArmorStand) nativeEntity).setBasePlate(basePlate);
    }

    // --- Item entity ---

    @Override
    public ItemStackWrapper getItemEntityStack(Object nativeEntity) {
        return ItemStackWrapper.of(((Item) nativeEntity).getItemStack());
    }

    @Override
    public void setItemEntityStack(Object nativeEntity, ItemStackWrapper item) {
        ((Item) nativeEntity).setItemStack(item.getNative());
    }

    // --- Projectile ---

    @Override
    public Object getProjectileShooter(Object nativeEntity) {
        Projectile projectile = (Projectile) nativeEntity;
        return projectile.getShooter();
    }

    @Override
    public void setProjectileShooter(Object nativeEntity, Object nativeShooter) {
        Projectile projectile = (Projectile) nativeEntity;
        projectile.setShooter((LivingEntity) nativeShooter);
    }

    // --- Display (common) ---

    @Override
    public void setDisplayBillboard(Object nativeEntity, Billboard billboard) {
        Display display = (Display) nativeEntity;
        Display.Billboard bukkitBillboard = switch (billboard) {
            case FIXED -> Display.Billboard.FIXED;
            case VERTICAL -> Display.Billboard.VERTICAL;
            case HORIZONTAL -> Display.Billboard.HORIZONTAL;
            case CENTER -> Display.Billboard.CENTER;
        };
        display.setBillboard(bukkitBillboard);
    }

    @Override
    public Billboard getDisplayBillboard(Object nativeEntity) {
        Display display = (Display) nativeEntity;
        return switch (display.getBillboard()) {
            case FIXED -> Billboard.FIXED;
            case VERTICAL -> Billboard.VERTICAL;
            case HORIZONTAL -> Billboard.HORIZONTAL;
            case CENTER -> Billboard.CENTER;
        };
    }

    @Override
    public void setDisplaySize(Object nativeEntity, float width, float height) {
        Display display = (Display) nativeEntity;
        display.setDisplayWidth(width);
        display.setDisplayHeight(height);
    }

    @Override
    public void setDisplayGlowColorOverride(Object nativeEntity, int argb) {
        Display display = (Display) nativeEntity;
        display.setGlowColorOverride(org.bukkit.Color.fromARGB(argb));
    }

    @Override
    public void setDisplayInterpolationDelay(Object nativeEntity, int ticks) {
        Display display = (Display) nativeEntity;
        display.setInterpolationDelay(ticks);
    }

    @Override
    public void setDisplayInterpolationDuration(Object nativeEntity, int ticks) {
        Display display = (Display) nativeEntity;
        display.setInterpolationDuration(ticks);
    }

    // --- Block display ---

    @Override
    public void setBlockDisplayBlock(Object nativeEntity, Key blockType) {
        BlockDisplay blockDisplay = (BlockDisplay) nativeEntity;
        BlockData blockData = Bukkit.createBlockData(blockType.asString());
        blockDisplay.setBlock(blockData);
    }

    @Override
    public Key getBlockDisplayBlock(Object nativeEntity) {
        BlockDisplay blockDisplay = (BlockDisplay) nativeEntity;
        return Key.key(
                blockDisplay.getBlock().getMaterial().key().namespace(),
                blockDisplay.getBlock().getMaterial().key().value()
        );
    }

    // --- Item display ---

    @Override
    public void setItemDisplayStack(Object nativeEntity, ItemStackWrapper item) {
        ItemDisplay itemDisplay = (ItemDisplay) nativeEntity;
        itemDisplay.setItemStack(item.getNative());
    }

    @Override
    public ItemStackWrapper getItemDisplayStack(Object nativeEntity) {
        ItemDisplay itemDisplay = (ItemDisplay) nativeEntity;
        ItemStack stack = itemDisplay.getItemStack();
        return stack != null ? ItemStackWrapper.of(stack) : ItemStackWrapper.create(Key.key("minecraft:air"));
    }

    // --- Text display ---

    @Override
    public void setTextDisplayText(Object nativeEntity, Component text) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        textDisplay.text(text);
    }

    @Override
    public Component getTextDisplayText(Object nativeEntity) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        Component text = textDisplay.text();
        return text != null ? text : Component.empty();
    }

    @Override
    public void setTextDisplayLineWidth(Object nativeEntity, int width) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        textDisplay.setLineWidth(width);
    }

    @Override
    public void setTextDisplayBackgroundColor(Object nativeEntity, int argb) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        textDisplay.setBackgroundColor(org.bukkit.Color.fromARGB(argb));
    }

    @Override
    public void setTextDisplayTextOpacity(Object nativeEntity, byte opacity) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        textDisplay.setTextOpacity(opacity);
    }

    @Override
    public void setTextDisplayShadowed(Object nativeEntity, boolean shadowed) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        textDisplay.setShadowed(shadowed);
    }

    @Override
    public void setTextDisplaySeeThrough(Object nativeEntity, boolean seeThrough) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        textDisplay.setSeeThrough(seeThrough);
    }

    @Override
    public void setTextDisplayAlignment(Object nativeEntity, TextAlignment alignment) {
        TextDisplay textDisplay = (TextDisplay) nativeEntity;
        TextDisplay.TextAlignment bukkitAlignment = switch (alignment) {
            case CENTER -> TextDisplay.TextAlignment.CENTER;
            case LEFT -> TextDisplay.TextAlignment.LEFT;
            case RIGHT -> TextDisplay.TextAlignment.RIGHT;
        };
        textDisplay.setAlignment(bukkitAlignment);
    }

    // --- Mannequin ---

    @Override
    public void setMannequinProfile(Object nativeEntity, UUID uuid, String name) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        var profile = Bukkit.createProfile(uuid, name);
        profile.complete();
        mannequin.setProfile(io.papermc.paper.datacomponent.item.ResolvableProfile.resolvableProfile(profile));
    }

    @Override
    public void setMannequinSkinParts(
            Object nativeEntity,
            boolean cape,
            boolean hat,
            boolean jacket,
            boolean leftSleeve,
            boolean rightSleeve,
            boolean leftPants,
            boolean rightPants
    ) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        com.destroystokyo.paper.SkinParts.Mutable parts = com.destroystokyo.paper.SkinParts.allParts();
        parts.setCapeEnabled(cape);
        parts.setHatsEnabled(hat);
        parts.setJacketEnabled(jacket);
        parts.setLeftSleeveEnabled(leftSleeve);
        parts.setRightSleeveEnabled(rightSleeve);
        parts.setLeftPantsEnabled(leftPants);
        parts.setRightPantsEnabled(rightPants);
        mannequin.setSkinParts(parts);
    }

    @Override
    public void setMannequinImmovable(Object nativeEntity, boolean immovable) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        mannequin.setImmovable(immovable);
    }

    @Override
    public void setMannequinMainHand(Object nativeEntity, boolean rightHand) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        mannequin.setMainHand(rightHand ? org.bukkit.inventory.MainHand.RIGHT : org.bukkit.inventory.MainHand.LEFT);
    }
}
