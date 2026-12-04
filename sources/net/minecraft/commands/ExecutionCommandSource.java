package net.minecraft.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.TraceCallbacks;

/* loaded from: client (1).jar:net/minecraft/commands/ExecutionCommandSource.class */
public interface ExecutionCommandSource<T extends ExecutionCommandSource<T>> {
    T withCallback(CommandResultCallback resultCallback);

    CommandResultCallback callback();

    void handleError(CommandExceptionType type, Message message, boolean forked, TraceCallbacks tracer);

    boolean isSilent();

    default T clearCallbacks() {
        return withCallback(CommandResultCallback.EMPTY);
    }

    default void handleError(final CommandSyntaxException e, final boolean forked, final TraceCallbacks tracer) {
        handleError(e.getType(), e.getRawMessage(), forked, tracer);
    }

    static <T extends ExecutionCommandSource<T>> ResultConsumer<T> resultConsumer() {
        return context, success, result -> {
            ((ExecutionCommandSource) context.getSource()).callback().onResult(success, result);
        };
    }
}
