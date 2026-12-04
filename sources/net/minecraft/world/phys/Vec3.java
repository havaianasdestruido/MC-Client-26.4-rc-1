package net.minecraft.world.phys;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.network.LpVec3;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:net/minecraft/world/phys/Vec3.class */
public class Vec3 implements Position {
    public static final Codec<Vec3> CODEC = Codec.DOUBLE.listOf().comapFlatMap(input -> {
        return Util.fixedSize(input, 3).map(doubles -> {
            return new Vec3(((Double) doubles.get(0)).doubleValue(), ((Double) doubles.get(1)).doubleValue(), ((Double) doubles.get(2)).doubleValue());
        });
    }, pos -> {
        return List.of(Double.valueOf(pos.x()), Double.valueOf(pos.y()), Double.valueOf(pos.z()));
    });
    public static final StreamCodec<ByteBuf, Vec3> STREAM_CODEC = new StreamCodec<ByteBuf, Vec3>() { // from class: net.minecraft.world.phys.Vec3.1
        @Override // net.minecraft.network.codec.StreamDecoder
        public Vec3 decode(final ByteBuf input) {
            return new Vec3(input.readDouble(), input.readDouble(), input.readDouble());
        }

        @Override // net.minecraft.network.codec.StreamEncoder
        public void encode(final ByteBuf output, final Vec3 value) {
            output.writeDouble(value.x());
            output.writeDouble(value.y());
            output.writeDouble(value.z());
        }
    };
    public static final StreamCodec<ByteBuf, Vec3> LP_STREAM_CODEC = StreamCodec.of(LpVec3::write, LpVec3::read);
    public static final Vec3 ZERO = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    public static final Vec3 X_AXIS = new Vec3(1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    public static final Vec3 Y_AXIS = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    public static final Vec3 Z_AXIS = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d);
    public final double x;
    public final double y;
    public final double z;

    public static Vec3 atLowerCornerOf(final Vec3i pos) {
        return new Vec3(pos.getX(), pos.getY(), pos.getZ());
    }

    public static Vec3 atLowerCornerWithOffset(final Vec3i pos, final double x, final double y, final double z) {
        return new Vec3(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
    }

    public static Vec3 atCenterOf(final Vec3i pos) {
        return atLowerCornerWithOffset(pos, 0.5d, 0.5d, 0.5d);
    }

    public static Vec3 atCenterOfWithY(final Vec3i pos, final double y) {
        return new Vec3(pos.getX() + 0.5d, y, pos.getZ() + 0.5d);
    }

    public static Vec3 atBottomCenterOf(final Vec3i pos) {
        return atLowerCornerWithOffset(pos, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d);
    }

    public static Vec3 upFromBottomCenterOf(final Vec3i pos, final double yOffset) {
        return atLowerCornerWithOffset(pos, 0.5d, yOffset, 0.5d);
    }

    public Vec3(final double x, final double y, final double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3(final Vector3fc vec) {
        this(vec.x(), vec.y(), vec.z());
    }

    public Vec3(final Vec3i vec) {
        this(vec.getX(), vec.getY(), vec.getZ());
    }

    public Vec3 vectorTo(final Vec3 vec) {
        return new Vec3(vec.x - this.x, vec.y - this.y, vec.z - this.z);
    }

    public Vec3 normalize() {
        double dist = Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
        if (dist < 9.999999747378752E-6d) {
            return ZERO;
        }
        return new Vec3(this.x / dist, this.y / dist, this.z / dist);
    }

    public double dot(final Vec3 vec) {
        return (this.x * vec.x) + (this.y * vec.y) + (this.z * vec.z);
    }

    public Vec3 cross(final Vec3 vec) {
        return new Vec3((this.y * vec.z) - (this.z * vec.y), (this.z * vec.x) - (this.x * vec.z), (this.x * vec.y) - (this.y * vec.x));
    }

    public Vec3 subtract(final Vec3 vec) {
        return subtract(vec.x, vec.y, vec.z);
    }

    public Vec3 subtract(final double value) {
        return subtract(value, value, value);
    }

    public Vec3 subtract(final double x, final double y, final double z) {
        return add(-x, -y, -z);
    }

    public Vec3 add(final double value) {
        return add(value, value, value);
    }

    public Vec3 add(final Vec3 vec) {
        return add(vec.x, vec.y, vec.z);
    }

    public Vec3 add(final double x, final double y, final double z) {
        return new Vec3(this.x + x, this.y + y, this.z + z);
    }

    public boolean closerThan(final Position pos, final double distance) {
        return distanceToSqr(pos.x(), pos.y(), pos.z()) < distance * distance;
    }

    public double distanceTo(final Vec3 vec) {
        double xd = vec.x - this.x;
        double yd = vec.y - this.y;
        double zd = vec.z - this.z;
        return Math.sqrt((xd * xd) + (yd * yd) + (zd * zd));
    }

    public double distanceToSqr(final Vec3 vec) {
        double xd = vec.x - this.x;
        double yd = vec.y - this.y;
        double zd = vec.z - this.z;
        return (xd * xd) + (yd * yd) + (zd * zd);
    }

    public double distanceToSqr(final double x, final double y, final double z) {
        double xd = x - this.x;
        double yd = y - this.y;
        double zd = z - this.z;
        return (xd * xd) + (yd * yd) + (zd * zd);
    }

    public boolean closerThan(final Vec3 vec, final double distanceXZ, final double distanceY) {
        double dx = vec.x() - this.x;
        double dy = vec.y() - this.y;
        double dz = vec.z() - this.z;
        return Mth.lengthSquared(dx, dz) < Mth.square(distanceXZ) && Math.abs(dy) < distanceY;
    }

    public Vec3 scale(final double scale) {
        return multiply(scale, scale, scale);
    }

    public Vec3 reverse() {
        return scale(-1.0d);
    }

    public Vec3 multiply(final Vec3 scale) {
        return multiply(scale.x, scale.y, scale.z);
    }

    public Vec3 multiply(final double xScale, final double yScale, final double zScale) {
        return new Vec3(this.x * xScale, this.y * yScale, this.z * zScale);
    }

    public Vec3 horizontal() {
        return new Vec3(this.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, this.z);
    }

    public Vec3 offsetRandom(final RandomSource random, final float offset) {
        return add((random.nextFloat() - 0.5f) * offset, (random.nextFloat() - 0.5f) * offset, (random.nextFloat() - 0.5f) * offset);
    }

    public Vec3 offsetRandomXZ(final RandomSource random, final float offset) {
        return add((random.nextFloat() - 0.5f) * offset, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (random.nextFloat() - 0.5f) * offset);
    }

    public double length() {
        return Math.sqrt((this.x * this.x) + (this.y * this.y) + (this.z * this.z));
    }

    public double lengthSqr() {
        return (this.x * this.x) + (this.y * this.y) + (this.z * this.z);
    }

    public double horizontalDistance() {
        return Math.sqrt((this.x * this.x) + (this.z * this.z));
    }

    public double horizontalDistanceSqr() {
        return (this.x * this.x) + (this.z * this.z);
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof Vec3) {
            Vec3 vec3 = (Vec3) o;
            return Double.compare(vec3.x, this.x) == 0 && Double.compare(vec3.y, this.y) == 0 && Double.compare(vec3.z, this.z) == 0;
        }
        return false;
    }

    public int hashCode() {
        long temp = Double.doubleToLongBits(this.x);
        int result = (int) (temp ^ (temp >>> 32));
        long temp2 = Double.doubleToLongBits(this.y);
        int result2 = (31 * result) + ((int) (temp2 ^ (temp2 >>> 32)));
        long temp3 = Double.doubleToLongBits(this.z);
        return (31 * result2) + ((int) (temp3 ^ (temp3 >>> 32)));
    }

    public String toString() {
        double d = this.x;
        double d2 = this.y;
        double d3 = this.z;
        return "(" + d + ", " + d + ", " + d2 + ")";
    }

    public Vec3 lerp(final Vec3 vec, final double a) {
        return new Vec3(Mth.lerp(a, this.x, vec.x), Mth.lerp(a, this.y, vec.y), Mth.lerp(a, this.z, vec.z));
    }

    public Vec3 xRot(final float radians) {
        float cos = Mth.cos(radians);
        float sin = Mth.sin(radians);
        double xx = this.x;
        double yy = (this.y * cos) + (this.z * sin);
        double zz = (this.z * cos) - (this.y * sin);
        return new Vec3(xx, yy, zz);
    }

    public Vec3 yRot(final float radians) {
        float cos = Mth.cos(radians);
        float sin = Mth.sin(radians);
        double xx = (this.x * cos) + (this.z * sin);
        double yy = this.y;
        double zz = (this.z * cos) - (this.x * sin);
        return new Vec3(xx, yy, zz);
    }

    public Vec3 zRot(final float radians) {
        float cos = Mth.cos(radians);
        float sin = Mth.sin(radians);
        double xx = (this.x * cos) + (this.y * sin);
        double yy = (this.y * cos) - (this.x * sin);
        double zz = this.z;
        return new Vec3(xx, yy, zz);
    }

    public Vec3 rotateClockwise90() {
        return new Vec3(-this.z, this.y, this.x);
    }

    public static Vec3 directionFromRotation(final Vec2 rotation) {
        return directionFromRotation(rotation.x, rotation.y);
    }

    public static Vec3 directionFromRotation(final float rotX, final float rotY) {
        float yCos = Mth.cos(((-rotY) * 0.017453292f) - 3.1415927f);
        float ySin = Mth.sin(((-rotY) * 0.017453292f) - 3.1415927f);
        float xCos = -Mth.cos((-rotX) * 0.017453292f);
        float xSin = Mth.sin((-rotX) * 0.017453292f);
        return new Vec3(ySin * xCos, xSin, yCos * xCos);
    }

    public Vec2 rotation() {
        float yaw = ((float) Math.atan2(-this.x, this.z)) * 57.295776f;
        float pitch = ((float) Math.asin((-this.y) / Math.sqrt(((this.x * this.x) + (this.y * this.y)) + (this.z * this.z)))) * 57.295776f;
        return new Vec2(pitch, yaw);
    }

    public Vec3 align(final EnumSet<Direction.Axis> axes) {
        double x = axes.contains(Direction.Axis.X) ? Mth.floor(this.x) : this.x;
        double y = axes.contains(Direction.Axis.Y) ? Mth.floor(this.y) : this.y;
        double z = axes.contains(Direction.Axis.Z) ? Mth.floor(this.z) : this.z;
        return new Vec3(x, y, z);
    }

    public double get(final Direction.Axis axis) {
        return axis.choose(this.x, this.y, this.z);
    }

    public Vec3 with(final Direction.Axis axis, final double value) {
        double x = axis == Direction.Axis.X ? value : this.x;
        double y = axis == Direction.Axis.Y ? value : this.y;
        double z = axis == Direction.Axis.Z ? value : this.z;
        return new Vec3(x, y, z);
    }

    public Vec3 relative(final Direction direction, final double distance) {
        Vec3i normal = direction.getUnitVec3i();
        return new Vec3(this.x + (distance * normal.getX()), this.y + (distance * normal.getY()), this.z + (distance * normal.getZ()));
    }

    @Override // net.minecraft.core.Position
    public final double x() {
        return this.x;
    }

    @Override // net.minecraft.core.Position
    public final double y() {
        return this.y;
    }

    @Override // net.minecraft.core.Position
    public final double z() {
        return this.z;
    }

    public Vector3f toVector3f() {
        return new Vector3f((float) this.x, (float) this.y, (float) this.z);
    }

    public Vec3 projectedOn(final Vec3 onto) {
        if (onto.lengthSqr() == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return onto;
        }
        return onto.scale(dot(onto)).scale(1.0d / onto.lengthSqr());
    }

    public boolean isFinite() {
        return Double.isFinite(this.x) && Double.isFinite(this.y) && Double.isFinite(this.z);
    }
}
