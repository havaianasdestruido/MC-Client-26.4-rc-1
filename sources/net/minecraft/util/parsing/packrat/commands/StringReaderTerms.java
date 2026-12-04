package net.minecraft.util.parsing.packrat.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.chars.CharList;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.parsing.packrat.Control;
import net.minecraft.util.parsing.packrat.DelayedException;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.util.parsing.packrat.Suggestion;
import net.minecraft.util.parsing.packrat.Term;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/StringReaderTerms.class */
public interface StringReaderTerms {
    static <S extends CommandParserState> Term<S> word(final String value) {
        return new TerminalWord(value);
    }

    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/StringReaderTerms$TerminalWord.class */
    public static final class TerminalWord<S extends CommandParserState> implements Term<S> {
        private final String value;
        private final DelayedException<CommandSyntaxException> error;
        private final Suggestion suggestion;

        public TerminalWord(final String value) {
            this.value = value;
            this.error = DelayedException.create(CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect(), value);
            this.suggestion = new Suggestion.Literals(Set.of(value));
        }

        @Override // net.minecraft.util.parsing.packrat.Term
        public boolean parse(final ParseState<S> state, final Scope scope, final Control control) {
            StringReader reader = state.input().reader();
            reader.skipWhitespace();
            int cursor = state.mark();
            String value = reader.readUnquotedString();
            if (!value.equals(this.value)) {
                state.errorCollector().store(cursor, this.suggestion, this.error);
                return false;
            }
            return true;
        }

        public String toString() {
            return "terminal[" + this.value + "]";
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/commands/StringReaderTerms$TerminalCharacters.class */
    public static abstract class TerminalCharacters<S extends CommandParserState> implements Term<S> {
        private final DelayedException<CommandSyntaxException> error;
        private final Suggestion suggestion;

        protected abstract boolean isAccepted(char value);

        public TerminalCharacters(final CharList values) {
            String joinedValues = (String) values.intStream().mapToObj(Character::toString).collect(Collectors.joining("|"));
            this.error = DelayedException.create(CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect(), joinedValues);
            this.suggestion = new Suggestion.Literals((Set) values.intStream().mapToObj(Character::toString).collect(Collectors.toSet()));
        }

        @Override // net.minecraft.util.parsing.packrat.Term
        public boolean parse(final ParseState<S> state, final Scope scope, final Control control) {
            StringReader reader = state.input().reader();
            reader.skipWhitespace();
            int cursor = state.mark();
            if (!reader.canRead() || !isAccepted(reader.read())) {
                state.errorCollector().store(cursor, this.suggestion, this.error);
                return false;
            }
            return true;
        }
    }

    static <S extends CommandParserState> Term<S> character(final char value) {
        return new TerminalCharacters<S>(CharList.of(value)) { // from class: net.minecraft.util.parsing.packrat.commands.StringReaderTerms.1
            @Override // net.minecraft.util.parsing.packrat.commands.StringReaderTerms.TerminalCharacters
            protected boolean isAccepted(final char v) {
                return value == v;
            }
        };
    }

    static <S extends CommandParserState> Term<S> characters(final char v1, final char v2) {
        return new TerminalCharacters<S>(CharList.of(v1, v2)) { // from class: net.minecraft.util.parsing.packrat.commands.StringReaderTerms.2
            @Override // net.minecraft.util.parsing.packrat.commands.StringReaderTerms.TerminalCharacters
            protected boolean isAccepted(final char v) {
                return v == v1 || v == v2;
            }
        };
    }

    static StringReader createReader(final String contents, final int cursor) {
        StringReader reader = new StringReader(contents);
        reader.setCursor(cursor);
        return reader;
    }
}
