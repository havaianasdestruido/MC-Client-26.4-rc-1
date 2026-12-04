package net.minecraft.util;

import java.util.Arrays;
import java.util.function.IntConsumer;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import org.apache.commons.lang3.Validate;

/* loaded from: client (1).jar:net/minecraft/util/SimpleBitStorage.class */
public class SimpleBitStorage implements BitStorage {
    private static final int[] MAGIC = {-1, -1, 0, ChunkSkyLightSources.NEGATIVE_INFINITY, 0, 0, 1431655765, 1431655765, 0, ChunkSkyLightSources.NEGATIVE_INFINITY, 0, 1, 858993459, 858993459, 0, 715827882, 715827882, 0, 613566756, 613566756, 0, ChunkSkyLightSources.NEGATIVE_INFINITY, 0, 2, 477218588, 477218588, 0, 429496729, 429496729, 0, 390451572, 390451572, 0, 357913941, 357913941, 0, 330382099, 330382099, 0, 306783378, 306783378, 0, 286331153, 286331153, 0, ChunkSkyLightSources.NEGATIVE_INFINITY, 0, 3, 252645135, 252645135, 0, 238609294, 238609294, 0, 226050910, 226050910, 0, 214748364, 214748364, 0, 204522252, 204522252, 0, 195225786, 195225786, 0, 186737708, 186737708, 0, 178956970, 178956970, 0, 171798691, 171798691, 0, 165191049, 165191049, 0, 159072862, 159072862, 0, 153391689, 153391689, 0, 148102320, 148102320, 0, 143165576, 143165576, 0, 138547332, 138547332, 0, ChunkSkyLightSources.NEGATIVE_INFINITY, 0, 4, 130150524, 130150524, 0, 126322567, 126322567, 0, 122713351, 122713351, 0, 119304647, 119304647, 0, 116080197, 116080197, 0, 113025455, 113025455, 0, 110127366, 110127366, 0, 107374182, 107374182, 0, 104755299, 104755299, 0, 102261126, 102261126, 0, 99882960, 99882960, 0, 97612893, 97612893, 0, 95443717, 95443717, 0, 93368854, 93368854, 0, 91382282, 91382282, 0, 89478485, 89478485, 0, 87652393, 87652393, 0, 85899345, 85899345, 0, 84215045, 84215045, 0, 82595524, 82595524, 0, 81037118, 81037118, 0, 79536431, 79536431, 0, 78090314, 78090314, 0, 76695844, 76695844, 0, 75350303, 75350303, 0, 74051160, 74051160, 0, 72796055, 72796055, 0, 71582788, 71582788, 0, 70409299, 70409299, 0, 69273666, 69273666, 0, 68174084, 68174084, 0, ChunkSkyLightSources.NEGATIVE_INFINITY, 0, 5};
    private final long[] data;
    private final int bits;
    private final long mask;
    private final int size;
    private final int valuesPerLong;
    private final int divideMul;
    private final int divideAdd;
    private final int divideShift;

    /* loaded from: client (1).jar:net/minecraft/util/SimpleBitStorage$InitializationException.class */
    public static class InitializationException extends RuntimeException {
        private InitializationException(final String message) {
            super(message);
        }
    }

    public SimpleBitStorage(final int bits, final int size, final int[] values) {
        this(bits, size);
        int inputOffset;
        int outputIndex = 0;
        int i = 0;
        while (true) {
            inputOffset = i;
            if (inputOffset > size - this.valuesPerLong) {
                break;
            }
            long packedValue = 0;
            for (int indexInLong = this.valuesPerLong - 1; indexInLong >= 0; indexInLong--) {
                packedValue = (packedValue << bits) | (values[inputOffset + indexInLong] & this.mask);
            }
            int i2 = outputIndex;
            outputIndex++;
            this.data[i2] = packedValue;
            i = inputOffset + this.valuesPerLong;
        }
        int remainderCount = size - inputOffset;
        if (remainderCount > 0) {
            long lastPackedValue = 0;
            for (int indexInLong2 = remainderCount - 1; indexInLong2 >= 0; indexInLong2--) {
                lastPackedValue = (lastPackedValue << bits) | (values[inputOffset + indexInLong2] & this.mask);
            }
            this.data[outputIndex] = lastPackedValue;
        }
    }

    public SimpleBitStorage(final int bits, final int size) {
        this(bits, size, (long[]) null);
    }

    public SimpleBitStorage(final int bits, final int size, final long[] data) {
        Validate.inclusiveBetween(1L, 32L, bits);
        this.size = size;
        this.bits = bits;
        this.mask = (1 << bits) - 1;
        this.valuesPerLong = (char) (64 / bits);
        int row = 3 * (this.valuesPerLong - 1);
        this.divideMul = MAGIC[row + 0];
        this.divideAdd = MAGIC[row + 1];
        this.divideShift = MAGIC[row + 2];
        int requiredLength = ((size + this.valuesPerLong) - 1) / this.valuesPerLong;
        if (data != null) {
            if (data.length != requiredLength) {
                throw new InitializationException("Invalid length given for storage, got: " + data.length + " but expected: " + requiredLength);
            }
            this.data = data;
            return;
        }
        this.data = new long[requiredLength];
    }

    private int cellIndex(final int bitIndex) {
        long mul = Integer.toUnsignedLong(this.divideMul);
        long add = Integer.toUnsignedLong(this.divideAdd);
        return (int) ((((bitIndex * mul) + add) >> 32) >> this.divideShift);
    }

    @Override // net.minecraft.util.BitStorage
    public int getAndSet(final int index, final int value) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        Validate.inclusiveBetween(0L, this.mask, value);
        int cellIndex = cellIndex(index);
        long cellValue = this.data[cellIndex];
        int bitIndex = (index - (cellIndex * this.valuesPerLong)) * this.bits;
        int oldValue = (int) ((cellValue >> bitIndex) & this.mask);
        this.data[cellIndex] = (cellValue & ((this.mask << bitIndex) ^ (-1))) | ((value & this.mask) << bitIndex);
        return oldValue;
    }

    @Override // net.minecraft.util.BitStorage
    public void set(final int index, final int value) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        Validate.inclusiveBetween(0L, this.mask, value);
        int cellIndex = cellIndex(index);
        long cellValue = this.data[cellIndex];
        int bitIndex = (index - (cellIndex * this.valuesPerLong)) * this.bits;
        this.data[cellIndex] = (cellValue & ((this.mask << bitIndex) ^ (-1))) | ((value & this.mask) << bitIndex);
    }

    @Override // net.minecraft.util.BitStorage
    public void fill(final int value) {
        Validate.inclusiveBetween(0L, this.mask, value);
        long cellValue = value & this.mask;
        int offset = this.bits;
        do {
            cellValue |= cellValue << offset;
            offset <<= 1;
        } while (offset < 64);
        Arrays.fill(this.data, cellValue);
    }

    @Override // net.minecraft.util.BitStorage
    public int get(final int index) {
        Validate.inclusiveBetween(0L, this.size - 1, index);
        int cellIndex = cellIndex(index);
        long cellValue = this.data[cellIndex];
        int bitIndex = (index - (cellIndex * this.valuesPerLong)) * this.bits;
        return (int) ((cellValue >> bitIndex) & this.mask);
    }

    @Override // net.minecraft.util.BitStorage
    public long[] getRaw() {
        return this.data;
    }

    @Override // net.minecraft.util.BitStorage
    public int getSize() {
        return this.size;
    }

    @Override // net.minecraft.util.BitStorage
    public int getBits() {
        return this.bits;
    }

    @Override // net.minecraft.util.BitStorage
    public void getAll(final IntConsumer output) {
        int count = 0;
        long[] jArr = this.data;
        int length = jArr.length;
        for (int i = 0; i < length; i++) {
            long cellValue = jArr[i];
            for (int value = 0; value < this.valuesPerLong; value++) {
                output.accept((int) (cellValue & this.mask));
                cellValue >>= this.bits;
                count++;
                if (count >= this.size) {
                    return;
                }
            }
        }
    }

    @Override // net.minecraft.util.BitStorage
    public void unpack(final int[] output) {
        int dataLength = this.data.length;
        int outputOffset = 0;
        for (int i = 0; i < dataLength - 1; i++) {
            long cellValue = this.data[i];
            for (int indexInLong = 0; indexInLong < this.valuesPerLong; indexInLong++) {
                output[outputOffset + indexInLong] = (int) (cellValue & this.mask);
                cellValue >>= this.bits;
            }
            outputOffset += this.valuesPerLong;
        }
        int remainder = this.size - outputOffset;
        if (remainder > 0) {
            long cellValue2 = this.data[dataLength - 1];
            for (int indexInLong2 = 0; indexInLong2 < remainder; indexInLong2++) {
                output[outputOffset + indexInLong2] = (int) (cellValue2 & this.mask);
                cellValue2 >>= this.bits;
            }
        }
    }

    @Override // net.minecraft.util.BitStorage
    public BitStorage copy() {
        return new SimpleBitStorage(this.bits, this.size, (long[]) this.data.clone());
    }
}
