package com.starseekstudios.mysticore.timer;

import net.kyori.adventure.key.Key;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/** Counts down to a fixed point in real time, like the end of a day or event. Cannot be paused. */
public class DeadlineTimer extends Timer {

    private final Clock clock;

    /** What time the boss bar is full. Before this, the bar stays full */
    private Instant start;
    private Instant end;

    DeadlineTimer(Key key, Instant start, Instant end, Clock clock) {
        super(key);
        this.clock = clock;
        setRange(start, end);
    }

    @Override
    public State state() {
        return clock.instant().isBefore(end) ? State.RUNNING : State.ENDED;
    }

    @Override
    public Duration total() {
        return Duration.between(start, end);
    }

    @Override
    public Duration timeLeft() {
        var timeLeft = Duration.between(clock.instant(), end);
        return timeLeft.isNegative() ? Duration.ZERO : timeLeft;
    }

    /** Move the timer range, like from a config reload */
    public void setRange(Instant start, Instant end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start " + start + " must be before end " + end);
        }
        this.start = start;
        this.end = end;
        timeJumped();
    }

    public Instant start() {
        return start;
    }

    public Instant end() {
        return end;
    }

}
