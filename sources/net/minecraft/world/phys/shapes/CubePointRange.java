package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/CubePointRange.class */
public class CubePointRange extends AbstractDoubleList {
    private final int parts;

    public CubePointRange(final int parts) {
        if (parts <= 0) {
            throw new IllegalArgumentException("Need at least 1 part");
        }
        this.parts = parts;
    }

    public double getDouble(final int index) {
        return index / this.parts;
    }

    public int size() {
        return this.parts + 1;
    }
}
