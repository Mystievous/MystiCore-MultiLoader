package com.starseekstudios.mysticore;


import com.starseekstudios.mysticore.command.*;
import com.starseekstudios.mysticore.item.UsableItemManager;
import com.starseekstudios.mysticore.platform.NeoForgePermissionHelper;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.TextUtil;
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

        NeoForgePermissionHelper neoForgePermissionHelper = (NeoForgePermissionHelper) Services.PERMISSION;

        if (Services.PLATFORM.isModLoaded("luckperms")) {
            neoForgePermissionHelper.setLuckPermsLoaded();
        }

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            for (var command : SimpleCommand.all()) {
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
                playerWrapper.toAudience().sendMessage(TextUtil.errorMessage("You do not have permission to use this item!"));
                return;
            }

            action.get().accept(playerWrapper);
        });

        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> {
            adventure = MinecraftServerAudiences.of(e.getServer());
            com.starseekstudios.mysticore.platform.MinecraftItemStackHelper.setServer(e.getServer());
            com.starseekstudios.mysticore.platform.MinecraftInventoryHelper.setServer(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            adventure = null;
            com.starseekstudios.mysticore.platform.MinecraftItemStackHelper.setServer(null);
            com.starseekstudios.mysticore.platform.MinecraftInventoryHelper.setServer(null);
        });
    }
}