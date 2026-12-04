package net.minecraft.util.profiling.metrics.profiling;

import net.minecraft.util.profiling.ProfilerFiller;

/* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/profiling/MetricsRecorder.class */
public interface MetricsRecorder {
    void end();

    void cancel();

    void startTick();

    void sampleDuringExtract();

    boolean isRecording();

    ProfilerFiller getProfiler();

    void endTick();
}
