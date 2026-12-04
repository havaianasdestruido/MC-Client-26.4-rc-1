package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: client (1).jar:net/minecraft/nbt/IntArrayTag.class */
public final class IntArrayTag implements CollectionTag {
    private static final int SELF_SIZE_IN_BYTES = 24;
    public static final TagType<IntArrayTag> TYPE = new TagType.VariableSize<IntArrayTag>() { // from class: net.minecraft.nbt.IntArrayTag.1
        @Override // net.minecraft.nbt.TagType
        public IntArrayTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
            return new IntArrayTag(readAccounted(input, accounter));
        }

        @Override // net.minecraft.nbt.TagType
        public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            return output.visit(readAccounted(input, accounter));
        }

        private static int[] readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.accountBytes(24L);
            int length = input.readInt();
            accounter.accountBytes(4L, length);
            int[] data = new int[length];
            for (int i = 0; i < length; i++) {
                data[i] = input.readInt();
            }
            return data;
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            input.skipBytes(input.readInt() * 4);
        }

        @Override // net.minecraft.nbt.TagType
        public String getName() {
            return "INT[]";
        }

        @Override // net.minecraft.nbt.TagType
        public String getPrettyName() {
            return "TAG_Int_Array";
        }
    };
    private int[] data;

    public IntArrayTag(final int[] data) {
        this.data = data;
    }

    @Override // net.minecraft.nbt.Tag
    public void write(final DataOutput output) throws IOException {
        int[] iArr;
        output.writeInt(this.data.length);
        for (int i : this.data) {
            output.writeInt(i);
        }
    }

    @Override // net.minecraft.nbt.Tag
    public int sizeInBytes() {
        return 24 + (4 * this.data.length);
    }

    @Override // net.minecraft.nbt.Tag
    public byte getId() {
        return (byte) 11;
    }

    @Override // net.minecraft.nbt.Tag
    public TagType<IntArrayTag> getType() {
        return TYPE;
    }

    @Override // net.minecraft.nbt.Tag
    public String toString() {
        StringTagVisitor visitor = new StringTagVisitor();
        visitor.visitIntArray(this);
        return visitor.build();
    }

    @Override // net.minecraft.nbt.Tag
    public IntArrayTag copy() {
        int[] cp = new int[this.data.length];
        System.arraycopy(this.data, 0, cp, 0, this.data.length);
        return new IntArrayTag(cp);
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof IntArrayTag) {
            IntArrayTag intArrayTag = (IntArrayTag) obj;
            if (Arrays.equals(this.data, intArrayTag.data)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return Arrays.hashCode(this.data);
    }

    public int[] getAsIntArray() {
        return this.data;
    }

    @Override // net.minecraft.nbt.Tag
    public void accept(final TagVisitor visitor) {
        visitor.visitIntArray(this);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public int size() {
        return this.data.length;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public IntTag get(final int index) {
        return IntTag.valueOf(this.data[index]);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean setTag(final int index, final Tag tag) {
        if (tag instanceof NumericTag) {
            NumericTag numeric = (NumericTag) tag;
            this.data[index] = numeric.intValue();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean addTag(final int index, final Tag tag) {
        if (tag instanceof NumericTag) {
            NumericTag numeric = (NumericTag) tag;
            this.data = ArrayUtils.add(this.data, index, numeric.intValue());
            return true;
        }
        return false;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public IntTag remove(final int index) {
        int prev = this.data[index];
        this.data = ArrayUtils.remove(this.data, index);
        return IntTag.valueOf(prev);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public void clear() {
        this.data = new int[0];
    }

    @Override // net.minecraft.nbt.Tag
    public Optional<int[]> asIntArray() {
        return Optional.of(this.data);
    }

    @Override // net.minecraft.nbt.Tag
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.data);
    }
}
