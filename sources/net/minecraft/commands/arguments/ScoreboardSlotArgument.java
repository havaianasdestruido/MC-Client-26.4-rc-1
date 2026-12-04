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
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/ScoreboardSlotArgument.class */
public class ScoreboardSlotArgument implements SerializableArgument.ContextFree<DisplaySlot> {
    public static final ScoreboardSlotArgument INSTANCE = new ScoreboardSlotArgument();
    public static final SerializableArgument.Type<ScoreboardSlotArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("sidebar", "sidebar.team.red");
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("argument.scoreboardDisplaySlot.invalid", value);
    });

    private ScoreboardSlotArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<ScoreboardSlotArgument> type() {
        return TYPE;
    }

    public static ArgumentType<DisplaySlot> displaySlot() {
        return INSTANCE.toBrigadier();
    }

    public static DisplaySlot getDisplaySlot(final CommandContext<?> context, final String name) {
        return (DisplaySlot) context.getArgument(name, DisplaySlot.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public DisplaySlot parse(final StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        DisplaySlot result = (DisplaySlot) DisplaySlot.CODEC.byName(name);
        if (result == null) {
            throw ERROR_INVALID_VALUE.createWithContext(reader, name);
        }
        return result;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Arrays.stream(DisplaySlot.values()).map((v0) -> {
            return v0.getSerializedName();
        }), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
