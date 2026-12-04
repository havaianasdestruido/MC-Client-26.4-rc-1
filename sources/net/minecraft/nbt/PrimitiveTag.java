package net.minecraft.nbt;

/* loaded from: client (1).jar:net/minecraft/nbt/PrimitiveTag.class */
public interface PrimitiveTag extends Tag {
    @Override // net.minecraft.nbt.Tag
    default Tag copy() {
        return this;
    }
}
