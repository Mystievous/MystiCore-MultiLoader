package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import net.kyori.adventure.key.Key;

public class ItemDisplayWrapper extends DisplayWrapper {

    protected ItemDisplayWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static ItemDisplayWrapper of(Object nativeEntity) {
        return new ItemDisplayWrapper(nativeEntity);
    }

    public static ItemDisplayWrapper spawn(LocationWrapper location, ItemStackWrapper item) {
        EntityWrapper entity =
                Services.ENTITY.spawnEntity(location, Key.key("minecraft:item_display"));
        ItemDisplayWrapper display = new ItemDisplayWrapper(entity.getNative());
        display.setItemStack(item);
        return display;
    }

    public ItemStackWrapper getItemStack() {
        return Services.ENTITY.getItemDisplayStack(nativeEntity);
    }

    public void setItemStack(ItemStackWrapper item) {
        Services.ENTITY.setItemDisplayStack(nativeEntity, item);
    }
}
