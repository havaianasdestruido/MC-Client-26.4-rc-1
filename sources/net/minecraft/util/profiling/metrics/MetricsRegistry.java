package net.minecraft.util.profiling.metrics;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import net.minecraft.util.profiling.metrics.MetricSampler;

/* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricsRegistry.class */
public class MetricsRegistry {
    public static final MetricsRegistry INSTANCE = new MetricsRegistry();
    private final WeakHashMap<ProfilerMeasured, Void> measuredInstances = new WeakHashMap<>();

    private MetricsRegistry() {
    }

    public void add(final ProfilerMeasured profilerMeasured) {
        this.measuredInstances.put(profilerMeasured, null);
    }

    public List<MetricSampler> getRegisteredSamplers() {
        Map<String, List<MetricSampler>> samplersByName = (Map) this.measuredInstances.keySet().stream().flatMap(measuredInstance -> {
            return measuredInstance.profiledMetrics().stream();
        }).collect(Collectors.groupingBy((v0) -> {
            return v0.getName();
        }));
        return aggregateDuplicates(samplersByName);
    }

    private static List<MetricSampler> aggregateDuplicates(final Map<String, List<MetricSampler>> potentialDuplicates) {
        return (List) potentialDuplicates.entrySet().stream().map(entry -> {
            String samplerName = (String) entry.getKey();
            List<MetricSampler> duplicateSamplers = (List) entry.getValue();
            return duplicateSamplers.size() > 1 ? new AggregatedMetricSampler(samplerName, duplicateSamplers) : duplicateSamplers.get(0);
        }).collect(Collectors.toList());
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricsRegistry$AggregatedMetricSampler.class */
    public static class AggregatedMetricSampler extends MetricSampler {
        private final List<MetricSampler> delegates;

        private AggregatedMetricSampler(final String name, final List<MetricSampler> delegates) {
            super(name, MetricSampler.SamplingPhase.END_TICK, delegates.get(0).getCategory(), () -> {
                return averageValueFromDelegates(delegates);
            }, () -> {
                beforeTick(delegates);
            }, thresholdTest(delegates));
            this.delegates = delegates;
        }

        private static MetricSampler.ThresholdTest thresholdTest(final List<MetricSampler> delegates) {
            return value -> {
                return delegates.stream().anyMatch(delegate -> {
                    if (delegate.thresholdTest != null) {
                        return delegate.thresholdTest.test(value);
                    }
                    return false;
                });
            };
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static void beforeTick(final List<MetricSampler> delegates) {
            for (MetricSampler delegate : delegates) {
                delegate.onStartTick();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static double averageValueFromDelegates(final List<MetricSampler> delegates) {
            double aggregatedValue = 0.0d;
            for (MetricSampler delegate : delegates) {
                aggregatedValue += delegate.getSampler().getAsDouble();
            }
            return aggregatedValue / delegates.size();
        }

        @Override // net.minecraft.util.profiling.metrics.MetricSampler
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass() || !super.equals(o)) {
                return false;
            }
            AggregatedMetricSampler that = (AggregatedMetricSampler) o;
            return this.delegates.equals(that.delegates);
        }

        @Override // net.minecraft.util.profiling.metrics.MetricSampler
        public int hashCode() {
            return Objects.hash(Integer.valueOf(super.hashCode()), this.delegates);
        }
    }
}
