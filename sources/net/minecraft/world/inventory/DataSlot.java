package net.minecraft.world.inventory;

/* loaded from: client (1).jar:net/minecraft/world/inventory/DataSlot.class */
public abstract class DataSlot {
    private int prevValue;

    public abstract int get();

    public abstract void set(int value);

    public static DataSlot forContainer(final ContainerData container, final int dataId) {
        return new DataSlot() { // from class: net.minecraft.world.inventory.DataSlot.1
            @Override // net.minecraft.world.inventory.DataSlot
            public int get() {
                return ContainerData.this.get(dataId);
            }

            @Override // net.minecraft.world.inventory.DataSlot
            public void set(final int value) {
                ContainerData.this.set(dataId, value);
            }
        };
    }

    public static DataSlot shared(final int[] storage, final int index) {
        return new DataSlot() { // from class: net.minecraft.world.inventory.DataSlot.2
            @Override // net.minecraft.world.inventory.DataSlot
            public int get() {
                return storage[index];
            }

            @Override // net.minecraft.world.inventory.DataSlot
            public void set(final int value) {
                storage[index] = value;
            }
        };
    }

    public static DataSlot standalone() {
        return new DataSlot() { // from class: net.minecraft.world.inventory.DataSlot.3
            private int value;

            @Override // net.minecraft.world.inventory.DataSlot
            public int get() {
                return this.value;
            }

            @Override // net.minecraft.world.inventory.DataSlot
            public void set(final int value) {
                this.value = value;
            }
        };
    }

    public boolean checkAndClearUpdateFlag() {
        int currentValue = get();
        boolean result = currentValue != this.prevValue;
        this.prevValue = currentValue;
        return result;
    }
}
