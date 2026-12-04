package net.minecraft.nbt.visitors;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;

/* loaded from: client (1).jar:net/minecraft/nbt/visitors/CollectFields.class */
public class CollectFields extends CollectToTag {
    private int fieldsToGetCount;
    private final Set<TagType<?>> wantedTypes;
    private final Deque<FieldTree> stack = new ArrayDeque();

    public CollectFields(final FieldSelector... wantedFields) {
        this.fieldsToGetCount = wantedFields.length;
        ImmutableSet.Builder<TagType<?>> wantedTypes = ImmutableSet.builder();
        FieldTree rootFrame = FieldTree.createRoot();
        for (FieldSelector wantedField : wantedFields) {
            rootFrame.addEntry(wantedField);
            wantedTypes.add(wantedField.type());
        }
        this.stack.push(rootFrame);
        wantedTypes.add(CompoundTag.TYPE);
        this.wantedTypes = wantedTypes.build();
    }

    @Override // net.minecraft.nbt.visitors.CollectToTag, net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visitRootEntry(final TagType<?> type) {
        if (type != CompoundTag.TYPE) {
            return StreamTagVisitor.ValueResult.HALT;
        }
        return super.visitRootEntry(type);
    }

    @Override // net.minecraft.nbt.visitors.CollectToTag, net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type) {
        FieldTree currentFrame = this.stack.element();
        if (depth() > currentFrame.depth()) {
            return super.visitEntry(type);
        }
        if (this.fieldsToGetCount <= 0) {
            return StreamTagVisitor.EntryResult.BREAK;
        }
        if (!this.wantedTypes.contains(type)) {
            return StreamTagVisitor.EntryResult.SKIP;
        }
        return super.visitEntry(type);
    }

    @Override // net.minecraft.nbt.visitors.CollectToTag, net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.EntryResult visitEntry(final TagType<?> type, final String id) {
        FieldTree newFrame;
        FieldTree currentFrame = this.stack.element();
        if (depth() > currentFrame.depth()) {
            return super.visitEntry(type, id);
        }
        if (currentFrame.selectedFields().remove(id, type)) {
            this.fieldsToGetCount--;
            return super.visitEntry(type, id);
        } else if (type == CompoundTag.TYPE && (newFrame = currentFrame.fieldsToRecurse().get(id)) != null) {
            this.stack.push(newFrame);
            return super.visitEntry(type, id);
        } else {
            return StreamTagVisitor.EntryResult.SKIP;
        }
    }

    @Override // net.minecraft.nbt.visitors.CollectToTag, net.minecraft.nbt.StreamTagVisitor
    public StreamTagVisitor.ValueResult visitContainerEnd() {
        if (depth() == this.stack.element().depth()) {
            this.stack.pop();
        }
        return super.visitContainerEnd();
    }

    public int getMissingFieldCount() {
        return this.fieldsToGetCount;
    }
}
