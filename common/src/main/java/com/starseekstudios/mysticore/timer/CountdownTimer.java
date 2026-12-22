package com.starseekstudios.mysticore.timer;

import net.kyori.adventure.key.Key;

import java.time.Duration;
import java.util.function.LongSupplier;

/**
 * Counts down a fixed duration. Can be paused, resumed, and set. State is lost
 * on server restart. For a countdown until a set real time, use {@link DeadlineTimer}.
 */
public class CountdownTimer extends Timer {

    private final LongSupplier nanoClock;

    /** The total duration of the timer. */
    private Duration duration;
    private State state = State.PAUSED;
    /** When RUNNING, this is the clock value when the timer runs out. */
    private long endNanos;
    /** When PAUSED or ENDED, this is the amount of time that was left before it was frozen. */
    private Duration pausedTimeLeft;

    CountdownTimer(Key key, Duration duration, LongSupplier nanoClock) {
        super(key);
        this.duration = duration;
        this.pausedTimeLeft = duration;
        this.nanoClock = nanoClock;
        timeJumped();
    }

    @Override
    public State state() {
        return state;
    }

    @Override
    public Duration total() {
        return duration;
    }

    @Override
    public Duration timeLeft() {
        if (state != State.RUNNING) {
            return pausedTimeLeft;
        }
        Duration left = Duration.ofNanos(endNanos - nanoClock.getAsLong());
        return left.isNegative() ? Duration.ZERO : left;
    }

    /** @return false if the timer was already running, or has ended (ended needs a reset to start). */
    public boolean start() {
        if (state != State.PAUSED) {
            return false;
        }
        endNanos = nanoClock.getAsLong() + pausedTimeLeft.toNanos();
        state = State.RUNNING;
        return true;
    }

    public void pause() {
        if (state == State.RUNNING) {
            pausedTimeLeft = timeLeft();
            state = State.PAUSED;
        }
    }

    public void setTimeLeft(Duration timeLeft) {
        if (timeLeft.isNegative() || timeLeft.compareTo(duration) > 0) {
            throw new IllegalArgumentException("Time left must be between 0 and " + duration);
        }
        pausedTimeLeft = timeLeft;
        if (state == State.RUNNING) {
            endNanos = nanoClock.getAsLong() + timeLeft.toNanos();
        } else {
            // un-end ended timers.
            state = State.PAUSED;
        }
        timeJumped();
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
        reset();
    }

    /** Reset the timer back to the full duration, and pause it. */
    public void reset() {
        pause();
        setTimeLeft(duration);
    }

    @Override
    protected void updateState() {
        if (state == State.RUNNING && timeLeft().isZero()) {
            pausedTimeLeft = Duration.ZERO;
            state = State.ENDED;
        }
    }

}
