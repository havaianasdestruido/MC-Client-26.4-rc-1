package com.mojang.math;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:com/mojang/math/Axis.class */
public interface Axis {
    public static final Axis XN = new Axis() { // from class: com.mojang.math.Axis.1
        @Override // com.mojang.math.Axis
        public Quaternionf rotation(final float angle) {
            return new Quaternionf().rotationX(-angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix3f rotate(final Matrix3f matrix, final float angle) {
            return matrix.rotateX(-angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix4f rotate(final Matrix4f matrix, final float angle) {
            return matrix.rotateX(-angle);
        }

        public String toString() {
            return "<rotation around -X>";
        }
    };
    public static final Axis XP = new Axis() { // from class: com.mojang.math.Axis.2
        @Override // com.mojang.math.Axis
        public Quaternionf rotation(final float angle) {
            return new Quaternionf().rotationX(angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix3f rotate(final Matrix3f matrix, final float angle) {
            return matrix.rotateX(angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix4f rotate(final Matrix4f matrix, final float angle) {
            return matrix.rotateX(angle);
        }

        public String toString() {
            return "<rotation around +X>";
        }
    };
    public static final Axis YN = new Axis() { // from class: com.mojang.math.Axis.3
        @Override // com.mojang.math.Axis
        public Quaternionf rotation(final float angle) {
            return new Quaternionf().rotationY(-angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix3f rotate(final Matrix3f matrix, final float angle) {
            return matrix.rotateY(-angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix4f rotate(final Matrix4f matrix, final float angle) {
            return matrix.rotateY(-angle);
        }

        public String toString() {
            return "<rotation around -Y>";
        }
    };
    public static final Axis YP = new Axis() { // from class: com.mojang.math.Axis.4
        @Override // com.mojang.math.Axis
        public Quaternionf rotation(final float angle) {
            return new Quaternionf().rotationY(angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix3f rotate(final Matrix3f matrix, final float angle) {
            return matrix.rotateY(angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix4f rotate(final Matrix4f matrix, final float angle) {
            return matrix.rotateY(angle);
        }

        public String toString() {
            return "<rotation around +Y>";
        }
    };
    public static final Axis ZN = new Axis() { // from class: com.mojang.math.Axis.5
        @Override // com.mojang.math.Axis
        public Quaternionf rotation(final float angle) {
            return new Quaternionf().rotationZ(-angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix3f rotate(final Matrix3f matrix, final float angle) {
            return matrix.rotateZ(-angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix4f rotate(final Matrix4f matrix, final float angle) {
            return matrix.rotateZ(-angle);
        }

        public String toString() {
            return "<rotation around -Z>";
        }
    };
    public static final Axis ZP = new Axis() { // from class: com.mojang.math.Axis.6
        @Override // com.mojang.math.Axis
        public Quaternionf rotation(final float angle) {
            return new Quaternionf().rotationZ(angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix3f rotate(final Matrix3f matrix, final float angle) {
            return matrix.rotateZ(angle);
        }

        @Override // com.mojang.math.Axis
        public Matrix4f rotate(final Matrix4f matrix, final float angle) {
            return matrix.rotateZ(angle);
        }

        public String toString() {
            return "<rotation around +Z>";
        }
    };

    Quaternionf rotation(float angle);

    Matrix3f rotate(Matrix3f matrix, float angle);

    Matrix4f rotate(Matrix4f matrix, float angle);

    static Axis of(final Vector3fc axis) {
        return new Axis() { // from class: com.mojang.math.Axis.7
            @Override // com.mojang.math.Axis
            public Quaternionf rotation(final float angle) {
                return new Quaternionf().rotationAxis(angle, axis);
            }

            @Override // com.mojang.math.Axis
            public Matrix3f rotate(final Matrix3f matrix, final float angle) {
                return matrix.rotate(angle, axis);
            }

            @Override // com.mojang.math.Axis
            public Matrix4f rotate(final Matrix4f matrix, final float angle) {
                return matrix.rotate(angle, axis);
            }

            public String toString() {
                return "<rotation around " + String.valueOf(axis) + ">";
            }
        };
    }

    default Quaternionf rotationDegrees(final float angle) {
        return rotation(angle * 0.017453292f);
    }

    default Matrix3f rotateDegrees(final Matrix3f matrix, final float angle) {
        return rotate(matrix, angle * 0.017453292f);
    }

    default Matrix4f rotateDegrees(final Matrix4f matrix, final float angle) {
        return rotate(matrix, angle * 0.017453292f);
    }
}
