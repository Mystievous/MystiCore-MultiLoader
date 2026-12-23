package com.starseekstudios.mysticore.mixin.fabric;

import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.event.player.PlayerDiedEvent;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.text.Serialize;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    // At HEAD so the combat tracker still has the context.
    // Vanilla clears them before fabric calls the normal death event.
    @Inject(method = "die", at = @At("HEAD"))
    private void mysticore$firePlayerDied(DamageSource cause, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        MystiEvents.PLAYER_DIED.fire(
                new PlayerDiedEvent(
                        PlayerWrapper.of(player),
                        Serialize.toAdventure(player.getCombatTracker().getDeathMessage())
                )
        );
    }

}
