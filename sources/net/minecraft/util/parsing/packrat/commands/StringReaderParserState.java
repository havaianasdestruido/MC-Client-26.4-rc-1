package net.minecraft.util.parsing.packrat.commands;

import net.minecraft.util.parsing.packrat.CachedParseState;
import net.minecraft.util.parsing.packrat.ErrorCollector;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/StringReaderParserState.class */
public class StringReaderParserState<S extends CommandParserState> extends CachedParseState<S> {
    private final S input;

    public StringReaderParserState(final ErrorCollector errorCollector, final S input) {
        super(errorCollector);
        this.input = input;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public S input() {
        return this.input;
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public int mark() {
        return this.input.reader().getCursor();
    }

    @Override // net.minecraft.util.parsing.packrat.ParseState
    public void restore(final int mark) {
        this.input.reader().setCursor(mark);
    }
}
