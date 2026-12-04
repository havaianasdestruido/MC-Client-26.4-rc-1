package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.TeamColor;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/TeamColorArgument.class */
public class TeamColorArgument implements SerializableArgument.ContextFree<TeamColor> {
    public static final TeamColorArgument INSTANCE = new TeamColorArgument();
    public static final SerializableArgument.Type<TeamColorArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("red", "green");
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("argument.color.invalid", value);
    });

    private TeamColorArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<TeamColorArgument> type() {
        return TYPE;
    }

    public static ArgumentType<TeamColor> teamColor() {
        return INSTANCE.toBrigadier();
    }

    public static TeamColor getTeamColor(final CommandContext<?> context, final String name) {
        return (TeamColor) context.getArgument(name, TeamColor.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public TeamColor parse(final StringReader reader) throws CommandSyntaxException {
        String id = reader.readUnquotedString();
        TeamColor result = TeamColor.byName(id);
        if (result == null) {
            throw ERROR_INVALID_VALUE.createWithContext(reader, id);
        }
        return result;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest((Stream<String>) TeamColor.VALUES.stream().map((v0) -> {
            return v0.getSerializedName();
        }), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
