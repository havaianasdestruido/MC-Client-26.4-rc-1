package net.minecraft.core;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.stream.IntStream;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.joml.Vector3i;

/* loaded from: client (1).jar:net/minecraft/core/Vec3i.class */
public class Vec3i implements Comparable<Vec3i> {
    public static final Codec<Vec3i> CODEC = Codec.INT_STREAM.comapFlatMap(input -> {
        return Util.fixedSize(input, 3).map(ints -> {
            return new Vec3i(ints[0], ints[1], ints[2]);
        });
    }, pos -> {
        return IntStream.of(pos.getX(), pos.getY(), pos.getZ());
    });
    public static final StreamCodec<ByteBuf, Vec3i> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, (v0) -> {
        return v0.getX();
    }, ByteBufCodecs.VAR_INT, (v0) -> {
        return v0.getY();
    }, ByteBufCodecs.VAR_INT, (v0) -> {
        return v0.getZ();
    }, (v1, v2, v3) -> {
        return new Vec3i(v1, v2, v3);
    });
    public static final Vec3i ZERO = new Vec3i(0, 0, 0);
    private int x;
    private int y;
    private int z;

    public static Codec<Vec3i> offsetCodec(final int maxOffsetPerAxis) {
        return CODEC.validate(value -> {
            if (Math.abs(value.getX()) <= maxOffsetPerAxis && Math.abs(value.getY()) <= maxOffsetPerAxis && Math.abs(value.getZ()) <= maxOffsetPerAxis) {
                return DataResult.success(value);
            }
            return DataResult.error(() -> {
                return "Position out of range, expected at most " + maxOffsetPerAxis + ": " + String.valueOf(value);
            });
        });
    }

    public Vec3i(final int x, final int y, final int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof Vec3i) {
            Vec3i vec3i = (Vec3i) o;
            return getX() == vec3i.getX() && getY() == vec3i.getY() && getZ() == vec3i.getZ();
        }
        return false;
    }

    public int hashCode() {
        return ((getY() + (getZ() * 31)) * 31) + getX();
    }

    @Override // java.lang.Comparable
    public int compareTo(final Vec3i pos) {
        if (getY() == pos.getY()) {
            if (getZ() == pos.getZ()) {
                return getX() - pos.getX();
            }
            return getZ() - pos.getZ();
        }
        return getY() - pos.getY();
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Vec3i setX(final int x) {
        this.x = x;
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Vec3i setY(final int y) {
        this.y = y;
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Vec3i setZ(final int z) {
        this.z = z;
        return this;
    }

    public Vec3i offset(final int x, final int y, final int z) {
        if (x == 0 && y == 0 && z == 0) {
            return this;
        }
        return new Vec3i(getX() + x, getY() + y, getZ() + z);
    }

    public Vec3i offset(final Vec3i vec) {
        return offset(vec.getX(), vec.getY(), vec.getZ());
    }

    public Vec3i subtract(final Vec3i vec) {
        return offset(-vec.getX(), -vec.getY(), -vec.getZ());
    }

    public Vec3i multiply(final int scale) {
        if (scale == 1) {
            return this;
        }
        if (scale == 0) {
            return ZERO;
        }
        return new Vec3i(getX() * scale, getY() * scale, getZ() * scale);
    }

    public Vec3i multiply(final int xScale, final int yScale, final int zScale) {
        return new Vec3i(getX() * xScale, getY() * yScale, getZ() * zScale);
    }

    public Vec3i above() {
        return above(1);
    }

    public Vec3i above(final int steps) {
        return relative(Direction.UP, steps);
    }

    public Vec3i below() {
        return below(1);
    }

    public Vec3i below(final int steps) {
        return relative(Direction.DOWN, steps);
    }

    public Vec3i north() {
        return north(1);
    }

    public Vec3i north(final int steps) {
        return relative(Direction.NORTH, steps);
    }

    public Vec3i south() {
        return south(1);
    }

    public Vec3i south(final int steps) {
        return relative(Direction.SOUTH, steps);
    }

    public Vec3i west() {
        return west(1);
    }

    public Vec3i west(final int steps) {
        return relative(Direction.WEST, steps);
    }

    public Vec3i east() {
        return east(1);
    }

    public Vec3i east(final int steps) {
        return relative(Direction.EAST, steps);
    }

    public Vec3i relative(final Direction direction) {
        return relative(direction, 1);
    }

    public Vec3i relative(final Direction direction, final int steps) {
        if (steps == 0) {
            return this;
        }
        return new Vec3i(getX() + (direction.getStepX() * steps), getY() + (direction.getStepY() * steps), getZ() + (direction.getStepZ() * steps));
    }

    public Vec3i relative(final Direction.Axis axis, final int steps) {
        if (steps == 0) {
            return this;
        }
        int xStep = axis == Direction.Axis.X ? steps : 0;
        int yStep = axis == Direction.Axis.Y ? steps : 0;
        int zStep = axis == Direction.Axis.Z ? steps : 0;
        return new Vec3i(getX() + xStep, getY() + yStep, getZ() + zStep);
    }

    public Vec3i cross(final Vec3i upVector) {
        return new Vec3i((getY() * upVector.getZ()) - (getZ() * upVector.getY()), (getZ() * upVector.getX()) - (getX() * upVector.getZ()), (getX() * upVector.getY()) - (getY() * upVector.getX()));
    }

    public boolean closerThan(final Vec3i pos, final double distance) {
        return distSqr(pos) < Mth.square(distance);
    }

    public boolean closerToCenterThan(final Position pos, final double distance) {
        return distToCenterSqr(pos) < Mth.square(distance);
    }

    public double distSqr(final Vec3i pos) {
        return distToLowCornerSqr(pos.getX(), pos.getY(), pos.getZ());
    }

    public double distToCenterSqr(final Position pos) {
        return distToCenterSqr(pos.x(), pos.y(), pos.z());
    }

    public double distToCenterSqr(final double x, final double y, final double z) {
        double dx = (getX() + 0.5d) - x;
        double dy = (getY() + 0.5d) - y;
        double dz = (getZ() + 0.5d) - z;
        return (dx * dx) + (dy * dy) + (dz * dz);
    }

    public double distToLowCornerSqr(final double x, final double y, final double z) {
        double dx = getX() - x;
        double dy = getY() - y;
        double dz = getZ() - z;
        return (dx * dx) + (dy * dy) + (dz * dz);
    }

    public int distManhattan(final Vec3i pos) {
        float xd = Math.abs(pos.getX() - getX());
        float yd = Math.abs(pos.getY() - getY());
        float zd = Math.abs(pos.getZ() - getZ());
        return (int) (xd + yd + zd);
    }

    public int distChessboard(final Vec3i pos) {
        int xd = Math.abs(getX() - pos.getX());
        int yd = Math.abs(getY() - pos.getY());
        int zd = Math.abs(getZ() - pos.getZ());
        return Math.max(Math.max(xd, yd), zd);
    }

    public boolean differsHorizontally(final Vec3i pos) {
        return (this.x == pos.x && this.z == pos.z) ? false : true;
    }

    public int get(final Direction.Axis axis) {
        return axis.choose(this.x, this.y, this.z);
    }

    public Vector3i toMutable() {
        return new Vector3i(this.x, this.y, this.z);
    }

    public String toString() {
        return MoreObjects.toStringHelper(this).add("x", getX()).add("y", getY()).add("z", getZ()).toString();
    }

    public String toShortString() {
        return getX() + ", " + getY() + ", " + getZ();
    }
}
