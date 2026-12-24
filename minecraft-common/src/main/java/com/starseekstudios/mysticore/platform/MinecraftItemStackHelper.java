package com.starseekstudios.mysticore.platform;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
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
import com.starseekstudios.mysticore.text.Serialize;
import com.starseekstudios.mysticore.util.MinecraftColorUtil;
import com.starseekstudios.mysticore.util.MinecraftConversions;
import net.kyori.adventure.key.Key;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

public class MinecraftItemStackHelper implements IItemStackHelper {

    private static volatile RegistryAccess registryAccess;

    public static void setServer(MinecraftServer server) {
        registryAccess = server != null ? server.registryAccess() : null;
    }

    private static RegistryAccess getRegistryAccess() {
        RegistryAccess ra = registryAccess;
        if (ra == null) throw new IllegalStateException("Server not available yet");
        return ra;
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null ? customData.copyTag() : new CompoundTag();
    }

    private static void updateCustomTag(ItemStack stack, Consumer<CompoundTag> modifier) {
        CompoundTag tag = getCustomTag(stack);
        modifier.accept(tag);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    // -- Binding registry --

    private record Binding<T, N>(DataComponentType<N> nativeType, Function<T, N> toNative, Function<N, T> fromNative) {
        Optional<T> get(ItemStack stack) {
            N val = stack.get(nativeType);
            return val == null ? Optional.empty() : Optional.of(fromNative.apply(val));
        }

        void set(ItemStack stack, T value) {
            stack.set(nativeType, toNative.apply(value));
        }

        void remove(ItemStack stack) {
            stack.remove(nativeType);
        }
    }

    private static final Map<ItemDataType<?>, Binding<?, ?>> BINDINGS = new HashMap<>();

    private static <T, N> void bind(
            ItemDataType<T> type,
            DataComponentType<N> nativeType,
            Function<T, N> toNative,
            Function<N, T> fromNative
    ) {
        BINDINGS.put(type, new Binding<>(nativeType, toNative, fromNative));
    }

    private static <T, N> void bind(
            ItemDataType<T> type,
            DataComponentType<N> nativeType,
            DataConverter<T, N> converter
    ) {
        BINDINGS.put(type, new Binding<>(nativeType, converter::encode, converter::decode));
    }

    private static <T> void direct(ItemDataType<T> type, DataComponentType<T> nativeType) {
        BINDINGS.put(type, new Binding<>(nativeType, Function.identity(), Function.identity()));
    }

    static {
        bind(ItemDataType.ITEM_NAME, DataComponents.ITEM_NAME, Serialize::toMC, Serialize::toAdventure);
        bind(ItemDataType.CUSTOM_NAME, DataComponents.CUSTOM_NAME, Serialize::toMC, Serialize::toAdventure);
        bind(
                ItemDataType.ITEM_MODEL,
                DataComponents.ITEM_MODEL,
                MinecraftConversions::keyToIdentifier,
                MinecraftConversions::identifierToKey
        );
        bind(
                ItemDataType.JUKEBOX_PLAYABLE,
                DataComponents.JUKEBOX_PLAYABLE,
                key -> new JukeboxPlayable(
                        getRegistryAccess().lookupOrThrow(Registries.JUKEBOX_SONG)
                                .getOrThrow(
                                        ResourceKey.create(
                                                Registries.JUKEBOX_SONG,
                                                MinecraftConversions.keyToIdentifier(key)
                                        )
                                )
                ),
                playable -> MinecraftConversions.identifierToKey(
                        playable.song()
                                .unwrapKey()
                                .orElseThrow()
                                .identifier()
                )
        );
        direct(ItemDataType.MAX_STACK_SIZE, DataComponents.MAX_STACK_SIZE);
        direct(ItemDataType.ENCHANTMENT_GLINT_OVERRIDE, DataComponents.ENCHANTMENT_GLINT_OVERRIDE);

        bind(
                ItemDataType.LORE,
                DataComponents.LORE,
                lore -> new ItemLore(lore.stream().map(Serialize::toMC).toList()),
                itemLore -> itemLore.lines().stream().map(Serialize::toAdventure).toList()
        );
        bind(ItemDataType.POTION_CONTENTS, DataComponents.POTION_CONTENTS, new PotionDataConverter());
        bind(
                ItemDataType.DYED_COLOR,
                DataComponents.DYED_COLOR,
                MinecraftColorUtil::toDyedItemColor,
                MinecraftColorUtil::fromDyedItemColor
        );

        bind(ItemDataType.ATTRIBUTE_MODIFIERS, DataComponents.ATTRIBUTE_MODIFIERS, new AttributeModifierConverter());
        bind(ItemDataType.UNBREAKABLE, DataComponents.UNBREAKABLE, b -> Unit.INSTANCE, u -> true);

        var enchantmentConverter = new EnchantmentConverter(MinecraftItemStackHelper::getRegistryAccess);
        bind(ItemDataType.ENCHANTMENTS, DataComponents.ENCHANTMENTS, enchantmentConverter);
        bind(ItemDataType.STORED_ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS, enchantmentConverter);
        bind(ItemDataType.EQUIPPABLE, DataComponents.EQUIPPABLE, new EquippableConverter());
        bind(
                ItemDataType.TRIM,
                DataComponents.TRIM,
                new ArmorTrimConverter(MinecraftItemStackHelper::getRegistryAccess)
        );
        bind(
                ItemDataType.INSTRUMENT,
                DataComponents.INSTRUMENT,
                new InstrumentConverter(MinecraftItemStackHelper::getRegistryAccess)
        );
    }

    // -- Creation --

    @Override
    public Object create(Key itemId, int count) {
        var item = BuiltInRegistries.ITEM.getOptional(MinecraftConversions.keyToIdentifier(itemId));
        if (item.isEmpty()) {
            throw new IllegalArgumentException(itemId + " is not a valid item type.");
        }
        return new ItemStack(item.get(), count);
    }

    // -- Generic data component API --

    @SuppressWarnings("unchecked")
    @Override
    public <T> Optional<T> getData(Object stack, ItemDataType<T> type) {
        ItemStack itemStack = (ItemStack) stack;

        if (type == ItemDataType.UNBREAKABLE) {
            return (Optional<T>) Optional.of(itemStack.has(DataComponents.UNBREAKABLE));
        }

        var binding = (Binding<T, ?>) BINDINGS.get(type);
        if (binding != null) return binding.get(itemStack);

        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> void setData(Object stack, ItemDataType<T> type, T value) {
        ItemStack itemStack = (ItemStack) stack;

        if (type == ItemDataType.UNBREAKABLE) {
            if (Boolean.TRUE.equals(value)) {
                itemStack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
            } else {
                itemStack.remove(DataComponents.UNBREAKABLE);
            }
            return;
        }

        var binding = (Binding<T, ?>) BINDINGS.get(type);
        if (binding != null) binding.set(itemStack, value);
    }

    @Override
    public void removeData(Object stack, ItemDataType<?> type) {
        ItemStack itemStack = (ItemStack) stack;

        var binding = BINDINGS.get(type);
        if (binding != null) binding.remove(itemStack);
    }

    @Override
    public void removeData(Object stack, Key type) {
        var componentType = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(MinecraftConversions.keyToIdentifier(type));
        if (componentType == null) {
            throw new IllegalArgumentException("Unknown data component type: " + type);
        }
        ((ItemStack) stack).remove(componentType);
    }

    @Override
    public void setData(Object stack, Key type, String snbt) throws IllegalArgumentException {
        var componentType = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(MinecraftConversions.keyToIdentifier(type));
        if (componentType == null) {
            throw new IllegalArgumentException("Unknown data component type: " + type);
        }
        setFromSnbt((ItemStack) stack, componentType, snbt);
    }

    private static <T> void setFromSnbt(ItemStack stack, DataComponentType<T> type, String snbt) {
        if (type.isTransient()) {
            throw new IllegalArgumentException(type + " is not a persistent component");
        }
        Tag tag;
        try {
            tag = TagParser.create(NbtOps.INSTANCE).parseFully(snbt);
        } catch (CommandSyntaxException e) {
            throw new IllegalArgumentException("Invalid SNBT: " + e.getMessage(), e);
        }
        var ops = getRegistryAccess().createSerializationContext(NbtOps.INSTANCE);
        T value = type.codecOrThrow()
                .parse(ops, tag)
                .getOrThrow(error -> new IllegalArgumentException("Invalid value for " + type + ": " + error));
        stack.set(type, value);
    }

    @Override
    public void clearDefaults(Object stack) {
        var itemStack = (ItemStack) stack;
        for (DataComponentType<?> type : itemStack.getPrototype().keySet()) {
            itemStack.remove(type);
        }
    }

    @Override
    public void hideData(Object stack, ItemDataType<?> type) {
        ItemStack itemStack = (ItemStack) stack;
        DataComponentType<?> mcType = resolveNativeType(type);
        if (mcType == null) return;
        var tooltip = itemStack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        itemStack.set(DataComponents.TOOLTIP_DISPLAY, tooltip.withHidden(mcType, true));
    }

    @Override
    public void hideTooltip(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var existing = itemStack.get(DataComponents.TOOLTIP_DISPLAY);
        var hiddenSet = existing != null
                ? new LinkedHashSet<>(existing.hiddenComponents())
                : new LinkedHashSet<DataComponentType<?>>();
        var splitLines = existing != null ? existing.splitLines() : true;
        itemStack.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(splitLines, true, hiddenSet));
    }

    private DataComponentType<?> resolveNativeType(ItemDataType<?> type) {
        var binding = BINDINGS.get(type);
        return binding != null ? binding.nativeType() : null;
    }

    // -- Count --

    @Override
    public int getCount(Object stack) {
        return ((ItemStack) stack).getCount();
    }

    @Override
    public void setCount(Object stack, int count) {
        ((ItemStack) stack).setCount(count);
    }

    // -- Custom data tags --

    @Override
    public void setBooleanTag(Object stack, Key key, boolean value) {
        updateCustomTag((ItemStack) stack, tag -> tag.putBoolean(key.asString(), value));
    }

    @Override
    public Optional<Boolean> getBooleanTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).getBoolean(key.asString());
    }

    @Override
    public boolean hasTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).contains(key.asString());
    }

    @Override
    public void setStringTag(Object stack, Key key, String value) {
        updateCustomTag((ItemStack) stack, tag -> tag.putString(key.asString(), value));
    }

    @Override
    public Optional<String> getStringTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).getString(key.asString());
    }

    @Override
    public void setIntTag(Object stack, Key key, int value) {
        updateCustomTag((ItemStack) stack, tag -> tag.putInt(key.asString(), value));
    }

    @Override
    public Optional<Integer> getIntTag(Object stack, Key key) {
        return getCustomTag((ItemStack) stack).getInt(key.asString());
    }

    // -- Skull --

    @Override
    public void setPlayerProfile(Object stack, PlayerWrapper playerWrapper) {
        ItemStack itemStack = (ItemStack) stack;
        Object nativePlayer = playerWrapper.getNative();
        GameProfile profile;
        if (nativePlayer instanceof GameProfile gameProfile) {
            profile = gameProfile;
        } else {
            net.minecraft.world.entity.player.Player player = (net.minecraft.world.entity.player.Player) nativePlayer;
            profile = player.getGameProfile();
        }
        itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
    }

    @Override
    public Optional<UUID> getPlayerID(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        var profile = itemStack.get(DataComponents.PROFILE);
        if (profile == null) {
            return Optional.empty();
        }
        return Optional.of(profile.partialProfile().id());
    }

    // -- Type --

    @Override
    public boolean isType(Object stack, String itemId) {
        return itemType(stack).equals(itemId);
    }

    @Override
    public String itemType(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        Identifier id = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
        return id.toString();
    }

    @Override
    public Object copy(Object stack) {
        ItemStack itemStack = (ItemStack) stack;
        return itemStack.copy();
    }
}
