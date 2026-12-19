package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IBlockHelper;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.util.MinecraftConversions;

import net.kyori.adventure.key.Key;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MinecraftBlockHelper implements IBlockHelper {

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
        return MinecraftConversions.identifierToKey(id);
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
                        .getOptional(MinecraftConversions.keyToIdentifier(blockType))
                        .orElseThrow(() ->
                                new IllegalArgumentException("Unknown block type: " + blockType));
        BlockState blockState = block.defaultBlockState();
        int flags = applyPhysics ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS;
        level.setBlock(blockPos, blockState, flags);
    }
}
