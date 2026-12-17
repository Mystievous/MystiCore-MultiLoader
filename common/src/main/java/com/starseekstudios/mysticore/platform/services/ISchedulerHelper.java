package com.starseekstudios.mysticore.platform.services;

import com.starseekstudios.mysticore.platform.util.ScheduledTask;

public interface ISchedulerHelper {
    ScheduledTask runLater(Runnable task, int tickDelay);

    ScheduledTask runRepeating(Runnable task, int delayTicks, int periodTicks);

    void runOnMainThread(Runnable task);
}
