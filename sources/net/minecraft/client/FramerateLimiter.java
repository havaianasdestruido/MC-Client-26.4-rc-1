package net.minecraft.client;

import java.util.concurrent.locks.LockSupport;

/* loaded from: client (1).jar:net/minecraft/client/FramerateLimiter.class */
public class FramerateLimiter {
    private static final double OVERSHOOT_SMOOTHING = 0.1d;
    private static final long MAX_CURRENT_OVERSHOOT_NS = 25000000;
    private static final long MAX_AVERAGE_OVERSHOOT_NS = 2000000;
    private static final long ONE_SECOND_IN_NANOSECONDS = 1000000000;
    private static final long SPIN_SAFETY_BUFFER_NS = 500000;
    private static long lastFrameTime = System.nanoTime();
    private static long averageOvershootNs = 0;
    private static int lastFramerateLimit;

    public static void limitDisplayFPS(final int framerateLimit) {
        long targetTimePerFrame = ONE_SECOND_IN_NANOSECONDS / framerateLimit;
        long targetTimeNs = lastFrameTime + targetTimePerFrame;
        if (framerateLimit != lastFramerateLimit) {
            averageOvershootNs = 0L;
            lastFramerateLimit = framerateLimit;
        }
        while (true) {
            long remainingTimeNs = targetTimeNs - System.nanoTime();
            if (remainingTimeNs > 0) {
                if (remainingTimeNs > averageOvershootNs + SPIN_SAFETY_BUFFER_NS) {
                    long sleepStartTimeNs = System.nanoTime();
                    long expectedSleepTimeNs = (remainingTimeNs - averageOvershootNs) - SPIN_SAFETY_BUFFER_NS;
                    if (!Thread.interrupted()) {
                        LockSupport.parkNanos(expectedSleepTimeNs);
                        long sleepDurationNs = System.nanoTime() - sleepStartTimeNs;
                        long currentOvershootNs = sleepDurationNs - expectedSleepTimeNs;
                        if (currentOvershootNs > 0 && currentOvershootNs < MAX_CURRENT_OVERSHOOT_NS) {
                            averageOvershootNs = (long) ((0.1d * currentOvershootNs) + (0.9d * averageOvershootNs));
                            averageOvershootNs = Math.min(averageOvershootNs, (long) MAX_AVERAGE_OVERSHOOT_NS);
                        }
                    }
                } else {
                    Thread.onSpinWait();
                }
            } else {
                lastFrameTime = System.nanoTime();
                return;
            }
        }
    }
}
