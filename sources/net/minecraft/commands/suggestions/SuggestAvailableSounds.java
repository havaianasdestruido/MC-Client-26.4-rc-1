package net.minecraft.commands.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;

/* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestAvailableSounds.class */
public class SuggestAvailableSounds implements SerializableCustomSuggestion {
    private static final SuggestAvailableSounds INSTANCE = new SuggestAvailableSounds();
    public static final SerializableCustomSuggestion.Type<SuggestAvailableSounds> TYPE = SerializableCustomSuggestion.singletonType(INSTANCE);

    @Override // net.minecraft.commands.suggestions.SerializableCustomSuggestion
    public SerializableCustomSuggestion.Type<SuggestAvailableSounds> type() {
        return TYPE;
    }

    public static SuggestionProvider<CommandSourceStack> suggestAvailableSounds() {
        return INSTANCE.toBrigadier();
    }

    @Override // net.minecraft.commands.suggestions.CustomSuggestion
    public CompletableFuture<Suggestions> generate(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        return SuggestionContext.suggestResource(((SuggestionContext) context.getSource()).availableSounds(), builder);
    }
}
