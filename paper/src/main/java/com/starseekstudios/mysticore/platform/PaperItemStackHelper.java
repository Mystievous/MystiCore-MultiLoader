package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.data.ArmorTrimConverter;
import com.starseekstudios.mysticore.platform.data.AttributeModifierConverter;
import com.starseekstudios.mysticore.platform.data.EnchantmentConverter;
import com.starseekstudios.mysticore.platform.data.EquippableConverter;
import com.starseekstudios.mysticore.platform.data.InstrumentConverter;
import com.starseekstudios.mysticore.platform.data.PotionDataConverter;
import com.starseekstudios.mysticore.platform.services.item.IItemStackHelper;
import com.starseekstudios.mysticore.platform.services.item.ItemDataType;
import com.starseekstudios.mysticore.platform.services.item.data.DataConverter;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import com.starseekstudios.mysticore.util.PaperColorUtil;
import com.starseekstudios.mysticore.util.PaperConversions;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.JukeboxPlayable;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@SuppressWarnings("UnstableApiUsage")
public class PaperItemStackHelper implements IItemStackHelper {

    // -- Helpers --

    private static TooltipDisplay.Builder copyOf(@Nullable TooltipDisplay tooltip) {
        var builder = TooltipDisplay.tooltipDisplay();
        if (tooltip != null) {
            builder
                    .splitLines(tooltip.splitLines())
                    .hideTooltip(tooltip.hideTooltip())
                    .hiddenComponents(tooltip.hiddenComponents());
        }
        return builder;
    }

    // -- Binding registry --

    private record Binding<T, N>(
            DataComponentType.Valued<N> nativeType,
            Function<T, N> toNative,
            Function<N, T> fromNative
    ) {
        Optional<T> get(ItemStack stack) {
            N val = stack.getData(nativeType);
            return val == null ? Optional.empty() : Optional.of(fromNative.apply(val));
        }

        void set(ItemStack stack, T value) {
            stack.setData(nativeType, toNative.apply(value));
        }

        void remove(ItemStack stack) {
            stack.unsetData(nativeType);
        }
    }

    private static final Map<ItemDataType<?>, Binding<?, ?>> BINDINGS = new HashMap<>();

    private static <T, N> void bind(
            ItemDataType<T> type,
            DataComponentType.Valued<N> nativeType,
            Function<T, N> toNative,
            Function<N, T> fromNative
    ) {
        BINDINGS.put(type, new Binding<>(nativeType, toNative, fromNative));
    }

    private static <T, N> void bind(
            ItemDataType<T> type,
            DataComponentType.Valued<N> nativeType,
            DataConverter<T, N> converter
    ) {
        BINDINGS.put(type, new Binding<>(nativeType, converter::encode, converter::decode));
    }

    private static <T> void direct(ItemDataType<T> type, DataComponentType.Valued<T> nativeType) {
        BINDINGS.put(type, new Binding<>(nativeType, Function.identity(), Function.identity()));
    }

    static {
        direct(ItemDataType.ITEM_NAME, DataComponentTypes.ITEM_NAME);
        direct(ItemDataType.CUSTOM_NAME, DataComponentTypes.CUSTOM_NAME);
        direct(ItemDataType.ITEM_MODEL, DataComponentTypes.ITEM_MODEL);
        bind(
                ItemDataType.JUKEBOX_PLAYABLE,
                DataComponentTypes.JUKEBOX_PLAYABLE,
                key -> JukeboxPlayable.jukeboxPlayable(
                        RegistryAccess.registryAccess()
                                .getRegistry(RegistryKey.JUKEBOX_SONG)
                                .getOrThrow(key)
                ).build(),
                playable -> playable.jukeboxSong().key()
        );
        direct(ItemDataType.MAX_STACK_SIZE, DataComponentTypes.MAX_STACK_SIZE);
        direct(ItemDataType.ENCHANTMENT_GLINT_OVERRIDE, DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);

        bind(ItemDataType.LORE, DataComponentTypes.LORE, ItemLore::lore, ItemLore::lines);
        bind(ItemDataType.POTION_CONTENTS, DataComponentTypes.POTION_CONTENTS, new PotionDataConverter());
        bind(
                ItemDataType.DYED_COLOR,
                DataComponentTypes.DYED_COLOR,
                PaperColorUtil::toDyedItemColor,
                PaperColorUtil::fromDyedItemColor
        );

        bind(
                ItemDataType.ATTRIBUTE_MODIFIERS,
                DataComponentTypes.ATTRIBUTE_MODIFIERS,
                new AttributeModifierConverter()
        );
        var enchantmentConverter = new EnchantmentConverter();
        bind(ItemDataType.ENCHANTMENTS, DataComponentTypes.ENCHANTMENTS, enchantmentConverter);
        bind(ItemDataType.STORED_ENCHANTMENTS, DataComponentTypes.STORED_ENCHANTMENTS, enchantmentConverter);
        bind(ItemDataType.EQUIPPABLE, DataComponentTypes.EQUIPPABLE, new EquippableConverter());
        bind(ItemDataType.TRIM, DataComponentTypes.TRIM, new ArmorTrimConverter());
        bind(ItemDataType.INSTRUMENT, DataComponentTypes.INSTRUMENT, new InstrumentConverter());
    }

    // -- Creation --

    @Override
    public Object create(Key itemId, int count) {
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM);
        ItemType itemType = registry.get(itemId);
        if (itemType == null) {
            throw new IllegalArgumentException("Unknown item type: " + itemId);
        }
        return itemType.createItemStack(count);
    }

    // -- Generic data component API --

    @SuppressWarnings("unchecked")
    @Override
    public <T> Optional<T> getData(Object stack, ItemDataType<T> type) {
        ItemStack itemStack = (ItemStack) stack;

        if (type == ItemDataType.UNBREAKABLE) {
            return (Optional<T>) Optional.of(itemStack.hasData(DataComponentTypes.UNBREAKABLE));
        }

        var binding = (Binding<T, ?>) BINDINGS.get(type);
        if (binding != null) return binding.get(itemStack);

        return Optional.empty();
    }

    @Override
    public <T> void setData(Object stack, ItemDataType<T> type, T value) {
        ItemStack itemStack = (ItemStack) stack;

        if (type == ItemDataType.UNBREAKABLE) {
            if (Boolean.TRUE.equals(value)) {
                itemStack.setData(DataComponentTypes.UNBREAKABLE);
            } else {
                itemStack.unsetData(DataComponentTypes.UNBREAKABLE);
            }
            return;
        }

        @SuppressWarnings("unchecked")
        var binding = (Binding<T, ?>) BINDINGS.get(type);
        if (binding != null) binding.set(itemStack, value);
    }

    @Override
    public void removeData(Object stack, ItemDataType<?> type) {
        ItemStack itemStack = (ItemStack) stack;

        if (type == ItemDataType.UNBREAKABLE) {
            itemStack.unsetData(DataComponentTypes.UNBREAKABLE);
            return;
        }

        var binding = BINDINGS.get(type);
        if (binding != null) binding.remove(itemStack);
    }

    @Override
    public void removeData(Object stack, Key type) {
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.DATA_COMPONENT_TYPE);
        var componentType = registry.get(type);
        if (componentType == null) {
            throw new IllegalArgumentException("Unknown data component type: " + type);
        }
        ((ItemStack) stack).unsetData(componentType);
    }

    @Override
    public void setData(Object stack, Key type, String snbt) throws IllegalArgumentException {
        var itemStack = (ItemStack) stack;
        var componentType = RegistryAccess.registryAccess().getRegistry(RegistryKey.DATA_COMPONENT_TYPE).get(type);
        if (componentType == null) {
            throw new IllegalArgumentException("Unknown data component type: " + type);
        }
        // Paper has no SNBT parser, so we construct a fake /give command input to parse it for us, and copy the result
        String input = itemStack.getType().getKey().asString() + "[" + type.asString() + "=" + snbt + "]";
        ItemStack source = Bukkit.getItemFactory().createItemStack(input);
        // componentType::equals makes it only copy the componentType we've selected back over to the item
        itemStack.copyDataFrom(source, componentType::equals);
    }

    @Override
    public void clearDefaults(Object stack) {
        var itemStack = (ItemStack) stack;
        itemStack.getType().asItemType().getDefaultDataTypes().forEach(itemStack::unsetData);
    }

    @Override
    public void hideData(Object stack, ItemDataType<?> type) {
        ItemStack itemStack = (ItemStack) stack;
        var componentType = resolveNativeType(type);
        if (componentType == null) return;
        var tooltip = copyOf(itemStack.getData(DataComponentTypes.TOOLTIP_DISPLAY))
                .addHiddenComponents(componentType);
        itemStack.setData(DataComponentTypes.TOOLTIP_DISPLAY, tooltip);
    }

    @Override
    public void hideTooltip(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var tooltip = copyOf(itemStack.getData(DataComponentTypes.TOOLTIP_DISPLAY))
                .hideTooltip(true);
        itemStack.setData(DataComponentTypes.TOOLTIP_DISPLAY, tooltip);
    }

    private DataComponentType resolveNativeType(ItemDataType<?> type) {
        if (type == ItemDataType.UNBREAKABLE) return DataComponentTypes.UNBREAKABLE;
        var binding = BINDINGS.get(type);
        return binding != null ? binding.nativeType() : null;
    }

    // -- Count --

    @Override
    public int getCount(Object stack) {
        return ((ItemStack) stack).getAmount();
    }

    @Override
    public void setCount(Object stack, int count) {
        ((ItemStack) stack).setAmount(count);
    }

    // -- Custom data tags --

    @Override
    public void setBooleanTag(Object stack, Key key, boolean value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editPersistentDataContainer(
                data -> data.set(PaperConversions.toNamespacedKey(key), PersistentDataType.BOOLEAN, value)
        );
    }

    @Override
    public Optional<Boolean> getBooleanTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return Optional.ofNullable(
                itemStack.getPersistentDataContainer()
                        .get(PaperConversions.toNamespacedKey(key), PersistentDataType.BOOLEAN)
        );
    }

    @Override
    public boolean hasTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getPersistentDataContainer().has(PaperConversions.toNamespacedKey(key));
    }

    @Override
    public void setStringTag(Object stack, Key key, String value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editPersistentDataContainer(
                data -> data.set(PaperConversions.toNamespacedKey(key), PersistentDataType.STRING, value)
        );
    }

    @Override
    public Optional<String> getStringTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return Optional.ofNullable(
                itemStack.getPersistentDataContainer()
                        .get(PaperConversions.toNamespacedKey(key), PersistentDataType.STRING)
        );
    }

    @Override
    public void setIntTag(Object stack, Key key, int value) {
        ItemStack itemStack = (ItemStack) stack;
        itemStack.editPersistentDataContainer(
                data -> data.set(PaperConversions.toNamespacedKey(key), PersistentDataType.INTEGER, value)
        );
    }

    @Override
    public Optional<Integer> getIntTag(Object stack, Key key) {
        ItemStack itemStack = (ItemStack) stack;
        return Optional.ofNullable(
                itemStack.getPersistentDataContainer()
                        .get(PaperConversions.toNamespacedKey(key), PersistentDataType.INTEGER)
        );
    }

    // -- Skull --

    @Override
    public void setPlayerProfile(Object stack, PlayerWrapper playerWrapper) {
        ItemStack itemStack = (ItemStack) stack;
        OfflinePlayer player = playerWrapper.getNative();
        itemStack.setData(DataComponentTypes.PROFILE, ResolvableProfile.resolvableProfile(player.getPlayerProfile()));
    }

    @Override
    public Optional<UUID> getPlayerID(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var profile = itemStack.getData(DataComponentTypes.PROFILE);
        if (profile == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(profile.uuid());
    }

    // -- Type --

    @Override
    public boolean isType(Object stack, String itemId) {
        return itemType(stack).equals(itemId);
    }

    @Override
    public String itemType(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.getType().getKey().toString();
    }

    @Override
    public Object copy(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.clone();
    }
}
