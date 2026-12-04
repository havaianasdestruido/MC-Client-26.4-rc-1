package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: client (1).jar:net/minecraft/nbt/LongArrayTag.class */
public final class LongArrayTag implements CollectionTag {
    private static final int SELF_SIZE_IN_BYTES = 24;
    public static final TagType<LongArrayTag> TYPE = new TagType.VariableSize<LongArrayTag>() { // from class: net.minecraft.nbt.LongArrayTag.1
        @Override // net.minecraft.nbt.TagType
        public LongArrayTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
            return new LongArrayTag(readAccounted(input, accounter));
        }

        @Override // net.minecraft.nbt.TagType
        public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            return output.visit(readAccounted(input, accounter));
        }

        private static long[] readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.accountBytes(24L);
            int length = input.readInt();
            accounter.accountBytes(8L, length);
            long[] data = new long[length];
            for (int i = 0; i < length; i++) {
                data[i] = input.readLong();
            }
            return data;
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            input.skipBytes(input.readInt() * 8);
        }

        @Override // net.minecraft.nbt.TagType
        public String getName() {
            return "LONG[]";
        }

        @Override // net.minecraft.nbt.TagType
        public String getPrettyName() {
            return "TAG_Long_Array";
        }
    };
    private long[] data;

    public LongArrayTag(final long[] data) {
        this.data = data;
    }

    @Override // net.minecraft.nbt.Tag
    public void write(final DataOutput output) throws IOException {
        long[] jArr;
        output.writeInt(this.data.length);
        for (long i : this.data) {
            output.writeLong(i);
        }
    }

    @Override // net.minecraft.nbt.Tag
    public int sizeInBytes() {
        return 24 + (8 * this.data.length);
    }

    @Override // net.minecraft.nbt.Tag
    public byte getId() {
        return (byte) 12;
    }

    @Override // net.minecraft.nbt.Tag
    public TagType<LongArrayTag> getType() {
        return TYPE;
    }

    @Override // net.minecraft.nbt.Tag
    public String toString() {
        StringTagVisitor visitor = new StringTagVisitor();
        visitor.visitLongArray(this);
        return visitor.build();
    }

    @Override // net.minecraft.nbt.Tag
    public LongArrayTag copy() {
        long[] cp = new long[this.data.length];
        System.arraycopy(this.data, 0, cp, 0, this.data.length);
        return new LongArrayTag(cp);
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof LongArrayTag) {
            LongArrayTag longArrayTag = (LongArrayTag) obj;
            if (Arrays.equals(this.data, longArrayTag.data)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return Arrays.hashCode(this.data);
    }

    @Override // net.minecraft.nbt.Tag
    public void accept(final TagVisitor visitor) {
        visitor.visitLongArray(this);
    }

    public long[] getAsLongArray() {
        return this.data;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public int size() {
        return this.data.length;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public LongTag get(final int index) {
        return LongTag.valueOf(this.data[index]);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean setTag(final int index, final Tag tag) {
        if (tag instanceof NumericTag) {
            NumericTag numeric = (NumericTag) tag;
            this.data[index] = numeric.longValue();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean addTag(final int index, final Tag tag) {
        if (tag instanceof NumericTag) {
            NumericTag numeric = (NumericTag) tag;
            this.data = ArrayUtils.add(this.data, index, numeric.longValue());
            return true;
        }
        return false;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public LongTag remove(final int index) {
        long prev = this.data[index];
        this.data = ArrayUtils.remove(this.data, index);
        return LongTag.valueOf(prev);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public void clear() {
        this.data = new long[0];
    }

    @Override // net.minecraft.nbt.Tag
    public Optional<long[]> asLongArray() {
        return Optional.of(this.data);
    }

    @Override // net.minecraft.nbt.Tag
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.data);
    }
}
