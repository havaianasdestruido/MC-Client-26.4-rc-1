package net.minecraft.util.debugchart;

/* loaded from: client (1).jar:net/minecraft/util/debugchart/SampleLogger.class */
public interface SampleLogger {
    void logFullSample(final long[] sample);

    void logSample(final long sample);

    void logPartialSample(final long sample, final int dimension);
}
