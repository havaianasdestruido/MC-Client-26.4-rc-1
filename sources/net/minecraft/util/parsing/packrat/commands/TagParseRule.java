package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/TagParseRule.class */
public class TagParseRule<S extends CommandParserState, T> implements Rule<S, Dynamic<?>> {
    private final TagParser<T> parser;

    public TagParseRule(final DynamicOps<T> ops) {
        this.parser = TagParser.create(ops);
    }

    @Override // net.minecraft.util.parsing.packrat.Rule
    /* renamed from: parse */
    public Dynamic<?> parse2(final ParseState<S> state) {
        StringReader reader = state.input().reader();
        reader.skipWhitespace();
        int mark = state.mark();
        try {
            return new Dynamic<>(this.parser.getOps(), this.parser.parseAsArgument(reader));
        } catch (Exception e) {
            state.errorCollector().store(mark, e);
            return null;
        }
    }
}
