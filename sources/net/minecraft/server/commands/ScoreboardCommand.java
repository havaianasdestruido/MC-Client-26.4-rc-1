package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.ScoreboardSlotArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.StyleArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.chat.numbers.FixedFormat;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/* loaded from: client (1).jar:net/minecraft/server/commands/ScoreboardCommand.class */
public class ScoreboardCommand {
    private static final SimpleCommandExceptionType ERROR_OBJECTIVE_ALREADY_EXISTS = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.objectives.add.duplicate"));
    private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_EMPTY = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.objectives.display.alreadyEmpty"));
    private static final SimpleCommandExceptionType ERROR_DISPLAY_SLOT_ALREADY_SET = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.objectives.display.alreadySet"));
    private static final SimpleCommandExceptionType ERROR_TRIGGER_ALREADY_ENABLED = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.players.enable.failed"));
    private static final SimpleCommandExceptionType ERROR_NOT_TRIGGER = new SimpleCommandExceptionType(Component.translatable("commands.scoreboard.players.enable.invalid"));
    private static final Dynamic2CommandExceptionType ERROR_NO_VALUE = new Dynamic2CommandExceptionType(objective, target -> {
        return Component.translatableEscape("commands.scoreboard.players.get.null", objective, target);
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective> RESPONSE_ENABLE = CommandResponseTracker.messages(ERROR_TRIGGER_ALREADY_ENABLED, holder, i, objective -> {
        return Component.translatable("commands.scoreboard.players.enable.success.single", objective.getFormattedDisplayName(), holder.getFeedbackDisplayName());
    }, holderCount, i2, objective2 -> {
        return Component.translatable("commands.scoreboard.players.enable.success.multiple", objective2.getFormattedDisplayName(), Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.Messages<ScoreHolder> RESPONSE_SCORE_RESET_ALL = CommandResponseTracker.messages(holder, i -> {
        return Component.translatable("commands.scoreboard.players.reset.all.single", holder.getFeedbackDisplayName());
    }, holderCount, i2 -> {
        return Component.translatable("commands.scoreboard.players.reset.all.multiple", Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective> RESPONSE_SCORE_RESET = CommandResponseTracker.messages(holder, i, objective -> {
        return Component.translatable("commands.scoreboard.players.reset.specific.single", objective.getFormattedDisplayName(), holder.getFeedbackDisplayName());
    }, holderCount, i2, objective2 -> {
        return Component.translatable("commands.scoreboard.players.reset.specific.multiple", objective2.getFormattedDisplayName(), Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Integer> RESPONSE_SCORE_SET = CommandResponseTracker.messages(holder, i, objective, value -> {
        return Component.translatable("commands.scoreboard.players.set.success.single", objective.getFormattedDisplayName(), holder.getFeedbackDisplayName(), value);
    }, holderCount, i2, objective2, value2 -> {
        return Component.translatable("commands.scoreboard.players.set.success.multiple", objective2.getFormattedDisplayName(), Integer.valueOf(holderCount), value2);
    });
    private static final CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Integer> RESPONSE_SCORE_ADD = CommandResponseTracker.messages(holder, totalValue, objective, value -> {
        return Component.translatable("commands.scoreboard.players.add.success.single", value, objective.getFormattedDisplayName(), holder.getFeedbackDisplayName(), Integer.valueOf(totalValue));
    }, holderCount, i, objective2, value2 -> {
        return Component.translatable("commands.scoreboard.players.add.success.multiple", value2, objective2.getFormattedDisplayName(), Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Integer> RESPONSE_SCORE_REMOVE = CommandResponseTracker.messages(holder, totalValue, objective, value -> {
        return Component.translatable("commands.scoreboard.players.remove.success.single", value, objective.getFormattedDisplayName(), holder.getFeedbackDisplayName(), Integer.valueOf(totalValue));
    }, holderCount, i, objective2, value2 -> {
        return Component.translatable("commands.scoreboard.players.remove.success.multiple", value2, objective2.getFormattedDisplayName(), Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective> RESPONSE_SCORE_OPERATION = CommandResponseTracker.messages(holder, totalValue, targetObjective -> {
        return Component.translatable("commands.scoreboard.players.operation.success.single", targetObjective.getFormattedDisplayName(), holder.getFeedbackDisplayName(), Integer.valueOf(totalValue));
    }, holderCount, i, targetObjective2 -> {
        return Component.translatable("commands.scoreboard.players.operation.success.multiple", targetObjective2.getFormattedDisplayName(), Integer.valueOf(holderCount));
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective> RESPONSE_NUMBER_FORMAT_CLEAR = CommandResponseTracker.messages(holder, i, objective -> {
        return Component.translatable("commands.scoreboard.players.display.numberFormat.clear.success.single", holder.getFeedbackDisplayName(), objective.getFormattedDisplayName());
    }, holderCount, i2, objective2 -> {
        return Component.translatable("commands.scoreboard.players.display.numberFormat.clear.success.multiple", Integer.valueOf(holderCount), objective2.getFormattedDisplayName());
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective> RESPONSE_NUMBER_FORMAT_SET = CommandResponseTracker.messages(holder, i, objective -> {
        return Component.translatable("commands.scoreboard.players.display.numberFormat.set.success.single", holder.getFeedbackDisplayName(), objective.getFormattedDisplayName());
    }, holderCount, i2, objective2 -> {
        return Component.translatable("commands.scoreboard.players.display.numberFormat.set.success.multiple", Integer.valueOf(holderCount), objective2.getFormattedDisplayName());
    });
    private static final CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective> RESPONSE_DISPLAY_CLEAR = CommandResponseTracker.messages(holder, i, objective -> {
        return Component.translatable("commands.scoreboard.players.display.name.clear.success.single", holder.getFeedbackDisplayName(), objective.getFormattedDisplayName());
    }, holderCount, i2, objective2 -> {
        return Component.translatable("commands.scoreboard.players.display.name.clear.success.multiple", Integer.valueOf(holderCount), objective2.getFormattedDisplayName());
    });
    private static final CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Component> RESPONSE_DISPLAY_SET = CommandResponseTracker.messages(holder, i, objective, display -> {
        return Component.translatable("commands.scoreboard.players.display.name.set.success.single", display, holder.getFeedbackDisplayName(), objective.getFormattedDisplayName());
    }, holderCount, i2, objective2, display2 -> {
        return Component.translatable("commands.scoreboard.players.display.name.set.success.multiple", display2, Integer.valueOf(holderCount), objective2.getFormattedDisplayName());
    });

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/ScoreboardCommand$NumberFormatCommandExecutor.class */
    public interface NumberFormatCommandExecutor {
        int run(CommandContext<CommandSourceStack> context, NumberFormat format) throws CommandSyntaxException;
    }

    private static SuggestionProvider<CommandSourceStack> suggestTargetTriggers() {
        return SuggestionProviders.serverOnly(server, context, builder -> {
            return suggestTriggers(server, ScoreHolderArgument.getSuggestedNames(server, context, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), builder);
        });
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("scoreboard").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("objectives").then(Commands.literal("list").executes(c -> {
            return listObjectives((CommandSourceStack) c.getSource());
        })).then(Commands.literal("add").then(Commands.argument("objective", StringArgument.word()).then(Commands.argument("criteria", ObjectiveCriteriaArgument.criteria()).executes(c2 -> {
            return addObjective((CommandSourceStack) c2.getSource(), StringArgument.getString(c2, "objective"), ObjectiveCriteriaArgument.getCriteria(c2, "criteria"), Component.literal(StringArgument.getString(c2, "objective")));
        }).then(Commands.argument("displayName", ComponentArgument.textComponent()).executes(c3 -> {
            return addObjective((CommandSourceStack) c3.getSource(), StringArgument.getString(c3, "objective"), ObjectiveCriteriaArgument.getCriteria(c3, "criteria"), ComponentArgument.getResolvedComponent(c3, "displayName"));
        }))))).then(Commands.literal("modify").then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.literal("displayname").then(Commands.argument("displayName", ComponentArgument.textComponent()).executes(c4 -> {
            return setDisplayName((CommandSourceStack) c4.getSource(), ObjectiveArgument.getObjective(c4, "objective"), ComponentArgument.getResolvedComponent(c4, "displayName"));
        }))).then(createRenderTypeModify()).then(Commands.literal("displayautoupdate").then(Commands.argument("value", BooleanArgument.bool()).executes(c5 -> {
            return setDisplayAutoUpdate((CommandSourceStack) c5.getSource(), ObjectiveArgument.getObjective(c5, "objective"), BooleanArgument.getBool(c5, "value"));
        }))).then(addNumberFormats(Commands.literal("numberformat"), c6, numberFormat -> {
            return setObjectiveFormat((CommandSourceStack) c6.getSource(), ObjectiveArgument.getObjective(c6, "objective"), numberFormat);
        })))).then(Commands.literal("remove").then(Commands.argument("objective", ObjectiveArgument.objective()).executes(c7 -> {
            return removeObjective((CommandSourceStack) c7.getSource(), ObjectiveArgument.getObjective(c7, "objective"));
        }))).then(Commands.literal("setdisplay").then(Commands.argument("slot", ScoreboardSlotArgument.displaySlot()).executes(c8 -> {
            return clearDisplaySlot((CommandSourceStack) c8.getSource(), ScoreboardSlotArgument.getDisplaySlot(c8, "slot"));
        }).then(Commands.argument("objective", ObjectiveArgument.objective()).executes(c9 -> {
            return setDisplaySlot((CommandSourceStack) c9.getSource(), ScoreboardSlotArgument.getDisplaySlot(c9, "slot"), ObjectiveArgument.getObjective(c9, "objective"));
        }))))).then(Commands.literal("players").then(Commands.literal("list").executes(c10 -> {
            return listTrackedPlayers((CommandSourceStack) c10.getSource());
        }).then(Commands.argument(JigsawBlockEntity.TARGET, ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes(c11 -> {
            return listTrackedPlayerScores((CommandSourceStack) c11.getSource(), ScoreHolderArgument.getName(c11, JigsawBlockEntity.TARGET, ScoreHolderArgument.EMPTY_WILDCARD));
        }))).then(Commands.literal("set").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument("score", IntegerArgument.integer()).executes(c12 -> {
            return setScore((CommandSourceStack) c12.getSource(), ScoreHolderArgument.getNames(c12, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getWritableObjective(c12, "objective"), IntegerArgument.getInteger(c12, "score"));
        }))))).then(Commands.literal("get").then(Commands.argument(JigsawBlockEntity.TARGET, ScoreHolderArgument.scoreHolder()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).executes(c13 -> {
            return getScore((CommandSourceStack) c13.getSource(), ScoreHolderArgument.getName(c13, JigsawBlockEntity.TARGET, ScoreHolderArgument.EMPTY_WILDCARD), ObjectiveArgument.getObjective(c13, "objective"));
        })))).then(Commands.literal("add").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument("score", IntegerArgument.integer(0)).executes(c14 -> {
            return addScore((CommandSourceStack) c14.getSource(), ScoreHolderArgument.getNames(c14, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getWritableObjective(c14, "objective"), IntegerArgument.getInteger(c14, "score"));
        }))))).then(Commands.literal("remove").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument("score", IntegerArgument.integer(0)).executes(c15 -> {
            return removeScore((CommandSourceStack) c15.getSource(), ScoreHolderArgument.getNames(c15, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getWritableObjective(c15, "objective"), IntegerArgument.getInteger(c15, "score"));
        }))))).then(Commands.literal("reset").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).executes(c16 -> {
            return resetScores((CommandSourceStack) c16.getSource(), ScoreHolderArgument.getNames(c16, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD));
        }).then(Commands.argument("objective", ObjectiveArgument.objective()).executes(c17 -> {
            return resetScore((CommandSourceStack) c17.getSource(), ScoreHolderArgument.getNames(c17, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c17, "objective"));
        })))).then(Commands.literal("enable").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).suggests(suggestTargetTriggers()).executes(c18 -> {
            return enableTrigger((CommandSourceStack) c18.getSource(), ScoreHolderArgument.getNames(c18, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c18, "objective"));
        })))).then(Commands.literal("display").then(Commands.literal(JigsawBlockEntity.NAME).then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("objective", ObjectiveArgument.objective()).then(Commands.argument(JigsawBlockEntity.NAME, ComponentArgument.textComponent()).executes(c19 -> {
            return setScoreDisplay((CommandSourceStack) c19.getSource(), ScoreHolderArgument.getNames(c19, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c19, "objective"), ComponentArgument.getResolvedComponent(c19, JigsawBlockEntity.NAME));
        })).executes(c20 -> {
            return setScoreDisplay((CommandSourceStack) c20.getSource(), ScoreHolderArgument.getNames(c20, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c20, "objective"), null);
        })))).then(Commands.literal("numberformat").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(addNumberFormats(Commands.argument("objective", ObjectiveArgument.objective()), c21, format -> {
            return setScoreNumberFormat((CommandSourceStack) c21.getSource(), ScoreHolderArgument.getNames(c21, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c21, "objective"), format);
        }))))).then(Commands.literal("operation").then(Commands.argument("targets", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("targetObjective", ObjectiveArgument.objective()).then(Commands.argument("operation", OperationArgument.operation()).then(Commands.argument("source", ScoreHolderArgument.scoreHolders()).suggests(ScoreHolderArgument.SUGGEST_SCORE_HOLDERS).then(Commands.argument("sourceObjective", ObjectiveArgument.objective()).executes(c22 -> {
            return performOperation((CommandSourceStack) c22.getSource(), ScoreHolderArgument.getNames(c22, "targets", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getWritableObjective(c22, "targetObjective"), OperationArgument.getOperation(c22, "operation"), ScoreHolderArgument.getNames(c22, "source", ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD), ObjectiveArgument.getObjective(c22, "sourceObjective"));
        })))))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> addNumberFormats(final ArgumentBuilder<CommandSourceStack, ?> top, final NumberFormatCommandExecutor callback) {
        return top.then(Commands.literal("blank").executes(c -> {
            return callback.run(c, BlankFormat.INSTANCE);
        })).then(Commands.literal("fixed").then(Commands.argument("contents", ComponentArgument.textComponent()).executes(c2 -> {
            Component contents = ComponentArgument.getResolvedComponent(c2, "contents");
            return callback.run(c2, new FixedFormat(contents));
        }))).then(Commands.literal("styled").then(Commands.argument("style", StyleArgument.style()).executes(c3 -> {
            Style style = StyleArgument.getStyle(c3, "style");
            return callback.run(c3, new StyledFormat(style));
        }))).executes(c4 -> {
            return callback.run(c4, null);
        });
    }

    private static LiteralArgumentBuilder<CommandSourceStack> createRenderTypeModify() {
        ObjectiveCriteria.RenderType[] values;
        LiteralArgumentBuilder<CommandSourceStack> result = Commands.literal("rendertype");
        for (ObjectiveCriteria.RenderType renderType : ObjectiveCriteria.RenderType.values()) {
            result.then(Commands.literal(renderType.getId()).executes(c -> {
                return setRenderType((CommandSourceStack) c.getSource(), ObjectiveArgument.getObjective(c, "objective"), renderType);
            }));
        }
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0059  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestTriggers(final net.minecraft.server.MinecraftServer r4, final java.util.stream.Stream<? extends net.minecraft.world.scores.ScoreHolder> r5, final com.mojang.brigadier.suggestion.SuggestionsBuilder r6) {
        /*
            java.util.ArrayList r0 = new java.util.ArrayList
            r1 = r0
            r1.<init>()
            r7 = r0
            r0 = r4
            net.minecraft.server.ServerScoreboard r0 = r0.getScoreboard()
            r8 = r0
            r0 = r5
            java.util.List r0 = r0.toList()
            r9 = r0
            r0 = r8
            java.util.Collection r0 = r0.getObjectives()
            java.util.Iterator r0 = r0.iterator()
            r10 = r0
        L22:
            r0 = r10
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L9c
            r0 = r10
            java.lang.Object r0 = r0.next()
            net.minecraft.world.scores.Objective r0 = (net.minecraft.world.scores.Objective) r0
            r11 = r0
            r0 = r11
            net.minecraft.world.scores.criteria.ObjectiveCriteria r0 = r0.getCriteria()
            net.minecraft.world.scores.criteria.ObjectiveCriteria r1 = net.minecraft.world.scores.criteria.ObjectiveCriteria.TRIGGER
            if (r0 != r1) goto L99
            r0 = 0
            r12 = r0
            r0 = r9
            java.util.Iterator r0 = r0.iterator()
            r13 = r0
        L4f:
            r0 = r13
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L88
            r0 = r13
            java.lang.Object r0 = r0.next()
            net.minecraft.world.scores.ScoreHolder r0 = (net.minecraft.world.scores.ScoreHolder) r0
            r14 = r0
            r0 = r8
            r1 = r14
            r2 = r11
            net.minecraft.world.scores.ReadOnlyScoreInfo r0 = r0.getPlayerScoreInfo(r1, r2)
            r15 = r0
            r0 = r15
            if (r0 == 0) goto L7f
            r0 = r15
            boolean r0 = r0.isLocked()
            if (r0 == 0) goto L85
        L7f:
            r0 = 1
            r12 = r0
            goto L88
        L85:
            goto L4f
        L88:
            r0 = r12
            if (r0 == 0) goto L99
            r0 = r7
            r1 = r11
            java.lang.String r1 = r1.getName()
            boolean r0 = r0.add(r1)
        L99:
            goto L22
        L9c:
            r0 = r7
            r1 = r6
            java.util.concurrent.CompletableFuture r0 = net.minecraft.commands.suggestions.SuggestionContext.suggest(r0, r1)
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.commands.ScoreboardCommand.suggestTriggers(net.minecraft.server.MinecraftServer, java.util.stream.Stream, com.mojang.brigadier.suggestion.SuggestionsBuilder):java.util.concurrent.CompletableFuture");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int getScore(final CommandSourceStack source, final ScoreHolder target, final Objective objective) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        ReadOnlyScoreInfo score = scoreboard.getPlayerScoreInfo(target, objective);
        if (score == null) {
            throw ERROR_NO_VALUE.create(objective.getName(), target.getFeedbackDisplayName());
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.players.get.success", target.getFeedbackDisplayName(), Integer.valueOf(score.value()), objective.getFormattedDisplayName());
        }, false);
        return score.value();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int performOperation(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective targetObjective, final OperationArgument.Operation operation, final Collection<? extends ScoreHolder> sources, final Objective sourceObjective) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        for (ScoreHolder target : targets) {
            ScoreAccess score = scoreboard.getOrCreatePlayerScore(target, targetObjective);
            for (ScoreHolder from : sources) {
                ScoreAccess sourceScore = scoreboard.getOrCreatePlayerScore(from, sourceObjective);
                operation.apply(score, sourceScore);
            }
            tracker.track((CommandResponseTracker<ScoreHolder>) target, score.get());
        }
        return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.ANY, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>>) RESPONSE_SCORE_OPERATION, (CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>) targetObjective);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int enableTrigger(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective) throws CommandSyntaxException {
        if (objective.getCriteria() != ObjectiveCriteria.TRIGGER) {
            throw ERROR_NOT_TRIGGER.create();
        }
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            ScoreAccess score = scoreboard.getOrCreatePlayerScore(target, objective);
            if (score.locked()) {
                score.unlock();
                tracker.track(target);
            }
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>>) RESPONSE_ENABLE, (CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>) objective);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetScores(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            scoreboard.resetAllPlayerScores(target);
            tracker.track(target);
        }
        return tracker.sendFeedback(source, true, RESPONSE_SCORE_RESET_ALL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetScore(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            scoreboard.resetSinglePlayerScore(target, objective);
            tracker.track(target);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>>) RESPONSE_SCORE_RESET, (CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>) objective);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setScore(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective, final int value) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            scoreboard.getOrCreatePlayerScore(target, objective).set(value);
            tracker.track((CommandResponseTracker<ScoreHolder>) target, value);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArgs<? super ScoreHolder, CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Integer>, Objective>) RESPONSE_SCORE_SET, (CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Integer>) objective, (Objective) Integer.valueOf(value));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setScoreDisplay(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective, final Component display) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            scoreboard.getOrCreatePlayerScore(target, objective).display(display);
            tracker.track(target);
        }
        if (display == null) {
            return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>>) RESPONSE_DISPLAY_CLEAR, (CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>) objective);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArgs<? super ScoreHolder, CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Component>, Objective>) RESPONSE_DISPLAY_SET, (CommandResponseTracker.MessagesWithArgs<ScoreHolder, Objective, Component>) objective, (Objective) display);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setScoreNumberFormat(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective, final NumberFormat numberFormat) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            scoreboard.getOrCreatePlayerScore(target, objective).numberFormatOverride(numberFormat);
            tracker.track(target);
        }
        if (numberFormat == null) {
            return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>>) RESPONSE_NUMBER_FORMAT_CLEAR, (CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>) objective);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ScoreHolder, CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>>) RESPONSE_NUMBER_FORMAT_SET, (CommandResponseTracker.MessagesWithArg<ScoreHolder, Objective>) objective);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addScore(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective, final int value) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            ScoreAccess score = scoreboard.getOrCreatePlayerScore(target, objective);
            score.set(score.get() + value);
            tracker.track((CommandResponseTracker<ScoreHolder>) target, score.get());
        }
        return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.ANY, RESPONSE_SCORE_ADD, objective, Integer.valueOf(value));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeScore(final CommandSourceStack source, final Collection<? extends ScoreHolder> targets, final Objective objective, final int value) throws CommandSyntaxException {
        CommandResponseTracker<ScoreHolder> tracker = CommandResponseTracker.create();
        Scoreboard scoreboard = source.getServer().getScoreboard();
        for (ScoreHolder target : targets) {
            ScoreAccess score = scoreboard.getOrCreatePlayerScore(target, objective);
            score.set(score.get() - value);
            tracker.track((CommandResponseTracker<ScoreHolder>) target, score.get());
        }
        return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.ANY, RESPONSE_SCORE_REMOVE, objective, Integer.valueOf(value));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listTrackedPlayers(final CommandSourceStack source) {
        Collection<ScoreHolder> entities = source.getServer().getScoreboard().getTrackedPlayers();
        if (entities.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.empty");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.success", Integer.valueOf(entities.size()), ComponentUtils.formatList(entities, (v0) -> {
                    return v0.getFeedbackDisplayName();
                }));
            }, false);
        }
        return entities.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listTrackedPlayerScores(final CommandSourceStack source, final ScoreHolder entity) {
        Object2IntMap<Objective> scores = source.getServer().getScoreboard().listPlayerScores(entity);
        if (scores.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.entity.empty", entity.getFeedbackDisplayName());
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.players.list.entity.success", entity.getFeedbackDisplayName(), Integer.valueOf(scores.size()));
            }, false);
            Object2IntMaps.fastForEach(scores, entry -> {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.scoreboard.players.list.entity.entry", ((Objective) entry.getKey()).getFormattedDisplayName(), Integer.valueOf(entry.getIntValue()));
                }, false);
            });
        }
        return scores.size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int clearDisplaySlot(final CommandSourceStack source, final DisplaySlot slot) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(slot) == null) {
            throw ERROR_DISPLAY_SLOT_ALREADY_EMPTY.create();
        }
        scoreboard.setDisplayObjective(slot, null);
        source.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.objectives.display.cleared", slot.getSerializedName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDisplaySlot(final CommandSourceStack source, final DisplaySlot slot, final Objective objective) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getDisplayObjective(slot) == objective) {
            throw ERROR_DISPLAY_SLOT_ALREADY_SET.create();
        }
        scoreboard.setDisplayObjective(slot, objective);
        source.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.objectives.display.set", slot.getSerializedName(), objective.getDisplayName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDisplayName(final CommandSourceStack source, final Objective objective, final Component displayName) {
        if (!objective.getDisplayName().equals(displayName)) {
            objective.setDisplayName(displayName);
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.modify.displayname", objective.getName(), objective.getFormattedDisplayName());
            }, true);
            return 0;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setDisplayAutoUpdate(final CommandSourceStack source, final Objective objective, final boolean displayAutoUpdate) {
        if (objective.displayAutoUpdate() != displayAutoUpdate) {
            objective.setDisplayAutoUpdate(displayAutoUpdate);
            if (displayAutoUpdate) {
                source.sendSuccess(() -> {
                    return Component.translatable("commands.scoreboard.objectives.modify.displayAutoUpdate.enable", objective.getName(), objective.getFormattedDisplayName());
                }, true);
                return 0;
            }
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.modify.displayAutoUpdate.disable", objective.getName(), objective.getFormattedDisplayName());
            }, true);
            return 0;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setObjectiveFormat(final CommandSourceStack source, final Objective objective, final NumberFormat numberFormat) {
        objective.setNumberFormat(numberFormat);
        if (numberFormat != null) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.modify.objectiveFormat.set", objective.getName());
            }, true);
            return 0;
        }
        source.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.objectives.modify.objectiveFormat.clear", objective.getName());
        }, true);
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setRenderType(final CommandSourceStack source, final Objective objective, final ObjectiveCriteria.RenderType renderType) {
        if (objective.getRenderType() != renderType) {
            objective.setRenderType(renderType);
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.modify.rendertype", objective.getFormattedDisplayName());
            }, true);
            return 0;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int removeObjective(final CommandSourceStack source, final Objective objective) {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        scoreboard.removeObjective(objective);
        source.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.objectives.remove.success", objective.getFormattedDisplayName());
        }, true);
        return scoreboard.getObjectives().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addObjective(final CommandSourceStack source, final String name, final ObjectiveCriteria criteria, final Component displayName) throws CommandSyntaxException {
        Scoreboard scoreboard = source.getServer().getScoreboard();
        if (scoreboard.getObjective(name) != null) {
            throw ERROR_OBJECTIVE_ALREADY_EXISTS.create();
        }
        scoreboard.addObjective(name, criteria, displayName, criteria.getDefaultRenderType(), false, null);
        Objective objective = scoreboard.getObjective(name);
        source.sendSuccess(() -> {
            return Component.translatable("commands.scoreboard.objectives.add.success", objective.getFormattedDisplayName());
        }, true);
        return scoreboard.getObjectives().size();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int listObjectives(final CommandSourceStack source) {
        Collection<Objective> objectives = source.getServer().getScoreboard().getObjectives();
        if (objectives.isEmpty()) {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.list.empty");
            }, false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.scoreboard.objectives.list.success", Integer.valueOf(objectives.size()), ComponentUtils.formatList(objectives, (v0) -> {
                    return v0.getFormattedDisplayName();
                }));
            }, false);
        }
        return objectives.size();
    }
}
