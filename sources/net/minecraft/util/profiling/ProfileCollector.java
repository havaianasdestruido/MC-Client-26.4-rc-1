package net.minecraft.util.profiling;

import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.util.profiling.ActiveProfiler;
import net.minecraft.util.profiling.metrics.MetricCategory;

/* loaded from: client (1).jar:net/minecraft/util/profiling/ProfileCollector.class */
public interface ProfileCollector extends ProfilerFiller {
    ProfileResults getResults();

    ActiveProfiler.PathEntry getEntry(final String path);

    Set<Pair<String, MetricCategory>> getChartedPaths();
}
