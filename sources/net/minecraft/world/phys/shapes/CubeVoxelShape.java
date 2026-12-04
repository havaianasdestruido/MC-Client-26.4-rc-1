package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/CubeVoxelShape.class */
public final class CubeVoxelShape extends VoxelShape {
    public CubeVoxelShape(final DiscreteVoxelShape shape) {
        super(shape);
    }

    @Override // net.minecraft.world.phys.shapes.VoxelShape
    public DoubleList getCoords(final Direction.Axis axis) {
        return new CubePointRange(this.shape.getSize(axis));
    }

    @Override // net.minecraft.world.phys.shapes.VoxelShape
    protected int findIndex(final Direction.Axis axis, final double coord) {
        int size = this.shape.getSize(axis);
        return Mth.floor(Math.clamp(coord * size, -1.0d, size));
    }
}
