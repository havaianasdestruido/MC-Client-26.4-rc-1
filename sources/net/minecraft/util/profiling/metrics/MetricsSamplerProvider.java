package net.minecraft.util.profiling.metrics;

import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.profiling.ProfileCollector;

/* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricsSamplerProvider.class */
public interface MetricsSamplerProvider {
    Set<MetricSampler> samplers(final Supplier<ProfileCollector> singleTickProfiler);
}
