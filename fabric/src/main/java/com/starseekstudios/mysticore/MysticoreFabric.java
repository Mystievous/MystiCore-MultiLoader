package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.*;
import com.starseekstudios.mysticore.item.UsableItemManager;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.TextUtil;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

public class MysticoreFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Constants.LOG.info("Hello Fabric world!");
        MysticoreMinecraft.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            for (var command : CommandRegistry.getCommands()) {
                dispatcher.register(command.create());
            }
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer)) return InteractionResult.PASS;

            PlayerWrapper playerWrapper = PlayerWrapper.of(player);
            ItemStackWrapper itemWrapper = ItemStackWrapper.of(player.getItemInHand(hand));

            var action = UsableItemManager.getAction(itemWrapper);
            if (action.isEmpty()) {
                return InteractionResult.PASS;
            }

            var permission = UsableItemManager.getPermission(itemWrapper);
            var hasPermission = true;
            if (permission.isPresent()) {
                hasPermission = Services.PERMISSION.hasPermission(playerWrapper, permission.get());
            }
            if (!hasPermission) {
                playerWrapper
                        .toAudience()
                        .sendMessage(
                                TextUtil.errorMessage(
                                        "You do not have permission to use this item!"));
                return InteractionResult.CONSUME;
            }

            action.get().accept(playerWrapper);

            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ((com.starseekstudios.mysticore.platform.MinecraftSchedulerHelper) Services.SCHEDULER)
                    .tick();
        });

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            MysticoreMinecraft.server = server;
            com.starseekstudios.mysticore.platform.MinecraftItemStackHelper.setServer(server);
            com.starseekstudios.mysticore.platform.MinecraftInventoryHelper.setServer(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            MysticoreMinecraft.server = null;
            com.starseekstudios.mysticore.platform.MinecraftItemStackHelper.setServer(null);
            com.starseekstudios.mysticore.platform.MinecraftInventoryHelper.setServer(null);
        });
    }
}
