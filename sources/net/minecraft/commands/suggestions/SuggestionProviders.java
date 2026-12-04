package net.minecraft.commands.suggestions;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;

/* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestionProviders.class */
public class SuggestionProviders {
    public static SuggestionProvider<CommandSourceStack> serverOnly(final ServerOnlyCustomSuggestion provider) {
        return provider.toBrigadier();
    }
}
