package net.minecraft.util.parsing.packrat;

import java.util.Optional;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/ParseState.class */
public interface ParseState<S> {
    Scope scope();

    ErrorCollector errorCollector();

    <T> T parse(NamedRule<S, T> rule);

    S input();

    int mark();

    void restore(int mark);

    Control acquireControl();

    void releaseControl();

    ParseState<S> silent();

    default <T> Optional<T> parseTopRule(final NamedRule<S, T> rule) {
        Object parse = parse(rule);
        if (parse != null) {
            errorCollector().finish(mark());
        }
        if (!scope().hasOnlySingleFrame()) {
            throw new IllegalStateException("Malformed scope: " + String.valueOf(scope()));
        }
        return Optional.ofNullable(parse);
    }
}
