package net.minecraft.util.profiling;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/profiling/ActiveProfiler.class */
public class ActiveProfiler implements ProfileCollector {
    private static final long WARNING_TIME_NANOS = Duration.ofMillis(100).toNanos();
    private static final Logger LOGGER = LogUtils.getLogger();
    private final IntSupplier getTickTime;
    private final LongSupplier getRealTime;
    private final long startTimeNano;
    private final int startTimeTicks;
    private boolean started;
    private PathEntry currentEntry;
    private final BooleanSupplier suppressWarnings;
    private final List<String> paths = new ArrayList();
    private final LongList startTimes = new LongArrayList();
    private final Map<String, PathEntry> entries = new HashMap();
    private String path = LocalTime.ROOT_LOCALE;
    private final Set<Pair<String, MetricCategory>> chartedPaths = new ObjectArraySet();

    public ActiveProfiler(final LongSupplier getRealTime, final IntSupplier getTickTime, final BooleanSupplier suppressWarnings) {
        this.startTimeNano = getRealTime.getAsLong();
        this.getRealTime = getRealTime;
        this.startTimeTicks = getTickTime.getAsInt();
        this.getTickTime = getTickTime;
        this.suppressWarnings = suppressWarnings;
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void startTick() {
        if (this.started) {
            LOGGER.error("Profiler tick already started - missing endTick()?");
            return;
        }
        this.started = true;
        this.path = LocalTime.ROOT_LOCALE;
        this.paths.clear();
        push("root");
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void endTick() {
        if (!this.started) {
            LOGGER.error("Profiler tick already ended - missing startTick()?");
            return;
        }
        pop();
        this.started = false;
        if (!this.path.isEmpty()) {
            LOGGER.error("Profiler tick ended before path was fully popped (remainder: '{}'). Mismatched push/pop?", LogUtils.defer(() -> {
                return ProfileResults.demanglePath(this.path);
            }));
        }
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void push(final String name) {
        if (!this.started) {
            LOGGER.error("Cannot push '{}' to profiler if profiler tick hasn't started - missing startTick()?", name);
            return;
        }
        if (!this.path.isEmpty()) {
            this.path += "\u001e";
        }
        this.path += name;
        this.paths.add(this.path);
        this.startTimes.add(Util.getNanos());
        this.currentEntry = null;
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void push(final Supplier<String> name) {
        push(name.get());
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void markForCharting(final MetricCategory category) {
        this.chartedPaths.add(Pair.of(this.path, category));
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void pop() {
        if (!this.started) {
            LOGGER.error("Cannot pop from profiler if profiler tick hasn't started - missing startTick()?");
        } else if (this.startTimes.isEmpty()) {
            LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
        } else {
            long endTime = Util.getNanos();
            long startTime = this.startTimes.removeLong(this.startTimes.size() - 1);
            this.paths.removeLast();
            long time = endTime - startTime;
            PathEntry currentEntry = getCurrentEntry();
            currentEntry.accumulatedDuration += time;
            currentEntry.count++;
            currentEntry.maxDuration = Math.max(currentEntry.maxDuration, time);
            currentEntry.minDuration = Math.min(currentEntry.minDuration, time);
            if (time > WARNING_TIME_NANOS && !this.suppressWarnings.getAsBoolean()) {
                LOGGER.warn("Something's taking too long! '{}' took approximately {} ms", LogUtils.defer(() -> {
                    return ProfileResults.demanglePath(this.path);
                }), LogUtils.defer(() -> {
                    return Double.valueOf(time / 1000000.0d);
                }));
            }
            this.path = this.paths.isEmpty() ? LocalTime.ROOT_LOCALE : (String) this.paths.getLast();
            this.currentEntry = null;
        }
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void popPush(final String name) {
        pop();
        push(name);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void popPush(final Supplier<String> name) {
        pop();
        push(name);
    }

    private PathEntry getCurrentEntry() {
        if (this.currentEntry == null) {
            this.currentEntry = this.entries.computeIfAbsent(this.path, key -> {
                return new PathEntry();
            });
        }
        return this.currentEntry;
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void incrementCounter(final String name, final int amount) {
        getCurrentEntry().counters.addTo(name, amount);
    }

    @Override // net.minecraft.util.profiling.ProfilerFiller
    public void incrementCounter(final Supplier<String> name, final int amount) {
        getCurrentEntry().counters.addTo(name.get(), amount);
    }

    @Override // net.minecraft.util.profiling.ProfileCollector
    public ProfileResults getResults() {
        return new FilledProfileResults(this.entries, this.startTimeNano, this.startTimeTicks, this.getRealTime.getAsLong(), this.getTickTime.getAsInt());
    }

    @Override // net.minecraft.util.profiling.ProfileCollector
    public PathEntry getEntry(final String path) {
        return this.entries.get(path);
    }

    @Override // net.minecraft.util.profiling.ProfileCollector
    public Set<Pair<String, MetricCategory>> getChartedPaths() {
        return this.chartedPaths;
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/ActiveProfiler$PathEntry.class */
    public static class PathEntry implements ProfilerPathEntry {
        private long accumulatedDuration;
        private long count;
        private long maxDuration = Long.MIN_VALUE;
        private long minDuration = DynamicGraphMinFixedPoint.SOURCE;
        private final Object2LongOpenHashMap<String> counters = new Object2LongOpenHashMap<>();

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public long getDuration() {
            return this.accumulatedDuration;
        }

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public long getMaxDuration() {
            return this.maxDuration;
        }

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public long getCount() {
            return this.count;
        }

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public Object2LongMap<String> getCounters() {
            return Object2LongMaps.unmodifiable(this.counters);
        }
    }
}
