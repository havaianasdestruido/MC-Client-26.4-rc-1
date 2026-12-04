package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/GameModeArgument.class */
public class GameModeArgument implements SerializableArgument.ContextFree<GameType> {
    public static final GameModeArgument INSTANCE = new GameModeArgument();
    public static final SerializableArgument.Type<GameModeArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = (Collection) Stream.of((Object[]) new GameType[]{GameType.SURVIVAL, GameType.CREATIVE}).map((v0) -> {
        return v0.getName();
    }).collect(Collectors.toList());
    private static final GameType[] VALUES = GameType.values();
    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("argument.gamemode.invalid", value);
    });

    private GameModeArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<GameModeArgument> type() {
        return TYPE;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public GameType parse(final StringReader reader) throws CommandSyntaxException {
        String gameTypeString = reader.readUnquotedString();
        GameType gameType = GameType.byName(gameTypeString, null);
        if (gameType == null) {
            throw ERROR_INVALID.createWithContext(reader, gameTypeString);
        }
        return gameType;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Arrays.stream(VALUES).map((v0) -> {
            return v0.getName();
        }), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static ArgumentType<GameType> gameMode() {
        return INSTANCE.toBrigadier();
    }

    public static GameType getGameMode(final CommandContext<?> context, final String name) throws CommandSyntaxException {
        return (GameType) context.getArgument(name, GameType.class);
    }
}
