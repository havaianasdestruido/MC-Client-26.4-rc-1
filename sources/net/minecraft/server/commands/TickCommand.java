package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.util.TimeUtil;

/* loaded from: client (1).jar:net/minecraft/server/commands/TickCommand.class */
public class TickCommand {
    private static final float MAX_TICKRATE = 10000.0f;
    private static final String DEFAULT_TICKRATE = String.valueOf(20);
    private static final SimpleCommandExceptionType ERROR_TICK_STEP_NOT_FROZEN = new SimpleCommandExceptionType(Component.translatable("commands.tick.step.fail"));
    private static final SimpleCommandExceptionType ERROR_STEP_STOP_NOT_STEPPING = new SimpleCommandExceptionType(Component.translatable("commands.tick.step.stop.fail"));
    private static final SimpleCommandExceptionType ERROR_SPRINT_STOP_NOT_SPRINTING = new SimpleCommandExceptionType(Component.translatable("commands.tick.sprint.stop.fail"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("tick").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS)).then(Commands.literal("query").executes(c -> {
            return tickQuery((CommandSourceStack) c.getSource());
        })).then(Commands.literal("rate").then(Commands.argument("rate", FloatArgument.floatArg(1.0f, MAX_TICKRATE)).suggests(SuggestLiteralString.suggestLiteral(DEFAULT_TICKRATE)).executes(c2 -> {
            return setTickingRate((CommandSourceStack) c2.getSource(), FloatArgument.getFloat(c2, "rate"));
        }))).then(Commands.literal("step").executes(c3 -> {
            return step((CommandSourceStack) c3.getSource(), 1);
        }).then(Commands.literal("stop").executes(c4 -> {
            return stopStepping((CommandSourceStack) c4.getSource());
        })).then(Commands.argument("time", TimeArgument.time(1)).suggests(SuggestLiteralString.suggestLiteral("1t", "1s")).executes(c5 -> {
            return step((CommandSourceStack) c5.getSource(), IntegerArgument.getInteger(c5, "time"));
        }))).then(Commands.literal("sprint").then(Commands.literal("stop").executes(c6 -> {
            return stopSprinting((CommandSourceStack) c6.getSource());
        })).then(Commands.argument("time", TimeArgument.time(1)).suggests(SuggestLiteralString.suggestLiteral("60s", "1d", "3d")).executes(c7 -> {
            return sprint((CommandSourceStack) c7.getSource(), IntegerArgument.getInteger(c7, "time"));
        }))).then(Commands.literal("unfreeze").executes(c8 -> {
            return setFreeze((CommandSourceStack) c8.getSource(), false);
        })).then(Commands.literal("freeze").executes(c9 -> {
            return setFreeze((CommandSourceStack) c9.getSource(), true);
        })));
    }

    private static String nanosToMilisString(final long nanos) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(((float) nanos) / ((float) TimeUtil.NANOSECONDS_PER_MILLISECOND)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setTickingRate(final CommandSourceStack source, final float rate) {
        ServerTickRateManager manager = source.getServer().tickRateManager();
        manager.setTickRate(rate);
        String tickRateString = String.format(Locale.ROOT, "%.1f", Float.valueOf(rate));
        source.sendSuccess(() -> {
            return Component.translatable("commands.tick.rate.success", tickRateString);
        }, true);
        return (int) rate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int tickQuery(final CommandSourceStack source) {
        ServerTickRateManager manager = source.getServer().tickRateManager();
        String busyTime = nanosToMilisString(source.getServer().getAverageTickTimeNanos());
        float tickRate = manager.tickrate();
        String tickRateString = String.format(Locale.ROOT, "%.1f", Float.valueOf(tickRate));
        if (manager.isSprinting()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.tick.status.sprinting");
            }, false);
            source.sendSuccess(() -> {
                return Component.translatable("commands.tick.query.rate.sprinting", tickRateString, busyTime);
            }, false);
        } else {
            if (manager.isFrozen()) {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.tick.status.frozen");
                }, false);
            } else if (manager.nanosecondsPerTick() < source.getServer().getAverageTickTimeNanos()) {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.tick.status.lagging");
                }, false);
            } else {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.tick.status.running");
                }, false);
            }
            String milliSecondsPerTickTarget = nanosToMilisString(manager.nanosecondsPerTick());
            source.sendSuccess(() -> {
                return Component.translatable("commands.tick.query.rate.running", tickRateString, busyTime, milliSecondsPerTickTarget);
            }, false);
        }
        long[] samples = Arrays.copyOf(source.getServer().getTickTimesNanos(), source.getServer().getTickTimesNanos().length);
        Arrays.sort(samples);
        String p50 = nanosToMilisString(samples[samples.length / 2]);
        String p95 = nanosToMilisString(samples[(int) (samples.length * 0.95d)]);
        String p99 = nanosToMilisString(samples[(int) (samples.length * 0.99d)]);
        source.sendSuccess(() -> {
            return Component.translatable("commands.tick.query.percentiles", p50, p95, p99, Integer.valueOf(samples.length));
        }, false);
        return (int) tickRate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int sprint(final CommandSourceStack source, final int time) {
        boolean interrupted = source.getServer().tickRateManager().requestGameToSprint(time);
        if (interrupted) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.tick.sprint.stop.success");
            }, true);
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.tick.status.sprinting");
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setFreeze(final CommandSourceStack source, final boolean freeze) {
        ServerTickRateManager manager = source.getServer().tickRateManager();
        if (freeze) {
            if (manager.isSprinting()) {
                manager.stopSprinting(source);
            }
            if (manager.isSteppingForward()) {
                manager.stopStepping();
            }
        }
        manager.setFrozen(freeze);
        if (freeze) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.tick.status.frozen");
            }, true);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.tick.status.running");
            }, true);
        }
        return freeze ? 1 : 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int step(final CommandSourceStack source, final int advance) throws CommandSyntaxException {
        if (!source.getServer().tickRateManager().stepGameIfPaused(advance)) {
            throw ERROR_TICK_STEP_NOT_FROZEN.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.tick.step.success", Integer.valueOf(advance));
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stopStepping(final CommandSourceStack source) throws CommandSyntaxException {
        if (!source.getServer().tickRateManager().stopStepping()) {
            throw ERROR_STEP_STOP_NOT_STEPPING.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.tick.step.stop.success");
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int stopSprinting(final CommandSourceStack source) throws CommandSyntaxException {
        if (!source.getServer().tickRateManager().stopSprinting(source)) {
            throw ERROR_SPRINT_STOP_NOT_SPRINTING.create();
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.tick.sprint.stop.success");
        }, true);
        return 1;
    }
}
