package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ClockTimeMarkers;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.timeline.Timeline;

/* loaded from: client (1).jar:net/minecraft/server/commands/TimeCommand.class */
public class TimeCommand {
    private static final DynamicCommandExceptionType ERROR_NO_DEFAULT_CLOCK = new DynamicCommandExceptionType(dimension -> {
        return Component.translatableEscape("commands.time.no_default_clock", dimension);
    });
    private static final Dynamic2CommandExceptionType ERROR_NO_TIME_MARKER_FOUND = new Dynamic2CommandExceptionType(clock, timeMarker -> {
        return Component.translatableEscape("commands.time.no_time_marker_found", timeMarker, clock);
    });
    private static final Dynamic2CommandExceptionType ERROR_WRONG_TIMELINE_FOR_CLOCK = new Dynamic2CommandExceptionType(clock, timeline -> {
        return Component.translatableEscape("commands.time.wrong_timeline_for_clock", timeline, clock);
    });
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_AT_TIME_MARKER = new Dynamic2CommandExceptionType(clock, marker -> {
        return Component.translatableEscape("commands.time.set.already_at_time_marker", clock, marker);
    });
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_AT_TIME = new Dynamic2CommandExceptionType(clock, time -> {
        return Component.translatableEscape("commands.time.set.already_at_time", clock, time);
    });
    private static final DynamicCommandExceptionType ERROR_ALREADY_PAUSED = new DynamicCommandExceptionType(clock -> {
        return Component.translatableEscape("commands.time.pause.already_paused", clock);
    });
    private static final DynamicCommandExceptionType ERROR_ALREADY_RUNNING = new DynamicCommandExceptionType(clock -> {
        return Component.translatableEscape("commands.time.pause.already_running", clock);
    });
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_SAME_RATE = new Dynamic2CommandExceptionType(clock, rate -> {
        return Component.translatableEscape("commands.time.rate.already_same", clock, rate);
    });
    private static final int MAX_CLOCK_RATE = 1000;

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> baseCommand = Commands.literal("time").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        dispatcher.register(addClockNodes(baseCommand, ClockGetter.FOR_LEVEL_DEFAULT));
        dispatcher.register(baseCommand.then(Commands.literal("query").then(Commands.literal("gametime").executes(c -> {
            return queryGameTime((CommandSourceStack) c.getSource());
        }))).then(Commands.literal("of").then(addClockNodes(Commands.argument("clock", ResourceArgument.resource(Registries.WORLD_CLOCK)), ClockGetter.fromContext("clock")))));
    }

    private static <A extends ArgumentBuilder<CommandSourceStack, A>> A addClockNodes(final A node, final ClockGetter clockGetter) {
        return (A) node.then(Commands.literal("set").then(Commands.argument("time", TimeArgument.time(0)).executes(c -> {
            return setTotalTicks((CommandSourceStack) c.getSource(), clockGetter.getClock(c), IntegerArgument.getInteger(c, "time"));
        })).then(Commands.argument("timemarker", IdentifierArgument.id()).suggests(suggestTimeMarker(clockGetter)).executes(c2 -> {
            return setTimeToTimeMarker((CommandSourceStack) c2.getSource(), clockGetter.getClock(c2), ResourceKey.create(ClockTimeMarkers.ROOT_ID, IdentifierArgument.getId(c2, "timemarker")));
        }))).then(Commands.literal("add").then(Commands.argument("time", TimeArgument.unboundedTime()).executes(c3 -> {
            return addTime((CommandSourceStack) c3.getSource(), clockGetter.getClock(c3), IntegerArgument.getInteger(c3, "time"));
        }))).then(Commands.literal("pause").executes(c4 -> {
            return setPaused((CommandSourceStack) c4.getSource(), clockGetter.getClock(c4), true);
        })).then(Commands.literal("resume").executes(c5 -> {
            return setPaused((CommandSourceStack) c5.getSource(), clockGetter.getClock(c5), false);
        })).then(Commands.literal("rate").then(Commands.argument("rate", FloatArgument.floatArg(1.0E-5f, 1000.0f)).executes(c6 -> {
            return setRate((CommandSourceStack) c6.getSource(), clockGetter.getClock(c6), FloatArgument.getFloat(c6, "rate"));
        }))).then(Commands.literal("query").then(Commands.literal("time").executes(c7 -> {
            return queryTime((CommandSourceStack) c7.getSource(), clockGetter.getClock(c7));
        })).then(Commands.argument("timeline", ResourceArgument.resource(Registries.TIMELINE)).suggests(suggestTimelines(clockGetter)).executes(c8 -> {
            return queryTimelineTicks((CommandSourceStack) c8.getSource(), clockGetter.getClock(c8), ResourceArgument.getTimeline(c8, "timeline"));
        }).then(Commands.literal("repetition").executes(c9 -> {
            return queryTimelineRepetitions((CommandSourceStack) c9.getSource(), clockGetter.getClock(c9), ResourceArgument.getTimeline(c9, "timeline"));
        }))));
    }

    private static SuggestionProvider<CommandSourceStack> suggestTimeMarker(final ClockGetter clockGetter) {
        return SuggestionProviders.serverOnly(server, context, builder -> {
            Holder<WorldClock> clock = clockGetter.getClockForSuggestions(context);
            return SuggestionContext.suggestResource((Stream<Identifier>) server.clockManager().commandTimeMarkersForClock(clock).map((v0) -> {
                return v0.identifier();
            }), builder);
        });
    }

    private static SuggestionProvider<CommandSourceStack> suggestTimelines(final ClockGetter clockGetter) {
        return SuggestionProviders.serverOnly(server, context, builder -> {
            Holder<WorldClock> clock = clockGetter.getClockForSuggestions(context);
            Stream<ResourceKey<Timeline>> timelines = server.registryAccess().lookupOrThrow((ResourceKey) Registries.TIMELINE).listElements().filter(timeline -> {
                return ((Timeline) timeline.value()).clock().equals(clock);
            }).map((v0) -> {
                return v0.key();
            });
            return SuggestionContext.suggestResource(timelines.map((v0) -> {
                return v0.identifier();
            }), builder);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int queryGameTime(final CommandSourceStack source) {
        long gameTime = source.getLevel().getGameTime();
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.query.gametime", Long.valueOf(gameTime));
        }, false);
        return wrapTime(gameTime);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int queryTime(final CommandSourceStack source, final Holder<WorldClock> clock) {
        ServerClockManager clockManager = source.getServer().clockManager();
        long totalTicks = clockManager.getInstance(clock).totalTicks();
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.query.absolute", clock.getRegisteredName(), Long.valueOf(totalTicks));
        }, false);
        return wrapTime(totalTicks);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int queryTimelineTicks(final CommandSourceStack source, final Holder<WorldClock> clock, final Holder<Timeline> timeline) throws CommandSyntaxException {
        if (!clock.equals(timeline.value().clock())) {
            throw ERROR_WRONG_TIMELINE_FOR_CLOCK.create(clock.getRegisteredName(), timeline.getRegisteredName());
        }
        ServerClockManager clockManager = source.getServer().clockManager();
        long currentTicks = timeline.value().getCurrentTicks(clockManager);
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.query.timeline", timeline.getRegisteredName(), Long.valueOf(currentTicks));
        }, false);
        return wrapTime(currentTicks);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int queryTimelineRepetitions(final CommandSourceStack source, final Holder<WorldClock> clock, final Holder<Timeline> timeline) throws CommandSyntaxException {
        if (!clock.equals(timeline.value().clock())) {
            throw ERROR_WRONG_TIMELINE_FOR_CLOCK.create(clock.getRegisteredName(), timeline.getRegisteredName());
        }
        ServerClockManager clockManager = source.getServer().clockManager();
        long repetitions = timeline.value().getPeriodCount(clockManager);
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.query.timeline.repetitions", timeline.getRegisteredName(), Long.valueOf(repetitions));
        }, false);
        return wrapTime(repetitions);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setTotalTicks(final CommandSourceStack source, final Holder<WorldClock> clock, final int totalTicks) throws CommandSyntaxException {
        ServerClockManager clockManager = source.getServer().clockManager();
        if (clockManager.getInstance(clock).totalTicks() == totalTicks) {
            throw ERROR_ALREADY_AT_TIME.create(clock.getRegisteredName(), Integer.valueOf(totalTicks));
        }
        clockManager.setTotalTicks(clock, totalTicks);
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.set.absolute", clock.getRegisteredName(), Integer.valueOf(totalTicks));
        }, true);
        return totalTicks;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addTime(final CommandSourceStack source, final Holder<WorldClock> clock, final int time) {
        ServerClockManager clockManager = source.getServer().clockManager();
        clockManager.addTicks(clock, time);
        long totalTicks = clockManager.getInstance(clock).totalTicks();
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.set.absolute", clock.getRegisteredName(), Long.valueOf(totalTicks));
        }, true);
        return wrapTime(totalTicks);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static int setTimeToTimeMarker(final CommandSourceStack source, final Holder<WorldClock> clock, final ResourceKey<ClockTimeMarker> timeMarkerId) throws CommandSyntaxException {
        ServerClockManager clockManager = source.getServer().clockManager();
        ServerClockManager.MoveResult moveResult = clockManager.moveToTimeMarker(clock, timeMarkerId);
        String clockName = clock.getRegisteredName();
        String timeMarkerName = timeMarkerId.identifier().toString();
        switch (moveResult) {
            case NO_TIME_MARKER_FOUND:
                throw ERROR_NO_TIME_MARKER_FOUND.create(clockName, timeMarkerName);
            case NOT_MOVED:
                throw ERROR_ALREADY_AT_TIME_MARKER.create(clockName, timeMarkerName);
            case MOVED:
                source.sendSuccess(() -> {
                    return Component.translatable("commands.time.set.time_marker", clockName, timeMarkerName);
                }, true);
                break;
        }
        return wrapTime(clockManager.getInstance(clock).totalTicks());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setPaused(final CommandSourceStack source, final Holder<WorldClock> clock, final boolean paused) throws CommandSyntaxException {
        ServerClockManager clockManager = source.getServer().clockManager();
        String clockName = clock.getRegisteredName();
        if (clockManager.getInstance(clock).isPaused() == paused) {
            if (paused) {
                throw ERROR_ALREADY_PAUSED.create(clockName);
            }
            throw ERROR_ALREADY_RUNNING.create(clockName);
        }
        clockManager.setPaused(clock, paused);
        source.sendSuccess(() -> {
            return Component.translatable(paused ? "commands.time.pause" : "commands.time.resume", clockName);
        }, true);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setRate(final CommandSourceStack source, final Holder<WorldClock> clock, final float rate) throws CommandSyntaxException {
        ServerClockManager clockManager = source.getServer().clockManager();
        if (clockManager.getInstance(clock).rate() == rate) {
            throw ERROR_ALREADY_SAME_RATE.create(clock.getRegisteredName(), Float.valueOf(rate));
        }
        clockManager.setRate(clock, rate);
        source.sendSuccess(() -> {
            return Component.translatable("commands.time.rate", clock.getRegisteredName(), Float.valueOf(rate));
        }, true);
        return 1;
    }

    private static int wrapTime(final long ticks) {
        return Math.toIntExact(ticks % 2147483647L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/TimeCommand$ClockGetter.class */
    public interface ClockGetter {
        public static final ClockGetter FOR_LEVEL_DEFAULT = new ClockGetter() { // from class: net.minecraft.server.commands.TimeCommand.ClockGetter.1
            private static Holder<WorldClock> getDefaultClock(final Optional<? extends Level> serverLevel) throws CommandSyntaxException {
                Optional<U> map = serverLevel.map((v0) -> {
                    return v0.dimensionTypeRegistration();
                });
                return (Holder) map.flatMap(dim -> {
                    return ((DimensionType) dim.value()).defaultClock();
                }).orElseThrow(() -> {
                    return TimeCommand.ERROR_NO_DEFAULT_CLOCK.create(map.map((v0) -> {
                        return v0.getRegisteredName();
                    }).orElse("<null>"));
                });
            }

            @Override // net.minecraft.server.commands.TimeCommand.ClockGetter
            public Holder<WorldClock> getClockForSuggestions(final CommandContext<? extends SuggestionContext> context) throws CommandSyntaxException {
                return getDefaultClock(Optional.ofNullable(((SuggestionContext) context.getSource()).level()));
            }

            @Override // net.minecraft.server.commands.TimeCommand.ClockGetter
            public Holder<WorldClock> getClock(final CommandContext<? extends CommandSourceStack> context) throws CommandSyntaxException {
                return getDefaultClock(Optional.of(((CommandSourceStack) context.getSource()).getLevel()));
            }
        };

        Holder<WorldClock> getClockForSuggestions(CommandContext<? extends SuggestionContext> context) throws CommandSyntaxException;

        Holder<WorldClock> getClock(CommandContext<? extends CommandSourceStack> context) throws CommandSyntaxException;

        static ClockGetter fromContext(final String name) {
            return new ClockGetter() { // from class: net.minecraft.server.commands.TimeCommand.ClockGetter.2
                private Holder.Reference<WorldClock> getClockFromContext(final CommandContext<?> context) throws CommandSyntaxException {
                    return ResourceArgument.getClock(context, name);
                }

                @Override // net.minecraft.server.commands.TimeCommand.ClockGetter
                public Holder<WorldClock> getClockForSuggestions(final CommandContext<? extends SuggestionContext> context) throws CommandSyntaxException {
                    return getClockFromContext(context);
                }

                @Override // net.minecraft.server.commands.TimeCommand.ClockGetter
                public Holder<WorldClock> getClock(final CommandContext<? extends CommandSourceStack> context) throws CommandSyntaxException {
                    return getClockFromContext(context);
                }
            };
        }
    }
}
