package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IBlockHelper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;

import net.kyori.adventure.key.Key;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockType;

public class PaperBlockHelper implements IBlockHelper {

    @Override
    public Key getBlockType(LocationWrapper location) {
        World world =
                location.getWorld()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown world: " + location.worldKey()))
                        .getNative();
        Block block =
                world.getBlockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return block.getType().getKey();
    }

    @Override
    public void setBlockType(LocationWrapper location, Key blockType) {
        setBlockType(location, blockType, true);
    }

    @Override
    public void setBlockType(LocationWrapper location, Key blockType, boolean applyPhysics) {
        World world =
                location.getWorld()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown world: " + location.worldKey()))
                        .getNative();
        Block block =
                world.getBlockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BLOCK);
        BlockType type = registry.get(blockType);
        if (type == null) {
            throw new IllegalArgumentException("Unknown block type: " + blockType);
        }
        block.setBlockData(type.createBlockData(), applyPhysics);
    }
}
