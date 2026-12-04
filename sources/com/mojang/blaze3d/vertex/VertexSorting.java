package com.mojang.blaze3d.vertex;

import com.google.common.primitives.Floats;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.Objects;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/VertexSorting.class */
public interface VertexSorting {
    public static final VertexSorting DISTANCE_TO_ORIGIN = byDistance(0.0f, 0.0f, 0.0f);
    public static final VertexSorting ORTHOGRAPHIC_Z = byDistance(point -> {
        return -point.z();
    });

    @FunctionalInterface
    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/VertexSorting$DistanceFunction.class */
    public interface DistanceFunction {
        float apply(Vector3f value);
    }

    int[] sort(CompactVectorArray points);

    static VertexSorting byDistance(final float x, final float y, final float z) {
        return byDistance((Vector3fc) new Vector3f(x, y, z));
    }

    static VertexSorting byDistance(final Vector3fc origin) {
        Objects.requireNonNull(origin);
        return byDistance((v1) -> {
            return r0.distanceSquared(v1);
        });
    }

    static VertexSorting byDistance(final DistanceFunction function) {
        return values -> {
            Vector3f scratch = new Vector3f();
            float[] keys = new float[values.size()];
            int[] indices = new int[values.size()];
            for (int i = 0; i < values.size(); i++) {
                keys[i] = function.apply(values.get(i, scratch));
                indices[i] = i;
            }
            IntArrays.mergeSort(indices, o1, o2 -> {
                return Floats.compare(keys[o2], keys[o1]);
            });
            return indices;
        };
    }
}
