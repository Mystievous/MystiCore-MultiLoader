package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import net.kyori.adventure.key.Key;

public class ItemEntityWrapper extends EntityWrapper {

    protected ItemEntityWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static ItemEntityWrapper of(Object nativeEntity) {
        return new ItemEntityWrapper(nativeEntity);
    }

    public static ItemEntityWrapper spawn(LocationWrapper location, ItemStackWrapper item) {
        EntityWrapper entity = Services.ENTITY.spawnEntity(location, Key.key("minecraft:item"));
        ItemEntityWrapper itemEntity = new ItemEntityWrapper(entity.getNative());
        itemEntity.setItemStack(item);
        return itemEntity;
    }

    public ItemStackWrapper getItemStack() {
        return Services.ENTITY.getItemEntityStack(nativeEntity);
    }

    public void setItemStack(ItemStackWrapper item) {
        Services.ENTITY.setItemEntityStack(nativeEntity, item);
    }
}
