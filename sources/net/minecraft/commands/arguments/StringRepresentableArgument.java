package net.minecraft.commands.arguments;

import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.lang.Enum;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/StringRepresentableArgument.class */
public abstract class StringRepresentableArgument<T extends Enum<T> & StringRepresentable> implements SerializableArgument.ContextFree<T> {
    private static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("argument.enum.invalid", value);
    });
    private final Codec<T> codec;
    private final Supplier<T[]> values;

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public abstract SerializableArgument.Type<? extends StringRepresentableArgument<T>> type();

    /* JADX INFO: Access modifiers changed from: protected */
    public StringRepresentableArgument(final Codec<T> codec, final Supplier<T[]> values) {
        this.codec = codec;
        this.values = values;
    }

    /* JADX WARN: Incorrect return type in method signature: (Lcom/mojang/brigadier/StringReader;)TT; */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Enum parse(final StringReader reader) throws CommandSyntaxException {
        String id = reader.readUnquotedString();
        return (Enum) this.codec.parse(JsonOps.INSTANCE, new JsonPrimitive(id)).result().orElseThrow(() -> {
            return ERROR_INVALID_VALUE.createWithContext(reader, id);
        });
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest((Iterable) Arrays.stream((Enum[]) this.values.get()).map(rec$ -> {
            return ((StringRepresentable) rec$).getSerializedName();
        }).map(this::convertId).collect(Collectors.toList()), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return (Collection) Arrays.stream((Enum[]) this.values.get()).map(rec$ -> {
            return ((StringRepresentable) rec$).getSerializedName();
        }).map(this::convertId).limit(2L).collect(Collectors.toList());
    }

    protected String convertId(final String id) {
        return id;
    }
}
