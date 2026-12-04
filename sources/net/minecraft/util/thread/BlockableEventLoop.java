package net.minecraft.util.thread;

import com.google.common.collect.ImmutableList;
import com.mojang.jtracy.TracyClient;
import com.mojang.jtracy.Zone;
import com.mojang.logging.LogUtils;
import java.lang.Runnable;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.util.DevUtil;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import net.minecraft.util.profiling.metrics.MetricsRegistry;
import net.minecraft.util.profiling.metrics.ProfilerMeasured;
import org.jetbrains.annotations.CheckReturnValue;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/thread/BlockableEventLoop.class */
public abstract class BlockableEventLoop<R extends Runnable> implements Executor, TaskScheduler<R>, ProfilerMeasured {
    public static final long BLOCK_TIME_NANOS = 100000;
    private static volatile Supplier<CrashReport> delayedCrash;
    private final boolean propagatesCrashes;
    private final String name;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Queue<R> pendingRunnables = new ConcurrentLinkedQueue();
    private int blockingCount;

    protected abstract boolean shouldRun(final R task);

    protected abstract Thread getRunningThread();

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockableEventLoop(final String name, final boolean propagatesCrashes) {
        this.propagatesCrashes = propagatesCrashes;
        this.name = name;
        MetricsRegistry.INSTANCE.add(this);
    }

    public boolean isSameThread() {
        return Thread.currentThread() == getRunningThread();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean scheduleExecutables() {
        return !isSameThread();
    }

    public int getPendingTasksCount() {
        return this.pendingRunnables.size();
    }

    @Override // net.minecraft.util.thread.TaskScheduler
    public String name() {
        return this.name;
    }

    public <V> CompletableFuture<V> submit(final Supplier<V> supplier) {
        if (scheduleExecutables()) {
            return CompletableFuture.supplyAsync(supplier, this);
        }
        return CompletableFuture.completedFuture(supplier.get());
    }

    private CompletableFuture<Void> submitAsync(final Runnable runnable) {
        return CompletableFuture.supplyAsync(() -> {
            runnable.run();
            return null;
        }, this);
    }

    @CheckReturnValue
    public CompletableFuture<Void> submit(final Runnable runnable) {
        if (scheduleExecutables()) {
            return submitAsync(runnable);
        }
        runnable.run();
        return CompletableFuture.completedFuture(null);
    }

    public void executeBlocking(final Runnable runnable) {
        if (!isSameThread()) {
            submitAsync(runnable).join();
        } else {
            runnable.run();
        }
    }

    public void schedule(final R r) {
        this.pendingRunnables.add(r);
        LockSupport.unpark(getRunningThread());
    }

    @Override // java.util.concurrent.Executor
    public void execute(final Runnable command) {
        R task = wrapRunnable(command);
        if (scheduleExecutables()) {
            schedule(task);
        } else {
            doRunTask(task);
        }
    }

    public void executeIfPossible(final Runnable command) {
        execute(command);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropAllTasks() {
        this.pendingRunnables.clear();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void runAllTasks() {
        do {
        } while (pollTask());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean shouldRunAllTasks() {
        return this.blockingCount > 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean pollTask() {
        throwDelayedException();
        R task = this.pendingRunnables.peek();
        if (task == null) {
            return false;
        }
        if (!shouldRunAllTasks() && !shouldRun(task)) {
            return false;
        }
        doRunTask(this.pendingRunnables.remove());
        return true;
    }

    public void managedBlock(final BooleanSupplier condition) {
        this.blockingCount++;
        while (!condition.getAsBoolean()) {
            try {
                if (!pollTask()) {
                    waitForTasks();
                }
            } finally {
                this.blockingCount--;
            }
        }
    }

    protected void waitForTasks() {
        Thread.yield();
        LockSupport.parkNanos("waiting for tasks", BLOCK_TIME_NANOS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void doRunTask(final R task) {
        try {
            Zone ignored = TracyClient.beginZone("Task", DevUtil.IS_RUNNING_IN_IDE);
            task.run();
            if (ignored != null) {
                ignored.close();
            }
        } catch (Exception e) {
            LOGGER.error(LogUtils.FATAL_MARKER, "Error executing task on {}", name(), e);
            if (isNonRecoverable(e)) {
                throw e;
            }
        }
    }

    @Override // net.minecraft.util.profiling.metrics.ProfilerMeasured
    public List<MetricSampler> profiledMetrics() {
        return ImmutableList.of(MetricSampler.create(this.name + "-pending-tasks", MetricCategory.EVENT_LOOPS, this::getPendingTasksCount));
    }

    public static boolean isNonRecoverable(final Throwable t) {
        if (!(t instanceof ReportedException)) {
            return (t instanceof OutOfMemoryError) || (t instanceof StackOverflowError);
        }
        ReportedException r = (ReportedException) t;
        return isNonRecoverable(r.getCause());
    }

    private void throwDelayedException() {
        Supplier<CrashReport> delayedCrash2;
        if (this.propagatesCrashes && (delayedCrash2 = delayedCrash) != null) {
            throw new ReportedException(delayedCrash2.get());
        }
    }

    public void delayCrash(final CrashReport crashReport) {
        delayedCrash = () -> {
            return crashReport;
        };
    }

    public static synchronized void relayDelayCrash(final CrashReport crashReport) {
        Supplier<CrashReport> delayedCrash2 = delayedCrash;
        if (delayedCrash2 == null) {
            delayedCrash = () -> {
                return crashReport;
            };
        } else {
            delayedCrash2.get().getException().addSuppressed(crashReport.getException());
        }
    }
}
