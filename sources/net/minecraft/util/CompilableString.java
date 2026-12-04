package net.minecraft.util;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/util/CompilableString.class */
public class CompilableString<T> {
    private final String source;
    private final T compiled;

    private CompilableString(final String source, final T compiled) {
        this.source = source;
        this.compiled = compiled;
    }

    public static <T> Codec<CompilableString<T>> codec(final Function<String, DataResult<T>> compiler) {
        return Codec.STRING.comapFlatMap(s -> {
            return ((DataResult) compiler.apply(s)).map(compiled -> {
                return new CompilableString(s, compiled);
            });
        }, (v0) -> {
            return v0.source();
        });
    }

    public String source() {
        return this.source;
    }

    public T compiled() {
        return this.compiled;
    }

    public boolean equals(final Object o) {
        if (o instanceof CompilableString) {
            CompilableString<?> that = (CompilableString) o;
            if (Objects.equals(this.source, that.source)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.source.hashCode();
    }

    public String toString() {
        return this.source;
    }

    /* loaded from: client (1).jar:net/minecraft/util/CompilableString$CommandParserHelper.class */
    public static abstract class CommandParserHelper<T> implements Function<String, DataResult<T>> {
        private static final DynamicCommandExceptionType TRAILING_DATA = new DynamicCommandExceptionType(commandAndRemainder -> {
            return Component.translatableEscape("command.trailing_data", commandAndRemainder);
        });

        protected abstract T parse(StringReader reader) throws CommandSyntaxException;

        protected abstract String errorMessage(String original, CommandSyntaxException exception);

        @Override // java.util.function.Function
        public final DataResult<T> apply(final String contents) {
            StringReader reader = new StringReader(contents);
            try {
                T result = parse(reader);
                if (reader.canRead()) {
                    String parsed = reader.getString().substring(0, reader.getCursor());
                    String leftovers = reader.getString().substring(reader.getCursor());
                    throw TRAILING_DATA.create(parsed + "[" + leftovers + "]");
                }
                return DataResult.success(result);
            } catch (CommandSyntaxException ex) {
                return DataResult.error(() -> {
                    return errorMessage(contents, ex);
                });
            }
        }
    }
}
