package net.minecraft.commands.execution;

import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:net/minecraft/commands/execution/TraceCallbacks.class */
public interface TraceCallbacks extends AutoCloseable {
    void onCommand(int depth, String command);

    void onReturn(int depth, String command, int result);

    void onError(String message);

    void onCall(int depth, Identifier function, int size);

    @Override // java.lang.AutoCloseable
    void close();
}
