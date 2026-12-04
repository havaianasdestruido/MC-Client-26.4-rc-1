package net.minecraft.util.profiling;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.profiling.ActiveProfiler;
import net.minecraft.util.profiling.metrics.MetricCategory;

/* loaded from: client (1).jar:net/minecraft/util/profiling/InactiveProfiler.class */
public class InactiveProfiler implements ProfileCollector {
    public static final InactiveProfiler INSTANCE = new InactiveProfiler();

    private InactiveProfiler() {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void startTick() {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void endTick() {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void push(final String name) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void push(final Supplier<String> name) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void markForCharting(final MetricCategory category) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void pop() {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void popPush(final String name) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void popPush(final Supplier<String> name) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public Zone zone(final String name) {
        return Zone.INACTIVE;
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public Zone zone(final Supplier<String> name) {
        return Zone.INACTIVE;
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void incrementCounter(final String name, final int amount) {
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void incrementCounter(final Supplier<String> name, final int amount) {
    }

    @Override // net.minecraft.util.profiling.ProfileCollector
    public ProfileResults getResults() {
        return EmptyProfileResults.EMPTY;
    }

    @Override // net.minecraft.util.profiling.ProfileCollector
    public ActiveProfiler.PathEntry getEntry(final String path) {
        return null;
    }

    @Override // net.minecraft.util.profiling.ProfileCollector
    public Set<Pair<String, MetricCategory>> getChartedPaths() {
        return ImmutableSet.of();
    }
}
