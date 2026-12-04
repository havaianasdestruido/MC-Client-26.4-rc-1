package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.resources.Identifier;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.NamedRule;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.parsing.packrat.Suggestion;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/ResourceLookupRule.class */
public abstract class ResourceLookupRule<S extends CommandParserState, V> implements Rule<S, V> {
    private final NamedRule<S, Identifier> idParser;
    private final DelayedException<CommandSyntaxException> error = DelayedException.create(Identifier.ERROR_INVALID);

    protected abstract V validateElement(S context, Identifier id) throws Exception;

    protected abstract Suggestion suggestion(S context);

    /* JADX INFO: Access modifiers changed from: protected */
    public ResourceLookupRule(final NamedRule<S, Identifier> idParser) {
        this.idParser = idParser;
    }

    @Override // net.minecraft.util.parsing.packrat.Rule
    public V parse(final ParseState<S> state) {
        S context = state.input();
        StringReader reader = context.reader();
        reader.skipWhitespace();
        int mark = state.mark();
        Identifier id = (Identifier) state.parse((NamedRule<S, Identifier>) this.idParser);
        if (id != null) {
            try {
                return validateElement(context, id);
            } catch (Exception e) {
                state.errorCollector().store(mark, suggestion(context), e);
                return null;
            }
        }
        state.errorCollector().store(mark, suggestion(context), this.error);
        return null;
    }
}
