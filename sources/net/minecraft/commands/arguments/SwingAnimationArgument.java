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
import net.minecraft.world.item.SwingAnimationType;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/SwingAnimationArgument.class */
public class SwingAnimationArgument implements SerializableArgument.ContextFree<SwingAnimationType> {
    public static final SwingAnimationArgument INSTANCE = new SwingAnimationArgument();
    public static final SerializableArgument.Type<SwingAnimationArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = (Collection) Stream.of((Object[]) new SwingAnimationType[]{SwingAnimationType.WHACK, SwingAnimationType.STAB}).map((v0) -> {
        return v0.getSerializedName();
    }).collect(Collectors.toList());
    private static final SwingAnimationType[] VALUES = SwingAnimationType.values();
    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("argument.swing_animation.invalid", value);
    });

    private SwingAnimationArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<SwingAnimationArgument> type() {
        return TYPE;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public SwingAnimationType parse(final StringReader reader) throws CommandSyntaxException {
        String swingAnimationString = reader.readUnquotedString();
        SwingAnimationType swingAnimation = SwingAnimationType.byName(swingAnimationString, null);
        if (swingAnimation == null) {
            throw ERROR_INVALID.createWithContext(reader, swingAnimationString);
        }
        return swingAnimation;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Arrays.stream(VALUES).map((v0) -> {
            return v0.getSerializedName();
        }), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static ArgumentType<SwingAnimationType> swingAnimationType() {
        return INSTANCE.toBrigadier();
    }

    public static SwingAnimationType getSwingAnimationType(final CommandContext<?> context, final String name) {
        return (SwingAnimationType) context.getArgument(name, SwingAnimationType.class);
    }
}
