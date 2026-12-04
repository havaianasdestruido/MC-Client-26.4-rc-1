package net.minecraft.world.level.block;

import com.mojang.math.OctahedralGroup;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/world/level/block/Rotation.class */
public enum Rotation implements StringRepresentable {
    NONE(0, "none", OctahedralGroup.IDENTITY),
    CLOCKWISE_90(1, "clockwise_90", OctahedralGroup.ROT_90_Y_NEG),
    CLOCKWISE_180(2, "180", OctahedralGroup.ROT_180_FACE_XZ),
    COUNTERCLOCKWISE_90(3, "counterclockwise_90", OctahedralGroup.ROT_90_Y_POS);
    
    public static final Codec<Rotation> CODEC = StringRepresentable.fromEnum(Rotation::values);
    public static final StreamCodec<ByteBuf, Rotation> STREAM_CODEC = ByteBufCodecs.enumCodec(Rotation.class, (v0) -> {
        return v0.getIndex();
    }, ByIdMap.OutOfBoundsStrategy.WRAP);
    @Deprecated
    public static final Codec<Rotation> LEGACY_CODEC = ExtraCodecs.legacyEnum(Rotation::valueOf);
    private final int index;
    private final String id;
    private final OctahedralGroup rotation;

    Rotation(final int index, final String id, final OctahedralGroup rotation) {
        this.index = index;
        this.id = id;
        this.rotation = rotation;
    }

    public Rotation getRotated(final Rotation rot) {
        switch (rot.ordinal()) {
            case 1:
                switch (ordinal()) {
                    case 0:
                        return CLOCKWISE_90;
                    case 1:
                        return CLOCKWISE_180;
                    case 2:
                        return COUNTERCLOCKWISE_90;
                    case 3:
                        return NONE;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            case 2:
                switch (ordinal()) {
                    case 0:
                        return CLOCKWISE_180;
                    case 1:
                        return COUNTERCLOCKWISE_90;
                    case 2:
                        return NONE;
                    case 3:
                        return CLOCKWISE_90;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            case 3:
                switch (ordinal()) {
                    case 0:
                        return COUNTERCLOCKWISE_90;
                    case 1:
                        return NONE;
                    case 2:
                        return CLOCKWISE_90;
                    case 3:
                        return CLOCKWISE_180;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            default:
                return this;
        }
    }

    public OctahedralGroup rotation() {
        return this.rotation;
    }

    public Direction rotate(final Direction direction) {
        if (direction.getAxis() == Direction.Axis.Y) {
            return direction;
        }
        switch (ordinal()) {
            case 1:
                return direction.getClockWise();
            case 2:
                return direction.getOpposite();
            case 3:
                return direction.getCounterClockWise();
            default:
                return direction;
        }
    }

    public int rotate(final int rotation, final int steps) {
        switch (ordinal()) {
            case 1:
                return (rotation + (steps / 4)) % steps;
            case 2:
                return (rotation + (steps / 2)) % steps;
            case 3:
                return (rotation + ((steps * 3) / 4)) % steps;
            default:
                return rotation;
        }
    }

    public static Rotation getRandom(final RandomSource random) {
        return (Rotation) Util.getRandom(values(), random);
    }

    public static List<Rotation> getShuffled(final RandomSource random) {
        return Util.shuffledCopy(values(), random);
    }

    @Override // net.minecraft.util.StringRepresentable
    public String getSerializedName() {
        return this.id;
    }

    private int getIndex() {
        return this.index;
    }
}
