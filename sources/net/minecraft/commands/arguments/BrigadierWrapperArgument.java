package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/BrigadierWrapperArgument.class */
public abstract class BrigadierWrapperArgument<T, A extends ArgumentType<T>> implements SerializableArgument.ContextFree<T> {
    private final A original;

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public abstract SerializableArgument.Type<? extends BrigadierWrapperArgument<T, A>> type();

    /* JADX INFO: Access modifiers changed from: protected */
    public BrigadierWrapperArgument(final A original) {
        this.original = original;
    }

    protected A original() {
        return this.original;
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public T parse(final StringReader reader) throws CommandSyntaxException {
        return (T) this.original.parse(reader);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return this.original.listSuggestions(context, builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return this.original.getExamples();
    }

    public boolean equals(final Object o) {
        if (o instanceof BrigadierWrapperArgument) {
            BrigadierWrapperArgument<?, ?> that = (BrigadierWrapperArgument) o;
            if (Objects.equals(this.original, that.original)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.original.hashCode();
    }
}
