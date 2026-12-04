package net.minecraft.util.debugchart;

/* loaded from: client (1).jar:net/minecraft/util/debugchart/LocalSampleLogger.class */
public class LocalSampleLogger extends AbstractSampleLogger implements SampleStorage {
    public static final int CAPACITY = 240;
    private final long[][] samples;
    private int start;
    private int size;

    public LocalSampleLogger(final int dimensions) {
        this(dimensions, new long[dimensions]);
    }

    public LocalSampleLogger(final int dimensions, final long[] defaults) {
        super(dimensions, defaults);
        this.samples = new long[240][dimensions];
    }

    @Override // net.minecraft.util.debugchart.AbstractSampleLogger
    protected void useSample() {
        int nextIndex = wrapIndex(this.start + this.size);
        System.arraycopy(this.sample, 0, this.samples[nextIndex], 0, this.sample.length);
        if (this.size < 240) {
            this.size++;
        } else {
            this.start = wrapIndex(this.start + 1);
        }
    }

    @Override // net.minecraft.util.debugchart.SampleStorage
    public int capacity() {
        return this.samples.length;
    }

    @Override // net.minecraft.util.debugchart.SampleStorage
    public int size() {
        return this.size;
    }

    @Override // net.minecraft.util.debugchart.SampleStorage
    public long get(final int index) {
        return get(index, 0);
    }

    @Override // net.minecraft.util.debugchart.SampleStorage
    public long get(final int index, final int dimension) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException(index + " out of bounds for length " + this.size);
        }
        long[] sampleArray = this.samples[wrapIndex(this.start + index)];
        if (dimension < 0 || dimension >= sampleArray.length) {
            throw new IndexOutOfBoundsException(dimension + " out of bounds for dimensions " + sampleArray.length);
        }
        return sampleArray[dimension];
    }

    private int wrapIndex(final int index) {
        return index % 240;
    }

    @Override // net.minecraft.util.debugchart.SampleStorage
    public void reset() {
        this.start = 0;
        this.size = 0;
    }
}
