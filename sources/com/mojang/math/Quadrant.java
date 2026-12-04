package com.mojang.math;

import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:com/mojang/math/Quadrant.class */
public enum Quadrant {
    R0(0, OctahedralGroup.IDENTITY, OctahedralGroup.IDENTITY, OctahedralGroup.IDENTITY),
    R90(1, OctahedralGroup.BLOCK_ROT_X_90, OctahedralGroup.BLOCK_ROT_Y_90, OctahedralGroup.BLOCK_ROT_Z_90),
    R180(2, OctahedralGroup.BLOCK_ROT_X_180, OctahedralGroup.BLOCK_ROT_Y_180, OctahedralGroup.BLOCK_ROT_Z_180),
    R270(3, OctahedralGroup.BLOCK_ROT_X_270, OctahedralGroup.BLOCK_ROT_Y_270, OctahedralGroup.BLOCK_ROT_Z_270);
    
    public static final Codec<Quadrant> CODEC = Codec.INT.comapFlatMap(degrees -> {
        switch (Mth.positiveModulo(degrees.intValue(), 360)) {
            case 0:
                return DataResult.success(R0);
            case 90:
                return DataResult.success(R90);
            case 180:
                return DataResult.success(R180);
            case 270:
                return DataResult.success(R270);
            default:
                return DataResult.error(() -> {
                    return "Invalid rotation " + degrees + " found, only 0/90/180/270 allowed";
                });
        }
    }, quadrant -> {
        switch (quadrant.ordinal()) {
            case 0:
                return 0;
            case 1:
                return 90;
            case 2:
                return 180;
            case 3:
                return 270;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    });
    public final int shift;
    public final OctahedralGroup rotationX;
    public final OctahedralGroup rotationY;
    public final OctahedralGroup rotationZ;

    Quadrant(final int shift, final OctahedralGroup rotationX, final OctahedralGroup rotationY, final OctahedralGroup rotationZ) {
        this.shift = shift;
        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;
    }

    @Deprecated
    public static Quadrant parseJson(final int degrees) {
        switch (Mth.positiveModulo(degrees, 360)) {
            case 0:
                return R0;
            case 90:
                return R90;
            case 180:
                return R180;
            case 270:
                return R270;
            default:
                throw new JsonParseException("Invalid rotation " + degrees + " found, only 0/90/180/270 allowed");
        }
    }

    public static OctahedralGroup fromXYAngles(final Quadrant xRotation, final Quadrant yRotation) {
        return yRotation.rotationY.compose(xRotation.rotationX);
    }

    public static OctahedralGroup fromXYZAngles(final Quadrant xRotation, final Quadrant yRotation, final Quadrant zRotation) {
        return zRotation.rotationZ.compose(yRotation.rotationY.compose(xRotation.rotationX));
    }

    public int rotateVertexIndex(final int index) {
        return (index + this.shift) % 4;
    }
}
