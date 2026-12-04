package net.minecraft.commands.execution;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/commands/execution/EntryAction.class */
public interface EntryAction<T> {
    void execute(ExecutionContext<T> context, Frame frame);
}
