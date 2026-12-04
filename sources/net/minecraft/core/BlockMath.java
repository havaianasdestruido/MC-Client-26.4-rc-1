package net.minecraft.core;

import com.mojang.math.MatrixUtil;
import com.mojang.math.Transformation;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/core/BlockMath.class */
public class BlockMath {
    private static final Map<Direction, Transformation> VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL = new EnumMap(Map.of(Direction.SOUTH, Transformation.IDENTITY, Direction.EAST, new Transformation(null, new Quaternionf().rotateY(1.5707964f), null, null), Direction.WEST, new Transformation(null, new Quaternionf().rotateY(-1.5707964f), null, null), Direction.NORTH, new Transformation(null, new Quaternionf().rotateY(3.1415927f), null, null), Direction.UP, new Transformation(null, new Quaternionf().rotateX(-1.5707964f), null, null), Direction.DOWN, new Transformation(null, new Quaternionf().rotateX(1.5707964f), null, null)));
    private static final Map<Direction, Transformation> VANILLA_UV_TRANSFORM_GLOBAL_TO_LOCAL = new EnumMap(Util.mapValues(VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL, (v0) -> {
        return v0.inverse();
    }));

    public static Transformation blockCenterToCorner(final Transformation transform) {
        Matrix4f ret = new Matrix4f().translation(0.5f, 0.5f, 0.5f);
        ret.mul(transform.getMatrix());
        ret.translate(-0.5f, -0.5f, -0.5f);
        return new Transformation(ret);
    }

    public static Transformation blockCornerToCenter(final Transformation transform) {
        Matrix4f ret = new Matrix4f().translation(-0.5f, -0.5f, -0.5f);
        ret.mul(transform.getMatrix());
        ret.translate(0.5f, 0.5f, 0.5f);
        return new Transformation(ret);
    }

    public static Transformation getFaceTransformation(final Transformation transformation, final Direction originalSide) {
        if (MatrixUtil.isIdentity(transformation.getMatrix())) {
            return transformation;
        }
        Transformation faceAction = transformation.compose(VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL.get(originalSide));
        Vector3f transformedNormal = faceAction.getMatrix().transformDirection(new Vector3f(0.0f, 0.0f, 1.0f));
        Direction newSide = Direction.getApproximateNearest(transformedNormal.x, transformedNormal.y, transformedNormal.z);
        return VANILLA_UV_TRANSFORM_GLOBAL_TO_LOCAL.get(newSide).compose(faceAction);
    }
}
