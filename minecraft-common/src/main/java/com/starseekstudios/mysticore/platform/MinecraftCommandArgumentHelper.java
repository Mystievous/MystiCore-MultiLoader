package com.starseekstudios.mysticore.platform;

import com.mojang.brigadier.arguments.ArgumentType;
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
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.core.BlockPos;

import java.util.Collection;
import java.util.UUID;

public class MinecraftCommandArgumentHelper implements ICommandArgumentHelper {

    @Override
    @SuppressWarnings("unchecked")
    public <S> SuggestionProvider<S> suggestions(SuggestionProvider<S> provider) {
        ServerOnlyCustomSuggestion suggestion = (server, ctx, builder) -> provider
                .getSuggestions((CommandContext<S>) ctx, builder);
        return suggestion.toBrigadier();
    }

    /** Fabric/NeoForge always has CommandSourceStack as the command source */
    @SuppressWarnings("unchecked")
    private static CommandContext<CommandSourceStack> vanilla(CommandContext<?> ctx) {
        return (CommandContext<CommandSourceStack>) ctx;
    }

    @Override
    public ArgumentType<String> word() {
        return StringArgument.word();
    }

    @Override
    public ArgumentType<String> string() {
        return StringArgument.string();
    }

    @Override
    public ArgumentType<String> greedyString() {
        return StringArgument.greedyString();
    }

    @Override
    public ArgumentType<Integer> integer() {
        return IntegerArgument.integer();
    }

    @Override
    public ArgumentType<Integer> integer(int min) {
        return IntegerArgument.integer(min);
    }

    @Override
    public ArgumentType<Integer> integer(int min, int max) {
        return IntegerArgument.integer(min, max);
    }

    @Override
    public ArgumentType<Double> decimal() {
        return DoubleArgument.doubleArg();
    }

    @Override
    public ArgumentType<Double> decimal(double min) {
        return DoubleArgument.doubleArg(min);
    }

    @Override
    public ArgumentType<Double> decimal(double min, double max) {
        return DoubleArgument.doubleArg(min, max);
    }

    @Override
    public ArgumentType<Boolean> bool() {
        return BooleanArgument.bool();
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
