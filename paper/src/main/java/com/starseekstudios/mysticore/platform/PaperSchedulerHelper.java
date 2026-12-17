package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.platform.services.ISchedulerHelper;
import com.starseekstudios.mysticore.platform.util.ScheduledTask;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class PaperSchedulerHelper implements ISchedulerHelper {

    private static Plugin plugin;

    public static void init(Plugin plugin) {
        PaperSchedulerHelper.plugin = plugin;
    }

    @Override
    public ScheduledTask runLater(Runnable task, int tickDelay) {
        return wrap(Bukkit.getScheduler().runTaskLater(plugin, task, tickDelay));
    }

    @Override
    public ScheduledTask runRepeating(Runnable task, int delayTicks, int periodTicks) {
        return wrap(Bukkit.getScheduler().runTaskTimer(plugin, task, delayTicks, periodTicks));
    }

    @Override
    public void runOnMainThread(Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    private static ScheduledTask wrap(BukkitTask bukkitTask) {
        return new ScheduledTask() {
            @Override
            public void cancel() {
                bukkitTask.cancel();
            }

            @Override
            public boolean isCancelled() {
                return bukkitTask.isCancelled();
            }
        };
    }
}
