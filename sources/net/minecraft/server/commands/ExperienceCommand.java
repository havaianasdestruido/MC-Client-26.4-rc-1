package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.CommandResponseTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:net/minecraft/server/commands/ExperienceCommand.class */
public class ExperienceCommand {
    private static final SimpleCommandExceptionType ERROR_SET_POINTS_INVALID = new SimpleCommandExceptionType(Component.translatable("commands.experience.set.points.invalid"));

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> command = dispatcher.register(Commands.literal("experience").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal("add").then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.players()).then(Commands.argument("amount", IntegerArgument.integer()).executes(c -> {
            return addExperience((CommandSourceStack) c.getSource(), EntityArgument.getPlayers(c, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c, "amount"), Type.POINTS);
        }).then(Commands.literal("points").executes(c2 -> {
            return addExperience((CommandSourceStack) c2.getSource(), EntityArgument.getPlayers(c2, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c2, "amount"), Type.POINTS);
        })).then(Commands.literal("levels").executes(c3 -> {
            return addExperience((CommandSourceStack) c3.getSource(), EntityArgument.getPlayers(c3, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c3, "amount"), Type.LEVELS);
        }))))).then(Commands.literal("set").then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.players()).then(Commands.argument("amount", IntegerArgument.integer(0)).executes(c4 -> {
            return setExperience((CommandSourceStack) c4.getSource(), EntityArgument.getPlayers(c4, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c4, "amount"), Type.POINTS);
        }).then(Commands.literal("points").executes(c5 -> {
            return setExperience((CommandSourceStack) c5.getSource(), EntityArgument.getPlayers(c5, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c5, "amount"), Type.POINTS);
        })).then(Commands.literal("levels").executes(c6 -> {
            return setExperience((CommandSourceStack) c6.getSource(), EntityArgument.getPlayers(c6, JigsawBlockEntity.TARGET), IntegerArgument.getInteger(c6, "amount"), Type.LEVELS);
        }))))).then(Commands.literal("query").then(Commands.argument(JigsawBlockEntity.TARGET, EntityArgument.player()).then(Commands.literal("points").executes(c7 -> {
            return queryExperience((CommandSourceStack) c7.getSource(), EntityArgument.getPlayer(c7, JigsawBlockEntity.TARGET), Type.POINTS);
        })).then(Commands.literal("levels").executes(c8 -> {
            return queryExperience((CommandSourceStack) c8.getSource(), EntityArgument.getPlayer(c8, JigsawBlockEntity.TARGET), Type.LEVELS);
        })))));
        dispatcher.register(Commands.literal("xp").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).redirect(command));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int queryExperience(final CommandSourceStack source, final ServerPlayer target, final Type type) {
        int result = type.query.applyAsInt(target);
        source.sendSuccess(() -> {
            return type.queryResponse(target, result);
        }, false);
        return result;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int addExperience(final CommandSourceStack source, final Collection<? extends ServerPlayer> players, final int amount, final Type type) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            type.add.accept(player, Integer.valueOf(amount));
            tracker.track(player);
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer>>) type.addResponse, (CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer>) Integer.valueOf(amount));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int setExperience(final CommandSourceStack source, final Collection<? extends ServerPlayer> players, final int amount, final Type type) throws CommandSyntaxException {
        CommandResponseTracker<ServerPlayer> tracker = CommandResponseTracker.create();
        for (ServerPlayer player : players) {
            tracker.track((CommandResponseTracker<ServerPlayer>) player, type.set.test(player, Integer.valueOf(amount)));
        }
        return tracker.sendFeedback(source, true, (CommandResponseTracker.MessagesWithArg<? super ServerPlayer, CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer>>) type.setResponse, (CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer>) Integer.valueOf(amount));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/server/commands/ExperienceCommand$Type.class */
    public enum Type {
        POINTS("points", (v0, v1) -> {
            v0.giveExperiencePoints(v1);
        }, p, a -> {
            if (a.intValue() >= p.getXpNeededForNextLevel()) {
                return false;
            }
            p.setExperiencePoints(a.intValue());
            return true;
        }, p2 -> {
            return Mth.floor(p2.experienceProgress * p2.getXpNeededForNextLevel());
        }),
        LEVELS("levels", (v0, v1) -> {
            v0.giveExperienceLevels(v1);
        }, p3, a2 -> {
            p3.setExperienceLevels(a2.intValue());
            return true;
        }, p4 -> {
            return p4.experienceLevel;
        });
        
        public final BiConsumer<ServerPlayer, Integer> add;
        public final BiPredicate<ServerPlayer, Integer> set;
        public final ToIntFunction<ServerPlayer> query;
        public final String queryTranslationKey;
        public final CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer> addResponse;
        public final CommandResponseTracker.MessagesWithArg<ServerPlayer, Integer> setResponse;

        Type(final String name, final BiConsumer add, final BiPredicate set, final ToIntFunction query) {
            this.add = add;
            this.addResponse = CommandResponseTracker.messages(player, i, amount -> {
                return Component.translatable("commands.experience.add." + name + ".success.single", amount, player.getDisplayName());
            }, playerCount, i2, amount2 -> {
                return Component.translatable("commands.experience.add." + name + ".success.multiple", amount2, Integer.valueOf(playerCount));
            });
            this.set = set;
            this.setResponse = CommandResponseTracker.messages(ExperienceCommand.ERROR_SET_POINTS_INVALID, player2, i3, amount3 -> {
                return Component.translatable("commands.experience.set." + name + ".success.single", amount3, player2.getDisplayName());
            }, playerCount2, i4, amount4 -> {
                return Component.translatable("commands.experience.set." + name + ".success.multiple", amount4, Integer.valueOf(playerCount2));
            });
            this.query = query;
            this.queryTranslationKey = "commands.experience.query." + name;
        }

        public Component queryResponse(final ServerPlayer target, final int result) {
            return Component.translatable(this.queryTranslationKey, target.getDisplayName(), Integer.valueOf(result));
        }
    }
}
