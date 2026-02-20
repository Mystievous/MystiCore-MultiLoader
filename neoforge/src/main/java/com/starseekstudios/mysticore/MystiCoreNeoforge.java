package com.starseekstudios.mysticore;


import com.starseekstudios.mysticore.command.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(Constants.MOD_ID)
public class MystiCoreNeoforge {

    public MystiCoreNeoforge(IEventBus eventBus) {
        Constants.LOG.info("Hello NeoForge world!");
        MinecraftCommonClass.init();

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            event.getDispatcher().register(HelloCommand.create());
            event.getDispatcher().register(ChestCommand.create(ChestCommandHelper::openChest));
            event.getDispatcher().register(WandCommand.create());
            event.getDispatcher().register(BrushCommand.create());
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getLevel().isClientSide()) return;
            if (WandCommandHelper.isWand(event.getItemStack()) && event.getEntity() instanceof ServerPlayer serverPlayer) {
                WandCommandHelper.openWandGui(serverPlayer);
                event.setCanceled(true);
            }
        });
    }
}