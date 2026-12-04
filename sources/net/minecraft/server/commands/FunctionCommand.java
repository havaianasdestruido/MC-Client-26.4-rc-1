package net.minecraft.server.commands;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.execution.tasks.FallthroughTask;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/server/commands/FunctionCommand.class */
public class FunctionCommand {
    private static final DynamicCommandExceptionType ERROR_ARGUMENT_NOT_COMPOUND = new DynamicCommandExceptionType(type -> {
        return Component.translatableEscape("commands.function.error.argument_not_compound", type);
    });
    private static final DynamicCommandExceptionType ERROR_NO_FUNCTIONS = new DynamicCommandExceptionType(name -> {
        return Component.translatableEscape("commands.function.scheduled.no_functions", name);
    });
    @VisibleForTesting
    public static final Dynamic2CommandExceptionType ERROR_FUNCTION_INSTANTATION_FAILURE = new Dynamic2CommandExceptionType(id, reason -> {
        return Component.translatableEscape("commands.function.instantiationFailure", id, reason);
    });
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_FUNCTION = SuggestionProviders.serverOnly(server, commandContext, builder -> {
        ServerFunctionManager manager = server.getFunctions();
        SuggestionContext.suggestResource(manager.getTagNames(), builder, Scoreboard.HIDDEN_SCORE_PREFIX);
        return SuggestionContext.suggestResource(manager.getFunctionNames(), builder);
    });
    private static final Callbacks<CommandSourceStack> FULL_CONTEXT_CALLBACKS = new Callbacks<CommandSourceStack>() { // from class: net.minecraft.server.commands.FunctionCommand.5
        @Override // net.minecraft.server.commands.FunctionCommand.Callbacks
        public void signalResult(final CommandSourceStack originalSource, final Identifier id, final int newValue) {
            originalSource.sendSuccess(() -> {
                return Component.translatable("commands.function.result", Component.translationArg(id), Integer.valueOf(newValue));
            }, true);
        }
    };

    /* loaded from: client (1).jar:net/minecraft/server/commands/FunctionCommand$Callbacks.class */
    public interface Callbacks<T> {
        void signalResult(T originalSource, Identifier functionId, int newValue);
    }

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        ArgumentBuilder<CommandSourceStack, ?> literal = Commands.literal("with");
        for (ArgProvider<DataAccessor> provider : DataCommands.SOURCE_PROVIDERS) {
            provider.wrap(literal, p -> {
                return p.executes(new FunctionCustomExecutor() { // from class: net.minecraft.server.commands.FunctionCommand.1
                    @Override // net.minecraft.server.commands.FunctionCommand.FunctionCustomExecutor
                    protected CompoundTag arguments(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                        return ((DataAccessor) ArgProvider.this.access(context)).getData();
                    }
                }).then(Commands.argument("path", NbtPathArgument.nbtPath()).executes(new FunctionCustomExecutor() { // from class: net.minecraft.server.commands.FunctionCommand.2
                    @Override // net.minecraft.server.commands.FunctionCommand.FunctionCustomExecutor
                    protected CompoundTag arguments(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
                        return FunctionCommand.getArgumentTag(NbtPathArgument.getPath(context, "path"), (DataAccessor) ArgProvider.this.access(context));
                    }
                }));
            });
        }
        dispatcher.register(Commands.literal("function").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).then(Commands.argument(JigsawBlockEntity.NAME, FunctionArgument.functions()).suggests(SUGGEST_FUNCTION).executes(new FunctionCustomExecutor() { // from class: net.minecraft.server.commands.FunctionCommand.3
            @Override // net.minecraft.server.commands.FunctionCommand.FunctionCustomExecutor
            protected CompoundTag arguments(final CommandContext<CommandSourceStack> context) {
                return null;
            }
        }).then(Commands.argument("arguments", CompoundTagArgument.compoundTag()).executes(new FunctionCustomExecutor() { // from class: net.minecraft.server.commands.FunctionCommand.4
            @Override // net.minecraft.server.commands.FunctionCommand.FunctionCustomExecutor
            protected CompoundTag arguments(final CommandContext<CommandSourceStack> context) {
                return CompoundTagArgument.getCompoundTag(context, "arguments");
            }
        })).then(literal)));
    }

    private static CompoundTag getArgumentTag(final NbtPathArgument.NbtPath path, final DataAccessor accessor) throws CommandSyntaxException {
        Tag tag = DataCommands.getSingleTag(path, accessor);
        if (tag instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag) tag;
            return compoundTag;
        }
        throw ERROR_ARGUMENT_NOT_COMPOUND.create(tag.getType().getName());
    }

    /* loaded from: client (1).jar:net/minecraft/server/commands/FunctionCommand$FunctionCustomExecutor.class */
    private static abstract class FunctionCustomExecutor extends CustomCommandExecutor.WithErrorHandling<CommandSourceStack> implements CustomCommandExecutor.CommandAdapter<CommandSourceStack> {
        protected abstract CompoundTag arguments(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException;

        private FunctionCustomExecutor() {
        }

        @Override // net.minecraft.commands.execution.CustomCommandExecutor.WithErrorHandling
        public void runGuarded(final CommandSourceStack sender, final ContextChain<CommandSourceStack> currentStep, final ChainModifiers modifiers, final ExecutionControl<CommandSourceStack> output) throws CommandSyntaxException {
            CommandContext<CommandSourceStack> currentContext = currentStep.getTopContext().copyFor(sender);
            Pair<Identifier, Collection<CommandFunction<CommandSourceStack>>> nameAndFunctions = FunctionArgument.getFunctionCollection(currentContext, JigsawBlockEntity.NAME);
            Collection<CommandFunction<CommandSourceStack>> functions = (Collection) nameAndFunctions.getSecond();
            if (functions.isEmpty()) {
                throw FunctionCommand.ERROR_NO_FUNCTIONS.create(Component.translationArg((Identifier) nameAndFunctions.getFirst()));
            }
            CompoundTag arguments = arguments(currentContext);
            CommandSourceStack commonFunctionContext = FunctionCommand.modifySenderForExecution(sender);
            if (functions.size() == 1) {
                sender.sendSuccess(() -> {
                    return Component.translatable("commands.function.scheduled.single", Component.translationArg(((CommandFunction) functions.iterator().next()).id()));
                }, true);
            } else {
                sender.sendSuccess(() -> {
                    return Component.translatable("commands.function.scheduled.multiple", ComponentUtils.formatList(functions.stream().map((v0) -> {
                        return v0.id();
                    }).toList(), Component::translationArg));
                }, true);
            }
            FunctionCommand.queueFunctions(functions, arguments, sender, commonFunctionContext, output, FunctionCommand.FULL_CONTEXT_CALLBACKS, modifiers);
        }
    }

    public static CommandSourceStack modifySenderForExecution(final CommandSourceStack sender) {
        return sender.withSuppressedOutput().withMaximumPermission(LevelBasedPermissionSet.GAMEMASTER);
    }

    public static <T extends ExecutionCommandSource<T>> void queueFunctions(final Collection<CommandFunction<T>> functions, final CompoundTag arguments, final T originalSource, final T functionSource, final ExecutionControl<T> output, final Callbacks<T> callbacks, final ChainModifiers modifiers) throws CommandSyntaxException {
        if (modifiers.isReturn()) {
            queueFunctionsAsReturn(functions, arguments, originalSource, functionSource, output, callbacks);
        } else {
            queueFunctionsNoReturn(functions, arguments, originalSource, functionSource, output, callbacks);
        }
    }

    private static <T extends ExecutionCommandSource<T>> void instantiateAndQueueFunctions(final CompoundTag arguments, final ExecutionControl<T> output, final T noCallbackSource, final CommandFunction<T> function, final Identifier id, final CommandResultCallback functionResultCollector, final boolean returnParentFrame) throws CommandSyntaxException {
        try {
            InstantiatedFunction<T> instantiatedFunction = function.instantiate(arguments);
            output.queueNext(new CallFunction(instantiatedFunction, functionResultCollector, returnParentFrame).bind(noCallbackSource));
        } catch (FunctionInstantiationException exception) {
            throw ERROR_FUNCTION_INSTANTATION_FAILURE.create(id, exception.messageComponent());
        }
    }

    private static <T extends ExecutionCommandSource<T>> CommandResultCallback decorateOutputIfNeeded(final T originalSource, final Callbacks<T> callbacks, final Identifier id, final CommandResultCallback callback) {
        if (originalSource.isSilent()) {
            return callback;
        }
        return success, result -> {
            callbacks.signalResult(originalSource, id, result);
            callback.onResult(success, result);
        };
    }

    private static <T extends ExecutionCommandSource<T>> void queueFunctionsAsReturn(final Collection<CommandFunction<T>> functions, final CompoundTag arguments, final T originalSource, final T functionSource, final ExecutionControl<T> output, final Callbacks<T> callbacks) throws CommandSyntaxException {
        ExecutionCommandSource clearCallbacks = functionSource.clearCallbacks();
        CommandResultCallback functionCommandOutputCallback = CommandResultCallback.chain(originalSource.callback(), output.currentFrame().returnValueConsumer());
        for (CommandFunction<T> function : functions) {
            Identifier id = function.id();
            CommandResultCallback functionResultCollector = decorateOutputIfNeeded(originalSource, callbacks, id, functionCommandOutputCallback);
            instantiateAndQueueFunctions(arguments, output, clearCallbacks, function, id, functionResultCollector, true);
        }
        output.queueNext(FallthroughTask.instance());
    }

    private static <T extends ExecutionCommandSource<T>> void queueFunctionsNoReturn(final Collection<CommandFunction<T>> functions, final CompoundTag arguments, final T originalSource, final T functionSource, final ExecutionControl<T> output, final Callbacks<T> callbacks) throws CommandSyntaxException {
        ExecutionCommandSource clearCallbacks = functionSource.clearCallbacks();
        CommandResultCallback originalCallback = originalSource.callback();
        if (functions.isEmpty()) {
            return;
        }
        if (functions.size() == 1) {
            CommandFunction<T> function = functions.iterator().next();
            Identifier id = function.id();
            CommandResultCallback functionResultCollector = decorateOutputIfNeeded(originalSource, callbacks, id, originalCallback);
            instantiateAndQueueFunctions(arguments, output, clearCallbacks, function, id, functionResultCollector, false);
        } else if (originalCallback == CommandResultCallback.EMPTY) {
            for (CommandFunction<T> function2 : functions) {
                Identifier id2 = function2.id();
                CommandResultCallback functionResultCollector2 = decorateOutputIfNeeded(originalSource, callbacks, id2, originalCallback);
                instantiateAndQueueFunctions(arguments, output, clearCallbacks, function2, id2, functionResultCollector2, false);
            }
        } else {
            C1Accumulator accumulator = new C1Accumulator();
            CommandResultCallback partialResultCallback = success, result -> {
                accumulator.add(result);
            };
            for (CommandFunction<T> function3 : functions) {
                Identifier id3 = function3.id();
                CommandResultCallback functionResultCollector3 = decorateOutputIfNeeded(originalSource, callbacks, id3, partialResultCallback);
                instantiateAndQueueFunctions(arguments, output, clearCallbacks, function3, id3, functionResultCollector3, false);
            }
            output.queueNext(context, frame -> {
                if (accumulator.anyResult) {
                    originalCallback.onSuccess(accumulator.sum);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: net.minecraft.server.commands.FunctionCommand$1Accumulator  reason: invalid class name */
    /* loaded from: client (1).jar:net/minecraft/server/commands/FunctionCommand$1Accumulator.class */
    public class C1Accumulator {
        private boolean anyResult;
        private int sum;

        C1Accumulator() {
        }

        public void add(final int result) {
            this.anyResult = true;
            this.sum += result;
        }
    }
}
