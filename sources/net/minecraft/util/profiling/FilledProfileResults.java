package net.minecraft.util.profiling;

import com.google.common.base.Splitter;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.ReportType;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/util/profiling/FilledProfileResults.class */
public class FilledProfileResults implements ProfileResults {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ProfilerPathEntry EMPTY = new ProfilerPathEntry() { // from class: net.minecraft.util.profiling.FilledProfileResults.1
        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public long getDuration() {
            return 0L;
        }

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public long getMaxDuration() {
            return 0L;
        }

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public long getCount() {
            return 0L;
        }

        @Override // net.minecraft.util.profiling.ProfilerPathEntry
        public Object2LongMap<String> getCounters() {
            return Object2LongMaps.emptyMap();
        }
    };
    private static final Splitter SPLITTER = Splitter.on(30);
    private static final Comparator<Map.Entry<String, CounterCollector>> COUNTER_ENTRY_COMPARATOR = Map.Entry.comparingByValue(Comparator.comparingLong(c -> {
        return c.totalValue;
    })).reversed();
    private final Map<String, ? extends ProfilerPathEntry> entries;
    private final long startTimeNano;
    private final int startTimeTicks;
    private final long endTimeNano;
    private final int endTimeTicks;
    private final int tickDuration;

    public FilledProfileResults(final Map<String, ? extends ProfilerPathEntry> entries, final long startTimeNano, final int startTimeTicks, final long endTimeNano, final int endTimeTicks) {
        this.entries = entries;
        this.startTimeNano = startTimeNano;
        this.startTimeTicks = startTimeTicks;
        this.endTimeNano = endTimeNano;
        this.endTimeTicks = endTimeTicks;
        this.tickDuration = endTimeTicks - startTimeTicks;
    }

    private ProfilerPathEntry getEntry(final String path) {
        ProfilerPathEntry result = this.entries.get(path);
        return result != null ? result : EMPTY;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public List<ResultField> getTimes(String path) {
        ProfilerPathEntry rootEntry = getEntry("root");
        long globalTime = rootEntry.getDuration();
        ProfilerPathEntry currentEntry = getEntry(path);
        long selfTime = currentEntry.getDuration();
        long selfCount = currentEntry.getCount();
        List<ResultField> result = new ArrayList<>();
        if (!path.isEmpty()) {
            path = path + "\u001e";
        }
        long totalTime = 0;
        for (String key : this.entries.keySet()) {
            if (isDirectChild(path, key)) {
                totalTime += getEntry(key).getDuration();
            }
        }
        float oldTime = (float) totalTime;
        if (totalTime < selfTime) {
            totalTime = selfTime;
        }
        if (globalTime < totalTime) {
            globalTime = totalTime;
        }
        for (String key2 : this.entries.keySet()) {
            if (isDirectChild(path, key2)) {
                ProfilerPathEntry entry = getEntry(key2);
                long time = entry.getDuration();
                double timePercentage = (time * 100.0d) / totalTime;
                double globalPercentage = (time * 100.0d) / globalTime;
                String name = key2.substring(path.length());
                result.add(new ResultField(name, timePercentage, globalPercentage, entry.getCount()));
            }
        }
        if (((float) totalTime) > oldTime) {
            result.add(new ResultField("unspecified", ((((float) totalTime) - oldTime) * 100.0d) / totalTime, ((((float) totalTime) - oldTime) * 100.0d) / globalTime, selfCount));
        }
        Collections.sort(result);
        result.add(0, new ResultField(path, 100.0d, (totalTime * 100.0d) / globalTime, selfCount));
        return result;
    }

    private static boolean isDirectChild(final String path, final String test) {
        return test.length() > path.length() && test.startsWith(path) && test.indexOf(30, path.length() + 1) < 0;
    }

    private Map<String, CounterCollector> getCounterValues() {
        Map<String, CounterCollector> result = new TreeMap<>();
        this.entries.forEach(path, entry -> {
            Object2LongMap<String> counters = entry.getCounters();
            if (!counters.isEmpty()) {
                List<String> pathSegments = SPLITTER.splitToList(path);
                counters.forEach(counter, value -> {
                    ((CounterCollector) result.computeIfAbsent(counter, k -> {
                        return new CounterCollector();
                    })).addValue(pathSegments.iterator(), value);
                });
            }
        });
        return result;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public long getStartTimeNano() {
        return this.startTimeNano;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public int getStartTimeTicks() {
        return this.startTimeTicks;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public long getEndTimeNano() {
        return this.endTimeNano;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public int getEndTimeTicks() {
        return this.endTimeTicks;
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public boolean saveResults(final Path file) {
        Writer writer = null;
        try {
            Files.createDirectories(file.getParent(), new FileAttribute[0]);
            writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8, new OpenOption[0]);
            writer.write(getProfilerResults(getNanoDuration(), getTickDuration()));
            IOUtils.closeQuietly(writer);
            return true;
        } catch (Throwable t) {
            try {
                LOGGER.error("Could not save profiler results to {}", file, t);
                IOUtils.closeQuietly(writer);
                return false;
            } catch (Throwable th) {
                IOUtils.closeQuietly(writer);
                throw th;
            }
        }
    }

    protected String getProfilerResults(final long timespan, final int tickspan) {
        StringBuilder builder = new StringBuilder();
        ReportType.PROFILE.appendHeader(builder, List.of());
        builder.append("Version: ").append(SharedConstants.getCurrentVersion().id()).append('\n');
        builder.append("Time span: ").append(timespan / Util.NANOS_PER_MILLI).append(" ms\n");
        builder.append("Tick span: ").append(tickspan).append(" ticks\n");
        builder.append("// This is approximately ").append(String.format(Locale.ROOT, "%.2f", Float.valueOf(tickspan / (((float) timespan) / 1.0E9f)))).append(" ticks per second. It should be ").append(20).append(" ticks per second\n\n");
        builder.append("--- BEGIN PROFILE DUMP ---\n\n");
        appendProfilerResults(0, "root", builder);
        builder.append("--- END PROFILE DUMP ---\n\n");
        Map<String, CounterCollector> counters = getCounterValues();
        if (!counters.isEmpty()) {
            builder.append("--- BEGIN COUNTER DUMP ---\n\n");
            appendCounters(counters, builder, tickspan);
            builder.append("--- END COUNTER DUMP ---\n\n");
        }
        return builder.toString();
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public String getProfilerResults() {
        StringBuilder builder = new StringBuilder();
        appendProfilerResults(0, "root", builder);
        return builder.toString();
    }

    private static StringBuilder indentLine(final StringBuilder builder, final int depth) {
        builder.append(String.format(Locale.ROOT, "[%02d] ", Integer.valueOf(depth)));
        for (int j = 0; j < depth; j++) {
            builder.append("|   ");
        }
        return builder;
    }

    private void appendProfilerResults(final int depth, final String path, final StringBuilder builder) {
        List<ResultField> results = getTimes(path);
        Object2LongMap<String> counters = ((ProfilerPathEntry) ObjectUtils.firstNonNull(new ProfilerPathEntry[]{this.entries.get(path), EMPTY})).getCounters();
        counters.forEach(id, value -> {
            indentLine(builder, depth).append('#').append(id).append(' ').append(value).append('/').append(value / this.tickDuration).append('\n');
        });
        if (results.size() < 3) {
            return;
        }
        for (int i = 1; i < results.size(); i++) {
            ResultField result = results.get(i);
            indentLine(builder, depth).append(result.name).append('(').append(result.count).append('/').append(String.format(Locale.ROOT, "%.0f", Float.valueOf(((float) result.count) / this.tickDuration))).append(')').append(" - ").append(String.format(Locale.ROOT, "%.2f", Double.valueOf(result.percentage))).append("%/").append(String.format(Locale.ROOT, "%.2f", Double.valueOf(result.globalPercentage))).append("%\n");
            if (!"unspecified".equals(result.name)) {
                try {
                    appendProfilerResults(depth + 1, path + "\u001e" + result.name, builder);
                } catch (Exception e) {
                    builder.append("[[ EXCEPTION ").append(e).append(" ]]");
                }
            }
        }
    }

    private void appendCounterResults(final int depth, final String name, final CounterCollector result, final int tickspan, final StringBuilder builder) {
        indentLine(builder, depth).append(name).append(" total:").append(result.selfValue).append('/').append(result.totalValue).append(" average: ").append(result.selfValue / tickspan).append('/').append(result.totalValue / tickspan).append('\n');
        result.children.entrySet().stream().sorted(COUNTER_ENTRY_COMPARATOR).forEach(e -> {
            appendCounterResults(depth + 1, (String) e.getKey(), (CounterCollector) e.getValue(), tickspan, builder);
        });
    }

    private void appendCounters(final Map<String, CounterCollector> counters, final StringBuilder builder, final int tickspan) {
        counters.forEach(counter, counterRoot -> {
            builder.append("-- Counter: ").append(counter).append(" --\n");
            appendCounterResults(0, "root", counterRoot.children.get("root"), tickspan, builder);
            builder.append("\n\n");
        });
    }

    @Override // net.minecraft.util.profiling.ProfileResults
    public int getTickDuration() {
        return this.tickDuration;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/profiling/FilledProfileResults$CounterCollector.class */
    public static class CounterCollector {
        private long selfValue;
        private long totalValue;
        private final Map<String, CounterCollector> children = new HashMap();

        private CounterCollector() {
        }

        public void addValue(final Iterator<String> path, final long value) {
            this.totalValue += value;
            if (!path.hasNext()) {
                this.selfValue += value;
            } else {
                this.children.computeIfAbsent(path.next(), k -> {
                    return new CounterCollector();
                }).addValue(path, value);
            }
        }
    }
}
