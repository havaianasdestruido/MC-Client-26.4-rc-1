package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.resources.Identifier;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/IdentifierParseRule.class */
public class IdentifierParseRule implements Rule<CommandParserState, Identifier> {
    public static final Rule<CommandParserState, Identifier> INSTANCE = new IdentifierParseRule();

    public static <S extends CommandParserState> Rule<S, Identifier> instance() {
        return (Rule<S, Identifier>) INSTANCE;
    }

    private IdentifierParseRule() {
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.util.parsing.packrat.Rule
    public Identifier parse(final ParseState<CommandParserState> state) {
        StringReader reader = state.input().reader();
        reader.skipWhitespace();
        try {
            return Identifier.readNonEmpty(reader);
        } catch (CommandSyntaxException e) {
            return null;
        }
    }
}
