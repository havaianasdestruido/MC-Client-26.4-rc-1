package net.minecraft.commands.functions;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.resources.Identifier;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/commands/functions/CommandParser.class */
public interface CommandParser<Runtime> extends AutoCloseable {

    /* loaded from: client (1).jar:net/minecraft/commands/functions/CommandParser$Provider.class */
    public interface Provider<Runtime> {
        CommandParser<Runtime> create(Identifier functionId);
    }

    ContextChain<Runtime> parse(StringReader input) throws CommandSyntaxException;

    @Override // java.lang.AutoCloseable
    default void close() {
    }
}
