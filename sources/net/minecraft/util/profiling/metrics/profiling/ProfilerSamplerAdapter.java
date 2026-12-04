package net.minecraft.util.profiling.metrics.profiling;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.ActiveProfiler;
import net.minecraft.util.profiling.ProfileCollector;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;

/* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/profiling/ProfilerSamplerAdapter.class */
public class ProfilerSamplerAdapter {
    private final Set<String> previouslyFoundSamplerNames = new ObjectOpenHashSet();

    public Set<MetricSampler> newSamplersFoundInProfiler(final Supplier<ProfileCollector> profiler) {
        Set<MetricSampler> newSamplers = (Set) profiler.get().getChartedPaths().stream().filter(pathAndCategory -> {
            return !this.previouslyFoundSamplerNames.contains(pathAndCategory.getFirst());
        }).map(pathAndCategory2 -> {
            return samplerForProfilingPath(profiler, (String) pathAndCategory2.getFirst(), (MetricCategory) pathAndCategory2.getSecond());
        }).collect(Collectors.toSet());
        for (MetricSampler sampler : newSamplers) {
            this.previouslyFoundSamplerNames.add(sampler.getName());
        }
        return newSamplers;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static MetricSampler samplerForProfilingPath(final Supplier<ProfileCollector> profiler, final String profilerPath, final MetricCategory category) {
        return MetricSampler.create(profilerPath, category, () -> {
            ActiveProfiler.PathEntry entry = ((ProfileCollector) profiler.get()).getEntry(profilerPath);
            return entry == null ? RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE : entry.getMaxDuration() / TimeUtil.NANOSECONDS_PER_MILLISECOND;
        });
    }
}
