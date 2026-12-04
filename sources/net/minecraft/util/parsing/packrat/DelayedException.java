package net.minecraft.util.parsing.packrat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.lang.Exception;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;

/* loaded from: client (1).jar:net/minecraft/util/parsing/packrat/DelayedException.class */
public interface DelayedException<T extends Exception> {
    T create(String contents, int position);

    static DelayedException<CommandSyntaxException> create(final SimpleCommandExceptionType type) {
        return contents, position -> {
            return type.createWithContext(StringReaderTerms.createReader(contents, position));
        };
    }

    static DelayedException<CommandSyntaxException> create(final DynamicCommandExceptionType type, final String argument) {
        return contents, position -> {
            return type.createWithContext(StringReaderTerms.createReader(contents, position), argument);
        };
    }
}
