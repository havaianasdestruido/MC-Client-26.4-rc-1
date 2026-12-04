package net.minecraft.nbt;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/nbt/CompoundTag.class */
public final class CompoundTag implements Tag {
    private static final int SELF_SIZE_IN_BYTES = 48;
    private static final int MAP_ENTRY_SIZE_IN_BYTES = 32;
    private final Map<String, Tag> tags;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<CompoundTag> CODEC = Codec.PASSTHROUGH.comapFlatMap(t -> {
        Tag tag = (Tag) t.convert(NbtOps.INSTANCE).getValue();
        if (tag instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag) tag;
            return DataResult.success(compoundTag == t.getValue() ? compoundTag.copy() : compoundTag);
        }
        return DataResult.error(() -> {
            return "Not a compound tag: " + String.valueOf(tag);
        });
    }, t2 -> {
        return new Dynamic(NbtOps.INSTANCE, t2.copy());
    });
    public static final TagType<CompoundTag> TYPE = new TagType.VariableSize<CompoundTag>() { // from class: net.minecraft.nbt.CompoundTag.1
        @Override // net.minecraft.nbt.TagType
        public CompoundTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.pushDepth();
            try {
                CompoundTag loadCompound = loadCompound(input, accounter);
                accounter.popDepth();
                return loadCompound;
            } catch (Throwable th) {
                accounter.popDepth();
                throw th;
            }
        }

        private static CompoundTag loadCompound(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.accountBytes(48L);
            Map<String, Tag> values = new HashMap<>();
            while (true) {
                byte tagType = input.readByte();
                if (tagType != 0) {
                    String key = readString(input, accounter);
                    Tag tag = CompoundTag.readNamedTagData(TagTypes.getType(tagType), key, input, accounter);
                    if (values.put(key, tag) == null) {
                        accounter.accountBytes(36L);
                    }
                } else {
                    return new CompoundTag(values);
                }
            }
        }

        @Override // net.minecraft.nbt.TagType
        public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            accounter.pushDepth();
            try {
                StreamTagVisitor.ValueResult parseCompound = parseCompound(input, output, accounter);
                accounter.popDepth();
                return parseCompound;
            } catch (Throwable th) {
                accounter.popDepth();
                throw th;
            }
        }

        private static StreamTagVisitor.ValueResult parseCompound(final DataInput input, final StreamTagVisitor output, final NbtAccounter accounter) throws IOException {
            byte tagTypeId;
            accounter.accountBytes(48L);
            while (true) {
                tagTypeId = input.readByte();
                if (tagTypeId != 0) {
                    TagType<?> tagType = TagTypes.getType(tagTypeId);
                    switch (AnonymousClass2.$SwitchMap$net$minecraft$nbt$StreamTagVisitor$EntryResult[output.visitEntry(tagType).ordinal()]) {
                        case 1:
                            return StreamTagVisitor.ValueResult.HALT;
                        case 2:
                            StringTag.skipString(input);
                            tagType.skip(input, accounter);
                            break;
                        case 3:
                            StringTag.skipString(input);
                            tagType.skip(input, accounter);
                            break;
                        default:
                            String key = readString(input, accounter);
                            switch (AnonymousClass2.$SwitchMap$net$minecraft$nbt$StreamTagVisitor$EntryResult[output.visitEntry(tagType, key).ordinal()]) {
                                case 1:
                                    return StreamTagVisitor.ValueResult.HALT;
                                case 2:
                                    tagType.skip(input, accounter);
                                    break;
                                case 3:
                                    tagType.skip(input, accounter);
                                    continue;
                                default:
                                    accounter.accountBytes(36L);
                                    switch (AnonymousClass2.$SwitchMap$net$minecraft$nbt$StreamTagVisitor$ValueResult[tagType.parse(input, output, accounter).ordinal()]) {
                                        case 1:
                                            return StreamTagVisitor.ValueResult.HALT;
                                        case 2:
                                        default:
                                            continue;
                                    }
                            }
                    }
                }
            }
            if (tagTypeId != 0) {
                while (true) {
                    byte tagTypeId2 = input.readByte();
                    if (tagTypeId2 != 0) {
                        StringTag.skipString(input);
                        TagTypes.getType(tagTypeId2).skip(input, accounter);
                    }
                }
            }
            return output.visitContainerEnd();
        }

        private static String readString(final DataInput input, final NbtAccounter accounter) throws IOException {
            String key = input.readUTF();
            accounter.accountBytes(28L);
            accounter.accountBytes(2L, key.length());
            return key;
        }

        @Override // net.minecraft.nbt.TagType
        public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
            accounter.pushDepth();
            while (true) {
                try {
                    byte tagTypeId = input.readByte();
                    if (tagTypeId != 0) {
                        StringTag.skipString(input);
                        TagTypes.getType(tagTypeId).skip(input, accounter);
                    } else {
                        return;
                    }
                } finally {
                    accounter.popDepth();
                }
            }
        }

        @Override // net.minecraft.nbt.TagType
        public String getName() {
            return "COMPOUND";
        }

        @Override // net.minecraft.nbt.TagType
        public String getPrettyName() {
            return "TAG_Compound";
        }
    };

    /* JADX INFO: Access modifiers changed from: package-private */
    public CompoundTag(final Map<String, Tag> tags) {
        this.tags = tags;
    }

    public CompoundTag() {
        this(new HashMap());
    }

    @Override // net.minecraft.nbt.Tag
    public void write(final DataOutput output) throws IOException {
        for (String key : this.tags.keySet()) {
            Tag tag = this.tags.get(key);
            writeNamedTag(key, tag, output);
        }
        output.writeByte(0);
    }

    @Override // net.minecraft.nbt.Tag
    public int sizeInBytes() {
        int size = 48;
        for (Map.Entry<String, Tag> entry : this.tags.entrySet()) {
            size = size + 28 + (2 * entry.getKey().length()) + 36 + entry.getValue().sizeInBytes();
        }
        return size;
    }

    public Set<String> keySet() {
        return this.tags.keySet();
    }

    public Set<Map.Entry<String, Tag>> entrySet() {
        return this.tags.entrySet();
    }

    public Collection<Tag> values() {
        return this.tags.values();
    }

    public void forEach(final BiConsumer<String, Tag> consumer) {
        this.tags.forEach(consumer);
    }

    @Override // net.minecraft.nbt.Tag
    public byte getId() {
        return (byte) 10;
    }

    @Override // net.minecraft.nbt.Tag
    public TagType<CompoundTag> getType() {
        return TYPE;
    }

    public int size() {
        return this.tags.size();
    }

    public Tag put(final String name, final Tag tag) {
        return this.tags.put(name, tag);
    }

    public void putByte(final String name, final byte value) {
        this.tags.put(name, ByteTag.valueOf(value));
    }

    public void putShort(final String name, final short value) {
        this.tags.put(name, ShortTag.valueOf(value));
    }

    public void putInt(final String name, final int value) {
        this.tags.put(name, IntTag.valueOf(value));
    }

    public void putLong(final String name, final long value) {
        this.tags.put(name, LongTag.valueOf(value));
    }

    public void putFloat(final String name, final float value) {
        this.tags.put(name, FloatTag.valueOf(value));
    }

    public void putDouble(final String name, final double value) {
        this.tags.put(name, DoubleTag.valueOf(value));
    }

    public void putString(final String name, final String value) {
        this.tags.put(name, StringTag.valueOf(value));
    }

    public void putByteArray(final String name, final byte[] value) {
        this.tags.put(name, new ByteArrayTag(value));
    }

    public void putIntArray(final String name, final int[] value) {
        this.tags.put(name, new IntArrayTag(value));
    }

    public void putLongArray(final String name, final long[] value) {
        this.tags.put(name, new LongArrayTag(value));
    }

    public void putBoolean(final String name, final boolean value) {
        this.tags.put(name, ByteTag.valueOf(value));
    }

    public Tag get(final String name) {
        return this.tags.get(name);
    }

    public boolean contains(final String name) {
        return this.tags.containsKey(name);
    }

    private Optional<Tag> getOptional(final String name) {
        return Optional.ofNullable(this.tags.get(name));
    }

    public Optional<Byte> getByte(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asByte();
        });
    }

    public byte getByteOr(final String name, final byte defaultValue) {
        Tag tag = this.tags.get(name);
        if (tag instanceof NumericTag) {
            NumericTag tag2 = (NumericTag) tag;
            return tag2.byteValue();
        }
        return defaultValue;
    }

    public Optional<Short> getShort(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asShort();
        });
    }

    public short getShortOr(final String name, final short defaultValue) {
        Tag tag = this.tags.get(name);
        if (tag instanceof NumericTag) {
            NumericTag tag2 = (NumericTag) tag;
            return tag2.shortValue();
        }
        return defaultValue;
    }

    public Optional<Integer> getInt(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asInt();
        });
    }

    public int getIntOr(final String name, final int defaultValue) {
        Tag tag = this.tags.get(name);
        if (tag instanceof NumericTag) {
            NumericTag tag2 = (NumericTag) tag;
            return tag2.intValue();
        }
        return defaultValue;
    }

    public Optional<Long> getLong(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asLong();
        });
    }

    public long getLongOr(final String name, final long defaultValue) {
        Tag tag = this.tags.get(name);
        if (tag instanceof NumericTag) {
            NumericTag tag2 = (NumericTag) tag;
            return tag2.longValue();
        }
        return defaultValue;
    }

    public Optional<Float> getFloat(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asFloat();
        });
    }

    public float getFloatOr(final String name, final float defaultValue) {
        Tag tag = this.tags.get(name);
        if (tag instanceof NumericTag) {
            NumericTag tag2 = (NumericTag) tag;
            return tag2.floatValue();
        }
        return defaultValue;
    }

    public Optional<Double> getDouble(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asDouble();
        });
    }

    public double getDoubleOr(final String name, final double defaultValue) {
        Tag tag = this.tags.get(name);
        if (tag instanceof NumericTag) {
            NumericTag tag2 = (NumericTag) tag;
            return tag2.doubleValue();
        }
        return defaultValue;
    }

    public Optional<String> getString(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asString();
        });
    }

    public String getStringOr(final String name, final String defaultValue) {
        Tag tag = this.tags.get(name);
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

    public Optional<byte[]> getByteArray(final String name) {
        Tag tag = this.tags.get(name);
        if (tag instanceof ByteArrayTag) {
            ByteArrayTag tag2 = (ByteArrayTag) tag;
            return Optional.of(tag2.getAsByteArray());
        }
        return Optional.empty();
    }

    public Optional<int[]> getIntArray(final String name) {
        Tag tag = this.tags.get(name);
        if (tag instanceof IntArrayTag) {
            IntArrayTag tag2 = (IntArrayTag) tag;
            return Optional.of(tag2.getAsIntArray());
        }
        return Optional.empty();
    }

    public Optional<long[]> getLongArray(final String name) {
        Tag tag = this.tags.get(name);
        if (tag instanceof LongArrayTag) {
            LongArrayTag tag2 = (LongArrayTag) tag;
            return Optional.of(tag2.getAsLongArray());
        }
        return Optional.empty();
    }

    public Optional<CompoundTag> getCompound(final String name) {
        Tag tag = this.tags.get(name);
        if (tag instanceof CompoundTag) {
            CompoundTag tag2 = (CompoundTag) tag;
            return Optional.of(tag2);
        }
        return Optional.empty();
    }

    public CompoundTag getCompoundOrEmpty(final String name) {
        return getCompound(name).orElseGet(CompoundTag::new);
    }

    public Optional<ListTag> getList(final String name) {
        Tag tag = this.tags.get(name);
        if (tag instanceof ListTag) {
            ListTag tag2 = (ListTag) tag;
            return Optional.of(tag2);
        }
        return Optional.empty();
    }

    public ListTag getListOrEmpty(final String name) {
        return getList(name).orElseGet(ListTag::new);
    }

    public Optional<Boolean> getBoolean(final String name) {
        return getOptional(name).flatMap((v0) -> {
            return v0.asBoolean();
        });
    }

    public boolean getBooleanOr(final String string, final boolean defaultValue) {
        return getByteOr(string, defaultValue ? (byte) 1 : (byte) 0) != 0;
    }

    public Tag remove(final String name) {
        return this.tags.remove(name);
    }

    @Override // net.minecraft.nbt.Tag
    public String toString() {
        StringTagVisitor visitor = new StringTagVisitor();
        visitor.visitCompound(this);
        return visitor.build();
    }

    public boolean isEmpty() {
        return this.tags.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public CompoundTag shallowCopy() {
        return new CompoundTag(new HashMap(this.tags));
    }

    @Override // net.minecraft.nbt.Tag
    public CompoundTag copy() {
        HashMap<String, Tag> newTags = new HashMap<>();
        this.tags.forEach(key, tag -> {
            newTags.put(key, tag.copy());
        });
        return new CompoundTag(newTags);
    }

    @Override // net.minecraft.nbt.Tag
    public Optional<CompoundTag> asCompound() {
        return Optional.of(this);
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag) obj;
            if (Objects.equals(this.tags, compoundTag.tags)) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.tags.hashCode();
    }

    private static void writeNamedTag(final String name, final Tag tag, final DataOutput output) throws IOException {
        output.writeByte(tag.getId());
        if (tag.getId() == 0) {
            return;
        }
        output.writeUTF(name);
        tag.write(output);
    }

    /* JADX WARN: Type inference failed for: r0v10, types: [net.minecraft.nbt.Tag] */
    private static Tag readNamedTagData(final TagType<?> type, final String name, final DataInput input, final NbtAccounter accounter) {
        try {
            return type.load(input, accounter);
        } catch (IOException e) {
            CrashReport report = CrashReport.forThrowable(e, "Loading NBT data");
            CrashReportCategory category = report.addCategory("NBT Tag");
            category.setDetail("Tag name", name);
            category.setDetail("Tag type", type.getName());
            throw new ReportedNbtException(report);
        }
    }

    public CompoundTag merge(final CompoundTag other) {
        for (String tagName : other.tags.keySet()) {
            Tag otherTag = other.tags.get(tagName);
            if (otherTag instanceof CompoundTag) {
                CompoundTag otherCompound = (CompoundTag) otherTag;
                Tag tag = this.tags.get(tagName);
                if (tag instanceof CompoundTag) {
                    CompoundTag selfCompound = (CompoundTag) tag;
                    selfCompound.merge(otherCompound);
                }
            }
            put(tagName, otherTag.copy());
        }
        return this;
    }

    @Override // net.minecraft.nbt.Tag
    public void accept(final TagVisitor visitor) {
        visitor.visitCompound(this);
    }

    @Override // net.minecraft.nbt.Tag
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        for (Map.Entry<String, Tag> entry : this.tags.entrySet()) {
            Tag value = entry.getValue();
            TagType<?> type = value.getType();
            StreamTagVisitor.EntryResult entryParseResult = visitor.visitEntry(type);
            switch (entryParseResult) {
                case HALT:
                    return StreamTagVisitor.ValueResult.HALT;
                case BREAK:
                    return visitor.visitContainerEnd();
                case SKIP:
                    break;
                default:
                    StreamTagVisitor.EntryResult entryParseResult2 = visitor.visitEntry(type, entry.getKey());
                    switch (entryParseResult2) {
                        case HALT:
                            return StreamTagVisitor.ValueResult.HALT;
                        case BREAK:
                            return visitor.visitContainerEnd();
                        case SKIP:
                            break;
                        default:
                            StreamTagVisitor.ValueResult valueResult = value.accept(visitor);
                            switch (valueResult) {
                                case HALT:
                                    return StreamTagVisitor.ValueResult.HALT;
                                case BREAK:
                                    return visitor.visitContainerEnd();
                                default:
                                    continue;
                            }
                    }
            }
        }
        return visitor.visitContainerEnd();
    }

    public <T> void store(final String name, final Codec<T> codec, final T value) {
        store(name, codec, NbtOps.INSTANCE, value);
    }

    public <T> void storeNullable(final String name, final Codec<T> codec, final T value) {
        if (value != null) {
            store(name, (Codec<Codec<T>>) codec, (Codec<T>) value);
        }
    }

    public <T> void store(final String name, final Codec<T> codec, final DynamicOps<Tag> ops, final T value) {
        put(name, (Tag) codec.encodeStart(ops, value).getOrThrow());
    }

    public <T> void storeNullable(final String name, final Codec<T> codec, final DynamicOps<Tag> ops, final T value) {
        if (value != null) {
            store(name, codec, ops, value);
        }
    }

    public <T> void store(final MapCodec<T> codec, final T value) {
        store((MapCodec<NbtOps>) codec, (DynamicOps<Tag>) NbtOps.INSTANCE, (NbtOps) value);
    }

    public <T> void store(final MapCodec<T> codec, final DynamicOps<Tag> ops, final T value) {
        merge((CompoundTag) codec.encoder().encodeStart(ops, value).getOrThrow());
    }

    public <T> Optional<T> read(final String name, final Codec<T> codec) {
        return read(name, codec, NbtOps.INSTANCE);
    }

    public <T> Optional<T> read(final String name, final Codec<T> codec, final DynamicOps<Tag> ops) {
        Tag tag = get(name);
        if (tag == null) {
            return Optional.empty();
        }
        return codec.parse(ops, tag).resultOrPartial(error -> {
            LOGGER.error("Failed to read field ({}={}): {}", new Object[]{name, tag, error});
        });
    }

    public <T> Optional<T> read(final MapCodec<T> codec) {
        return read(codec, NbtOps.INSTANCE);
    }

    public <T> Optional<T> read(final MapCodec<T> codec, final DynamicOps<Tag> ops) {
        return codec.decode(ops, (MapLike) ops.getMap(this).getOrThrow()).resultOrPartial(error -> {
            LOGGER.error("Failed to read value ({}): {}", this, error);
        });
    }
}
