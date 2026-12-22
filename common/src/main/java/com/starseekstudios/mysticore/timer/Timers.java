package com.starseekstudios.mysticore.timer;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.event.MystiEvents;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.ScheduledTask;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Manages timers, stored by {@link Key}. All timers tick together on the main thread. */
public final class Timers {

    private static final int TICK_PERIOD = 1;

    private static final Map<Key, Timer> TIMERS = new LinkedHashMap<>();
    private static ScheduledTask task;

    @ApiStatus.Internal
    public static void init() {
        MystiEvents.SERVER_STARTED.register(event -> {
            task = Services.SCHEDULER.runRepeating(Timers::tickAll, 0, TICK_PERIOD);
        });
        MystiEvents.SERVER_STOPPING.register(event -> {
            if (task != null) {
                task.cancel();
                task = null;
            }
        });
        MystiEvents.PLAYER_JOINED
                .register(event -> TIMERS.values().forEach(timer -> timer.playerJoined(event.player())));
        MystiEvents.PLAYER_LEAVING
                .register(event -> TIMERS.values().forEach(timer -> timer.playerLeaving(event.player())));
    }

    public static CountdownTimer countdown(Key key, Duration duration) {
        return register(new CountdownTimer(key, duration, System::nanoTime));
    }

    public static DeadlineTimer deadline(Key key, Instant start, Instant end) {
        return register(new DeadlineTimer(key, start, end, Clock.systemUTC()));
    }

    /** For custom {@link Timer} kinds from other mods. */
    public static <T extends Timer> T register(T timer) {
        if (TIMERS.putIfAbsent(timer.key(), timer) != null) {
            throw new IllegalArgumentException("A timer with key " + timer.key() + " is already registered.");
        }
        return timer;
    }

    public static Optional<Timer> get(Key key) {
        return Optional.ofNullable(TIMERS.get(key));
    }

    public static Collection<Timer> all() {
        return Collections.unmodifiableCollection(TIMERS.values());
    }

    /** Stops and forgets the timer. */
    public static void remove(Key key) {
        Timer timer = TIMERS.remove(key);
        if (timer != null) {
            timer.hideFromAll();
        }
    }

    private static void tickAll() {
        for (Timer timer : TIMERS.values().toArray(Timer[]::new)) {
            if (TIMERS.get(timer.key()) == timer) {
                try {
                    timer.tick();
                } catch (RuntimeException e) {
                    Constants.LOG.error("Timer {} failed to tick", timer.key(), e);
                }
            }
        }
    }

    private Timers() {}

}
