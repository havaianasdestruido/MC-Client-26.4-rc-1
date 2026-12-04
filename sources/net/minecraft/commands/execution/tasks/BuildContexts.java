package net.minecraft.commands.execution.tasks;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.execution.CommandQueueEntry;
import net.minecraft.commands.execution.CustomCommandExecutor;
import net.minecraft.commands.execution.CustomModifierExecutor;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.execution.ExecutionControl;
import net.minecraft.commands.execution.Frame;
import net.minecraft.commands.execution.TraceCallbacks;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/commands/execution/tasks/BuildContexts.class */
public class BuildContexts<T extends ExecutionCommandSource<T>> {
    @VisibleForTesting
    public static final DynamicCommandExceptionType ERROR_FORK_LIMIT_REACHED = new DynamicCommandExceptionType(limit -> {
        return Component.translatableEscape("command.forkLimit", limit);
    });
    private final String commandInput;
    private final ContextChain<T> command;

    public BuildContexts(final String commandInput, final ContextChain<T> command) {
        this.commandInput = commandInput;
        this.command = command;
    }

    protected void execute(final T originalSource, final List<T> initialSources, final ExecutionContext<T> context, final Frame frame, final ChainModifiers initialModifiers) {
        int forkLimit;
        Collection<T> newSources;
        ContextChain<T> currentStage = this.command;
        ChainModifiers modifiers = initialModifiers;
        List<T> currentSources = initialSources;
        if (currentStage.getStage() != ContextChain.Stage.EXECUTE) {
            context.profiler().push(() -> {
                return "prepare " + this.commandInput;
            });
            try {
                forkLimit = context.forkLimit();
            } catch (Throwable th) {
                context.profiler().pop();
                throw th;
            }
            while (currentStage.getStage() != ContextChain.Stage.EXECUTE) {
                CommandContext<T> contextToRun = currentStage.getTopContext();
                if (contextToRun.isForked()) {
                    modifiers = modifiers.setForked();
                }
                CustomModifierExecutor<T> redirectModifier = contextToRun.getRedirectModifier();
                if (redirectModifier instanceof CustomModifierExecutor) {
                    CustomModifierExecutor<T> customModifierExecutor = redirectModifier;
                    customModifierExecutor.apply(originalSource, currentSources, currentStage, modifiers, ExecutionControl.create(context, frame));
                    context.profiler().pop();
                    return;
                }
                if (redirectModifier != null) {
                    context.incrementCost();
                    boolean forkedMode = modifiers.isForked();
                    List<T> nextSources = new ObjectArrayList<>();
                    for (T source : currentSources) {
                        try {
                            newSources = ContextChain.runModifier(contextToRun, source, c, s, r -> {
                            }, forkedMode);
                        } catch (CommandSyntaxException e) {
                            source.handleError(e, forkedMode, context.tracer());
                            if (!forkedMode) {
                                context.profiler().pop();
                                return;
                            }
                        }
                        if (nextSources.size() + newSources.size() >= forkLimit) {
                            originalSource.handleError(ERROR_FORK_LIMIT_REACHED.create(Integer.valueOf(forkLimit)), forkedMode, context.tracer());
                            context.profiler().pop();
                            return;
                        }
                        nextSources.addAll(newSources);
                    }
                    currentSources = nextSources;
                }
                currentStage = currentStage.nextStage();
                context.profiler().pop();
                throw th;
            }
            context.profiler().pop();
        }
        if (currentSources.isEmpty()) {
            if (modifiers.isReturn()) {
                context.queueNext(new CommandQueueEntry<>(frame, FallthroughTask.instance()));
                return;
            }
            return;
        }
        CommandContext<T> executeContext = currentStage.getTopContext();
        CustomCommandExecutor<T> command = executeContext.getCommand();
        if (!(command instanceof CustomCommandExecutor)) {
            if (modifiers.isReturn()) {
                T returningSource = currentSources.get(0);
                currentSources = List.of(returningSource.withCallback(CommandResultCallback.chain(returningSource.callback(), frame.returnValueConsumer())));
            }
            ExecuteCommand<T> action = new ExecuteCommand<>(this.commandInput, modifiers, executeContext);
            ContinuationTask.schedule(context, frame, currentSources, frame1, entrySource -> {
                return new CommandQueueEntry(frame1, action.bind(entrySource));
            });
            return;
        }
        CustomCommandExecutor<T> customCommandExecutor = command;
        ExecutionControl<T> executionControl = ExecutionControl.create(context, frame);
        for (T executionSource : currentSources) {
            customCommandExecutor.run(executionSource, currentStage, modifiers, executionControl);
        }
    }

    protected void traceCommandStart(final ExecutionContext<T> context, final Frame frame) {
        TraceCallbacks tracer = context.tracer();
        if (tracer != null) {
            tracer.onCommand(frame.depth(), this.commandInput);
        }
    }

    public String toString() {
        return this.commandInput;
    }

    /* loaded from: client (1).jar:net/minecraft/commands/execution/tasks/BuildContexts$Unbound.class */
    public static class Unbound<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements UnboundEntryAction<T> {
        /* JADX WARN: Multi-variable type inference failed */
        @Override // net.minecraft.commands.execution.UnboundEntryAction
        public /* bridge */ /* synthetic */ void execute(final Object sender, final ExecutionContext context, final Frame frame) {
            execute((Unbound<T>) ((ExecutionCommandSource) sender), (ExecutionContext<Unbound<T>>) context, frame);
        }

        public Unbound(final String commandInput, final ContextChain<T> command) {
            super(commandInput, command);
        }

        public void execute(final T sender, final ExecutionContext<T> context, final Frame frame) {
            traceCommandStart(context, frame);
            execute(sender, List.of(sender), context, frame, ChainModifiers.DEFAULT);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/execution/tasks/BuildContexts$Continuation.class */
    public static class Continuation<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements EntryAction<T> {
        private final ChainModifiers modifiers;
        private final T originalSource;
        private final List<T> sources;

        public Continuation(final String commandInput, final ContextChain<T> command, final ChainModifiers modifiers, final T originalSource, final List<T> sources) {
            super(commandInput, command);
            this.originalSource = originalSource;
            this.sources = sources;
            this.modifiers = modifiers;
        }

        @Override // net.minecraft.commands.execution.EntryAction
        public void execute(final ExecutionContext<T> context, final Frame frame) {
            execute(this.originalSource, this.sources, context, frame, this.modifiers);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/commands/execution/tasks/BuildContexts$TopLevel.class */
    public static class TopLevel<T extends ExecutionCommandSource<T>> extends BuildContexts<T> implements EntryAction<T> {
        private final T source;

        public TopLevel(final String commandInput, final ContextChain<T> command, final T source) {
            super(commandInput, command);
            this.source = source;
        }

        @Override // net.minecraft.commands.execution.EntryAction
        public void execute(final ExecutionContext<T> context, final Frame frame) {
            traceCommandStart(context, frame);
            execute(this.source, List.of(this.source), context, frame, ChainModifiers.DEFAULT);
        }
    }
}
