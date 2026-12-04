package net.minecraft.server;

/* loaded from: client (1).jar:net/minecraft/server/TickTask.class */
public class TickTask implements Runnable {
    private final int tick;
    private final Runnable runnable;

    public TickTask(final int tick, final Runnable runnable) {
        this.tick = tick;
        this.runnable = runnable;
    }

    public int getTick() {
        return this.tick;
    }

    @Override // java.lang.Runnable
    public void run() {
        this.runnable.run();
    }
}
