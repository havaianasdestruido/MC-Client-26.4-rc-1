package net.minecraft.nbt.visitors;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagType;

/* loaded from: client (1).jar:net/minecraft/nbt/visitors/CollectToTag.class */
public class CollectToTag implements StreamTagVisitor {
    private final Deque<ContainerBuilder> containerStack = new ArrayDeque();

    public CollectToTag() {
        this.containerStack.addLast(new RootBuilder());
    }

    public Tag getResult() {
        return this.containerStack.getFirst().build();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int depth() {
        return this.containerStack.size() - 1;
    }

    private void appendEntry(final Tag instance) {
        this.containerStack.getLast().acceptValue(instance);
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visitEnd() {
        appendEntry(EndTag.INSTANCE);
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final String value) {
        appendEntry(StringTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final byte value) {
        appendEntry(ByteTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final short value) {
        appendEntry(ShortTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final int value) {
        appendEntry(IntTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final long value) {
        appendEntry(LongTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final float value) {
        appendEntry(FloatTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final double value) {
        appendEntry(DoubleTag.valueOf(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final byte[] value) {
        appendEntry(new ByteArrayTag(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final int[] value) {
        appendEntry(new IntArrayTag(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visit(final long[] value) {
        appendEntry(new LongArrayTag(value));
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visitList(final TagType<?> elementType, final int size) {
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.EntryResult visitElement(final TagType<?> type, final int index) {
        enterContainerIfNeeded(type);
        return StreamTagVisitor.EntryResult.ENTER;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type) {
        return StreamTagVisitor.EntryResult.ENTER;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type, final String id) {
        this.containerStack.getLast().acceptKey(id);
        enterContainerIfNeeded(type);
        return StreamTagVisitor.EntryResult.ENTER;
    }

    private void enterContainerIfNeeded(final TagType<?> type) {
        if (type == ListTag.TYPE) {
            this.containerStack.addLast(new ListBuilder());
        } else if (type == CompoundTag.TYPE) {
            this.containerStack.addLast(new CompoundBuilder());
        }
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visitContainerEnd() {
        ContainerBuilder container = this.containerStack.removeLast();
        Tag tag = container.build();
        if (tag != null) {
            this.containerStack.getLast().acceptValue(tag);
        }
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    @Override // net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visitRootEntry(final TagType<?> type) {
        enterContainerIfNeeded(type);
        return StreamTagVisitor.ValueResult.CONTINUE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/visitors/CollectToTag$ContainerBuilder.class */
    public interface ContainerBuilder {
        void acceptValue(Tag tag);

        Tag build();

        default void acceptKey(final String id) {
        }
    }

    /* loaded from: client (1).jar:net/minecraft/nbt/visitors/CollectToTag$RootBuilder.class */
    private static class RootBuilder implements ContainerBuilder {
        private Tag result;

        private RootBuilder() {
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public void acceptValue(final Tag tag) {
            this.result = tag;
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public Tag build() {
            return this.result;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/visitors/CollectToTag$CompoundBuilder.class */
    public static class CompoundBuilder implements ContainerBuilder {
        private final CompoundTag compound = new CompoundTag();
        private String lastId = LocalTime.ROOT_LOCALE;

        private CompoundBuilder() {
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public void acceptKey(final String id) {
            this.lastId = id;
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public void acceptValue(final Tag tag) {
            this.compound.put(this.lastId, tag);
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public Tag build() {
            return this.compound;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/nbt/visitors/CollectToTag$ListBuilder.class */
    public static class ListBuilder implements ContainerBuilder {
        private final ListTag list = new ListTag();

        private ListBuilder() {
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public void acceptValue(final Tag tag) {
            this.list.addAndUnwrap(tag);
        }

        @Override // net.minecraft.nbt.visitors.CollectToTag.ContainerBuilder
        public Tag build() {
            return this.list;
        }
    }
}
