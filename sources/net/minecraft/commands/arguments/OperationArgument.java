package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.ScoreAccess;

/* loaded from: client (1).jar:net/minecraft/commands/arguments/OperationArgument.class */
public class OperationArgument implements SerializableArgument.ContextFree<Operation> {
    public static final OperationArgument INSTANCE = new OperationArgument();
    public static final SerializableArgument.Type<OperationArgument> TYPE = SerializableArgument.singletonType(INSTANCE);
    private static final List<String> VALUES = List.of("=", "+=", "-=", "*=", "/=", "%=", "<", ">", "><");
    private static final SimpleCommandExceptionType ERROR_INVALID_OPERATION = new SimpleCommandExceptionType(Component.translatable("arguments.operation.invalid"));
    private static final SimpleCommandExceptionType ERROR_DIVIDE_BY_ZERO = new SimpleCommandExceptionType(Component.translatable("arguments.operation.div0"));

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/OperationArgument$Operation.class */
    public interface Operation {
        void apply(ScoreAccess a, ScoreAccess b) throws CommandSyntaxException;
    }

    private OperationArgument() {
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree, net.minecraft.commands.arguments.SerializableArgument
    public SerializableArgument.Type<OperationArgument> type() {
        return TYPE;
    }

    public static ArgumentType<Operation> operation() {
        return INSTANCE.toBrigadier();
    }

    public static Operation getOperation(final CommandContext<?> context, final String name) {
        return (Operation) context.getArgument(name, Operation.class);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.commands.arguments.SerializableArgument.ContextFree
    public Operation parse(final StringReader reader) throws CommandSyntaxException {
        if (reader.canRead()) {
            int start = reader.getCursor();
            while (reader.canRead() && reader.peek() != ' ') {
                reader.skip();
            }
            return getOperation(reader.getString().substring(start, reader.getCursor()));
        }
        throw ERROR_INVALID_OPERATION.createWithContext(reader);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(VALUES, builder);
    }

    @Override // net.minecraft.commands.arguments.SerializableArgument
    public Collection<String> getExamples() {
        return VALUES;
    }

    private static Operation getOperation(final String op) throws CommandSyntaxException {
        if (op.equals("><")) {
            return a, b -> {
                int swap = a.get();
                a.set(b.get());
                b.set(swap);
            };
        }
        return getSimpleOperation(op);
    }

    private static SimpleOperation getSimpleOperation(final String op) throws CommandSyntaxException {
        boolean z = true;
        switch (op.hashCode()) {
            case 60:
                if (op.equals("<")) {
                    z = true;
                    break;
                }
                break;
            case 61:
                if (op.equals("=")) {
                    z = false;
                    break;
                }
                break;
            case 62:
                if (op.equals(">")) {
                    z = true;
                    break;
                }
                break;
            case 1208:
                if (op.equals("%=")) {
                    z = true;
                    break;
                }
                break;
            case 1363:
                if (op.equals("*=")) {
                    z = true;
                    break;
                }
                break;
            case 1394:
                if (op.equals("+=")) {
                    z = true;
                    break;
                }
                break;
            case 1456:
                if (op.equals("-=")) {
                    z = true;
                    break;
                }
                break;
            case 1518:
                if (op.equals("/=")) {
                    z = true;
                    break;
                }
                break;
        }
        switch (z) {
            case false:
                return a, b -> {
                    return b;
                };
            case true:
                return Integer::sum;
            case true:
                return a2, b2 -> {
                    return a2 - b2;
                };
            case true:
                return a3, b3 -> {
                    return a3 * b3;
                };
            case true:
                return a4, b4 -> {
                    if (b4 == 0) {
                        throw ERROR_DIVIDE_BY_ZERO.create();
                    }
                    return Mth.floorDiv(a4, b4);
                };
            case true:
                return a5, b5 -> {
                    if (b5 == 0) {
                        throw ERROR_DIVIDE_BY_ZERO.create();
                    }
                    return Mth.positiveModulo(a5, b5);
                };
            case true:
                return Math::min;
            case true:
                return Math::max;
            default:
                throw ERROR_INVALID_OPERATION.create();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/commands/arguments/OperationArgument$SimpleOperation.class */
    public interface SimpleOperation extends Operation {
        int apply(int a, int b) throws CommandSyntaxException;

        @Override // net.minecraft.commands.arguments.OperationArgument.Operation
        default void apply(final ScoreAccess a, final ScoreAccess b) throws CommandSyntaxException {
            a.set(apply(a.get(), b.get()));
        }
    }
}
