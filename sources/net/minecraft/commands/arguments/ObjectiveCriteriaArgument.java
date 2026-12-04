package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/ObjectiveCriteriaArgument.class */
public class ObjectiveCriteriaArgument implements SerializableArgument.ContextFree<ObjectiveCriteria> {
    public static final ObjectiveCriteriaArgument INSTANCE = new ObjectiveCriteriaArgument();
    public static final SerializableArgument.Type<ObjectiveCriteriaArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("dummy", "teamkill.red", "minecraft.mined:minecraft.dirt");
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("argument.criteria.invalid", value);
    });

    private ObjectiveCriteriaArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<ObjectiveCriteriaArgument> type() {
        return TYPE;
    }

    public static ArgumentType<ObjectiveCriteria> criteria() {
        return INSTANCE.toBrigadier();
    }

    public static ObjectiveCriteria getCriteria(final CommandContext<?> context, final String name) {
        return (ObjectiveCriteria) context.getArgument(name, ObjectiveCriteria.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public ObjectiveCriteria parse(final StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        String id = reader.getString().substring(start, reader.getCursor());
        return ObjectiveCriteria.byName(id).orElseThrow(() -> {
            reader.setCursor(start);
            return ERROR_INVALID_VALUE.createWithContext(reader, id);
        });
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        List<String> ids = new ArrayList<>(ObjectiveCriteria.getCustomCriteriaNames());
        for (StatType<?> type : BuiltInRegistries.STAT_TYPE) {
            for (Object value : type.getRegistry()) {
                String name = getName(type, value);
                ids.add(name);
            }
        }
        return SuggestionContext.suggest(ids, builder);
    }

    public <T> String getName(final StatType<T> type, final Object value) {
        return Stat.buildName(type, value);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
