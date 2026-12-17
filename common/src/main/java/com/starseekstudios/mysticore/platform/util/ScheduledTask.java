package com.starseekstudios.mysticore.platform.util;

public interface ScheduledTask {
    void cancel();

    boolean isCancelled();
}
