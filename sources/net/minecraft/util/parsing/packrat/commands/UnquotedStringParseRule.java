package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/UnquotedStringParseRule.class */
public class UnquotedStringParseRule<S extends CommandParserState> implements Rule<S, String> {
    private final int minSize;
    private final DelayedException<CommandSyntaxException> error;

    public UnquotedStringParseRule(final int minSize, final DelayedException<CommandSyntaxException> error) {
        this.minSize = minSize;
        this.error = error;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.util.parsing.packrat.Rule
    public String parse(final ParseState<S> state) {
        StringReader reader = state.input().reader();
        reader.skipWhitespace();
        int cursor = state.mark();
        String value = reader.readUnquotedString();
        if (value.length() < this.minSize) {
            state.errorCollector().store(cursor, this.error);
            return null;
        }
        return value;
    }
}
