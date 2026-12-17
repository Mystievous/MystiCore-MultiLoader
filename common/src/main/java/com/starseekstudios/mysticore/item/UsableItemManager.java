package com.starseekstudios.mysticore.item;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.util.ItemStackWrapper;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;

import net.kyori.adventure.key.Key;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class UsableItemManager {

    public static final Key USABLE_ITEM_TYPE_KEY = Key.key(Constants.MOD_ID, "usable-type");

    public static final Map<Key, Consumer<PlayerWrapper>> actions = new HashMap<>();
    public static final Map<Key, String> permissions = new HashMap<>();

    public static UsableItem createItem(
            Key usableType, Supplier<ItemStackWrapper> template, Consumer<PlayerWrapper> action) {
        return new UsableItem(usableType, template, action);
    }

    public static UsableItem createItem(Key usableType, Supplier<ItemStackWrapper> template) {
        return new UsableItem(usableType, template);
    }

    public static Optional<String> getPermission(ItemStackWrapper item) {
        return item.getKey(USABLE_ITEM_TYPE_KEY).map(permissions::get);
    }

    public static Optional<Consumer<PlayerWrapper>> getAction(ItemStackWrapper item) {
        return item.getKey(USABLE_ITEM_TYPE_KEY).map(actions::get);
    }

    public static class UsableItem {

        private final Key usableType;
        private final Supplier<ItemStackWrapper> template;
        private String permission;

        private UsableItem(Key usableType, Supplier<ItemStackWrapper> template) {
            this.usableType = usableType;
            this.template = template;
        }

        private UsableItem(
                Key usableType,
                Supplier<ItemStackWrapper> template,
                Consumer<PlayerWrapper> action) {
            this(usableType, template);
            withAction(action);
        }

        public UsableItem withAction(Consumer<PlayerWrapper> action) {
            actions.put(usableType, action);
            return this;
        }

        public UsableItem withPermission(String permission) {
            this.permission = permission;
            permissions.put(usableType, this.permission);
            return this;
        }

        public String getPermission() {
            return this.permission;
        }

        public ItemStackWrapper getItem() {
            return template.get().copy().setKey(USABLE_ITEM_TYPE_KEY, usableType);
        }
    }
}
