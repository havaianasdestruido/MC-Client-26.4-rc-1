package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/SlotArgument.class */
public class SlotArgument implements SerializableArgument.ContextFree<Integer> {
    public static final SlotArgument INSTANCE = new SlotArgument();
    public static final SerializableArgument.Type<SlotArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("container.5", "weapon");
    private static final DynamicCommandExceptionType ERROR_ONLY_SINGLE_SLOT_ALLOWED = new DynamicCommandExceptionType(id -> {
        return Component.translatableEscape("slot.only_single_allowed", id);
    });

    private SlotArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<SlotArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Integer> slot() {
        return INSTANCE.toBrigadier();
    }

    public static int getSlot(final CommandContext<?> context, final String name) {
        return ((Integer) context.getArgument(name, Integer.class)).intValue();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Integer parse(final StringReader reader) throws CommandSyntaxException {
        SlotRange result = SlotRanges.read(reader);
        if (result.size() != 1) {
            throw ERROR_ONLY_SINGLE_SLOT_ALLOWED.createWithContext(reader, result.getSerializedName());
        }
        return Integer.valueOf(result.slots().getInt(0));
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(SlotRanges.singleSlotNames(), builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
