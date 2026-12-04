package net.minecraft.commands.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.MinecraftServer;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/commands/suggestions/ServerOnlyCustomSuggestion.class */
public interface ServerOnlyCustomSuggestion extends CustomSuggestion {
    CompletableFuture<Suggestions> generate(MinecraftServer server, CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException;

    @Override // net.minecraft.commands.suggestions.CustomSuggestion
    default CompletableFuture<Suggestions> generate(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        MinecraftServer server = (MinecraftServer) Objects.requireNonNull(((SuggestionContext) context.getSource()).server(), "This class can only run in server suggestion context");
        return generate(server, context, builder);
    }

    @Override // net.minecraft.commands.suggestions.CustomSuggestion
    default SerializableCustomSuggestion serializable() {
        return AskServer.INSTANCE;
    }
}
