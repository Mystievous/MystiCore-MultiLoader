package com.starseekstudios.mysticore.timer;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.util.PlayerWrapper;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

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

    /**
     * Notified when a timer's state changes, e.g. paused to running. Changes are seen on the next tick, so a pause and
     * resume within the same tick is not caught. Register with {@link Timer#onStateChange(Key, StateListener)}.
     */
    @FunctionalInterface
    public interface StateListener {
        void onStateChange(Timer timer, State from, State to);
    }

    /** HH:MM:SS, rounded up so it only reads as 00:00:00 at the end. */
    public static String formatTime(Duration timeLeft) {
        long seconds = (timeLeft.toMillis() + 999) / 1000;
        return String.format("%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    private final Key key;

    private TimerDisplay display = TimerDisplay.DEFAULT;
    private final BossBar bossBar = BossBar.bossBar(Component.empty(), 1f, display.color(), display.overlay());
    private Function<Duration, String> timeFormat = Timer::formatTime;
    /** The last time text shown, so the template is only re-parsed when it changes. Null forces a re-render. */
    private @Nullable String lastTimeText;

    private boolean shownToAll;
    private final Set<UUID> viewers = new HashSet<>();

    private final Map<Key, Action> actions = new LinkedHashMap<>();
    /** timeLeft at the last tick. Null while ended, so actions don't fire again. */
    private @Nullable Duration previousTimeLeft;

    private final Map<Key, StateListener> stateListeners = new LinkedHashMap<>();
    private final Map<Key, Consumer<Timer>> tickListeners = new LinkedHashMap<>();
    /** State at the last tick. Null until the first tick. */
    private @Nullable State lastState;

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

    // --- Listeners ---

    /** Runs when the state changes, seen at most one tick late. Replaces any state listener with the same key. */
    public final void onStateChange(Key key, StateListener listener) {
        stateListeners.put(key, listener);
    }

    /** Runs once, the next time the timer goes from paused to running, then removes itself. */
    public final void onceResumed(Key key, Consumer<Timer> listener) {
        onStateChange(key, (timer, from, to) -> {
            if (from == State.PAUSED && to == State.RUNNING) {
                removeStateListener(key);
                listener.accept(timer);
            }
        });
    }

    /** Runs once each time the timer ticks. Replaces any tick listener with the same key. */
    public final void onTick(Key key, Consumer<Timer> listener) {
        tickListeners.put(key, listener);
    }

    public final boolean removeStateListener(Key key) {
        return stateListeners.remove(key) != null;
    }

    public final boolean removeTickListener(Key key) {
        return tickListeners.remove(key) != null;
    }

    // --- Boss Bar ---

    public final void setDisplay(TimerDisplay display) {
        this.display = display;
        bossBar.color(display.color());
        bossBar.overlay(display.overlay());
        lastTimeText = null;
    }

    public final void setTimeFormat(Function<Duration, String> timeFormat) {
        this.timeFormat = timeFormat;
        lastTimeText = null;
    }

    /** Shows the bar to everyone online, and to anyone who joins later. */
    public final void showToAll() {
        updateBossBar();
        shownToAll = true;
        Services.SERVER.getOnlinePlayers().forEach(player -> player.toAudience().showBossBar(bossBar));
    }

    /** Shows the bar to this player, including after they rejoin. */
    public final void show(PlayerWrapper player) {
        updateBossBar();
        viewers.add(player.getUUID());
        player.toAudience().showBossBar(bossBar);
    }

    /** Stops showing the bar to this player, unless it is shown to all. */
    public final void hide(PlayerWrapper player) {
        viewers.remove(player.getUUID());
        if (!shownToAll) {
            player.toAudience().hideBossBar(bossBar);
        }
    }

    /** Hides the bar from everyone, and removes every viewer. */
    public final void hideFromAll() {
        shownToAll = false;
        viewers.clear();
        Services.SERVER.getOnlinePlayers().forEach(player -> player.toAudience().hideBossBar(bossBar));
    }

    public final boolean isShownTo(PlayerWrapper player) {
        return shownToAll || viewers.contains(player.getUUID());
    }

    void playerJoined(PlayerWrapper player) {
        if (isShownTo(player)) {
            player.toAudience().showBossBar(bossBar);
        }
    }

    void playerLeaving(PlayerWrapper player) {
        player.toAudience().hideBossBar(bossBar);
    }

    // --- Subclass Utils ---

    /**
     * Subclasses call this at the end of their constructor, and after any manual time change.
     * This ensures actions between the old and new times are skipped instead of triggered.
     */
    protected final void timeJumped() {
        previousTimeLeft = state() == State.ENDED ? null : timeLeft();
    }

    /** Allows a subclass to update its own state each tick, before actions and listeners run. */
    protected void updateState() {}

    // --- Ticks ---

    /** Called by {@link Timers} every tick. */
    final void tick() {
        updateState();
        runActions();
        fireStateChange();
        for (Consumer<Timer> listener : List.copyOf(tickListeners.values())) {
            safely("tick listener", () -> listener.accept(this));
        }
        updateBossBar();
    }

    private void updateBossBar() {
        Duration timeLeft = timeLeft();
        String timeText = timeFormat.apply(timeLeft);
        if (!timeText.equals(lastTimeText)) {
            lastTimeText = timeText;
            bossBar.name(
                    MiniMessage.miniMessage()
                            .deserialize(
                                    display.template(),
                                    Placeholder.unparsed("time", timeText)
                            )
            );
        }
        long totalMillis = total().toMillis();
        float progress = totalMillis <= 0 ? 0f : (float) timeLeft.toMillis() / totalMillis;
        bossBar.progress(Math.round(Math.clamp(progress, 0f, 1f) * 200) / 200f);
    }

    private void fireStateChange() {
        State now = state();
        State before = lastState;
        lastState = now;
        if (before == null || before == now) {
            return;
        }
        for (StateListener listener : List.copyOf(stateListeners.values())) {
            safely("state listener", () -> listener.onStateChange(this, before, now));
        }
    }

    /** Runs timer callbacks so that one throwing is just logged without stopping the rest. */
    private void safely(String what, Runnable callback) {
        try {
            callback.run();
        } catch (RuntimeException e) {
            Constants.LOG.error("A {} on timer {} failed", what, key, e);
        }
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
            safely("action", () -> action.run.accept(this));
        }

    }

}
