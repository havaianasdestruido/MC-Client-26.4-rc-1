package net.minecraft.commands.execution;

import net.minecraft.commands.ExecutionCommandSource;

/* loaded from: client (1).jar:net/minecraft/commands/execution/ExecutionControl.class */
public interface ExecutionControl<T> {
    void queueNext(EntryAction<T> action);

    void tracer(TraceCallbacks tracer);

    TraceCallbacks tracer();

    Frame currentFrame();

    static <T extends ExecutionCommandSource<T>> ExecutionControl<T> create(final ExecutionContext<T> context, final Frame frame) {
        return new ExecutionControl<T>() { // from class: net.minecraft.commands.execution.ExecutionControl.1
            @Override // net.minecraft.commands.execution.ExecutionControl
            public void queueNext(final EntryAction<T> action) {
                ExecutionContext.this.queueNext(new CommandQueueEntry<>(frame, action));
            }

            @Override // net.minecraft.commands.execution.ExecutionControl
            public void tracer(final TraceCallbacks tracer) {
                ExecutionContext.this.tracer(tracer);
            }

            @Override // net.minecraft.commands.execution.ExecutionControl
            public TraceCallbacks tracer() {
                return ExecutionContext.this.tracer();
            }

            @Override // net.minecraft.commands.execution.ExecutionControl
            public Frame currentFrame() {
                return frame;
            }
        };
    }
}
