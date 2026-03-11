package com.starseekstudios.mysticore.platform.util;

import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.Billboard;

public class DisplayWrapper extends EntityWrapper {

    protected DisplayWrapper(Object nativeEntity) {
        super(nativeEntity);
    }

    public static DisplayWrapper of(Object nativeEntity) {
        return new DisplayWrapper(nativeEntity);
    }

    public Billboard getBillboard() {
        return Services.ENTITY.getDisplayBillboard(nativeEntity);
    }

    public void setBillboard(Billboard billboard) {
        Services.ENTITY.setDisplayBillboard(nativeEntity, billboard);
    }

    public void setDisplaySize(float width, float height) {
        Services.ENTITY.setDisplaySize(nativeEntity, width, height);
    }

    public void setGlowColorOverride(int argb) {
        Services.ENTITY.setDisplayGlowColorOverride(nativeEntity, argb);
    }

    public void setInterpolationDelay(int ticks) {
        Services.ENTITY.setDisplayInterpolationDelay(nativeEntity, ticks);
    }

    public void setInterpolationDuration(int ticks) {
        Services.ENTITY.setDisplayInterpolationDuration(nativeEntity, ticks);
    }
}
