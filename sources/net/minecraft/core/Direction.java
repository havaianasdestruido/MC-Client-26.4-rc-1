package net.minecraft.core;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/core/Direction.class */
public enum Direction implements Directional, StringRepresentable {
    DOWN(0, 1, -1, "down", AxisDirection.NEGATIVE, Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", AxisDirection.POSITIVE, Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", AxisDirection.NEGATIVE, Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", AxisDirection.POSITIVE, Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", AxisDirection.NEGATIVE, Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", AxisDirection.POSITIVE, Axis.X, new Vec3i(1, 0, 0));
    
    private final int data3d;
    private final int oppositeIndex;
    private final int data2d;
    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final Vec3i normal;
    private final Vec3 normalVec3;
    private final Vector3fc normalVec3f;
    public static final StringRepresentable.EnumCodec<Direction> CODEC = StringRepresentable.fromEnum(Direction::values);
    public static final Codec<Direction> VERTICAL_CODEC = CODEC.validate(Direction::verifyVertical);
    public static final StreamCodec<ByteBuf, Direction> STREAM_CODEC = ByteBufCodecs.enumCodec(Direction.class, (v0) -> {
        return v0.get3DDataValue();
    }, ByIdMap.OutOfBoundsStrategy.WRAP);
    @Deprecated
    public static final Codec<Direction> LEGACY_ID_CODEC = Codec.BYTE.xmap((v0) -> {
        return from3DDataValue(v0);
    }, d -> {
        return Byte.valueOf((byte) d.get3DDataValue());
    });
    @Deprecated
    public static final Codec<Direction> LEGACY_ID_CODEC_2D = Codec.BYTE.xmap((v0) -> {
        return from2DDataValue(v0);
    }, d -> {
        return Byte.valueOf((byte) d.get2DDataValue());
    });
    private static final ImmutableList<Axis> YXZ_AXIS_ORDER = ImmutableList.of(Axis.Y, Axis.X, Axis.Z);
    private static final ImmutableList<Axis> YZX_AXIS_ORDER = ImmutableList.of(Axis.Y, Axis.Z, Axis.X);
    private static final Direction[] VALUES = values();
    private static final Direction[] BY_3D_DATA = (Direction[]) Arrays.stream(VALUES).sorted(Comparator.comparingInt(d -> {
        return d.data3d;
    })).toArray(x$0 -> {
        return new Direction[x$0];
    });
    private static final Direction[] BY_2D_DATA = (Direction[]) Arrays.stream(VALUES).filter(d -> {
        return d.getAxis().isHorizontal();
    }).sorted(Comparator.comparingInt(d2 -> {
        return d2.data2d;
    })).toArray(x$0 -> {
        return new Direction[x$0];
    });

    Direction(final int data3d, final int oppositeIndex, final int data2d, final String name, final AxisDirection axisDirection, final Axis axis, final Vec3i normal) {
        this.data3d = data3d;
        this.data2d = data2d;
        this.oppositeIndex = oppositeIndex;
        this.name = name;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.normal = normal;
        this.normalVec3 = Vec3.atLowerCornerOf(normal);
        this.normalVec3f = new Vector3f(normal.getX(), normal.getY(), normal.getZ());
    }

    public static Direction[] orderedByNearest(final Entity entity) {
        float pitch = entity.getViewXRot(1.0f) * 0.017453292f;
        float yaw = (-entity.getViewYRot(1.0f)) * 0.017453292f;
        float pitchSin = Mth.sin(pitch);
        float pitchCos = Mth.cos(pitch);
        float yawSin = Mth.sin(yaw);
        float yawCos = Mth.cos(yaw);
        boolean xPos = yawSin > 0.0f;
        boolean yPos = pitchSin < 0.0f;
        boolean zPos = yawCos > 0.0f;
        float xYaw = xPos ? yawSin : -yawSin;
        float yMag = yPos ? -pitchSin : pitchSin;
        float zYaw = zPos ? yawCos : -yawCos;
        float xMag = xYaw * pitchCos;
        float zMag = zYaw * pitchCos;
        Direction axisX = xPos ? EAST : WEST;
        Direction axisY = yPos ? UP : DOWN;
        Direction axisZ = zPos ? SOUTH : NORTH;
        if (xYaw > zYaw) {
            if (yMag > xMag) {
                return makeDirectionArray(axisY, axisX, axisZ);
            }
            if (zMag > yMag) {
                return makeDirectionArray(axisX, axisZ, axisY);
            }
            return makeDirectionArray(axisX, axisY, axisZ);
        } else if (yMag > zMag) {
            return makeDirectionArray(axisY, axisZ, axisX);
        } else {
            if (xMag > yMag) {
                return makeDirectionArray(axisZ, axisX, axisY);
            }
            return makeDirectionArray(axisZ, axisY, axisX);
        }
    }

    private static Direction[] makeDirectionArray(final Direction axis1, final Direction axis2, final Direction axis3) {
        return new Direction[]{axis1, axis2, axis3, axis3.getOpposite(), axis2.getOpposite(), axis1.getOpposite()};
    }

    public static Direction rotate(final Matrix4fc matrix, final Direction facing) {
        Vector3f vec = matrix.transformDirection(facing.normalVec3f, new Vector3f());
        return getApproximateNearest(vec.x(), vec.y(), vec.z());
    }

    public static Collection<Direction> allShuffled(final RandomSource random) {
        return Util.shuffledCopy(values(), random);
    }

    public static Stream<Direction> stream() {
        return Stream.of((Object[]) VALUES);
    }

    public static float getYRot(final Direction direction) {
        switch (direction.ordinal()) {
            case 2:
                return 180.0f;
            case 3:
                return 0.0f;
            case 4:
                return 90.0f;
            case 5:
                return -90.0f;
            default:
                throw new IllegalStateException("No y-Rot for vertical axis: " + String.valueOf(direction));
        }
    }

    public Quaternionf getRotation() {
        switch (ordinal()) {
            case 0:
                return new Quaternionf().rotationX(3.1415927f);
            case 1:
                return new Quaternionf();
            case 2:
                return new Quaternionf().rotationXYZ(1.5707964f, 0.0f, 3.1415927f);
            case 3:
                return new Quaternionf().rotationX(1.5707964f);
            case 4:
                return new Quaternionf().rotationXYZ(1.5707964f, 0.0f, 1.5707964f);
            case 5:
                return new Quaternionf().rotationXYZ(1.5707964f, 0.0f, -1.5707964f);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public int get3DDataValue() {
        return this.data3d;
    }

    public int get2DDataValue() {
        return this.data2d;
    }

    public AxisDirection getAxisDirection() {
        return this.axisDirection;
    }

    public static Direction getFacingAxis(final Entity entity, final Axis axis) {
        switch (axis.ordinal()) {
            case 0:
                return EAST.isFacingAngle(entity.getViewYRot(1.0f)) ? EAST : WEST;
            case 1:
                return entity.getViewXRot(1.0f) < 0.0f ? UP : DOWN;
            case 2:
                return SOUTH.isFacingAngle(entity.getViewYRot(1.0f)) ? SOUTH : NORTH;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public Direction getOpposite() {
        return from3DDataValue(this.oppositeIndex);
    }

    public Direction getClockWise(final Axis axis) {
        switch (axis.ordinal()) {
            case 0:
                return (this == WEST || this == EAST) ? this : getClockWiseX();
            case 1:
                return (this == UP || this == DOWN) ? this : getClockWise();
            case 2:
                return (this == NORTH || this == SOUTH) ? this : getClockWiseZ();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public Direction getCounterClockWise(final Axis axis) {
        switch (axis.ordinal()) {
            case 0:
                return (this == WEST || this == EAST) ? this : getCounterClockWiseX();
            case 1:
                return (this == UP || this == DOWN) ? this : getCounterClockWise();
            case 2:
                return (this == NORTH || this == SOUTH) ? this : getCounterClockWiseZ();
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public Direction getClockWise() {
        switch (ordinal()) {
            case 2:
                return EAST;
            case 3:
                return WEST;
            case 4:
                return NORTH;
            case 5:
                return SOUTH;
            default:
                throw new IllegalStateException("Unable to get Y-rotated facing of " + String.valueOf(this));
        }
    }

    private Direction getClockWiseX() {
        switch (ordinal()) {
            case 0:
                return SOUTH;
            case 1:
                return NORTH;
            case 2:
                return DOWN;
            case 3:
                return UP;
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + String.valueOf(this));
        }
    }

    private Direction getCounterClockWiseX() {
        switch (ordinal()) {
            case 0:
                return NORTH;
            case 1:
                return SOUTH;
            case 2:
                return UP;
            case 3:
                return DOWN;
            default:
                throw new IllegalStateException("Unable to get X-rotated facing of " + String.valueOf(this));
        }
    }

    private Direction getClockWiseZ() {
        switch (ordinal()) {
            case 0:
                return WEST;
            case 1:
                return EAST;
            case 2:
            case 3:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + String.valueOf(this));
            case 4:
                return UP;
            case 5:
                return DOWN;
        }
    }

    private Direction getCounterClockWiseZ() {
        switch (ordinal()) {
            case 0:
                return EAST;
            case 1:
                return WEST;
            case 2:
            case 3:
            default:
                throw new IllegalStateException("Unable to get Z-rotated facing of " + String.valueOf(this));
            case 4:
                return DOWN;
            case 5:
                return UP;
        }
    }

    public Direction getCounterClockWise() {
        switch (ordinal()) {
            case 2:
                return WEST;
            case 3:
                return EAST;
            case 4:
                return SOUTH;
            case 5:
                return NORTH;
            default:
                throw new IllegalStateException("Unable to get CCW facing of " + String.valueOf(this));
        }
    }

    @Override // net.minecraft.core.Directional
    public int getStepX() {
        return this.normal.getX();
    }

    @Override // net.minecraft.core.Directional
    public int getStepY() {
        return this.normal.getY();
    }

    @Override // net.minecraft.core.Directional
    public int getStepZ() {
        return this.normal.getZ();
    }

    @Override // net.minecraft.core.Directional
    public Vec3i getStep() {
        return getUnitVec3i();
    }

    public Vector3f step() {
        return new Vector3f(this.normalVec3f);
    }

    public String getName() {
        return this.name;
    }

    public Axis getAxis() {
        return this.axis;
    }

    public static Direction byName(final String name) {
        return (Direction) CODEC.byName(name);
    }

    public static Direction from3DDataValue(final int data) {
        return BY_3D_DATA[Mth.abs(data % BY_3D_DATA.length)];
    }

    public static Direction from2DDataValue(final int data) {
        return BY_2D_DATA[Mth.abs(data % BY_2D_DATA.length)];
    }

    public static Direction fromYRot(final double yRot) {
        return from2DDataValue(Mth.floor((yRot / 90.0d) + 0.5d) & 3);
    }

    public static Direction fromAxisAndDirection(final Axis axis, final AxisDirection direction) {
        switch (axis.ordinal()) {
            case 0:
                return direction == AxisDirection.POSITIVE ? EAST : WEST;
            case 1:
                return direction == AxisDirection.POSITIVE ? UP : DOWN;
            case 2:
                return direction == AxisDirection.POSITIVE ? SOUTH : NORTH;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    public float toYRot() {
        return (this.data2d & 3) * 90;
    }

    public static Direction getRandom(final RandomSource random) {
        return (Direction) Util.getRandom(VALUES, random);
    }

    public static Direction getApproximateNearest(final double dx, final double dy, final double dz) {
        return getApproximateNearest((float) dx, (float) dy, (float) dz);
    }

    public static Direction getApproximateNearest(final float dx, final float dy, final float dz) {
        Direction[] directionArr;
        Direction result = NORTH;
        float highestDot = Float.NEGATIVE_INFINITY;
        for (Direction direction : VALUES) {
            float dot = (dx * direction.normal.getX()) + (dy * direction.normal.getY()) + (dz * direction.normal.getZ());
            if (dot > highestDot) {
                highestDot = dot;
                result = direction;
            }
        }
        return result;
    }

    public static Direction getApproximateNearest(final Vec3 vec) {
        return getApproximateNearest(vec.x, vec.y, vec.z);
    }

    @Contract("_,_,_,!null->!null;_,_,_,_->_")
    public static Direction getNearest(final int x, final int y, final int z, final Direction orElse) {
        int absX = Math.abs(x);
        int absY = Math.abs(y);
        int absZ = Math.abs(z);
        if (absX > absZ && absX > absY) {
            return x < 0 ? WEST : EAST;
        } else if (absZ > absX && absZ > absY) {
            return z < 0 ? NORTH : SOUTH;
        } else if (absY <= absX || absY <= absZ) {
            return orElse;
        } else {
            return y < 0 ? DOWN : UP;
        }
    }

    @Contract("_,!null->!null;_,_->_")
    public static Direction getNearest(final Vec3i vec, final Direction orElse) {
        return getNearest(vec.getX(), vec.getY(), vec.getZ(), orElse);
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.name;
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.name;
    }

    private static DataResult<Direction> verifyVertical(final Direction v) {
        return v.getAxis().isVertical() ? DataResult.success(v) : DataResult.error(() -> {
            return "Expected a vertical direction";
        });
    }

    public static Direction get(final AxisDirection axisDirection, final Axis axis) {
        Direction[] directionArr;
        for (Direction direction : VALUES) {
            if (direction.getAxisDirection() == axisDirection && direction.getAxis() == axis) {
                return direction;
            }
        }
        throw new IllegalArgumentException("No such direction: " + String.valueOf(axisDirection) + " " + String.valueOf(axis));
    }

    public static ImmutableList<Axis> axisStepOrder(final Vec3 movement) {
        if (Math.abs(movement.x) < Math.abs(movement.z)) {
            return YZX_AXIS_ORDER;
        }
        return YXZ_AXIS_ORDER;
    }

    /* loaded from: client (1).jar:net/minecraft/core/Direction$Axis.class */
    public enum Axis implements Predicate<Direction>, StringRepresentable {
        X("x"),
        Y("y"),
        Z("z");
        
        public static final Axis[] VALUES = values();
        public static final StringRepresentable.EnumCodec<Axis> CODEC = StringRepresentable.fromEnum(Axis::values);
        private final String name;

        Axis(final String name) {
            this.name = name;
        }

        public static Axis byName(final String name) {
            return (Axis) CODEC.byName(name);
        }

        public String getName() {
            return this.name;
        }

        public boolean isVertical() {
            return this == Y;
        }

        public boolean isHorizontal() {
            return this == X || this == Z;
        }

        public Direction getPositive() {
            switch (ordinal()) {
                case 0:
                    return Direction.EAST;
                case 1:
                    return Direction.UP;
                case 2:
                    return Direction.SOUTH;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        public Direction getNegative() {
            switch (ordinal()) {
                case 0:
                    return Direction.WEST;
                case 1:
                    return Direction.DOWN;
                case 2:
                    return Direction.NORTH;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        public Direction[] getDirections() {
            return new Direction[]{getPositive(), getNegative()};
        }

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        public static Axis getRandom(final RandomSource random) {
            return (Axis) Util.getRandom(VALUES, random);
        }

        @Override // java.util.function.Predicate
        public boolean test(final Direction input) {
            return input != null && input.getAxis() == this;
        }

        public Plane getPlane() {
            switch (ordinal()) {
                case 0:
                case 2:
                    return Plane.HORIZONTAL;
                case 1:
                    return Plane.VERTICAL;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        public int choose(final int x, final int y, final int z) {
            switch (ordinal()) {
                case 0:
                    return x;
                case 1:
                    return y;
                case 2:
                    return z;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        public double choose(final double x, final double y, final double z) {
            switch (ordinal()) {
                case 0:
                    return x;
                case 1:
                    return y;
                case 2:
                    return z;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }

        public boolean choose(final boolean x, final boolean y, final boolean z) {
            switch (ordinal()) {
                case 0:
                    return x;
                case 1:
                    return y;
                case 2:
                    return z;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/Direction$AxisDirection.class */
    public enum AxisDirection {
        POSITIVE(1, "Towards positive"),
        NEGATIVE(-1, "Towards negative");
        
        private final int step;
        private final String name;

        AxisDirection(final int step, final String name) {
            this.step = step;
            this.name = name;
        }

        public int getStep() {
            return this.step;
        }

        public String getName() {
            return this.name;
        }

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        public AxisDirection opposite() {
            return this == POSITIVE ? NEGATIVE : POSITIVE;
        }
    }

    public Vec3i getUnitVec3i() {
        return this.normal;
    }

    public Vec3 getUnitVec3() {
        return this.normalVec3;
    }

    public Vector3fc getUnitVec3f() {
        return this.normalVec3f;
    }

    public boolean isFacingAngle(final float yAngle) {
        float radians = yAngle * 0.017453292f;
        float dx = -Mth.sin(radians);
        float dz = Mth.cos(radians);
        return (((float) this.normal.getX()) * dx) + (((float) this.normal.getZ()) * dz) > 0.0f;
    }

    /* loaded from: client (1).jar:net/minecraft/core/Direction$Plane.class */
    public enum Plane implements Predicate<Direction>, Iterable<Direction> {
        HORIZONTAL(new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}, new Axis[]{Axis.X, Axis.Z}),
        VERTICAL(new Direction[]{Direction.UP, Direction.DOWN}, new Axis[]{Axis.Y});
        
        private final Direction[] faces;
        private final Axis[] axis;

        Plane(final Direction[] faces, final Axis[] axis) {
            this.faces = faces;
            this.axis = axis;
        }

        public Direction getRandomDirection(final RandomSource random) {
            return (Direction) Util.getRandom(this.faces, random);
        }

        public Axis getRandomAxis(final RandomSource random) {
            return (Axis) Util.getRandom(this.axis, random);
        }

        @Override // java.util.function.Predicate
        public boolean test(final Direction input) {
            return input != null && input.getAxis().getPlane() == this;
        }

        @Override // java.lang.Iterable
        public Iterator<Direction> iterator() {
            return Iterators.forArray(this.faces);
        }

        public Stream<Direction> stream() {
            return Arrays.stream(this.faces);
        }

        public List<Direction> shuffledCopy(final RandomSource random) {
            return Util.shuffledCopy(this.faces, random);
        }

        public int length() {
            return this.faces.length;
        }
    }
}
