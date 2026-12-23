package com.starseekstudios.mysticore.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.ICommandArgumentHelper;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;
import com.starseekstudios.mysticore.util.MinecraftConversions;
import net.kyori.adventure.key.Key;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;

import java.util.Collection;
import java.util.UUID;

public class MinecraftCommandArgumentHelper implements ICommandArgumentHelper {

    @Override
    public <S> SuggestionProvider<S> suggestions(SuggestionProvider<S> provider) {
        return provider;
    }

    /** Fabric/NeoForge always has CommandSourceStack as the command source */
    @SuppressWarnings("unchecked")
    private static CommandContext<CommandSourceStack> vanilla(CommandContext<?> ctx) {
        return (CommandContext<CommandSourceStack>) ctx;
    }

    @Override
    public ArgumentType<String> word() {
        return StringArgumentType.word();
    }

    @Override
    public ArgumentType<String> string() {
        return StringArgumentType.string();
    }

    @Override
    public ArgumentType<String> greedyString() {
        return StringArgumentType.greedyString();
    }

    @Override
    public ArgumentType<Integer> integer() {
        return IntegerArgumentType.integer();
    }

    @Override
    public ArgumentType<Integer> integer(int min) {
        return IntegerArgumentType.integer(min);
    }

    @Override
    public ArgumentType<Integer> integer(int min, int max) {
        return IntegerArgumentType.integer(min, max);
    }

    @Override
    public ArgumentType<Double> decimal() {
        return DoubleArgumentType.doubleArg();
    }

    @Override
    public ArgumentType<Double> decimal(double min) {
        return DoubleArgumentType.doubleArg(min);
    }

    @Override
    public ArgumentType<Double> decimal(double min, double max) {
        return DoubleArgumentType.doubleArg(min, max);
    }

    @Override
    public ArgumentType<Boolean> bool() {
        return BoolArgumentType.bool();
    }

    @Override
    public ArgumentType<UUID> uuid() {
        return UuidArgument.uuid();
    }

    @Override
    public ArgumentType<?> entity() {
        return EntityArgument.entity();
    }

    @Override
    public EntityWrapper getEntity(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return EntityWrapper.of(EntityArgument.getEntity(vanilla(ctx), name));
    }

    @Override
    public ArgumentType<?> entities() {
        return EntityArgument.entities();
    }

    @Override
    public Collection<EntityWrapper> getEntities(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return EntityArgument.getEntities(vanilla(ctx), name).stream().map(EntityWrapper::of).toList();
    }

    @Override
    public ArgumentType<?> player() {
        return EntityArgument.player();
    }

    @Override
    public PlayerWrapper getPlayer(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return PlayerWrapper.of(EntityArgument.getPlayer(vanilla(ctx), name));
    }

    @Override
    public ArgumentType<?> players() {
        return EntityArgument.players();
    }

    @Override
    public Collection<PlayerWrapper> getPlayers(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return EntityArgument.getPlayers(vanilla(ctx), name).stream().map(PlayerWrapper::of).toList();
    }

    @Override
    public ArgumentType<?> offlinePlayers() {
        return GameProfileArgument.gameProfile();
    }

    @Override
    public Collection<IPlayerIdentity> getOfflinePlayers(CommandContext<?> ctx, String name)
            throws CommandSyntaxException {
        var server = MysticoreMinecraft.getServer();
        return GameProfileArgument.getGameProfiles(vanilla(ctx), name).stream().map(entry -> {
            var player = server.getPlayerList().getPlayer(entry.id());
            if (player == null) {
                return OfflinePlayerWrapper.of(entry.id(), entry.name());
            }
            return PlayerWrapper.of(player);
        }).toList();
    }

    @Override
    public ArgumentType<?> gameMode() {
        return GameModeArgument.gameMode();
    }

    @Override
    public GameMode getGameMode(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return MinecraftConversions.fromGameType(GameModeArgument.getGameMode(vanilla(ctx), name));
    }

    @Override
    public ArgumentType<?> world() {
        return DimensionArgument.dimension();
    }

    @Override
    public WorldWrapper getWorld(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return WorldWrapper.of(DimensionArgument.getDimension(vanilla(ctx), name));
    }

    @Override
    public ArgumentType<?> key() {
        return IdentifierArgument.id();
    }

    @Override
    public Key getKey(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return MinecraftConversions.identifierToKey(IdentifierArgument.getId(vanilla(ctx), name));
    }

    @Override
    public ArgumentType<?> blockPosition() {
        return BlockPosArgument.blockPos();
    }

    @Override
    public LocationWrapper getBlockPosition(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        var context = vanilla(ctx);
        BlockPos blockPos = BlockPosArgument.getBlockPos(context, name);
        return new LocationWrapper(
                Key.key(context.getSource().getLevel().dimension().identifier().toString()),
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ()
        );
    }
}
