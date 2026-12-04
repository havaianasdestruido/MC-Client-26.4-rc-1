package net.minecraft.world.inventory;

/* loaded from: client (1).jar:net/minecraft/world/inventory/SimpleContainerData.class */
public class SimpleContainerData implements ContainerData {
    private final int[] ints;

    public SimpleContainerData(final int count) {
        this.ints = new int[count];
    }

    @Override // net.minecraft.world.inventory.ContainerData
    public int get(final int dataId) {
        return this.ints[dataId];
    }

    @Override // net.minecraft.world.inventory.ContainerData
    public void set(final int dataId, final int value) {
        this.ints[dataId] = value;
    }

    @Override // net.minecraft.world.inventory.ContainerData
    public int getCount() {
        return this.ints.length;
    }
}
