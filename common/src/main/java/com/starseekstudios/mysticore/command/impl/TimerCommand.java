package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.starseekstudios.mysticore.command.CommandArgs;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.text.TextUtil;
import com.starseekstudios.mysticore.timer.CountdownTimer;
import com.starseekstudios.mysticore.timer.DeadlineTimer;
import com.starseekstudios.mysticore.timer.Timer;
import com.starseekstudios.mysticore.timer.TimerDisplay;
import com.starseekstudios.mysticore.timer.Timers;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Consumer;

/** Mystimer Command, for testing boss bar timers */
public class TimerCommand implements SimpleCommand {

    private static <S> RequiredArgumentBuilder<S, ?> timerKey() {
        return CommandArgs.<S>argument("key", Services.COMMAND_ARGS.key())
                .suggests((ctx, builder) -> {
                    String typed = builder.getRemainingLowerCase();
                    for (Timer timer : Timers.all()) {
                        Key key = timer.key();
                        // Like vanilla, "a" should match "test:a" also
                        if (key.asString().startsWith(typed) || key.value().startsWith(typed)) {
                            builder.suggest(key.asString());
                        }
                    }
                    return builder.buildFuture();
                });
    }

    public <S> LiteralArgumentBuilder<S> create() {
        return LiteralArgumentBuilder.<S>literal("mystimer")
                .then(countdown())
                .then(runCountdownAction("start", CountdownTimer::start))
                .then(runCountdownAction("pause", CountdownTimer::pause))
                .then(runCountdownAction("reset", CountdownTimer::reset))
                .then(set())
                .then(deadline())
                .then(display())
                .then(remove());
    }

    @Override
    public String description() {
        return "Test timers in MystiCore.";
    }

    private static <S> LiteralArgumentBuilder<S> countdown() {
        return LiteralArgumentBuilder.<S>literal("countdown")
                .then(
                        CommandArgs.<S>argument("key", Services.COMMAND_ARGS.key())
                                .then(
                                        CommandArgs.<S>argument("seconds", IntegerArgumentType.integer(1))
                                                .executes(ctx -> {
                                                    Audience sender = Services.AUDIENCE
                                                            .fromCommandSource(ctx.getSource());
                                                    Key key = Services.COMMAND_ARGS.getKey(ctx, "key");
                                                    Duration duration = Duration
                                                            .ofSeconds(IntegerArgumentType.getInteger(ctx, "seconds"));
                                                    if (Timers.get(key).isPresent()) {
                                                        sender.sendMessage(
                                                                TextUtil.errorMessage(
                                                                        "Timer " + key.asString() + " already exists."
                                                                )
                                                        );
                                                        return 0;
                                                    }
                                                    CountdownTimer timer = Timers.countdown(key, duration);
                                                    addTestHooks(timer);
                                                    // Pause halfway, announce resume
                                                    timer.atTimeLeft(
                                                            Key.key("test", "intermission"),
                                                            duration.dividedBy(2),
                                                            t -> {
                                                                timer.pause();
                                                                broadcast(
                                                                        "Intermission! Resume with /mystimer start "
                                                                                + key.asString()
                                                                );
                                                                timer.onceResumed(
                                                                        Key.key("test", "intermission"),
                                                                        r -> broadcast("Intermission over!")
                                                                );
                                                            }
                                                    );
                                                    timer.showToAll();
                                                    sender.sendMessage(
                                                            TextUtil.formatText(
                                                                    "Created countdown timer " + key.asString() + "."
                                                            )
                                                    );
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                )
                );
    }

    private static <S> LiteralArgumentBuilder<S> runCountdownAction(String name, Consumer<CountdownTimer> action) {
        return LiteralArgumentBuilder.<S>literal(name)
                .then(TimerCommand.<S>timerKey().executes(ctx -> {
                    Audience sender = Services.AUDIENCE.fromCommandSource(ctx.getSource());
                    Key key = Services.COMMAND_ARGS.getKey(ctx, "key");
                    if (!(Timers.get(key).orElse(null) instanceof CountdownTimer timer)) {
                        sender.sendMessage(
                                TextUtil.errorMessage("No countdown timer " + key.asString() + ".")
                        );
                        return 0;
                    }
                    action.accept(timer);
                    sender.sendMessage(
                            TextUtil.formatText(
                                    name + ": " + key.asString() + " is now " + timer.state()
                            )
                    );
                    return Command.SINGLE_SUCCESS;
                }));
    }

    private static <S> LiteralArgumentBuilder<S> set() {
        return LiteralArgumentBuilder.<S>literal("set")
                .then(
                        TimerCommand.<S>timerKey()
                                .then(
                                        CommandArgs.<S>argument("timeLeft", IntegerArgumentType.integer(1))
                                                .executes(ctx -> {
                                                    Audience sender = Services.AUDIENCE
                                                            .fromCommandSource(ctx.getSource());
                                                    Key key = Services.COMMAND_ARGS.getKey(ctx, "key");
                                                    Optional<Timer> t = Timers.get(key);
                                                    if (t.isEmpty() || !(t.get() instanceof CountdownTimer timer)) {
                                                        sender.sendMessage(
                                                                TextUtil.errorMessage(
                                                                        "Timer " + key.asString()
                                                                                + " does not exist, or is not a countdown timer."
                                                                )
                                                        );
                                                        return 0;
                                                    }
                                                    Duration duration = Duration
                                                            .ofSeconds(IntegerArgumentType.getInteger(ctx, "timeLeft"));
                                                    timer.setTimeLeft(duration);
                                                    sender.sendMessage(
                                                            TextUtil.formatText(
                                                                    "Timer " + key.asString()
                                                                            + " now has a time left of "
                                                                            + duration.toString()
                                                            )
                                                    );
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                )
                );
    }

    private static <S> LiteralArgumentBuilder<S> deadline() {
        return LiteralArgumentBuilder.<S>literal("deadline")
                .then(
                        CommandArgs.<S>argument("key", Services.COMMAND_ARGS.key())
                                .then(
                                        CommandArgs.<S>argument("seconds", IntegerArgumentType.integer(1))
                                                .executes(ctx -> {
                                                    Audience sender = Services.AUDIENCE
                                                            .fromCommandSource(ctx.getSource());
                                                    Key key = Services.COMMAND_ARGS.getKey(ctx, "key");
                                                    Duration duration = Duration
                                                            .ofSeconds(IntegerArgumentType.getInteger(ctx, "seconds"));
                                                    if (Timers.get(key).isPresent()) {
                                                        sender.sendMessage(
                                                                TextUtil.errorMessage(
                                                                        "Timer " + key.asString() + " already exists."
                                                                )
                                                        );
                                                        return 0;
                                                    }
                                                    var now = Instant.now();
                                                    var deadline = now.plus(duration);
                                                    DeadlineTimer timer = Timers.deadline(key, now, deadline);
                                                    addTestHooks(timer);
                                                    timer.showToAll();
                                                    sender.sendMessage(
                                                            TextUtil.formatText(
                                                                    "Created deadline timer " + key.asString() + "."
                                                            )
                                                    );
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                )
                );
    }

    private static <S> LiteralArgumentBuilder<S> display() {
        return LiteralArgumentBuilder.<S>literal("display")
                .then(
                        TimerCommand.<S>timerKey()
                                .then(
                                        CommandArgs.<S>argument("template", Services.COMMAND_ARGS.greedyString())
                                                .executes(ctx -> {
                                                    Audience sender = Services.AUDIENCE
                                                            .fromCommandSource(ctx.getSource());
                                                    Key key = Services.COMMAND_ARGS.getKey(ctx, "key");
                                                    String template = ctx.getArgument("template", String.class);
                                                    Optional<Timer> t = Timers.get(key);
                                                    if (t.isEmpty()) {
                                                        sender.sendMessage(
                                                                TextUtil.errorMessage(
                                                                        "Timer " + key.asString() + " does not exist."
                                                                )
                                                        );
                                                        return 0;
                                                    }
                                                    t.get().setDisplay(new TimerDisplay(template));
                                                    sender.sendMessage(
                                                            TextUtil.formatText(
                                                                    "Timer " + key.asString() + " display updated."
                                                            )
                                                    );
                                                    return Command.SINGLE_SUCCESS;
                                                })
                                )
                );
    }

    private static <S> LiteralArgumentBuilder<S> remove() {
        return LiteralArgumentBuilder.<S>literal("remove")
                .then(TimerCommand.<S>timerKey().executes(ctx -> {
                    Audience sender = Services.AUDIENCE
                            .fromCommandSource(ctx.getSource());
                    Key key = Services.COMMAND_ARGS.getKey(ctx, "key");
                    if (!Timers.get(key).isPresent()) {
                        sender.sendMessage(
                                TextUtil.errorMessage("Timer " + key.asString() + " does not exist.")
                        );
                        return 0;
                    }
                    Timers.remove(key);
                    sender.sendMessage(TextUtil.formatText("Deleted timer " + key.asString() + "."));
                    return Command.SINGLE_SUCCESS;
                }));
    }

    private static void addTestHooks(Timer timer) {
        timer.atElapsed(Key.key("test", "start"), Duration.ZERO, t -> broadcast("Started from beginning."));
        timer.atTimeLeft(Key.key("test", "almost_done"), Duration.ofSeconds(10), t -> broadcast("10 seconds left."));
        timer.atTimeLeft(Key.key("test", "end"), Duration.ZERO, t -> broadcast("Ended."));
        timer.onStateChange(Key.key("test", "state"), (t, from, to) -> broadcast("State: " + from + " to " + to));
    }

    private static void broadcast(String message) {
        Services.SERVER.getOnlinePlayers()
                .forEach(player -> player.toAudience().sendMessage(TextUtil.formatText(message)));
    }

}
