package net.minecraft.nbt;

/* loaded from: client (1).jar:net/minecraft/nbt/TagTypes.class */
public class TagTypes {
    private static final TagType<?>[] TYPES = {EndTag.TYPE, ByteTag.TYPE, ShortTag.TYPE, IntTag.TYPE, LongTag.TYPE, FloatTag.TYPE, DoubleTag.TYPE, ByteArrayTag.TYPE, StringTag.TYPE, ListTag.TYPE, CompoundTag.TYPE, IntArrayTag.TYPE, LongArrayTag.TYPE};

    public static TagType<?> getType(final int typeId) {
        if (typeId < 0 || typeId >= TYPES.length) {
            return TagType.createInvalid(typeId);
        }
        return TYPES[typeId];
    }
}
