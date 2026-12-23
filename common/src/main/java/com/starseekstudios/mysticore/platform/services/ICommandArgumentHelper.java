package com.starseekstudios.mysticore.platform.services;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;
import net.kyori.adventure.key.Key;

import java.util.Collection;
import java.util.UUID;

public interface ICommandArgumentHelper {

    /**
     * Wraps a suggestion provider so it works in a command tree.
     *
     * <p>Use only the builder and already-parsed arguments in the provider. On some platforms
     * {@code ctx.getSource()} is not the usual command source, so reading it can fail.
     */
    <S> SuggestionProvider<S> suggestions(SuggestionProvider<S> provider);

    ArgumentType<String> word();

    ArgumentType<String> string();

    ArgumentType<String> greedyString();

    ArgumentType<Integer> integer();

    ArgumentType<Integer> integer(int min);

    ArgumentType<Integer> integer(int min, int max);

    ArgumentType<Double> decimal();

    ArgumentType<Double> decimal(double min);

    ArgumentType<Double> decimal(double min, double max);

    ArgumentType<Boolean> bool();

    ArgumentType<UUID> uuid();

    /**
     * Argument type depends on platform. Use {@link #getEntity(CommandContext, String)} to get the
     * EntityWrapper.
     */
    ArgumentType<?> entity();

    EntityWrapper getEntity(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getEntities(CommandContext, String)} to get
     * the EntityWrappers.
     */
    ArgumentType<?> entities();

    Collection<EntityWrapper> getEntities(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getPlayer(CommandContext, String)} to get the
     * PlayerWrapper.
     */
    ArgumentType<?> player();

    PlayerWrapper getPlayer(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getPlayers(CommandContext, String)} to get the
     * PlayerWrappers.
     */
    ArgumentType<?> players();

    Collection<PlayerWrapper> getPlayers(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Select players by username or selector, including offline players who have never joined.
     * Online players are returned as {@link PlayerWrapper}, offline ones are {@link OfflinePlayerWrapper}.
     *
     * <p>Argument type depends on platform. Use {@link #getOfflinePlayers(CommandContext, String)} to get the
     * IPlayerIdentity objects.
     */
    ArgumentType<?> offlinePlayers();

    Collection<IPlayerIdentity> getOfflinePlayers(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getGameMode(CommandContext, String)} to get
     * the GameMode.
     */
    ArgumentType<?> gameMode();

    GameMode getGameMode(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getWorld(CommandContext, String)} to get the
     * WorldWrapper.
     */
    ArgumentType<?> world();

    WorldWrapper getWorld(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getKey(CommandContext, String)} to get the
     * Key.
     */
    ArgumentType<?> key();

    Key getKey(CommandContext<?> ctx, String name) throws CommandSyntaxException;

    /**
     * Argument type depends on platform. Use {@link #getBlockPosition(CommandContext, String)} to
     * get the LocationWrapper.
     */
    ArgumentType<?> blockPosition();

    LocationWrapper getBlockPosition(CommandContext<?> ctx, String name) throws CommandSyntaxException;
}
