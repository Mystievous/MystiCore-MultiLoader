package com.starseekstudios.mysticore.timer;

import com.starseekstudios.mysticore.Constants;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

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

    private final Map<Key, Action> actions = new LinkedHashMap<>();
    /** timeLeft at the last tick. Null while ended, so actions don't fire again. */
    private @Nullable Duration previousTimeLeft;

    private record Action(Duration offset, boolean fromStart, Consumer<Timer> run) {
        Duration threshold(Duration total) {
            return fromStart ? total.minus(offset) : offset;
        }
    }

    protected Timer(Key key) {
        this.key = key;
    }

    public final Key key() {
        return key;
    }

    /** Time since the start, i.e. "30 seconds into the timer". */
    public final Duration elapsed() {
        return total().minus(timeLeft());
    }

    // --- For Override ---

    public abstract State state();

    /** The full length, affects the boss bar progress visual. */
    public abstract Duration total();

    /** Never negative. */
    public abstract Duration timeLeft();

    // --- Actions ---

    /** Runs when the specified amount of time is left. Replaces any action with the same key. */
    public final void atTimeLeft(Key key, Duration timeLeft, Consumer<Timer> action) {
        actions.put(key, new Action(timeLeft, false, action));
    }

    /** Runs at the specified time after the start. Replaces any action with the same key. */
    public final void atElapsed(Key key, Duration elapsed, Consumer<Timer> action) {
        actions.put(key, new Action(elapsed, true, action));
    }

    public final boolean removeAction(Key key) {
        return actions.remove(key) != null;
    }

    // --- Subclass Utils ---

    /**
     * Subclasses call this at the end of their constructor, and after any manual time change.
     * This ensures actions between the old and new times are skipped instead of triggered.
     */
    protected final void timeJumped() {
        previousTimeLeft = state() == State.ENDED ? null : timeLeft();
    }

    /** Allows a subclass to update its own state each tick, before actions run. */
    protected void onTick() {}

    // --- Ticks ---

    /** Called by {@link Timers} every tick. */
    final void tick() {
        onTick();
        runActions();
        // TODO: listeners, boss bar
    }

    private void runActions() {
        boolean ended = state() == State.ENDED;
        // If it's ended, set to just after zero, so ending actions run.
        Duration now = ended ? Duration.ofNanos(-1) : timeLeft();
        Duration previous = previousTimeLeft;
        previousTimeLeft = ended ? null : now;
        if (previous == null || now.compareTo(previous) >= 0) {
            return;
        }

        Duration total = total();
        List<Action> due = actions.values()
                .stream()
                .filter(action -> {
                    Duration threshold = action.threshold(total);
                    return now.compareTo(threshold) < 0 && threshold.compareTo(previous) <= 0;
                })
                .sorted(Comparator.comparing((Action action) -> action.threshold(total)).reversed())
                .toList();
        for (Action action : due) {
            try {
                action.run().accept(this);
            } catch (RuntimeException e) {
                Constants.LOG.error("A timer action on {} failed", key, e);
            }
        }

    }

}
