package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/SlotsArgument.class */
public class SlotsArgument implements SerializableArgument.ContextFree<SlotRange> {
    public static final SlotsArgument INSTANCE = new SlotsArgument();
    public static final SerializableArgument.Type<SlotsArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    static final Collection<String> EXAMPLES = List.of("container.*", "container.5", "weapon");

    private SlotsArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<SlotsArgument> type() {
        return TYPE;
    }

    public static ArgumentType<SlotRange> slots() {
        return INSTANCE.toBrigadier();
    }

    public static SlotRange getSlots(final CommandContext<?> context, final String name) {
        return (SlotRange) context.getArgument(name, SlotRange.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public SlotRange parse(final StringReader reader) throws CommandSyntaxException {
        return SlotRanges.read(reader);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(SlotRanges.allNames(), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
