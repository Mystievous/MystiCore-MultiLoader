package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.IAudienceHelper;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import org.bukkit.Bukkit;

public class PaperAudienceHelper implements IAudienceHelper {

    @Override
    public Audience fromCommandSource(Object commandSourceStack) {
        CommandSourceStack commandSource = (CommandSourceStack) commandSourceStack;
        return commandSource.getSender();
    }

    @Override
    public Audience server() {
        return Bukkit.getServer();
    }
}
