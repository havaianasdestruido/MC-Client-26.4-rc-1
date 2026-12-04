package net.minecraft.commands.suggestions;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/* loaded from: client (1).jar:net/minecraft/commands/suggestions/SuggestSummonableEntities.class */
public class SuggestSummonableEntities implements SerializableCustomSuggestion {
    private static final SuggestSummonableEntities INSTANCE = new SuggestSummonableEntities();
    public static final SerializableCustomSuggestion.Type<SuggestSummonableEntities> TYPE = SerializableCustomSuggestion.singletonType(INSTANCE);

    @Override // net.minecraft.commands.suggestions.SerializableCustomSuggestion
    public SerializableCustomSuggestion.Type<SuggestSummonableEntities> type() {
        return TYPE;
    }

    public static SuggestionProvider<CommandSourceStack> suggestSummonableEntities() {
        return INSTANCE.toBrigadier();
    }

    @Override // net.minecraft.commands.suggestions.CustomSuggestion
    public CompletableFuture<Suggestions> generate(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) throws CommandSyntaxException {
        return SuggestionContext.suggestResource(BuiltInRegistries.ENTITY_TYPE.stream().filter(entityType -> {
            return entityType.isEnabled(((SuggestionContext) context.getSource()).enabledFeatures()) && entityType.canSummon();
        }), builder, EntityType::getKey, (v0) -> {
            return v0.getDescription();
        });
    }
}
