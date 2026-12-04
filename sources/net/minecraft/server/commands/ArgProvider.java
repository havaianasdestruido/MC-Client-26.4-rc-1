package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/* loaded from: client (1).jar:net/minecraft/server/commands/ArgProvider.class */
public interface ArgProvider<T> {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/server/commands/ArgProvider$Factory.class */
    public interface Factory<T> {
        ArgProvider<T> create(String arg);
    }

    T access(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;

    ArgumentBuilder<CommandSourceStack, ?> wrap(ArgumentBuilder<CommandSourceStack, ?> parent, Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function);

    static <T> ArgProvider<T> create(final String key, final Supplier<ArgumentBuilder<CommandSourceStack, ?>> child, final InCommandFunction<CommandContext<CommandSourceStack>, T> access) {
        return new ArgProvider<T>() { // from class: net.minecraft.server.commands.ArgProvider.1
            @Override // net.minecraft.server.commands.ArgProvider
            public T access(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                return (T) InCommandFunction.this.apply(context);
            }

            @Override // net.minecraft.server.commands.ArgProvider
            public ArgumentBuilder<CommandSourceStack, ?> wrap(final ArgumentBuilder<CommandSourceStack, ?> parent, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> function) {
                return parent.then(Commands.literal(key).then(function.apply((ArgumentBuilder) child.get())));
            }
        };
    }

    static <T> List<ArgProvider<T>> buildList(final String argName, final List<Factory<T>> factories) {
        ImmutableList.Builder<ArgProvider<T>> result = ImmutableList.builderWithExpectedSize(factories.size());
        for (Factory<T> factory : factories) {
            result.add(factory.create(argName));
        }
        return result.build();
    }
}
