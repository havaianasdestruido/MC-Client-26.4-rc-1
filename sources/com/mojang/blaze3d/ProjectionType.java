package com.mojang.blaze3d;

import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Matrix4f;

/* loaded from: client (1).jar:com/mojang/blaze3d/ProjectionType.class */
public enum ProjectionType {
    PERSPECTIVE(VertexSorting.DISTANCE_TO_ORIGIN, matrix, bias -> {
        matrix.scale(1.0f - (bias / 4096.0f));
    }),
    ORTHOGRAPHIC(VertexSorting.ORTHOGRAPHIC_Z, matrix2, bias2 -> {
        matrix2.translate(0.0f, 0.0f, bias2 / 512.0f);
    });
    
    private final VertexSorting vertexSorting;
    private final LayeringTransform layeringTransform;

    @FunctionalInterface
    /* loaded from: client (1).jar:com/mojang/blaze3d/ProjectionType$LayeringTransform.class */
    private interface LayeringTransform {
        void apply(Matrix4f matrix, float bias);
    }

    ProjectionType(final VertexSorting vertexSorting, final LayeringTransform layeringTransform) {
        this.vertexSorting = vertexSorting;
        this.layeringTransform = layeringTransform;
    }

    public VertexSorting vertexSorting() {
        return this.vertexSorting;
    }

    public void applyLayeringTransform(final Matrix4f matrix, final float bias) {
        this.layeringTransform.apply(matrix, bias);
    }
}
