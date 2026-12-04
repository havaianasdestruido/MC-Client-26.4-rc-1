package net.minecraft.nbt;

/* loaded from: client (1).jar:net/minecraft/nbt/StreamTagVisitor.class */
public interface StreamTagVisitor {

    /* loaded from: client (1).jar:net/minecraft/nbt/StreamTagVisitor$EntryResult.class */
    public enum EntryResult {
        ENTER,
        SKIP,
        BREAK,
        HALT
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/StreamTagVisitor$ValueResult.class */
    public enum ValueResult {
        CONTINUE,
        BREAK,
        HALT
    }

    ValueResult visitEnd();

    ValueResult visit(final String value);

    ValueResult visit(final byte value);

    ValueResult visit(final short value);

    ValueResult visit(final int value);

    ValueResult visit(final long value);

    ValueResult visit(final float value);

    ValueResult visit(final double value);

    ValueResult visit(final byte[] value);

    ValueResult visit(final int[] value);

    ValueResult visit(final long[] value);

    ValueResult visitList(final TagType<?> elementType, final int size);

    EntryResult visitEntry(final TagType<?> type);

    EntryResult visitEntry(final TagType<?> type, final String id);

    EntryResult visitElement(final TagType<?> type, final int index);

    ValueResult visitContainerEnd();

    ValueResult visitRootEntry(final TagType<?> type);
}
