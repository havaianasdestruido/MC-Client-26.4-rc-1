package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.scores.ScoreHolder;

/* loaded from: client (1).jar:net/minecraft/server/commands/RandomCommand.class */
public class RandomCommand {
    private static final SimpleCommandExceptionType ERROR_RANGE_TOO_LARGE = new SimpleCommandExceptionType(Component.translatable("commands.random.error.range_too_large"));
    private static final SimpleCommandExceptionType ERROR_RANGE_TOO_SMALL = new SimpleCommandExceptionType(Component.translatable("commands.random.error.range_too_small"));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_RANDOM_SEQUENCE = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        return suggestRandomSequence(server, builder);
    });

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("random").then(drawRandomValueTree("value", false)).then(drawRandomValueTree("roll", true)).then(Commands.literal("reset").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.literal(ScoreHolder.WILDCARD_NAME).executes(c -> {
            return resetAllSequences((CommandSourceStack) c.getSource());
        }).then(Commands.argument("seed", IntegerArgument.integer()).executes(c2 -> {
            return resetAllSequencesAndSetNewDefaults((CommandSourceStack) c2.getSource(), IntegerArgument.getInteger(c2, "seed"), true, true);
        }).then(Commands.argument("includeWorldSeed", BooleanArgument.bool()).executes(c3 -> {
            return resetAllSequencesAndSetNewDefaults((CommandSourceStack) c3.getSource(), IntegerArgument.getInteger(c3, "seed"), BooleanArgument.getBool(c3, "includeWorldSeed"), true);
        }).then(Commands.argument("includeSequenceId", BooleanArgument.bool()).executes(c4 -> {
            return resetAllSequencesAndSetNewDefaults((CommandSourceStack) c4.getSource(), IntegerArgument.getInteger(c4, "seed"), BooleanArgument.getBool(c4, "includeWorldSeed"), BooleanArgument.getBool(c4, "includeSequenceId"));
        }))))).then(Commands.argument("sequence", IdentifierArgument.id()).suggests(SUGGEST_RANDOM_SEQUENCE).executes(c5 -> {
            return resetSequence((CommandSourceStack) c5.getSource(), IdentifierArgument.getId(c5, "sequence"));
        }).then(Commands.argument("seed", IntegerArgument.integer()).executes(c6 -> {
            return resetSequence((CommandSourceStack) c6.getSource(), IdentifierArgument.getId(c6, "sequence"), IntegerArgument.getInteger(c6, "seed"), true, true);
        }).then(Commands.argument("includeWorldSeed", BooleanArgument.bool()).executes(c7 -> {
            return resetSequence((CommandSourceStack) c7.getSource(), IdentifierArgument.getId(c7, "sequence"), IntegerArgument.getInteger(c7, "seed"), BooleanArgument.getBool(c7, "includeWorldSeed"), true);
        }).then(Commands.argument("includeSequenceId", BooleanArgument.bool()).executes(c8 -> {
            return resetSequence((CommandSourceStack) c8.getSource(), IdentifierArgument.getId(c8, "sequence"), IntegerArgument.getInteger(c8, "seed"), BooleanArgument.getBool(c8, "includeWorldSeed"), BooleanArgument.getBool(c8, "includeSequenceId"));
        })))))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> drawRandomValueTree(final String name, final boolean announce) {
        return Commands.literal(name).then(Commands.argument("range", RangeArgument.intRange()).executes(c -> {
            return randomSample((CommandSourceStack) c.getSource(), RangeArgument.Ints.getRange(c, "range"), null, announce);
        }).then(Commands.argument("sequence", IdentifierArgument.id()).suggests(SUGGEST_RANDOM_SEQUENCE).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c2 -> {
            return randomSample((CommandSourceStack) c2.getSource(), RangeArgument.Ints.getRange(c2, "range"), IdentifierArgument.getId(c2, "sequence"), announce);
        })));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static CompletableFuture<Suggestions> suggestRandomSequence(final MinecraftServer server, final SuggestionsBuilder builder) {
        List<String> result = new ArrayList<>();
        server.getRandomSequences().forAllSequences(key, randomSequence -> {
            result.add(key.toString());
        });
        return SuggestionContext.suggest(result, builder);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int randomSample(final CommandSourceStack source, final MinMaxBounds.Ints range, final Identifier sequence, final boolean announce) throws CommandSyntaxException {
        RandomSource random;
        if (sequence != null) {
            random = source.getServer().getRandomSequence(sequence);
        } else {
            random = source.getLevel().getRandom();
        }
        int min = range.min().orElse(Integer.valueOf((int) ChunkSkyLightSources.NEGATIVE_INFINITY)).intValue();
        int max = range.max().orElse(Integer.MAX_VALUE).intValue();
        long span = max - min;
        if (span == 0) {
            throw ERROR_RANGE_TOO_SMALL.create();
        }
        if (span >= 2147483647L) {
            throw ERROR_RANGE_TOO_LARGE.create();
        }
        int value = Mth.randomBetweenInclusive(random, min, max);
        if (announce) {
            source.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("commands.random.roll", source.getDisplayName(), Integer.valueOf(value), Integer.valueOf(min), Integer.valueOf(max)), false);
        } else {
            source.sendSuccess(() -> {
                return Component.translatable("commands.random.sample.success", Integer.valueOf(value));
            }, false);
        }
        return value;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetSequence(final CommandSourceStack source, final Identifier sequence) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        source.getServer().getRandomSequences().reset(sequence, level.getSeed());
        source.sendSuccess(() -> {
            return Component.translatable("commands.random.reset.success", Component.translationArg(sequence));
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetSequence(final CommandSourceStack source, final Identifier sequence, final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        source.getServer().getRandomSequences().reset(sequence, level.getSeed(), salt, includeWorldSeed, includeSequenceId);
        source.sendSuccess(() -> {
            return Component.translatable("commands.random.reset.success", Component.translationArg(sequence));
        }, false);
        return 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetAllSequences(final CommandSourceStack source) {
        int count = source.getServer().getRandomSequences().clear();
        source.sendSuccess(() -> {
            return Component.translatable("commands.random.reset.all.success", Integer.valueOf(count));
        }, false);
        return count;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int resetAllSequencesAndSetNewDefaults(final CommandSourceStack source, final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        RandomSequences randomSequences = source.getServer().getRandomSequences();
        randomSequences.setSeedDefaults(salt, includeWorldSeed, includeSequenceId);
        int count = randomSequences.clear();
        source.sendSuccess(() -> {
            return Component.translatable("commands.random.reset.all.success", Integer.valueOf(count));
        }, false);
        return count;
    }
}
