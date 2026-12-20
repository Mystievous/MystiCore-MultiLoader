package com.starseekstudios.mysticore.resourcepack;

import com.starseekstudios.mysticore.event.player.PlayerJoinedEvent;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.net.URI;
import java.util.List;

/**
 * ResourcePackSender
 */
public final class ResourcePackSender {

    private ResourcePackSender() {}

    public static void onJoin(PlayerJoinedEvent event) {
        List<ResourcePackInfo> packs = ResourcePacks.all()
                .stream()
                .flatMap(
                        pack -> ResourcePackServer.url(pack)
                                .map(
                                        url -> ResourcePackInfo.resourcePackInfo(
                                                pack.uuid(),
                                                URI.create(url),
                                                pack.sha1()
                                        )
                                )
                                .stream()
                )
                .toList();
        if (packs.isEmpty()) {
            return;
        }

        ResourcePackConfig.Settings settings = ResourcePackConfig.get();
        ResourcePackRequest request = ResourcePackRequest.resourcePackRequest()
                .packs(packs)
                .required(settings.required)
                .prompt(settings.prompt.isBlank() ? null : MiniMessage.miniMessage().deserialize(settings.prompt))
                // Keep packs sent by anything else on the server
                .replace(false)
                .build();
        event.player().toAudience().sendResourcePacks(request);
    }

}
