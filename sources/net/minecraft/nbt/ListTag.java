package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;

/* loaded from: client (1).jar:net/minecraft/nbt/ListTag.class */
public final class ListTag extends AbstractList<Tag> implements CollectionTag {
    private static final String WRAPPER_MARKER = "";
    private static final int SELF_SIZE_IN_BYTES = 36;
    public static final TagType<ListTag> TYPE = new TagType.VariableSize<ListTag>() { // from class: net.minecraft.nbt.ListTag.1
        @Override // net.minecraft.nbt.TagType
        public ListTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.pushDepth();
            try {
                ListTag loadList = loadList(input, accounter);
                accounter.popDepth();
                return loadList;
            } catch (Throwable th) {
                accounter.popDepth();
                throw th;
            }
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r1v5, types: [net.minecraft.nbt.Tag] */
        private static ListTag loadList(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.accountBytes(36L);
            byte typeId = input.readByte();
            int count = readListCount(input);
            if (typeId == 0 && count > 0) {
                throw new NbtFormatException("Missing type on ListTag");
            }
            accounter.accountBytes(4L, count);
            TagType<?> type = TagTypes.getType(typeId);
            ListTag list = new ListTag(new ArrayList(count));
            for (int i = 0; i < count; i++) {
                list.addAndUnwrap(type.load(input, accounter));
            }
            return list;
        }

        @Override // net.minecraft.nbt.TagType
        public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            accounter.pushDepth();
            try {
                StreamTagVisitor.ValueResult parseList = parseList(input, output, accounter);
                accounter.popDepth();
                return parseList;
            } catch (Throwable th) {
                accounter.popDepth();
                throw th;
            }
        }

        private static StreamTagVisitor.ValueResult parseList(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            accounter.accountBytes(36L);
            TagType<?> elementType = TagTypes.getType(input.readByte());
            int count = readListCount(input);
            switch (AnonymousClass2.$SwitchMap$net$minecraft$nbt$StreamTagVisitor$ValueResult[output.visitList(elementType, count).ordinal()]) {
                case 1:
                    return StreamTagVisitor.ValueResult.HALT;
                case 2:
                    elementType.skip(input, count, accounter);
                    return output.visitContainerEnd();
                default:
                    accounter.accountBytes(4L, count);
                    int i = 0;
                    while (true) {
                        if (i < count) {
                            switch (AnonymousClass2.$SwitchMap$net$minecraft$nbt$StreamTagVisitor$EntryResult[output.visitElement(elementType, i).ordinal()]) {
                                case 1:
                                    return StreamTagVisitor.ValueResult.HALT;
                                case 2:
                                    elementType.skip(input, accounter);
                                    break;
                                case 3:
                                    elementType.skip(input, accounter);
                                    break;
                                default:
                                    switch (AnonymousClass2.$SwitchMap$net$minecraft$nbt$StreamTagVisitor$ValueResult[elementType.parse(input, output, accounter).ordinal()]) {
                                        case 1:
                                            return StreamTagVisitor.ValueResult.HALT;
                                        case 2:
                                            break;
                                    }
                            }
                            i++;
                        }
                    }
                    int amountToSkip = (count - 1) - i;
                    if (amountToSkip > 0) {
                        elementType.skip(input, amountToSkip, accounter);
                    }
                    return output.visitContainerEnd();
            }
        }

        private static int readListCount(final DataInput input) throws IOException {
            int count = input.readInt();
            if (count < 0) {
                throw new NbtFormatException("ListTag length cannot be negative: " + count);
            }
            return count;
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.pushDepth();
            try {
                TagType<?> type = TagTypes.getType(input.readByte());
                int count = input.readInt();
                type.skip(input, count, accounter);
                accounter.popDepth();
            } catch (Throwable th) {
                accounter.popDepth();
                throw th;
            }
        }

        @Override // net.minecraft.nbt.TagType
        public String getName() {
            return "LIST";
        }

        @Override // net.minecraft.nbt.TagType
        public String getPrettyName() {
            return "TAG_List";
        }
    };
    private final List<Tag> list;

    public ListTag() {
        this(new ArrayList());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ListTag(final List<Tag> list) {
        this.list = list;
    }

    private static Tag tryUnwrap(final CompoundTag tag) {
        Tag value;
        if (tag.size() == 1 && (value = tag.get("")) != null) {
            return value;
        }
        return tag;
    }

    private static boolean isWrapper(final CompoundTag tag) {
        return tag.size() == 1 && tag.contains("");
    }

    private static Tag wrapIfNeeded(final byte elementType, final Tag tag) {
        if (elementType != 10) {
            return tag;
        }
        if (tag instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag) tag;
            if (!isWrapper(compoundTag)) {
                return compoundTag;
            }
        }
        return wrapElement(tag);
    }

    private static CompoundTag wrapElement(final Tag tag) {
        return new CompoundTag(Map.of("", tag));
    }

    @Override // net.minecraft.nbt.Tag
    public void write(final DataOutput output) throws IOException {
        byte elementType = identifyRawElementType();
        output.writeByte(elementType);
        output.writeInt(this.list.size());
        for (Tag element : this.list) {
            wrapIfNeeded(elementType, element).write(output);
        }
    }

    @VisibleForTesting
    byte identifyRawElementType() {
        byte homogenousType = 0;
        for (Tag element : this.list) {
            byte elementType = element.getId();
            if (homogenousType == 0) {
                homogenousType = elementType;
            } else if (homogenousType != elementType) {
                return (byte) 10;
            }
        }
        return homogenousType;
    }

    public void addAndUnwrap(final Tag tag) {
        if (tag instanceof CompoundTag) {
            CompoundTag compound = (CompoundTag) tag;
            add(tryUnwrap(compound));
            return;
        }
        add(tag);
    }

    @Override // net.minecraft.nbt.Tag
    public int sizeInBytes() {
        int size = 36 + (4 * this.list.size());
        for (Tag child : this.list) {
            size += child.sizeInBytes();
        }
        return size;
    }

    @Override // net.minecraft.nbt.Tag
    public byte getId() {
        return (byte) 9;
    }

    @Override // net.minecraft.nbt.Tag
    public TagType<ListTag> getType() {
        return TYPE;
    }

    @Override // java.util.AbstractCollection, net.minecraft.nbt.Tag
    public String toString() {
        StringTagVisitor visitor = new StringTagVisitor();
        visitor.visitList(this);
        return visitor.build();
    }

    @Override // java.util.AbstractList, java.util.List
    public Tag remove(final int index) {
        return this.list.remove(index);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List, net.minecraft.nbt.CollectionTag
    public boolean isEmpty() {
        return this.list.isEmpty();
    }

    public Optional<CompoundTag> getCompound(final int index) {
        Tag nullable = getNullable(index);
        if (nullable instanceof CompoundTag) {
            CompoundTag tag = (CompoundTag) nullable;
            return Optional.of(tag);
        }
        return Optional.empty();
    }

    public CompoundTag getCompoundOrEmpty(final int index) {
        return getCompound(index).orElseGet(CompoundTag::new);
    }

    public Optional<ListTag> getList(final int index) {
        Tag nullable = getNullable(index);
        if (nullable instanceof ListTag) {
            ListTag tag = (ListTag) nullable;
            return Optional.of(tag);
        }
        return Optional.empty();
    }

    public ListTag getListOrEmpty(final int index) {
        return getList(index).orElseGet(ListTag::new);
    }

    public Optional<Short> getShort(final int index) {
        return getOptional(index).flatMap((v0) -> {
            return v0.asShort();
        });
    }

    public short getShortOr(final int index, final short defaultValue) {
        Tag nullable = getNullable(index);
        if (nullable instanceof NumericTag) {
            NumericTag tag = (NumericTag) nullable;
            return tag.shortValue();
        }
        return defaultValue;
    }

    public Optional<Integer> getInt(final int index) {
        return getOptional(index).flatMap((v0) -> {
            return v0.asInt();
        });
    }

    public int getIntOr(final int index, final int defaultValue) {
        Tag nullable = getNullable(index);
        if (nullable instanceof NumericTag) {
            NumericTag tag = (NumericTag) nullable;
            return tag.intValue();
        }
        return defaultValue;
    }

    public Optional<int[]> getIntArray(final int index) {
        Tag nullable = getNullable(index);
        if (nullable instanceof IntArrayTag) {
            IntArrayTag tag = (IntArrayTag) nullable;
            return Optional.of(tag.getAsIntArray());
        }
        return Optional.empty();
    }

    public Optional<long[]> getLongArray(final int index) {
        Tag nullable = getNullable(index);
        if (nullable instanceof LongArrayTag) {
            LongArrayTag tag = (LongArrayTag) nullable;
            return Optional.of(tag.getAsLongArray());
        }
        return Optional.empty();
    }

    public Optional<Double> getDouble(final int index) {
        return getOptional(index).flatMap((v0) -> {
            return v0.asDouble();
        });
    }

    public double getDoubleOr(final int index, final double defaultValue) {
        Tag nullable = getNullable(index);
        if (nullable instanceof NumericTag) {
            NumericTag tag = (NumericTag) nullable;
            return tag.doubleValue();
        }
        return defaultValue;
    }

    public Optional<Float> getFloat(final int index) {
        return getOptional(index).flatMap((v0) -> {
            return v0.asFloat();
        });
    }

    public float getFloatOr(final int index, final float defaultValue) {
        Tag nullable = getNullable(index);
        if (nullable instanceof NumericTag) {
            NumericTag tag = (NumericTag) nullable;
            return tag.floatValue();
        }
        return defaultValue;
    }

    public Optional<String> getString(final int index) {
        return getOptional(index).flatMap((v0) -> {
            return v0.asString();
        });
    }

    public String getStringOr(final int index, final String defaultValue) {
        Tag tag = getNullable(index);
        if (tag instanceof StringTag) {
            try {
                String value = ((StringTag) tag).value();
                return value;
            } catch (Throwable th) {
                throw new MatchException(th.toString(), th);
            }
        }
        return defaultValue;
    }

    private Tag getNullable(final int index) {
        if (index < 0 || index >= this.list.size()) {
            return null;
        }
        return this.list.get(index);
    }

    private Optional<Tag> getOptional(final int index) {
        return Optional.ofNullable(getNullable(index));
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List, net.minecraft.nbt.CollectionTag
    public int size() {
        return this.list.size();
    }

    @Override // java.util.AbstractList, java.util.List
    public Tag get(final int index) {
        return this.list.get(index);
    }

    @Override // java.util.AbstractList, java.util.List
    public Tag set(final int index, final Tag tag) {
        return this.list.set(index, tag);
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(final int index, final Tag tag) {
        this.list.add(index, tag);
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean setTag(final int index, final Tag tag) {
        this.list.set(index, tag);
        return true;
    }

    @Override // net.minecraft.nbt.CollectionTag
    public boolean addTag(final int index, final Tag tag) {
        this.list.add(index, tag);
        return true;
    }

    @Override // net.minecraft.nbt.Tag
    public ListTag copy() {
        List<Tag> copy = new ArrayList<>(this.list.size());
        for (Tag tag : this.list) {
            copy.add(tag.copy());
        }
        return new ListTag(copy);
    }

    @Override // net.minecraft.nbt.Tag
    public Optional<ListTag> asList() {
        return Optional.of(this);
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof ListTag) {
            ListTag listTag = (ListTag) obj;
            if (Objects.equals(this.list, listTag.list)) {
                return true;
            }
        }
        return false;
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public int hashCode() {
        return this.list.hashCode();
    }

    @Override // java.util.Collection, net.minecraft.nbt.CollectionTag
    public Stream<Tag> stream() {
        return super.stream();
    }

    public Stream<CompoundTag> compoundStream() {
        return stream().mapMulti(tag, output -> {
            if (tag instanceof CompoundTag) {
                CompoundTag compound = (CompoundTag) tag;
                output.accept(compound);
            }
        });
    }

    @Override // net.minecraft.nbt.Tag
    public void accept(final TagVisitor visitor) {
        visitor.visitList(this);
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List, net.minecraft.nbt.CollectionTag
    public void clear() {
        this.list.clear();
    }

    @Override // net.minecraft.nbt.Tag
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        byte elementType = identifyRawElementType();
        switch (visitor.visitList(TagTypes.getType(elementType), this.list.size())) {
            case HALT:
                return StreamTagVisitor.ValueResult.HALT;
            case BREAK:
                return visitor.visitContainerEnd();
            default:
                for (int i = 0; i < this.list.size(); i++) {
                    wrapIfNeeded(elementType, this.list.get(i));
                    switch (visitor.visitElement(tag.getType(), i)) {
                        case HALT:
                            return StreamTagVisitor.ValueResult.HALT;
                        case BREAK:
                            return visitor.visitContainerEnd();
                        case SKIP:
                            break;
                        default:
                            switch (tag.accept(visitor)) {
                                case HALT:
                                    return StreamTagVisitor.ValueResult.HALT;
                                case BREAK:
                                    return visitor.visitContainerEnd();
                            }
                    }
                }
                return visitor.visitContainerEnd();
        }
    }
}
