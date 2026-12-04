package net.minecraft.world.inventory;

/* loaded from: client (1).jar:net/minecraft/world/inventory/ContainerData.class */
public interface ContainerData {
    int get(final int dataId);

    void set(final int dataId, final int value);

    int getCount();
}
