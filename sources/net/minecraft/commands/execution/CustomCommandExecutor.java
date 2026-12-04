package net.minecraft.commands.execution;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.ExecutionCommandSource;

/* loaded from: client (1).jar:net/minecraft/commands/execution/CustomCommandExecutor.class */
public interface CustomCommandExecutor<T> {
    void run(T sender, ContextChain<T> currentStep, ChainModifiers modifiers, ExecutionControl<T> output);

    /* loaded from: client (1).jar:net/minecraft/commands/execution/CustomCommandExecutor$CommandAdapter.class */
    public interface CommandAdapter<T> extends CustomCommandExecutor<T>, Command<T> {
        default int run(final CommandContext<T> context) throws CommandSyntaxException {
            throw new UnsupportedOperationException("This function should not run");
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/execution/CustomCommandExecutor$WithErrorHandling.class */
    public static abstract class WithErrorHandling<T extends ExecutionCommandSource<T>> implements CustomCommandExecutor<T> {
        protected abstract void runGuarded(T sender, ContextChain<T> currentStep, ChainModifiers modifiers, ExecutionControl<T> output) throws CommandSyntaxException;

        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.commands.execution.CustomCommandExecutor
        public /* bridge */ /* synthetic */ void run(final Object sender, final ContextChain currentStep, final ChainModifiers modifiers, final ExecutionControl output) {
            run((WithErrorHandling<T>) ((ExecutionCommandSource) sender), (ContextChain<WithErrorHandling<T>>) currentStep, modifiers, (ExecutionControl<WithErrorHandling<T>>) output);
        }

        public final void run(final T sender, final ContextChain<T> currentStep, final ChainModifiers modifiers, final ExecutionControl<T> output) {
            try {
                runGuarded(sender, currentStep, modifiers, output);
            } catch (CommandSyntaxException e) {
                onError(e, sender, modifiers, output.tracer());
                sender.callback().onFailure();
            }
        }

        protected void onError(final CommandSyntaxException e, final T sender, final ChainModifiers modifiers, final TraceCallbacks tracer) {
            sender.handleError(e, modifiers.isForked(), tracer);
        }
    }
}
