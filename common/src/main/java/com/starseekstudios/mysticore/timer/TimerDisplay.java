package com.starseekstudios.mysticore.timer;

import net.kyori.adventure.bossbar.BossBar;

/**
 * How a timer's boss bar looks. {@code template} is MiniMessage,
 * with {@code <time>} for the formatted time left.
 */
public record TimerDisplay(String template, BossBar.Color color, BossBar.Overlay overlay) {

    public TimerDisplay(String template) {
        this(template, BossBar.Color.BLUE, BossBar.Overlay.NOTCHED_10);
    }

    public static final TimerDisplay DEFAULT = new TimerDisplay(
            "Time Left: <blue><time></blue>",
            BossBar.Color.BLUE,
            BossBar.Overlay.NOTCHED_10
    );
}
