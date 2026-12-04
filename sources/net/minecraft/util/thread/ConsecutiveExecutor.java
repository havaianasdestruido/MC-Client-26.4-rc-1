package net.minecraft.util.thread;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.minecraft.util.thread.StrictQueue;

/* loaded from: client (1).jar:net/minecraft/util/thread/ConsecutiveExecutor.class */
public class ConsecutiveExecutor extends AbstractConsecutiveExecutor<Runnable> {
    public ConsecutiveExecutor(final Executor dispatcher, final String name) {
        super(new StrictQueue.QueueStrictQueue(new ConcurrentLinkedQueue()), dispatcher, name);
    }

    @Override // net.minecraft.util.thread.TaskScheduler
    public Runnable wrapRunnable(final Runnable runnable) {
        return runnable;
    }
}
