package com.starseekstudios.mysticore.text;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.starseekstudios.mysticore.MysticoreMinecraft;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.network.chat.ComponentSerialization;

public class Serialize {

    public static net.minecraft.network.chat.Component toMC(net.kyori.adventure.text.Component component) {
        String json = GsonComponentSerializer.gson().serialize(component);
        JsonElement jsonElement = JsonParser.parseString(json);
        return ComponentSerialization.CODEC
                .decode(
                        MysticoreMinecraft.getServer().registryAccess().createSerializationContext(JsonOps.INSTANCE),
                        jsonElement
                )
                .getOrThrow()
                .getFirst();
    }

    public static net.kyori.adventure.text.Component toAdventure(net.minecraft.network.chat.Component component) {
        JsonElement json = ComponentSerialization.CODEC
                .encodeStart(
                        MysticoreMinecraft.getServer().registryAccess().createSerializationContext(JsonOps.INSTANCE),
                        component
                )
                .getOrThrow();
        return GsonComponentSerializer.gson().deserialize(json.toString());
    }
}
