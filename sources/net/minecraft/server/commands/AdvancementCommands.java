package net.minecraft.server.commands;

import com.google.common.collect.Iterables;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/server/commands/AdvancementCommands.class */
public class AdvancementCommands {
    private static final Dynamic2CommandExceptionType ERROR_CRITERION_NOT_FOUND = new Dynamic2CommandExceptionType(name, criterion -> {
        return Component.translatableEscape("commands.advancement.criterionNotFound", name, criterion);
    });

    private static SuggestionProvider<CommandSourceStack> suggestAdvancementCriteria() {
        return SuggestionProviders.serverOnly(minecraftServer, context, builder -> {
            return SuggestionContext.suggest(ResourceArgument.getAdvancement(context, "advancement").value().criteria().keySet(), builder);
        });
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("advancement").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("grant").then(Commands.argument("targets", EntityArgument.players()).then(Commands.literal("only").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c -> {
            return perform((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, "targets"), Action.GRANT, getAdvancements(c, ResourceArgument.getAdvancement(c, "advancement"), Mode.ONLY));
        }).then(Commands.argument("criterion", StringArgument.greedyString()).suggests(suggestAdvancementCriteria()).executes(c2 -> {
            return performCriterion((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, "targets"), Action.GRANT, ResourceArgument.getAdvancement(c2, "advancement"), StringArgument.getString(c2, "criterion"));
        })))).then(Commands.literal("from").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c3 -> {
            return perform((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, "targets"), Action.GRANT, getAdvancements(c3, ResourceArgument.getAdvancement(c3, "advancement"), Mode.FROM));
        }))).then(Commands.literal("until").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c4 -> {
            return perform((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, "targets"), Action.GRANT, getAdvancements(c4, ResourceArgument.getAdvancement(c4, "advancement"), Mode.UNTIL));
        }))).then(Commands.literal("through").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c5 -> {
            return perform((CommandSourceStack) c5.getSource(), EntityArgument.getPlayers(c5, "targets"), Action.GRANT, getAdvancements(c5, ResourceArgument.getAdvancement(c5, "advancement"), Mode.THROUGH));
        }))).then(Commands.literal("everything").executes(c6 -> {
            return perform((CommandSourceStack) c6.getSource(), EntityArgument.getPlayers(c6, "targets"), Action.GRANT, ((CommandSourceStack) c6.getSource()).getServer().getAdvancements().getAllAdvancements(), false);
        })))).then(Commands.literal("revoke").then(Commands.argument("targets", EntityArgument.players()).then(Commands.literal("only").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c7 -> {
            return perform((CommandSourceStack) c7.getSource(), EntityArgument.getPlayers(c7, "targets"), Action.REVOKE, getAdvancements(c7, ResourceArgument.getAdvancement(c7, "advancement"), Mode.ONLY));
        }).then(Commands.argument("criterion", StringArgument.greedyString()).suggests(suggestAdvancementCriteria()).executes(c8 -> {
            return performCriterion((CommandSourceStack) c8.getSource(), EntityArgument.getPlayers(c8, "targets"), Action.REVOKE, ResourceArgument.getAdvancement(c8, "advancement"), StringArgument.getString(c8, "criterion"));
        })))).then(Commands.literal("from").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c9 -> {
            return perform((CommandSourceStack) c9.getSource(), EntityArgument.getPlayers(c9, "targets"), Action.REVOKE, getAdvancements(c9, ResourceArgument.getAdvancement(c9, "advancement"), Mode.FROM));
        }))).then(Commands.literal("until").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c10 -> {
            return perform((CommandSourceStack) c10.getSource(), EntityArgument.getPlayers(c10, "targets"), Action.REVOKE, getAdvancements(c10, ResourceArgument.getAdvancement(c10, "advancement"), Mode.UNTIL));
        }))).then(Commands.literal("through").then(Commands.argument("advancement", ResourceArgument.resource(Registries.ADVANCEMENT)).executes(c11 -> {
            return perform((CommandSourceStack) c11.getSource(), EntityArgument.getPlayers(c11, "targets"), Action.REVOKE, getAdvancements(c11, ResourceArgument.getAdvancement(c11, "advancement"), Mode.THROUGH));
        }))).then(Commands.literal("everything").executes(c12 -> {
            return perform((CommandSourceStack) c12.getSource(), EntityArgument.getPlayers(c12, "targets"), Action.REVOKE, ((CommandSourceStack) c12.getSource()).getServer().getAdvancements().getAllAdvancements());
        })))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int perform(final CommandSourceStack source, final Collection<ServerPlayer> players, final Action action, final Collection<AdvancementHolder> advancements) throws CommandSyntaxException {
        return perform(source, players, action, advancements, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int perform(final CommandSourceStack source, final Collection<ServerPlayer> players, final Action action, final Collection<AdvancementHolder> advancements, final boolean showAdvancements) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, action.perform(player, advancements, showAdvancements));
        }
        int advancementCount = advancements.size();
        if (advancementCount == 1) {
            AdvancementHolder advancementName = (AdvancementHolder) Iterables.getOnlyElement(advancements);
            if (tracker.totalValue() == 0) {
                throw ((CommandSyntaxException) tracker.dispatch(CommandResponseTracker.ElementType.ANY, action.singleAdvancementsError, advancementName));
            }
            return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.NON_ZERO, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, AdvancementHolder>>) action.singleAdvancementSuccessResponse, (CommandResponseTracker.MessagesWithArg<ServerPlayer, AdvancementHolder>) advancementName);
        } else if (tracker.totalValue() == 0) {
            throw ((CommandSyntaxException) tracker.dispatch(CommandResponseTracker.ElementType.ANY, action.multipleAdvancementsError, Integer.valueOf(advancementCount)));
        } else {
            return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.NON_ZERO, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer>>) action.multipleAdvancementsSuccessResponse, (CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer>) Integer.valueOf(advancementCount));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int performCriterion(final CommandSourceStack source, final Collection<ServerPlayer> players, final Action action, final Holder.Reference<Advancement> advancementHolder, final String criterion) throws CommandSyntaxException {
        AdvancementHolder holder = AdvancementHolder.wrap(advancementHolder);
        Advancement advancement = advancementHolder.value();
        if (!advancement.criteria().containsKey(criterion)) {
            throw ERROR_CRITERION_NOT_FOUND.create(Advancement.name(holder), criterion);
        }
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, action.performCriterion(player, holder, criterion));
        }
        if (tracker.totalValue() == 0) {
            throw ((CommandSyntaxException) tracker.dispatch(CommandResponseTracker.ElementType.ANY, action.criterionError, holder, criterion));
        }
        return tracker.sendFeedback(source, true, CommandResponseTracker.ElementType.NON_ZERO, action.criterionSuccessResponse, holder, criterion);
    }

    private static List<AdvancementHolder> getAdvancements(final CommandContext<CommandSourceStack> context, final Holder.Reference<Advancement> advancementHolder, final Mode mode) {
        AdvancementHolder target = AdvancementHolder.wrap(advancementHolder);
        AdvancementTree advancementTree = ((CommandSourceStack) context.getSource()).getServer().getAdvancements().tree();
        AdvancementNode targetNode = advancementTree.get(target);
        if (targetNode == null) {
            return List.of(target);
        }
        List<AdvancementHolder> advancements = new ArrayList<>();
        if (mode.parents) {
            AdvancementNode parent = targetNode.parent();
            while (true) {
                AdvancementNode parent2 = parent;
                if (parent2 == null) {
                    break;
                }
                advancements.add(parent2.holder());
                parent = parent2.parent();
            }
        }
        advancements.add(target);
        if (mode.children) {
            addChildren(targetNode, advancements);
        }
        return advancements;
    }

    private static void addChildren(final AdvancementNode parent, final List<AdvancementHolder> output) {
        for (AdvancementNode child : parent.children()) {
            output.add(child.holder());
            addChildren(child, output);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/AdvancementCommands$Action.class */
    public enum Action {
        GRANT("grant") { // from class: net.minecraft.server.commands.AdvancementCommands.Action.1
            @Override // net.minecraft.server.commands.AdvancementCommands.Action
            protected boolean perform(final ServerPlayer player, final AdvancementHolder advancement) {
                AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
                if (progress.isDone()) {
                    return false;
                }
                for (String criterion : progress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, criterion);
                }
                return true;
            }

            @Override // net.minecraft.server.commands.AdvancementCommands.Action
            protected boolean performCriterion(final ServerPlayer player, final AdvancementHolder advancement, final String criterion) {
                return player.getAdvancements().award(advancement, criterion);
            }
        },
        REVOKE("revoke") { // from class: net.minecraft.server.commands.AdvancementCommands.Action.2
            @Override // net.minecraft.server.commands.AdvancementCommands.Action
            protected boolean perform(final ServerPlayer player, final AdvancementHolder advancement) {
                AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
                if (!progress.hasProgress()) {
                    return false;
                }
                for (String criterion : progress.getCompletedCriteria()) {
                    player.getAdvancements().revoke(advancement, criterion);
                }
                return true;
            }

            @Override // net.minecraft.server.commands.AdvancementCommands.Action
            protected boolean performCriterion(final ServerPlayer player, final AdvancementHolder advancement, final String criterion) {
                return player.getAdvancements().revoke(advancement, criterion);
            }
        };
        
        public final CommandResponseTracker.MessagesWithArg<ServerPlayer, AdvancementHolder> singleAdvancementSuccessResponse;
        public final CommandResponseTracker.DispatchWithArg<CommandSyntaxException, ServerPlayer, AdvancementHolder> singleAdvancementsError;
        public final CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer> multipleAdvancementsSuccessResponse;
        public final CommandResponseTracker.DispatchWithArg<CommandSyntaxException, ServerPlayer, Integer> multipleAdvancementsError;
        public final CommandResponseTracker.MessagesWithArgs<ServerPlayer, AdvancementHolder, String> criterionSuccessResponse;
        public final CommandResponseTracker.DispatchWithArgs<CommandSyntaxException, ServerPlayer, AdvancementHolder, String> criterionError;

        protected abstract boolean perform(ServerPlayer player, AdvancementHolder advancement);

        protected abstract boolean performCriterion(ServerPlayer player, AdvancementHolder advancement, String criterion);

        Action(final String key) {
            this.singleAdvancementSuccessResponse = CommandResponseTracker.messages(player, i, advancement -> {
                return Component.translatable("commands.advancement." + key + ".one.to.one.success", Advancement.name(advancement), player.getDisplayName());
            }, playerCount, i2, advancement2 -> {
                return Component.translatable("commands.advancement." + key + ".one.to.many.success", Advancement.name(advancement2), Integer.valueOf(playerCount));
            });
            Dynamic2CommandExceptionType singleAdvancementSinglePlayerError = new Dynamic2CommandExceptionType(advancement3, player2 -> {
                return Component.translatableEscape("commands.advancement." + key + ".one.to.one.failure", advancement3, player2);
            });
            Dynamic2CommandExceptionType singleAdvancementMultiplePlayersError = new Dynamic2CommandExceptionType(advancement4, playerCount2 -> {
                return Component.translatableEscape("commands.advancement." + key + ".one.to.many.failure", advancement4, playerCount2);
            });
            this.singleAdvancementsError = new CommandResponseTracker.DispatchWithArg<>(player3, i3, advancement5 -> {
                return singleAdvancementSinglePlayerError.create(Advancement.name(advancement5), player3.getDisplayName());
            }, playerCount3, i4, advancement6 -> {
                return singleAdvancementMultiplePlayersError.create(Advancement.name(advancement6), Integer.valueOf(playerCount3));
            });
            this.multipleAdvancementsSuccessResponse = CommandResponseTracker.messages(player4, i5, advancementCount -> {
                return Component.translatable("commands.advancement." + key + ".many.to.one.success", advancementCount, player4.getDisplayName());
            }, playerCount4, i6, advancementCount2 -> {
                return Component.translatable("commands.advancement." + key + ".many.to.many.success", advancementCount2, Integer.valueOf(playerCount4));
            });
            Dynamic2CommandExceptionType multipleAdvancementSinglePlayerError = new Dynamic2CommandExceptionType(advancementCount3, player5 -> {
                return Component.translatableEscape("commands.advancement." + key + ".many.to.one.failure", advancementCount3, player5);
            });
            Dynamic2CommandExceptionType multipleAdvancementMultiplePlayersError = new Dynamic2CommandExceptionType(advancementCount4, playerCount5 -> {
                return Component.translatableEscape("commands.advancement." + key + ".many.to.many.failure", advancementCount4, playerCount5);
            });
            this.multipleAdvancementsError = new CommandResponseTracker.DispatchWithArg<>(player6, i7, advancementCount5 -> {
                return multipleAdvancementSinglePlayerError.create(advancementCount5, player6.getDisplayName());
            }, playerCount6, i8, advancementCount6 -> {
                return multipleAdvancementMultiplePlayersError.create(advancementCount6, Integer.valueOf(playerCount6));
            });
            this.criterionSuccessResponse = CommandResponseTracker.messages(player7, i9, advancement7, criterion -> {
                return Component.translatable("commands.advancement." + key + ".criterion.to.one.success", criterion, Advancement.name(advancement7), player7.getDisplayName());
            }, playerCount7, i10, advancement8, criterion2 -> {
                return Component.translatable("commands.advancement." + key + ".criterion.to.many.success", criterion2, Advancement.name(advancement8), Integer.valueOf(playerCount7));
            });
            Dynamic3CommandExceptionType criterionSinglePlayerError = new Dynamic3CommandExceptionType(criterion3, advancement9, player8 -> {
                return Component.translatableEscape("commands.advancement." + key + ".criterion.to.one.failure", criterion3, advancement9, player8);
            });
            Dynamic3CommandExceptionType criterionMultiplePlayersError = new Dynamic3CommandExceptionType(criterion4, advancement10, playerCount8 -> {
                return Component.translatableEscape("commands.advancement." + key + ".criterion.to.many.failure", criterion4, advancement10, playerCount8);
            });
            this.criterionError = new CommandResponseTracker.DispatchWithArgs<>(player9, i11, advancement11, criterion5 -> {
                return criterionSinglePlayerError.create(criterion5, Advancement.name(advancement11), player9.getDisplayName());
            }, playerCount9, i12, advancement12, criterion6 -> {
                return criterionMultiplePlayersError.create(criterion6, Advancement.name(advancement12), Integer.valueOf(playerCount9));
            });
        }

        public int perform(final ServerPlayer player, final Iterable<AdvancementHolder> advancements, final boolean showAdvancements) {
            int count = 0;
            if (!showAdvancements) {
                player.getAdvancements().flushDirty(player, true);
            }
            for (AdvancementHolder advancement : advancements) {
                if (perform(player, advancement)) {
                    count++;
                }
            }
            if (!showAdvancements) {
                player.getAdvancements().flushDirty(player, false);
            }
            return count;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/AdvancementCommands$Mode.class */
    public enum Mode {
        ONLY(false, false),
        THROUGH(true, true),
        FROM(false, true),
        UNTIL(true, false),
        EVERYTHING(true, true);
        
        private final boolean parents;
        private final boolean children;

        Mode(final boolean parents, final boolean children) {
            this.parents = parents;
            this.children = children;
        }
    }
}
