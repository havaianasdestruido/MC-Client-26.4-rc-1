package net.minecraft.commands.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;

/* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestPostEffects.class */
public class SuggestPostEffects implements SerializableCustomSuggestion {
    private static final SuggestPostEffects INSTANCE = new SuggestPostEffects();
    public static final SerializableCustomSuggestion.Type<SuggestPostEffects> TYPE = SerializableCustomSuggestion.singletonType(INSTANCE);

    @Override // net.minecraft.commands.suggestions.SerializableCustomSuggestion
    public SerializableCustomSuggestion.Type<SuggestPostEffects> type() {
        return TYPE;
    }

    public static SuggestionProvider<CommandSourceStack> suggestPostEffects() {
        return INSTANCE.toBrigadier();
    }

    @Override // net.minecraft.commands.suggestions.CustomSuggestion
    public CompletableFuture<Suggestions> generate(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        return SuggestionContext.suggestResource(((SuggestionContext) context.getSource()).availablePostEffects(), builder);
    }
}
