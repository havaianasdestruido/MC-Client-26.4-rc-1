package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import net.minecraft.core.Direction;
import net.minecraft.util.DevUtil;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/ArrayVoxelShape.class */
public class ArrayVoxelShape extends VoxelShape {
    private final DoubleList xs;
    private final DoubleList ys;
    private final DoubleList zs;

    ArrayVoxelShape(final DiscreteVoxelShape shape, final double[] xs, final double[] ys, final double[] zs) {
        this(shape, (DoubleList) DoubleArrayList.wrap(Arrays.copyOf(xs, shape.getXSize() + 1)), (DoubleList) DoubleArrayList.wrap(Arrays.copyOf(ys, shape.getYSize() + 1)), (DoubleList) DoubleArrayList.wrap(Arrays.copyOf(zs, shape.getZSize() + 1)));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ArrayVoxelShape(final DiscreteVoxelShape shape, final DoubleList xs, final DoubleList ys, final DoubleList zs) {
        super(shape);
        int xSize = shape.getXSize() + 1;
        int ySize = shape.getYSize() + 1;
        int zSize = shape.getZSize() + 1;
        if (xSize != xs.size() || ySize != ys.size() || zSize != zs.size()) {
            throw ((IllegalArgumentException) DevUtil.pauseInIde(new IllegalArgumentException("Lengths of point arrays must be consistent with the size of the VoxelShape.")));
        }
        this.xs = xs;
        this.ys = ys;
        this.zs = zs;
    }

    @Override // net.minecraft.world.phys.shapes.VoxelShape
    public DoubleList getCoords(final Direction.Axis axis) {
        switch (axis) {
            case X:
                return this.xs;
            case Y:
                return this.ys;
            case Z:
                return this.zs;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }
}
