package com.starseekstudios.mysticore.platform.services.item;

import com.starseekstudios.mysticore.platform.services.item.data.ArmorTrimData;
import com.starseekstudios.mysticore.platform.services.item.data.AttributeModifierData;
import com.starseekstudios.mysticore.platform.services.item.data.EquippableData;
import com.starseekstudios.mysticore.platform.services.item.data.InstrumentData;
import com.starseekstudios.mysticore.platform.services.item.data.PotionData;
import com.starseekstudios.mysticore.platform.services.item.data.SoundEventData;
import com.starseekstudios.mysticore.text.Color;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.Map;

public final class ItemDataType<T> {

    // Full get/set support
    public static final ItemDataType<Component> ITEM_NAME = new ItemDataType<>("item_name");
    public static final ItemDataType<Component> CUSTOM_NAME = new ItemDataType<>("custom_name");
    public static final ItemDataType<Key> ITEM_MODEL = new ItemDataType<>("item_model");
    public static final ItemDataType<Key> JUKEBOX_PLAYABLE = new ItemDataType<>("jukebox_playable");
    public static final ItemDataType<Integer> MAX_STACK_SIZE = new ItemDataType<>("max_stack_size");
    public static final ItemDataType<Boolean> ENCHANTMENT_GLINT_OVERRIDE = new ItemDataType<>(
            "enchantment_glint_override"
    );
    public static final ItemDataType<List<Component>> LORE = new ItemDataType<>("lore");
    public static final ItemDataType<PotionData> POTION_CONTENTS = new ItemDataType<>("potion_contents");
    public static final ItemDataType<Color> DYED_COLOR = new ItemDataType<>("dyed_color");
    public static final ItemDataType<List<AttributeModifierData>> ATTRIBUTE_MODIFIERS = new ItemDataType<>(
            "attribute_modifiers"
    );
    public static final ItemDataType<Map<Key, Integer>> ENCHANTMENTS = new ItemDataType<>("enchantments");
    public static final ItemDataType<Map<Key, Integer>> STORED_ENCHANTMENTS = new ItemDataType<>("stored_enchantments");
    public static final ItemDataType<Boolean> UNBREAKABLE = new ItemDataType<>("unbreakable");
    public static final ItemDataType<EquippableData> EQUIPPABLE = new ItemDataType<>("equippable");
    public static final ItemDataType<ArmorTrimData> TRIM = new ItemDataType<>("trim");
    /**
     * The Paper API lacks the ability to read all the fields back, so {@code get} returns
     * {@link InstrumentData#durabilityDamage()} as {@code 0} and {@link SoundEventData#fixedRange()}
     * as {@code null}.
     */
    public static final ItemDataType<InstrumentData> INSTRUMENT = new ItemDataType<>("instrument");

    private final String name;

    private ItemDataType(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
