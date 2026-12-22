package com.starseekstudios.mysticore.timer;

import net.kyori.adventure.key.Key;

import java.time.Duration;

/**
 * A boss-bar timer. Subclasses decide how time passes; actions, listeners and the boss bar work for any of them.
 * {@link #timeLeft()} is never negative.
 */
public abstract class Timer {

    public enum State {
        PAUSED,
        RUNNING,
        ENDED
    }

    private final Key key;

    protected Timer(Key key) {
        this.key = key;
    }

    public final Key key() {
        return key;
    }

    public abstract State state();

    /** The full length, affects the boss bar progress visual. */
    public abstract Duration total();

    /** Never negative. */
    public abstract Duration timeLeft();

    /** Time since the start, i.e. "30 seconds into the timer". */
    public final Duration elapsed() {
        return total().minus(timeLeft());
    }

    /** Called by {@link Timers} every tick. */
    final void tick() {
        onTick();
        // TODO: actions, listeners, boss bar
    }

    protected void onTick() {}

}
