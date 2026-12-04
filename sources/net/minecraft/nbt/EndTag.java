package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.nbt.StreamTagVisitor;

/* loaded from: client (1).jar:net/minecraft/nbt/EndTag.class */
public final class EndTag implements Tag {
    private static final int SELF_SIZE_IN_BYTES = 8;
    public static final TagType<EndTag> TYPE = new TagType<EndTag>() { // from class: net.minecraft.nbt.EndTag.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.nbt.TagType
        public EndTag load(final DataInput input, final NbtAccounter accounter) {
            accounter.accountBytes(8L);
            return EndTag.INSTANCE;
        }

        @Override // net.minecraft.nbt.TagType
        public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) {
            accounter.accountBytes(8L);
            return output.visitEnd();
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final int count, final NbtAccounter accounter) {
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final NbtAccounter accounter) {
        }

        @Override // net.minecraft.nbt.TagType
        public String getName() {
            return "END";
        }

        @Override // net.minecraft.nbt.TagType
        public String getPrettyName() {
            return "TAG_End";
        }
    };
    public static final EndTag INSTANCE = new EndTag();

    private EndTag() {
    }

    @Override // net.minecraft.nbt.Tag
    public void write(final DataOutput output) throws IOException {
    }

    @Override // net.minecraft.nbt.Tag
    public int sizeInBytes() {
        return 8;
    }

    @Override // net.minecraft.nbt.Tag
    public byte getId() {
        return (byte) 0;
    }

    @Override // net.minecraft.nbt.Tag
    public TagType<EndTag> getType() {
        return TYPE;
    }

    @Override // net.minecraft.nbt.Tag
    public String toString() {
        StringTagVisitor visitor = new StringTagVisitor();
        visitor.visitEnd(this);
        return visitor.build();
    }

    @Override // net.minecraft.nbt.Tag
    public EndTag copy() {
        return this;
    }

    @Override // net.minecraft.nbt.Tag
    public void accept(final TagVisitor visitor) {
        visitor.visitEnd(this);
    }

    @Override // net.minecraft.nbt.Tag
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visitEnd();
    }
}
