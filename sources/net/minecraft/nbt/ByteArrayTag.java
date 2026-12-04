package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: client (1).jar:net/minecraft/nbt/ByteArrayTag.class */
public final class ByteArrayTag implements CollectionTag {
    private static final int SELF_SIZE_IN_BYTES = 24;
    public static final TagType<ByteArrayTag> TYPE = new TagType.VariableSize<ByteArrayTag>() { // from class: net.minecraft.nbt.ByteArrayTag.1
        @Override // net.minecraft.nbt.TagType
        public ByteArrayTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
            return new ByteArrayTag(readAccounted(input, accounter));
        }

        @Override // net.minecraft.nbt.TagType
        public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            return output.visit(readAccounted(input, accounter));
        }

        private static byte[] readAccounted(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.accountBytes(24L);
            int length = input.readInt();
            accounter.accountBytes(1L, length);
            byte[] data = new byte[length];
            input.readFully(data);
            return data;
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            input.skipBytes(input.readInt() * 1);
        }

        @Override // net.minecraft.nbt.TagType
        public String getName() {
            return "BYTE[]";
        }

        @Override // net.minecraft.nbt.TagType
        public String getPrettyName() {
            return "TAG_Byte_Array";
        }
    };
    private byte[] data;

    public ByteArrayTag(final byte[] data) {
        this.data = data;
    }

    @Override // net.minecraft.nbt.Tag
    public void write(final DataOutput output) throws IOException {
        output.writeInt(this.data.length);
        output.write(this.data);
    }

    @Override // net.minecraft.nbt.Tag
    public int sizeInBytes() {
        return 24 + (1 * this.data.length);
    }

    @Override // net.minecraft.nbt.Tag
    public byte getId() {
        return (byte) 7;
    }

    @Override // net.minecraft.nbt.Tag
    public TagType<ByteArrayTag> getType() {
        return TYPE;
    }

    @Override // net.minecraft.nbt.Tag
    public String toString() {
        StringTagVisitor visitor = new StringTagVisitor();
        visitor.visitByteArray(this);
        return visitor.build();
    }

    @Override // net.minecraft.nbt.Tag
    public Tag copy() {
        byte[] cp = new byte[this.data.length];
        System.arraycopy(this.data, 0, cp, 0, this.data.length);
        return new ByteArrayTag(cp);
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof ByteArrayTag) {
            ByteArrayTag byteArrayTag = (ByteArrayTag) obj;
            if (Arrays.equals(this.data, byteArrayTag.data)) {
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
        visitor.visitByteArray(this);
    }

    public byte[] getAsByteArray() {
        return this.data;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public int size() {
        return this.data.length;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public ByteTag get(final int index) {
        return ByteTag.valueOf(this.data[index]);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean setTag(final int index, final Tag tag) {
        if (tag instanceof NumericTag) {
            NumericTag numeric = (NumericTag) tag;
            this.data[index] = numeric.byteValue();
            return true;
        }
        return false;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean addTag(final int index, final Tag tag) {
        if (tag instanceof NumericTag) {
            NumericTag numeric = (NumericTag) tag;
            this.data = ArrayUtils.add(this.data, index, numeric.byteValue());
            return true;
        }
        return false;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public ByteTag remove(final int index) {
        byte prev = this.data[index];
        this.data = ArrayUtils.remove(this.data, index);
        return ByteTag.valueOf(prev);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public void clear() {
        this.data = new byte[0];
    }

    @Override // net.minecraft.nbt.Tag
    public Optional<byte[]> asByteArray() {
        return Optional.of(this.data);
    }

    @Override // net.minecraft.nbt.Tag
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.data);
    }
}
