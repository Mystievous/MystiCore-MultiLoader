package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.TextAlignment;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

public class TextDisplayWrapper extends DisplayWrapper {

    protected TextDisplayWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static TextDisplayWrapper of(Object nativeEntity) {
        return new TextDisplayWrapper(nativeEntity);
    }

    public static TextDisplayWrapper spawn(LocationWrapper location) {
        EntityWrapper entity =
                Services.ENTITY.spawnEntity(location, Key.key("minecraft:text_display"));
        return new TextDisplayWrapper(entity.getNative());
    }

    public Component getText() {
        return Services.ENTITY.getTextDisplayText(nativeEntity);
    }

    public void setText(Component text) {
        Services.ENTITY.setTextDisplayText(nativeEntity, text);
    }

    public void setLineWidth(int width) {
        Services.ENTITY.setTextDisplayLineWidth(nativeEntity, width);
    }

    public void setBackgroundColor(int argb) {
        Services.ENTITY.setTextDisplayBackgroundColor(nativeEntity, argb);
    }

    public void setTextOpacity(byte opacity) {
        Services.ENTITY.setTextDisplayTextOpacity(nativeEntity, opacity);
    }

    public void setShadowed(boolean shadowed) {
        Services.ENTITY.setTextDisplayShadowed(nativeEntity, shadowed);
    }

    public void setSeeThrough(boolean seeThrough) {
        Services.ENTITY.setTextDisplaySeeThrough(nativeEntity, seeThrough);
    }

    public void setAlignment(TextAlignment alignment) {
        Services.ENTITY.setTextDisplayAlignment(nativeEntity, alignment);
    }
}
