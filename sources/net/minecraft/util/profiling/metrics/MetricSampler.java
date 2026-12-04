package net.minecraft.util.profiling.metrics;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.ToDoubleFunction;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;

/* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricSampler.class */
public class MetricSampler {
    private final String name;
    private final SamplingPhase samplingPhase;
    private final MetricCategory category;
    private final DoubleSupplier sampler;
    private final Runnable beforeTick;
    final ThresholdTest thresholdTest;
    private double currentValue;
    private final ByteBuf values = ByteBufAllocator.DEFAULT.buffer();
    private final ByteBuf ticks = ByteBufAllocator.DEFAULT.buffer();
    private volatile boolean isRunning = true;

    /* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricSampler$SamplingPhase.class */
    public enum SamplingPhase {
        EXTRACT,
        END_TICK
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricSampler$ThresholdTest.class */
    public interface ThresholdTest {
        boolean test(final double value);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public MetricSampler(final String name, final SamplingPhase samplingPhase, final MetricCategory category, final DoubleSupplier sampler, final Runnable beforeTick, final ThresholdTest thresholdTest) {
        this.name = name;
        this.samplingPhase = samplingPhase;
        this.category = category;
        this.beforeTick = beforeTick;
        this.sampler = sampler;
        this.thresholdTest = thresholdTest;
    }

    public static MetricSampler create(final String name, final MetricCategory category, final DoubleSupplier sampler) {
        return new MetricSampler(name, SamplingPhase.END_TICK, category, sampler, null, null);
    }

    public static MetricSampler createExtractSampler(final String name, final MetricCategory category, final DoubleSupplier sampler) {
        return new MetricSampler(name, SamplingPhase.EXTRACT, category, sampler, null, null);
    }

    public static <T> MetricSamplerBuilder<T> builder(final String metricName, final MetricCategory category, final ToDoubleFunction<T> sampler, final T context) {
        if (sampler == null) {
            throw new IllegalStateException();
        }
        return new MetricSamplerBuilder<>(metricName, category, sampler, context);
    }

    public void onStartTick() {
        if (!this.isRunning) {
            throw new IllegalStateException("Not running");
        }
        if (this.beforeTick != null) {
            this.beforeTick.run();
        }
    }

    public void onEndTick(final int currentTick) {
        verifyRunning();
        this.currentValue = this.sampler.getAsDouble();
        this.values.writeDouble(this.currentValue);
        this.ticks.writeInt(currentTick);
    }

    public void onFinished() {
        verifyRunning();
        this.values.release();
        this.ticks.release();
        this.isRunning = false;
    }

    private void verifyRunning() {
        if (!this.isRunning) {
            throw new IllegalStateException(String.format(Locale.ROOT, "Sampler for metric %s not started!", this.name));
        }
    }

    public DoubleSupplier getSampler() {
        return this.sampler;
    }

    public String getName() {
        return this.name;
    }

    public SamplingPhase samplingPhase() {
        return this.samplingPhase;
    }

    public MetricCategory getCategory() {
        return this.category;
    }

    public SamplerResult result() {
        Int2DoubleOpenHashMap int2DoubleOpenHashMap = new Int2DoubleOpenHashMap();
        int firstTick = Integer.MIN_VALUE;
        int i = ChunkSkyLightSources.NEGATIVE_INFINITY;
        while (true) {
            int lastTick = i;
            if (this.values.isReadable(8)) {
                int currentTick = this.ticks.readInt();
                if (firstTick == Integer.MIN_VALUE) {
                    firstTick = currentTick;
                }
                int2DoubleOpenHashMap.put(currentTick, this.values.readDouble());
                i = currentTick;
            } else {
                return new SamplerResult(firstTick, lastTick, int2DoubleOpenHashMap);
            }
        }
    }

    public boolean triggersThreshold() {
        return this.thresholdTest != null && this.thresholdTest.test(this.currentValue);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MetricSampler that = (MetricSampler) o;
        return this.name.equals(that.name) && this.category.equals(that.category);
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricSampler$SamplerResult.class */
    public static class SamplerResult {
        private final Int2DoubleMap recording;
        private final int firstTick;
        private final int lastTick;

        public SamplerResult(final int firstTick, final int lastTick, final Int2DoubleMap recording) {
            this.firstTick = firstTick;
            this.lastTick = lastTick;
            this.recording = recording;
        }

        public double valueAtTick(final int tick) {
            return this.recording.get(tick);
        }

        public int getFirstTick() {
            return this.firstTick;
        }

        public int getLastTick() {
            return this.lastTick;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricSampler$ValueIncreasedByPercentage.class */
    public static class ValueIncreasedByPercentage implements ThresholdTest {
        private final float percentageIncreaseThreshold;
        private double previousValue = Double.NEGATIVE_INFINITY;

        public ValueIncreasedByPercentage(final float percentageIncreaseThreshold) {
            this.percentageIncreaseThreshold = percentageIncreaseThreshold;
        }

        @Override // net.minecraft.util.profiling.metrics.MetricSampler.ThresholdTest
        public boolean test(final double value) {
            boolean result;
            if (this.previousValue == Double.NEGATIVE_INFINITY || value <= this.previousValue) {
                result = false;
            } else {
                result = (value - this.previousValue) / this.previousValue >= ((double) this.percentageIncreaseThreshold);
            }
            this.previousValue = value;
            return result;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/metrics/MetricSampler$MetricSamplerBuilder.class */
    public static class MetricSamplerBuilder<T> {
        private final String name;
        private final MetricCategory category;
        private final DoubleSupplier sampler;
        private final T context;
        private SamplingPhase samplingPhase = SamplingPhase.END_TICK;
        private Runnable beforeTick;
        private ThresholdTest thresholdTest;

        public MetricSamplerBuilder(final String name, final MetricCategory category, final ToDoubleFunction<T> sampler, final T context) {
            this.name = name;
            this.category = category;
            this.sampler = () -> {
                return sampler.applyAsDouble(context);
            };
            this.context = context;
        }

        public MetricSamplerBuilder<T> withBeforeTick(final Consumer<T> beforeTick) {
            this.beforeTick = () -> {
                beforeTick.accept(this.context);
            };
            return this;
        }

        public MetricSamplerBuilder<T> withThresholdAlert(final ThresholdTest thresholdTest) {
            this.thresholdTest = thresholdTest;
            return this;
        }

        public MetricSamplerBuilder<T> withSamplingPhase(final SamplingPhase samplingPhase) {
            this.samplingPhase = samplingPhase;
            return this;
        }

        public MetricSampler build() {
            return new MetricSampler(this.name, this.samplingPhase, this.category, this.sampler, this.beforeTick, this.thresholdTest);
        }
    }
}
