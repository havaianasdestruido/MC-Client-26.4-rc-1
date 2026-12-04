package net.minecraft.util.thread;

import java.lang.Runnable;

/* loaded from: client (1).jar:net/minecraft/util/thread/ReentrantBlockableEventLoop.class */
public abstract class ReentrantBlockableEventLoop<R extends Runnable> extends BlockableEventLoop<R> {
    private int reentrantCount;

    public ReentrantBlockableEventLoop(final String name, final boolean propagatesCrashes) {
        super(name, propagatesCrashes);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.util.thread.BlockableEventLoop
    public boolean scheduleExecutables() {
        return runningTask() || super.scheduleExecutables();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean runningTask() {
        return this.reentrantCount != 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.util.thread.BlockableEventLoop
    public void doRunTask(final R task) {
        this.reentrantCount++;
        try {
            super.doRunTask(task);
        } finally {
            this.reentrantCount--;
        }
    }
}
