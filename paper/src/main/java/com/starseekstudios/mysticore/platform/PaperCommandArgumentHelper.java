package com.starseekstudios.mysticore.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.ICommandArgumentHelper;
import com.starseekstudios.mysticore.platform.util.EntityWrapper;
import com.starseekstudios.mysticore.platform.util.IPlayerIdentity;
import com.starseekstudios.mysticore.platform.util.LocationWrapper;
import com.starseekstudios.mysticore.platform.util.OfflinePlayerWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.platform.util.WorldWrapper;
import com.starseekstudios.mysticore.util.PaperConversions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.BlockPositionResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.PlayerProfileListResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.Collection;
import java.util.UUID;

public class PaperCommandArgumentHelper implements ICommandArgumentHelper {

    @Override
    public <S> SuggestionProvider<S> suggestions(SuggestionProvider<S> provider) {
        return provider;
    }

    private static CommandSourceStack source(CommandContext<?> ctx) {
        return (CommandSourceStack) ctx.getSource();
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
        return ArgumentTypes.uuid();
    }

    @Override
    public ArgumentType<?> entity() {
        return ArgumentTypes.entity();
    }

    @Override
    public EntityWrapper getEntity(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        var resolver = ctx.getArgument(name, EntitySelectorArgumentResolver.class);
        var entity = resolver.resolve(source(ctx)).getFirst();
        return EntityWrapper.of(entity);
    }

    @Override
    public ArgumentType<?> entities() {
        return ArgumentTypes.entities();
    }

    @Override
    public Collection<EntityWrapper> getEntities(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        var resolver = ctx.getArgument(name, EntitySelectorArgumentResolver.class);
        return resolver.resolve(source(ctx)).stream().map(EntityWrapper::of).toList();
    }

    @Override
    public ArgumentType<?> player() {
        return ArgumentTypes.player();
    }

    @Override
    public PlayerWrapper getPlayer(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        var resolver = ctx.getArgument(name, PlayerSelectorArgumentResolver.class);
        var player = resolver.resolve(source(ctx)).getFirst();
        return PlayerWrapper.of(player);
    }

    @Override
    public ArgumentType<?> players() {
        return ArgumentTypes.players();
    }

    @Override
    public Collection<PlayerWrapper> getPlayers(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        var resolver = ctx.getArgument(name, PlayerSelectorArgumentResolver.class);
        return resolver.resolve(source(ctx)).stream().map(PlayerWrapper::of).toList();
    }

    @Override
    public ArgumentType<?> offlinePlayers() {
        return ArgumentTypes.playerProfiles();
    }

    @Override
    public Collection<IPlayerIdentity> getOfflinePlayers(CommandContext<?> ctx, String name)
            throws CommandSyntaxException {
        var resolver = ctx.getArgument(name, PlayerProfileListResolver.class);
        return resolver.resolve(source(ctx)).stream().map(entry -> {
            var player = Bukkit.getPlayer(entry.getId());
            if (player == null) {
                return OfflinePlayerWrapper.of(entry.getId(), entry.getName());
            }
            return PlayerWrapper.of(player);
        }).toList();
    }

    @Override
    public ArgumentType<?> gameMode() {
        return ArgumentTypes.gameMode();
    }

    @Override
    public GameMode getGameMode(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return PaperConversions.fromBukkitGameMode(ctx.getArgument(name, org.bukkit.GameMode.class));
    }

    @Override
    public ArgumentType<?> world() {
        return ArgumentTypes.world();
    }

    @Override
    public WorldWrapper getWorld(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return WorldWrapper.of(ctx.getArgument(name, World.class));
    }

    @Override
    public ArgumentType<?> key() {
        return ArgumentTypes.key();
    }

    @Override
    public Key getKey(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        return ctx.getArgument(name, Key.class);
    }

    @Override
    public ArgumentType<?> blockPosition() {
        return ArgumentTypes.blockPosition();
    }

    @Override
    public LocationWrapper getBlockPosition(CommandContext<?> ctx, String name) throws CommandSyntaxException {
        var resolver = ctx.getArgument(name, BlockPositionResolver.class);
        var source = source(ctx);
        var blockPos = resolver.resolve(source);
        return new LocationWrapper(source.getLocation().getWorld().key(), blockPos.x(), blockPos.y(), blockPos.z());
    }
}
