package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import java.util.Optional;

public class ProjectileWrapper extends EntityWrapper {

    protected ProjectileWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static ProjectileWrapper of(Object nativeEntity) {
        return new ProjectileWrapper(nativeEntity);
    }

    public Optional<EntityWrapper> getShooter() {
        Object shooter = Services.ENTITY.getProjectileShooter(nativeEntity);
        return shooter != null ? Optional.of(EntityWrapper.of(shooter)) : Optional.empty();
    }

    public void setShooter(EntityWrapper shooter) {
        Services.ENTITY.setProjectileShooter(nativeEntity, shooter.getNative());
    }
}
