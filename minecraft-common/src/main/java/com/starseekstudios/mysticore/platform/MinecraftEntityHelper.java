package com.starseekstudios.mysticore.platform;

import com.mojang.authlib.GameProfile;
import com.starseekstudios.mysticore.platform.services.Billboard;
import com.starseekstudios.mysticore.platform.services.IEntityHelper;
import com.starseekstudios.mysticore.platform.services.TextAlignment;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.util.MinecraftConversions;
import com.starseekstudios.mysticore.util.Vector3;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.starseekstudios.mysticore.text.Serialize.toAdventure;
import static com.starseekstudios.mysticore.text.Serialize.toMC;

public class MinecraftEntityHelper implements IEntityHelper {

    private ServerLevel getLevel(LocationWrapper location) {
        return location.requireWorld().getNative();
    }

    private static net.minecraft.world.entity.EquipmentSlot toVanillaSlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;
            case OFFHAND -> net.minecraft.world.entity.EquipmentSlot.OFFHAND;
            case FEET -> net.minecraft.world.entity.EquipmentSlot.FEET;
            case LEGS -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case CHEST -> net.minecraft.world.entity.EquipmentSlot.CHEST;
            case HEAD -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            case BODY -> net.minecraft.world.entity.EquipmentSlot.BODY;
            case SADDLE -> net.minecraft.world.entity.EquipmentSlot.SADDLE;
        };
    }

    // --- Type checking ---

    @Override
    public boolean isLivingEntity(Object nativeEntity) {
        return nativeEntity instanceof LivingEntity;
    }

    @Override
    public boolean isPlayer(Object nativeEntity) {
        return nativeEntity instanceof ServerPlayer;
    }

    @Override
    public boolean isItemEntity(Object nativeEntity) {
        return nativeEntity instanceof ItemEntity;
    }

    // --- Base entity ---

    @Override
    public LocationWrapper getLocation(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        ServerLevel level = (ServerLevel) entity.level();
        Key worldKey = MinecraftConversions.identifierToKey(level.dimension().identifier());
        return new LocationWrapper(
                worldKey,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                entity.getYRot(),
                entity.getXRot()
        );
    }

    @Override
    public void teleport(Object nativeEntity, LocationWrapper location) {
        Entity entity = (Entity) nativeEntity;
        ServerLevel targetLevel = getLevel(location);
        entity.teleportTo(
                targetLevel,
                location.x(),
                location.y(),
                location.z(),
                Set.of(),
                location.yaw(),
                location.pitch(),
                false
        );
    }

    @Override
    public UUID getUUID(Object nativeEntity) {
        return ((Entity) nativeEntity).getUUID();
    }

    @Override
    public Key getEntityType(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return MinecraftConversions.identifierToKey(id);
    }

    @Override
    public Component getCustomName(Object nativeEntity) {
        Entity entity = (Entity) nativeEntity;
        net.minecraft.network.chat.Component name = entity.getCustomName();
        return name != null ? toAdventure(name) : Component.empty();
    }

    @Override
    public void setCustomName(Object nativeEntity, Component name) {
        Entity entity = (Entity) nativeEntity;
        entity.setCustomName(name != null ? toMC(name) : null);
    }

    @Override
    public boolean isAlive(Object nativeEntity) {
        return ((Entity) nativeEntity).isAlive();
    }

    @Override
    public void remove(Object nativeEntity) {
        ((Entity) nativeEntity).discard();
    }

    @Override
    public void kill(Object nativeEntity) {
        ((Entity) nativeEntity).kill((ServerLevel) ((Entity) nativeEntity).level());
    }

    @Override
    public Vector3 getVelocity(Object nativeEntity) {
        Vec3 v = ((Entity) nativeEntity).getDeltaMovement();
        return new Vector3(v.x(), v.y(), v.z());
    }

    @Override
    public void setVelocity(Object nativeEntity, Vector3 vector) {
        Entity entity = (Entity) nativeEntity;
        entity.setDeltaMovement(vector.x(), vector.y(), vector.z());
        // Sends movement to client immediately
        entity.syncVelocity = true;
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
        ((Entity) nativeEntity).addTag(tag);
    }

    @Override
    public void removeTag(Object nativeEntity, String tag) {
        ((Entity) nativeEntity).removeTag(tag);
    }

    @Override
    public boolean hasTag(Object nativeEntity, String tag) {
        return ((Entity) nativeEntity).entityTags().contains(tag);
    }

    @Override
    public Set<String> getTags(Object nativeEntity) {
        return Set.copyOf(((Entity) nativeEntity).entityTags());
    }

    // --- Living entity ---

    @Override
    public double getHealth(Object nativeEntity) {
        return ((LivingEntity) nativeEntity).getHealth();
    }

    @Override
    public void setHealth(Object nativeEntity, double health) {
        ((LivingEntity) nativeEntity).setHealth((float) health);
    }

    @Override
    public double getMaxHealth(Object nativeEntity) {
        return ((LivingEntity) nativeEntity).getMaxHealth();
    }

    @Override
    public void heal(Object nativeEntity, double amount) {
        ((LivingEntity) nativeEntity).heal((float) amount);
    }

    @Override
    public void damage(Object nativeEntity, double amount) {
        LivingEntity living = (LivingEntity) nativeEntity;
        living.hurtServer((ServerLevel) living.level(), living.damageSources().generic(), (float) amount);
    }

    @Override
    public ItemStackWrapper getEquipment(Object nativeEntity, EquipmentSlot slot) {
        LivingEntity living = (LivingEntity) nativeEntity;
        ItemStack stack = living.getItemBySlot(toVanillaSlot(slot));
        return ItemStackWrapper.of(stack);
    }

    @Override
    public void setEquipment(Object nativeEntity, EquipmentSlot slot, ItemStackWrapper item) {
        LivingEntity living = (LivingEntity) nativeEntity;
        living.setItemSlot(toVanillaSlot(slot), item.getNative());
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
        Identifier effectId = MinecraftConversions.keyToIdentifier(effectType);
        ResourceKey<MobEffect> effectKey = ResourceKey.create(Registries.MOB_EFFECT, effectId);
        Optional<Holder.Reference<MobEffect>> holderOpt = BuiltInRegistries.MOB_EFFECT.get(effectKey);
        Holder<MobEffect> holder = holderOpt
                .orElseThrow(() -> new IllegalArgumentException("Unknown effect: " + effectType));
        living.addEffect(new MobEffectInstance(holder, durationTicks, amplifier, false, showParticles, showIcon));
    }

    @Override
    public boolean hasEffect(Object nativeEntity, Key effectType) {
        LivingEntity living = (LivingEntity) nativeEntity;
        Identifier effectId = MinecraftConversions.keyToIdentifier(effectType);
        ResourceKey<MobEffect> effectKey = ResourceKey.create(Registries.MOB_EFFECT, effectId);
        Optional<Holder.Reference<MobEffect>> holderOpt = BuiltInRegistries.MOB_EFFECT.get(effectKey);
        return holderOpt.isPresent() && living.hasEffect(holderOpt.get());
    }

    @Override
    public void removeEffect(Object nativeEntity, Key effectType) {
        LivingEntity living = (LivingEntity) nativeEntity;
        Identifier effectId = MinecraftConversions.keyToIdentifier(effectType);
        ResourceKey<MobEffect> effectKey = ResourceKey.create(Registries.MOB_EFFECT, effectId);
        BuiltInRegistries.MOB_EFFECT.get(effectKey).ifPresent(living::removeEffect);
    }

    @Override
    public void clearEffects(Object nativeEntity) {
        ((LivingEntity) nativeEntity).removeAllEffects();
    }

    // --- Spawning & queries ---

    @Override
    public EntityWrapper spawnEntity(LocationWrapper location, Key entityType) {
        ServerLevel level = getLevel(location);
        Optional<EntityType<?>> typeOpt = BuiltInRegistries.ENTITY_TYPE.getOptional(
                MinecraftConversions.keyToIdentifier(entityType)
        );
        EntityType<?> type = typeOpt.orElseThrow(
                () -> new IllegalArgumentException("Unknown entity type: " + entityType)
        );
        Entity entity = type.create(level, EntitySpawnReason.COMMAND);
        if (entity == null) {
            throw new IllegalStateException("Failed to create entity: " + entityType);
        }
        entity.setPos(location.x(), location.y(), location.z());
        entity.setYRot(location.yaw());
        entity.setXRot(location.pitch());
        level.addFreshEntity(entity);
        return EntityWrapper.of(entity);
    }

    @Override
    public Collection<EntityWrapper> getNearbyEntities(LocationWrapper center, double radius) {
        ServerLevel level = getLevel(center);
        Vec3 pos = new Vec3(center.x(), center.y(), center.z());
        AABB box = AABB.ofSize(pos, radius * 2, radius * 2, radius * 2);
        double radiusSq = radius * radius;
        Collection<EntityWrapper> result = new ArrayList<>();
        for (Entity entity : level.getEntitiesOfClass(Entity.class, box)) {
            if (entity.position().distanceToSqr(pos) <= radiusSq) {
                result.add(EntityWrapper.of(entity));
            }
        }
        return result;
    }

    // --- Armor stand ---

    @Override
    public float[] getArmorStandPose(Object nativeEntity, String part) {
        ArmorStand stand = (ArmorStand) nativeEntity;
        net.minecraft.core.Rotations pose = switch (part) {
            case "head" -> stand.getHeadPose();
            case "body" -> stand.getBodyPose();
            case "left_arm" -> stand.getLeftArmPose();
            case "right_arm" -> stand.getRightArmPose();
            case "left_leg" -> stand.getLeftLegPose();
            case "right_leg" -> stand.getRightLegPose();
            default -> throw new IllegalArgumentException("Unknown pose part: " + part);
        };
        return new float[]{
                pose.x(),
                pose.y(),
                pose.z()
        };
    }

    @Override
    public void setArmorStandPose(Object nativeEntity, String part, float x, float y, float z) {
        ArmorStand stand = (ArmorStand) nativeEntity;
        net.minecraft.core.Rotations rotations = new net.minecraft.core.Rotations(x, y, z);
        switch (part) {
            case "head" -> stand.setHeadPose(rotations);
            case "body" -> stand.setBodyPose(rotations);
            case "left_arm" -> stand.setLeftArmPose(rotations);
            case "right_arm" -> stand.setRightArmPose(rotations);
            case "left_leg" -> stand.setLeftLegPose(rotations);
            case "right_leg" -> stand.setRightLegPose(rotations);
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
        return ((ArmorStand) nativeEntity).showArms();
    }

    @Override
    public void setArmorStandArms(Object nativeEntity, boolean arms) {
        ((ArmorStand) nativeEntity).setShowArms(arms);
    }

    @Override
    public boolean armorStandHasBasePlate(Object nativeEntity) {
        return ((ArmorStand) nativeEntity).showBasePlate();
    }

    @Override
    public void setArmorStandBasePlate(Object nativeEntity, boolean basePlate) {
        ((ArmorStand) nativeEntity).setNoBasePlate(!basePlate);
    }

    // --- Item entity ---

    @Override
    public ItemStackWrapper getItemEntityStack(Object nativeEntity) {
        return ItemStackWrapper.of(((ItemEntity) nativeEntity).getItem());
    }

    @Override
    public void setItemEntityStack(Object nativeEntity, ItemStackWrapper item) {
        ((ItemEntity) nativeEntity).setItem(item.getNative());
    }

    // --- Projectile ---

    @Override
    public Object getProjectileShooter(Object nativeEntity) {
        return ((Projectile) nativeEntity).getOwner();
    }

    @Override
    public void setProjectileShooter(Object nativeEntity, Object nativeShooter) {
        ((Projectile) nativeEntity).setOwner((Entity) nativeShooter);
    }

    // --- Display (common) ---

    @Override
    public void setDisplayBillboard(Object nativeEntity, Billboard billboard) {
        Display display = (Display) nativeEntity;
        Display.BillboardConstraints constraints = switch (billboard) {
            case FIXED -> Display.BillboardConstraints.FIXED;
            case VERTICAL -> Display.BillboardConstraints.VERTICAL;
            case HORIZONTAL -> Display.BillboardConstraints.HORIZONTAL;
            case CENTER -> Display.BillboardConstraints.CENTER;
        };
        display.setBillboardConstraints(constraints);
    }

    @Override
    public Billboard getDisplayBillboard(Object nativeEntity) {
        Display display = (Display) nativeEntity;
        Display.BillboardConstraints constraints = display.getBillboardConstraints();
        return switch (constraints) {
            case FIXED -> Billboard.FIXED;
            case VERTICAL -> Billboard.VERTICAL;
            case HORIZONTAL -> Billboard.HORIZONTAL;
            case CENTER -> Billboard.CENTER;
        };
    }

    @Override
    public void setDisplaySize(Object nativeEntity, float width, float height) {
        Display display = (Display) nativeEntity;
        display.setWidth(width);
        display.setHeight(height);
    }

    @Override
    public void setDisplayGlowColorOverride(Object nativeEntity, int argb) {
        Display display = (Display) nativeEntity;
        display.setGlowColorOverride(argb);
    }

    @Override
    public void setDisplayInterpolationDelay(Object nativeEntity, int ticks) {
        Display display = (Display) nativeEntity;
        display.setTransformationInterpolationDelay(ticks);
    }

    @Override
    public void setDisplayInterpolationDuration(Object nativeEntity, int ticks) {
        Display display = (Display) nativeEntity;
        display.setTransformationInterpolationDuration(ticks);
    }

    // --- Block display ---

    @Override
    public void setBlockDisplayBlock(Object nativeEntity, Key blockType) {
        Display.BlockDisplay blockDisplay = (Display.BlockDisplay) nativeEntity;
        Block block = BuiltInRegistries.BLOCK.getOptional(MinecraftConversions.keyToIdentifier(blockType))
                .orElseThrow(() -> new IllegalArgumentException("Unknown block type: " + blockType));
        blockDisplay.setBlockState(block.defaultBlockState());
    }

    @Override
    public Key getBlockDisplayBlock(Object nativeEntity) {
        Display.BlockDisplay blockDisplay = (Display.BlockDisplay) nativeEntity;
        Block block = blockDisplay.getBlockState().getBlock();
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return MinecraftConversions.identifierToKey(id);
    }

    // --- Item display ---

    @Override
    public void setItemDisplayStack(Object nativeEntity, ItemStackWrapper item) {
        Display.ItemDisplay itemDisplay = (Display.ItemDisplay) nativeEntity;
        itemDisplay.setItemStack(item.getNative());
    }

    @Override
    public ItemStackWrapper getItemDisplayStack(Object nativeEntity) {
        Display.ItemDisplay itemDisplay = (Display.ItemDisplay) nativeEntity;
        return ItemStackWrapper.of(itemDisplay.getItemStack());
    }

    // --- Text display ---

    @Override
    public void setTextDisplayText(Object nativeEntity, Component text) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        textDisplay.setText(toMC(text));
    }

    @Override
    public Component getTextDisplayText(Object nativeEntity) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        return toAdventure(textDisplay.getText());
    }

    @Override
    public void setTextDisplayLineWidth(Object nativeEntity, int width) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        textDisplay.setLineWidth(width);
    }

    @Override
    public void setTextDisplayBackgroundColor(Object nativeEntity, int argb) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        textDisplay.setBackgroundColor(argb);
    }

    @Override
    public void setTextDisplayTextOpacity(Object nativeEntity, byte opacity) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        textDisplay.setTextOpacity(opacity);
    }

    @Override
    public void setTextDisplayShadowed(Object nativeEntity, boolean shadowed) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        byte flags = textDisplay.getFlags();
        if (shadowed) {
            flags |= Display.TextDisplay.FLAG_SHADOW;
        } else {
            flags &= ~Display.TextDisplay.FLAG_SHADOW;
        }
        textDisplay.setFlags(flags);
    }

    @Override
    public void setTextDisplaySeeThrough(Object nativeEntity, boolean seeThrough) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        byte flags = textDisplay.getFlags();
        if (seeThrough) {
            flags |= Display.TextDisplay.FLAG_SEE_THROUGH;
        } else {
            flags &= ~Display.TextDisplay.FLAG_SEE_THROUGH;
        }
        textDisplay.setFlags(flags);
    }

    @Override
    public void setTextDisplayAlignment(Object nativeEntity, TextAlignment alignment) {
        Display.TextDisplay textDisplay = (Display.TextDisplay) nativeEntity;
        byte flags = textDisplay.getFlags();
        // Clear alignment bits
        flags &= ~(Display.TextDisplay.FLAG_ALIGN_LEFT | Display.TextDisplay.FLAG_ALIGN_RIGHT);
        switch (alignment) {
            case LEFT -> flags |= Display.TextDisplay.FLAG_ALIGN_LEFT;
            case RIGHT -> flags |= Display.TextDisplay.FLAG_ALIGN_RIGHT;
            case CENTER -> {
            } // no alignment flags = center
        }
        textDisplay.setFlags(flags);
    }

    // --- Mannequin ---

    @Override
    public void setMannequinProfile(Object nativeEntity, UUID uuid, String name) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        mannequin.setProfile(ResolvableProfile.createResolved(new GameProfile(uuid, name)));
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
        byte parts = 0;
        if (cape) parts |= PlayerModelPart.CAPE.getMask();
        if (jacket) parts |= PlayerModelPart.JACKET.getMask();
        if (leftSleeve) parts |= PlayerModelPart.LEFT_SLEEVE.getMask();
        if (rightSleeve) parts |= PlayerModelPart.RIGHT_SLEEVE.getMask();
        if (leftPants) parts |= PlayerModelPart.LEFT_PANTS_LEG.getMask();
        if (rightPants) parts |= PlayerModelPart.RIGHT_PANTS_LEG.getMask();
        if (hat) parts |= PlayerModelPart.HAT.getMask();
        mannequin.getEntityData().set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, parts);
    }

    @Override
    public void setMannequinImmovable(Object nativeEntity, boolean immovable) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        mannequin.setImmovable(immovable);
    }

    @Override
    public void setMannequinMainHand(Object nativeEntity, boolean rightHand) {
        Mannequin mannequin = (Mannequin) nativeEntity;
        mannequin.setMainArm(rightHand ? HumanoidArm.RIGHT : HumanoidArm.LEFT);
    }
}
