package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.MysticoreMinecraft;
import com.starseekstudios.mysticore.platform.services.ISchedulerHelper;
import com.starseekstudios.mysticore.platform.util.ScheduledTask;

import net.minecraft.server.MinecraftServer;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class MinecraftSchedulerHelper implements ISchedulerHelper {

    private final List<PendingTask> pendingTasks = new CopyOnWriteArrayList<>();

    @Override
    public ScheduledTask runLater(Runnable task, int tickDelay) {
        AtomicBoolean cancelled = new AtomicBoolean(false);
        MinecraftServer server = MysticoreMinecraft.getServer();
        long targetTick = server.getTickCount() + tickDelay;
        pendingTasks.add(new PendingTask(task, targetTick, 0, false, cancelled));
        return new AtomicScheduledTask(cancelled);
    }

    @Override
    public ScheduledTask runRepeating(Runnable task, int delayTicks, int periodTicks) {
        AtomicBoolean cancelled = new AtomicBoolean(false);
        MinecraftServer server = MysticoreMinecraft.getServer();
        long targetTick = server.getTickCount() + delayTicks;
        pendingTasks.add(new PendingTask(task, targetTick, periodTicks, true, cancelled));
        return new AtomicScheduledTask(cancelled);
    }

    @Override
    public void runOnMainThread(Runnable task) {
        MysticoreMinecraft.getServer().execute(task);
    }

    public void tick() {
        MinecraftServer server = MysticoreMinecraft.getServer();
        long currentTick = server.getTickCount();

        Iterator<PendingTask> it = pendingTasks.iterator();
        while (it.hasNext()) {
            PendingTask pending = it.next();
            if (pending.cancelled.get()) {
                pendingTasks.remove(pending);
                continue;
            }
            if (currentTick >= pending.targetTick) {
                pending.task.run();
                if (pending.repeating && !pending.cancelled.get()) {
                    pending.targetTick = currentTick + pending.period;
                } else {
                    pendingTasks.remove(pending);
                }
            }
        }
    }

    private static class PendingTask {
        final Runnable task;
        long targetTick;
        final long period;
        final boolean repeating;
        final AtomicBoolean cancelled;

        PendingTask(
                Runnable task,
                long targetTick,
                long period,
                boolean repeating,
                AtomicBoolean cancelled) {
            this.task = task;
            this.targetTick = targetTick;
            this.period = period;
            this.repeating = repeating;
            this.cancelled = cancelled;
        }
    }

    private record AtomicScheduledTask(AtomicBoolean cancelled) implements ScheduledTask {
        @Override
        public void cancel() {
            cancelled.set(true);
        }

        @Override
        public boolean isCancelled() {
            return cancelled.get();
        }
    }
}
