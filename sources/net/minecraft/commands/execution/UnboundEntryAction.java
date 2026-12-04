package net.minecraft.commands.execution;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/commands/execution/UnboundEntryAction.class */
public interface UnboundEntryAction<T> {
    void execute(T sender, ExecutionContext<T> context, Frame frame);

    default EntryAction<T> bind(final T sender) {
        return context, frame -> {
            execute(sender, context, frame);
        };
    }
}
