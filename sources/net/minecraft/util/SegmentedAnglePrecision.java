package net.minecraft.util;

import net.minecraft.core.Direction;

/* loaded from: client (1).jar:net/minecraft/util/SegmentedAnglePrecision.class */
public class SegmentedAnglePrecision {
    private final int mask;
    private final int precision;
    private final float degreeToAngle;
    private final float angleToDegree;

    public SegmentedAnglePrecision(final int bitPrecision) {
        if (bitPrecision < 2) {
            throw new IllegalArgumentException("Precision cannot be less than 2 bits");
        }
        if (bitPrecision > 30) {
            throw new IllegalArgumentException("Precision cannot be greater than 30 bits");
        }
        int twoPi = 1 << bitPrecision;
        this.mask = twoPi - 1;
        this.precision = bitPrecision;
        this.degreeToAngle = twoPi / 360.0f;
        this.angleToDegree = 360.0f / twoPi;
    }

    public boolean isSameAxis(final int binaryAngleA, final int binaryAngleB) {
        int semicircleMask = getMask() >> 1;
        return (binaryAngleA & semicircleMask) == (binaryAngleB & semicircleMask);
    }

    public int fromDirection(final Direction direction) {
        if (direction.getAxis().isVertical()) {
            return 0;
        }
        int segmentedAngle2bit = direction.get2DDataValue();
        return segmentedAngle2bit << (this.precision - 2);
    }

    public int fromDegreesWithTurns(final float degrees) {
        return Math.round(degrees * this.degreeToAngle);
    }

    public int fromDegrees(final float degrees) {
        return normalize(fromDegreesWithTurns(degrees));
    }

    public float toDegreesWithTurns(final int binaryAngle) {
        return binaryAngle * this.angleToDegree;
    }

    public float toDegrees(final int binaryAngle) {
        float degrees = toDegreesWithTurns(normalize(binaryAngle));
        return degrees >= 180.0f ? degrees - 360.0f : degrees;
    }

    public int normalize(final int binaryAngle) {
        return binaryAngle & this.mask;
    }

    public int getMask() {
        return this.mask;
    }
}
