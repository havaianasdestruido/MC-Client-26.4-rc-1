package net.minecraft.client.sounds;

import java.util.concurrent.locks.LockSupport;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.util.thread.BlockableEventLoop;

/* loaded from: client (1).jar:net/minecraft/client/sounds/SoundEngineExecutor.class */
public class SoundEngineExecutor extends BlockableEventLoop<Runnable> {
    private Thread thread;
    private volatile boolean shutdown;

    public SoundEngineExecutor() {
        super("Sound executor", false);
        this.thread = createThread();
    }

    private Thread createThread() {
        Thread thread = new Thread(this::run, "Sound engine");
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(t, e -> {
            Minecraft.getInstance().delayCrash(CrashReport.forThrowable(e, "Uncaught exception on thread: " + t.getName()));
        });
        thread.start();
        return thread;
    }

    @Override // net.minecraft.util.thread.TaskScheduler
    public Runnable wrapRunnable(final Runnable runnable) {
        return runnable;
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop, net.minecraft.util.thread.TaskScheduler
    public void schedule(final Runnable runnable) {
        if (!this.shutdown) {
            super.schedule(runnable);
        }
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    protected boolean shouldRun(final Runnable task) {
        return !this.shutdown;
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    protected Thread getRunningThread() {
        return this.thread;
    }

    private void run() {
        while (!this.shutdown) {
            managedBlock(() -> {
                return this.shutdown;
            });
        }
    }

    @Override // net.minecraft.util.thread.BlockableEventLoop
    protected void waitForTasks() {
        LockSupport.park("waiting for tasks");
    }

    public void shutDown() {
        this.shutdown = true;
        dropAllTasks();
        this.thread.interrupt();
        try {
            this.thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void startUp() {
        this.shutdown = false;
        this.thread = createThread();
    }
}
