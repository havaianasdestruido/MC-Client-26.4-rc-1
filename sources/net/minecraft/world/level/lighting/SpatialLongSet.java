package net.minecraft.world.level.lighting;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.NoSuchElementException;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/SpatialLongSet.class */
public class SpatialLongSet extends LongLinkedOpenHashSet {
    private final InternalMap map;

    public SpatialLongSet(final int expected, final float f) {
        super(expected, f);
        this.map = new InternalMap(expected / 64, f);
    }

    @VisibleForTesting
    /* loaded from: client (1).jar:net/minecraft/world/level/lighting/SpatialLongSet$InternalMap.class */
    static class InternalMap extends Long2LongLinkedOpenHashMap {
        private static final int Y_OFFSET = 0;
        private int lastPos;
        private long lastOuterKey;
        private final int minSize;
        private static final int X_BITS = Mth.log2(Level.ACROSS_THE_WHOLE_WORLD);
        private static final int Z_BITS = Mth.log2(Level.ACROSS_THE_WHOLE_WORLD);
        private static final int Y_BITS = (64 - X_BITS) - Z_BITS;
        private static final int Z_OFFSET = Y_BITS;
        private static final int X_OFFSET = Y_BITS + Z_BITS;
        private static final long OUTER_MASK = ((3 << X_OFFSET) | 3) | (3 << Z_OFFSET);

        public InternalMap(final int expected, final float f) {
            super(expected, f);
            this.lastPos = -1;
            this.minSize = expected;
        }

        @VisibleForTesting
        static long getOuterKey(final long key) {
            return key & (OUTER_MASK ^ (-1));
        }

        @VisibleForTesting
        static int getInnerKey(final long key) {
            int innerX = (int) ((key >>> X_OFFSET) & 3);
            int innerY = (int) ((key >>> 0) & 3);
            int innerZ = (int) ((key >>> Z_OFFSET) & 3);
            return (innerX << 4) | (innerZ << 2) | innerY;
        }

        @VisibleForTesting
        static long getFullKey(long outerKey, final int innerKey) {
            return outerKey | (((innerKey >>> 4) & 3) << X_OFFSET) | (((innerKey >>> 2) & 3) << Z_OFFSET) | (((innerKey >>> 0) & 3) << 0);
        }

        public boolean addBit(final long key) {
            int pos;
            long outerKey = getOuterKey(key);
            int innerKey = getInnerKey(key);
            long bitMask = 1 << innerKey;
            if (outerKey == 0) {
                if (this.containsNullKey) {
                    return replaceBit(this.n, bitMask);
                }
                this.containsNullKey = true;
                pos = this.n;
            } else if (this.lastPos != -1 && outerKey == this.lastOuterKey) {
                return replaceBit(this.lastPos, bitMask);
            } else {
                long[] keys = this.key;
                pos = ((int) HashCommon.mix(outerKey)) & this.mask;
                long j = keys[pos];
                while (true) {
                    long curr = j;
                    if (curr == 0) {
                        break;
                    } else if (curr == outerKey) {
                        this.lastPos = pos;
                        this.lastOuterKey = outerKey;
                        return replaceBit(pos, bitMask);
                    } else {
                        pos = (pos + 1) & this.mask;
                        j = keys[pos];
                    }
                }
            }
            this.key[pos] = outerKey;
            this.value[pos] = bitMask;
            if (this.size == 0) {
                int i = pos;
                this.last = i;
                this.first = i;
                this.link[pos] = -1;
            } else {
                long[] jArr = this.link;
                int i2 = this.last;
                jArr[i2] = jArr[i2] ^ ((this.link[this.last] ^ (pos & 4294967295L)) & 4294967295L);
                this.link[pos] = ((this.last & 4294967295L) << 32) | 4294967295L;
                this.last = pos;
            }
            int i3 = this.size;
            this.size = i3 + 1;
            if (i3 >= this.maxFill) {
                rehash(HashCommon.arraySize(this.size + 1, this.f));
                return false;
            }
            return false;
        }

        private boolean replaceBit(final int pos, final long bitMask) {
            boolean oldValue = (this.value[pos] & bitMask) != 0;
            long[] jArr = this.value;
            jArr[pos] = jArr[pos] | bitMask;
            return oldValue;
        }

        public boolean removeBit(final long key) {
            long outerKey = getOuterKey(key);
            int innerKey = getInnerKey(key);
            long bitMask = 1 << innerKey;
            if (outerKey == 0) {
                if (this.containsNullKey) {
                    return removeFromNullEntry(bitMask);
                }
                return false;
            } else if (this.lastPos != -1 && outerKey == this.lastOuterKey) {
                return removeFromEntry(this.lastPos, bitMask);
            } else {
                long[] keys = this.key;
                int pos = ((int) HashCommon.mix(outerKey)) & this.mask;
                long j = keys[pos];
                while (true) {
                    long curr = j;
                    if (curr == 0) {
                        return false;
                    }
                    if (outerKey == curr) {
                        this.lastPos = pos;
                        this.lastOuterKey = outerKey;
                        return removeFromEntry(pos, bitMask);
                    }
                    pos = (pos + 1) & this.mask;
                    j = keys[pos];
                }
            }
        }

        private boolean removeFromNullEntry(final long bitMask) {
            if ((this.value[this.n] & bitMask) == 0) {
                return false;
            }
            long[] jArr = this.value;
            int i = this.n;
            jArr[i] = jArr[i] & (bitMask ^ (-1));
            if (this.value[this.n] != 0) {
                return true;
            }
            this.containsNullKey = false;
            this.size--;
            fixPointers(this.n);
            if (this.size < this.maxFill / 4 && this.n > 16) {
                rehash(this.n / 2);
                return true;
            }
            return true;
        }

        private boolean removeFromEntry(final int pos, final long bitMask) {
            if ((this.value[pos] & bitMask) == 0) {
                return false;
            }
            long[] jArr = this.value;
            jArr[pos] = jArr[pos] & (bitMask ^ (-1));
            if (this.value[pos] != 0) {
                return true;
            }
            this.lastPos = -1;
            this.size--;
            fixPointers(pos);
            shiftKeys(pos);
            if (this.size < this.maxFill / 4 && this.n > 16) {
                rehash(this.n / 2);
                return true;
            }
            return true;
        }

        public long removeFirstBit() {
            if (this.size == 0) {
                throw new NoSuchElementException();
            }
            int pos = this.first;
            long outerKey = this.key[pos];
            int innerKey = Long.numberOfTrailingZeros(this.value[pos]);
            long[] jArr = this.value;
            jArr[pos] = jArr[pos] & ((1 << innerKey) ^ (-1));
            if (this.value[pos] == 0) {
                removeFirstLong();
                this.lastPos = -1;
            }
            return getFullKey(outerKey, innerKey);
        }

        protected void rehash(final int newN) {
            if (newN > this.minSize) {
                super.rehash(newN);
            }
        }
    }

    public boolean add(final long k) {
        return this.map.addBit(k);
    }

    public boolean rem(final long k) {
        return this.map.removeBit(k);
    }

    public long removeFirstLong() {
        return this.map.removeFirstBit();
    }

    public int size() {
        throw new UnsupportedOperationException();
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }
}
