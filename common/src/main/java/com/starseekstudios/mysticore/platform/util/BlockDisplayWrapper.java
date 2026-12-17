package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;

import net.kyori.adventure.key.Key;

public class BlockDisplayWrapper extends DisplayWrapper {

    protected BlockDisplayWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static BlockDisplayWrapper of(Object nativeEntity) {
        return new BlockDisplayWrapper(nativeEntity);
    }

    public static BlockDisplayWrapper spawn(LocationWrapper location, Key blockType) {
        EntityWrapper entity =
                Services.ENTITY.spawnEntity(location, Key.key("minecraft:block_display"));
        BlockDisplayWrapper display = new BlockDisplayWrapper(entity.getNative());
        display.setBlock(blockType);
        return display;
    }

    public Key getBlock() {
        return Services.ENTITY.getBlockDisplayBlock(nativeEntity);
    }

    public void setBlock(Key blockType) {
        Services.ENTITY.setBlockDisplayBlock(nativeEntity, blockType);
    }
}
