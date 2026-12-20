package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import net.kyori.adventure.key.Key;

import java.util.UUID;

public class MannequinWrapper extends LivingEntityWrapper {

    protected MannequinWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static MannequinWrapper of(Object nativeEntity) {
        return new MannequinWrapper(nativeEntity);
    }

    public static MannequinWrapper spawn(LocationWrapper location) {
        EntityWrapper entity = Services.ENTITY.spawnEntity(location, Key.key("minecraft:mannequin"));
        return new MannequinWrapper(entity.getNative());
    }

    public void setProfile(UUID uuid, String name) {
        Services.ENTITY.setMannequinProfile(nativeEntity, uuid, name);
    }

    public void setSkinParts(
            boolean cape,
            boolean hat,
            boolean jacket,
            boolean leftSleeve,
            boolean rightSleeve,
            boolean leftPants,
            boolean rightPants
    ) {
        Services.ENTITY.setMannequinSkinParts(
                nativeEntity,
                cape,
                hat,
                jacket,
                leftSleeve,
                rightSleeve,
                leftPants,
                rightPants
        );
    }

    public void setImmovable(boolean immovable) {
        Services.ENTITY.setMannequinImmovable(nativeEntity, immovable);
    }

    public void setMainHand(boolean rightHand) {
        Services.ENTITY.setMannequinMainHand(nativeEntity, rightHand);
    }
}
