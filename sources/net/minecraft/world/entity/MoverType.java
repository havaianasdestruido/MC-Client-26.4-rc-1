package net.minecraft.world.entity;

/* loaded from: client (1).jar:net/minecraft/world/entity/MoverType.class */
public enum MoverType {
    SELF,
    PLAYER,
    PISTON,
    SHULKER_BOX,
    SHULKER;

    public boolean isServerAndClientSimulated() {
        return this != SELF;
    }
}
