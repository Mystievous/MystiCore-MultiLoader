package com.starseekstudios.mysticore;


import com.starseekstudios.mysticore.command.*;
import com.starseekstudios.mysticore.command.impl.BrushCommand;
import com.starseekstudios.mysticore.command.impl.ChestCommand;
import com.starseekstudios.mysticore.command.impl.HelloCommand;
import com.starseekstudios.mysticore.command.impl.WandCommand;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod(Constants.MOD_ID)
public class MystiCoreNeoforge {

    private static volatile MinecraftServerAudiences adventure;

    public static MinecraftServerAudiences adventure() {
        if (adventure == null) {
            throw new IllegalStateException("Tried to access Adventure without a running server!");
        }
        return adventure;
    }

    public MystiCoreNeoforge(IEventBus eventBus) {
        Constants.LOG.info("Hello NeoForge world!");
        MinecraftCommonClass.init();

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            for (var command : SimpleCommand.all()) {
                event.getDispatcher().register(command.create());
            }

            event.getDispatcher().register(new ChestCommand().create(ChestCommandHelper::openChest));
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getLevel().isClientSide()) return;
            if (WandCommandHelper.isWand(event.getItemStack()) && event.getEntity() instanceof ServerPlayer serverPlayer) {
                WandCommandHelper.openWandGui(serverPlayer);
                event.setCanceled(true);
            }
        });

        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> adventure = MinecraftServerAudiences.of(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> adventure = null);
    }
}