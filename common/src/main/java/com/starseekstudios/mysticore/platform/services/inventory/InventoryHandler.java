package com.starseekstudios.mysticore.platform.services.inventory;

import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

public interface InventoryHandler {
    void onClick(ClickContext context);

    default void onClose(PlayerWrapper player) {}
}
