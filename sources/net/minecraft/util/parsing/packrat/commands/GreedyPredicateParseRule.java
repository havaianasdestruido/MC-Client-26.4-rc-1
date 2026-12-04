package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/GreedyPredicateParseRule.class */
public abstract class GreedyPredicateParseRule<S extends CommandParserState> implements Rule<S, String> {
    private final int minSize;
    private final int maxSize;
    private final DelayedException<CommandSyntaxException> error;

    protected abstract boolean isAccepted(char c);

    public GreedyPredicateParseRule(final int minSize, final DelayedException<CommandSyntaxException> error) {
        this(minSize, Integer.MAX_VALUE, error);
    }

    public GreedyPredicateParseRule(final int minSize, final int maxSize, final DelayedException<CommandSyntaxException> error) {
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.error = error;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.util.parsing.packrat.Rule
    public String parse(final ParseState<S> state) {
        StringReader input = state.input().reader();
        String fullString = input.getString();
        int start = input.getCursor();
        int pos = start;
        while (pos < fullString.length() && isAccepted(fullString.charAt(pos)) && pos - start < this.maxSize) {
            pos++;
        }
        int length = pos - start;
        if (length < this.minSize) {
            state.errorCollector().store(state.mark(), this.error);
            return null;
        }
        input.setCursor(pos);
        return fullString.substring(start, pos);
    }
}
