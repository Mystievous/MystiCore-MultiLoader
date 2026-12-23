package com.starseekstudios.mysticore;

import com.starseekstudios.mysticore.command.CommandRegistry;
import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.event.player.PlayerChattingEvent;
import com.starseekstudios.mysticore.event.player.PlayerDiedEvent;
import com.starseekstudios.mysticore.event.player.PlayerJoinedEvent;
import com.starseekstudios.mysticore.event.player.PlayerLeavingEvent;
import com.starseekstudios.mysticore.item.UsableItemManager;
import com.starseekstudios.mysticore.platform.NeoForgePermissionHelper;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Serialize;
import com.starseekstudios.mysticore.text.TextUtil;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(Constants.MOD_ID)
public class MystiCoreNeoforge {

    public MystiCoreNeoforge(IEventBus eventBus) {
        Constants.LOG.info("Hello NeoForge world!");
        MysticoreMinecraft.init();

        NeoForgePermissionHelper neoForgePermissionHelper = (NeoForgePermissionHelper) Services.PERMISSION;

        if (Services.PLATFORM.isModLoaded("luckperms")) {
            neoForgePermissionHelper.setLuckPermsLoaded();
        }

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            for (var command : CommandRegistry.getCommands()) {
                event.getDispatcher().register(command.create());
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getLevel().isClientSide()) return;
            if (!(event.getEntity() instanceof ServerPlayer)) return;

            PlayerWrapper playerWrapper = PlayerWrapper.of(event.getEntity());
            ItemStackWrapper itemWrapper = ItemStackWrapper.of(event.getItemStack());

            var action = UsableItemManager.getAction(itemWrapper);
            if (action.isEmpty()) {
                return;
            }

            event.setCanceled(true);

            var permission = UsableItemManager.getPermission(itemWrapper);
            if (permission.isPresent() && !Services.PERMISSION.hasPermission(playerWrapper, permission.get())) {
                playerWrapper.sendMessage(TextUtil.errorMessage("You do not have permission to use this item!"));
                return;
            }

            action.get().accept(playerWrapper);
        });

        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            ((com.starseekstudios.mysticore.platform.MinecraftSchedulerHelper) Services.SCHEDULER).tick();
        });

        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> {
            MysticoreMinecraft.server = e.getServer();
            com.starseekstudios.mysticore.platform.MinecraftItemStackHelper.setServer(e.getServer());
            com.starseekstudios.mysticore.platform.MinecraftInventoryHelper.setServer(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> {
            MystiEvents.SERVER_STARTED.fire(new com.starseekstudios.mysticore.event.server.ServerStartedEvent());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> {
            MystiEvents.SERVER_STOPPING.fire(new com.starseekstudios.mysticore.event.server.ServerStoppingEvent());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            MysticoreMinecraft.server = null;
            com.starseekstudios.mysticore.platform.MinecraftItemStackHelper.setServer(null);
            com.starseekstudios.mysticore.platform.MinecraftInventoryHelper.setServer(null);
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            var playerWrapper = PlayerWrapper.of(player);
            MystiEvents.PLAYER_JOINED.fire(new PlayerJoinedEvent(playerWrapper));
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            var playerWrapper = PlayerWrapper.of(player);
            MystiEvents.PLAYER_LEAVING.fire(new PlayerLeavingEvent(playerWrapper));
        });

        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerChatEvent event) -> {
            MystiEvents.PLAYER_CHATTING.fire(
                    new PlayerChattingEvent(
                            PlayerWrapper.of(event.getPlayer()),
                            Serialize.toAdventure(event.getMessage())
                    )
            );
        });

        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            var playerWrapper = PlayerWrapper.of(player);
            MystiEvents.PLAYER_DIED.fire(
                    new PlayerDiedEvent(
                            playerWrapper,
                            Serialize.toAdventure(player.getCombatTracker().getDeathMessage())
                    )
            );
        });
    }
}
