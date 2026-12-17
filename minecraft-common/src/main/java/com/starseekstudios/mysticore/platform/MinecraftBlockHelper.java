package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IBlockHelper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;

import net.kyori.adventure.key.Key;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MinecraftBlockHelper implements IBlockHelper {

    private static Identifier keyToIdentifier(Key key) {
        return Identifier.fromNamespaceAndPath(key.namespace(), key.value());
    }

    private static Key identifierToKey(Identifier id) {
        return Key.key(id.getNamespace(), id.getPath());
    }

    @Override
    public Key getBlockType(LocationWrapper location) {
        ServerLevel level =
                location.getWorld()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown world: " + location.worldKey()))
                        .getNative();
        BlockPos blockPos =
                new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        Block block = level.getBlockState(blockPos).getBlock();
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return identifierToKey(id);
    }

    @Override
    public void setBlockType(LocationWrapper location, Key blockType) {
        setBlockType(location, blockType, true);
    }

    @Override
    public void setBlockType(LocationWrapper location, Key blockType, boolean applyPhysics) {
        ServerLevel level =
                location.getWorld()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown world: " + location.worldKey()))
                        .getNative();
        BlockPos blockPos =
                new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        Block block =
                BuiltInRegistries.BLOCK
                        .getOptional(keyToIdentifier(blockType))
                        .orElseThrow(() ->
                                new IllegalArgumentException("Unknown block type: " + blockType));
        BlockState blockState = block.defaultBlockState();
        int flags = applyPhysics ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS;
        level.setBlock(blockPos, blockState, flags);
    }
}
