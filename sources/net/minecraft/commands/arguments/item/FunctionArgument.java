package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/item/FunctionArgument.class */
public class FunctionArgument implements SerializableArgument.ContextFree<Result> {
    public static final FunctionArgument INSTANCE = new FunctionArgument();
    public static final SerializableArgument.Type<FunctionArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final Collection<String> EXAMPLES = List.of("foo", "foo:bar", "#foo");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(tag -> {
        return Component.translatableEscape("arguments.function.tag.unknown", tag);
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_FUNCTION = new DynamicCommandExceptionType(value -> {
        return Component.translatableEscape("arguments.function.unknown", value);
    });

    /* loaded from: client (1).jar:net/minecraft/commands/arguments/item/FunctionArgument$Result.class */
    public interface Result {
        Collection<CommandFunction<CommandSourceStack>> create(CommandSourceStack context) throws CommandSyntaxException;

        Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(CommandSourceStack context) throws CommandSyntaxException;

        Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(CommandSourceStack context) throws CommandSyntaxException;
    }

    private FunctionArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<FunctionArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Result> functions() {
        return INSTANCE.toBrigadier();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Result parse(final StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '#') {
            reader.skip();
            final Identifier id = Identifier.read(reader);
            return new Result(this) { // from class: net.minecraft.commands.arguments.item.FunctionArgument.1
                {
                    Objects.requireNonNull(this);
                }

                @Override // net.minecraft.commands.arguments.item.FunctionArgument.Result
                public Collection<CommandFunction<CommandSourceStack>> create(final CommandSourceStack source) throws CommandSyntaxException {
                    return FunctionArgument.getFunctionTag(source, id);
                }

                @Override // net.minecraft.commands.arguments.item.FunctionArgument.Result
                public Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(final CommandSourceStack context) throws CommandSyntaxException {
                    return Pair.of(id, Either.right(FunctionArgument.getFunctionTag(context, id)));
                }

                @Override // net.minecraft.commands.arguments.item.FunctionArgument.Result
                public Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(final CommandSourceStack context) throws CommandSyntaxException {
                    return Pair.of(id, FunctionArgument.getFunctionTag(context, id));
                }
            };
        }
        final Identifier id2 = Identifier.read(reader);
        return new Result(this) { // from class: net.minecraft.commands.arguments.item.FunctionArgument.2
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.commands.arguments.item.FunctionArgument.Result
            public Collection<CommandFunction<CommandSourceStack>> create(final CommandSourceStack context) throws CommandSyntaxException {
                return Collections.singleton(FunctionArgument.getFunction(context, id2));
            }

            @Override // net.minecraft.commands.arguments.item.FunctionArgument.Result
            public Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> unwrap(final CommandSourceStack context) throws CommandSyntaxException {
                return Pair.of(id2, Either.left(FunctionArgument.getFunction(context, id2)));
            }

            @Override // net.minecraft.commands.arguments.item.FunctionArgument.Result
            public Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> unwrapToCollection(final CommandSourceStack context) throws CommandSyntaxException {
                return Pair.of(id2, Collections.singleton(FunctionArgument.getFunction(context, id2)));
            }
        };
    }

    private static CommandFunction<CommandSourceStack> getFunction(final CommandSourceStack context, final Identifier id) throws CommandSyntaxException {
        return context.getServer().getFunctions().get(id).orElseThrow(() -> {
            return ERROR_UNKNOWN_FUNCTION.create(id.toString());
        });
    }

    private static Collection<CommandFunction<CommandSourceStack>> getFunctionTag(final CommandSourceStack context, final Identifier id) throws CommandSyntaxException {
        return context.getServer().getFunctions().getTag(id).orElseThrow(() -> {
            return ERROR_UNKNOWN_TAG.create(id.toString());
        });
    }

    public static Result getRawFunction(final CommandContext<?> context, final String name) {
        return (Result) context.getArgument(name, Result.class);
    }

    public static Collection<CommandFunction<CommandSourceStack>> getFunctions(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getRawFunction(context, name).create((CommandSourceStack) context.getSource());
    }

    public static Pair<Identifier, Either<CommandFunction<CommandSourceStack>, Collection<CommandFunction<CommandSourceStack>>>> getFunctionOrTag(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getRawFunction(context, name).unwrap((CommandSourceStack) context.getSource());
    }

    public static Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> getFunctionCollection(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getRawFunction(context, name).unwrapToCollection((CommandSourceStack) context.getSource());
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
