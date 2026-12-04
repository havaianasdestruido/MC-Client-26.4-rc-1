package net.minecraft.nbt;

import java.io.DataInput;
import java.io.IOException;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.Tag;

/* loaded from: client (1).jar:net/minecraft/nbt/TagType.class */
public interface TagType<T extends Tag> {
    T load(DataInput input, NbtAccounter accounter) throws IOException;

    StreamTagVisitor.ValueResult parse(DataInput input, StreamTagVisitor output, NbtAccounter accounter) throws IOException;

    void skip(DataInput input, int count, NbtAccounter accounter) throws IOException;

    void skip(DataInput input, NbtAccounter accounter) throws IOException;

    String getName();

    String getPrettyName();

    default void parseRoot(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
        switch (output.visitRootEntry(this)) {
            case CONTINUE:
                parse(input, output, accounter);
                return;
            case HALT:
            default:
                return;
            case BREAK:
                skip(input, accounter);
                return;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/TagType$StaticSize.class */
    public interface StaticSize<T extends Tag> extends TagType<T> {
        int size();

        @Override // net.minecraft.nbt.TagType
        default void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            input.skipBytes(size());
        }

        @Override // net.minecraft.nbt.TagType
        default void skip(final DataInput input, final int count, final NbtAccounter accounter) throws IOException {
            input.skipBytes(size() * count);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/TagType$VariableSize.class */
    public interface VariableSize<T extends Tag> extends TagType<T> {
        @Override // net.minecraft.nbt.TagType
        default void skip(final DataInput input, final int count, final NbtAccounter accounter) throws IOException {
            for (int i = 0; i < count; i++) {
                skip(input, accounter);
            }
        }
    }

    static TagType<EndTag> createInvalid(final int id) {
        return new TagType<EndTag>() { // from class: net.minecraft.nbt.TagType.1
            private IOException createException() {
                return new IOException("Invalid tag id: " + id);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // net.minecraft.nbt.TagType
            public EndTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                throw createException();
            }

            @Override // net.minecraft.nbt.TagType
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
                throw createException();
            }

            @Override // net.minecraft.nbt.TagType
            public void skip(final DataInput input, final int count, final NbtAccounter accounter) throws IOException {
                throw createException();
            }

            @Override // net.minecraft.nbt.TagType
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
                throw createException();
            }

            @Override // net.minecraft.nbt.TagType
            public String getName() {
                return "INVALID[" + id + "]";
            }

            @Override // net.minecraft.nbt.TagType
            public String getPrettyName() {
                return "UNKNOWN_" + id;
            }
        };
    }
}
