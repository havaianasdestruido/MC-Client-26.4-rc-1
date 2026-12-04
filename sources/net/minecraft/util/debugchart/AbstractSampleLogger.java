package net.minecraft.util.debugchart;

/* loaded from: client (1).jar:net/minecraft/util/debugchart/AbstractSampleLogger.class */
public abstract class AbstractSampleLogger implements SampleLogger {
    protected final long[] defaults;
    protected final long[] sample;

    protected abstract void useSample();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSampleLogger(final int dimensions, final long[] defaults) {
        if (defaults.length != dimensions) {
            throw new IllegalArgumentException("defaults have incorrect length of " + defaults.length);
        }
        this.sample = new long[dimensions];
        this.defaults = defaults;
    }

    @Override // net.minecraft.util.debugchart.SampleLogger
    public void logFullSample(final long[] sample) {
        System.arraycopy(sample, 0, this.sample, 0, sample.length);
        useSample();
        resetSample();
    }

    @Override // net.minecraft.util.debugchart.SampleLogger
    public void logSample(final long sample) {
        this.sample[0] = sample;
        useSample();
        resetSample();
    }

    @Override // net.minecraft.util.debugchart.SampleLogger
    public void logPartialSample(final long sample, final int dimension) {
        if (dimension < 1 || dimension >= this.sample.length) {
            throw new IndexOutOfBoundsException(dimension + " out of bounds for dimensions " + this.sample.length);
        }
        this.sample[dimension] = sample;
    }

    protected void resetSample() {
        System.arraycopy(this.defaults, 0, this.sample, 0, this.defaults.length);
    }
}
