package net.minecraft.util.profiling.metrics.profiling;

import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;

/* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/profiling/InactiveMetricsRecorder.class */
public class InactiveMetricsRecorder implements MetricsRecorder {
    public static final MetricsRecorder INSTANCE = new InactiveMetricsRecorder();

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public void end() {
    }

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public void cancel() {
    }

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public void startTick() {
    }

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public void sampleDuringExtract() {
    }

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public boolean isRecording() {
        return false;
    }

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public ProfilerFiller getProfiler() {
        return InactiveProfiler.INSTANCE;
    }

    @Override // net.minecraft.util.profiling.metrics.profiling.MetricsRecorder
    public void endTick() {
    }
}
