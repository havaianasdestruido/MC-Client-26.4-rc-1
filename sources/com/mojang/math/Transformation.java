package com.mojang.math;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:com/mojang/math/Transformation.class */
public final class Transformation {
    private final Matrix4fc matrix;
    private boolean decomposed;
    private Vector3fc translation;
    private Quaternionfc leftRotation;
    private Vector3fc scale;
    private Quaternionfc rightRotation;
    private static final Vector3fc ZERO_TRANSLATION = new Vector3f();
    private static final Vector3fc UNIT_SCALE = new Vector3f(1.0f, 1.0f, 1.0f);
    private static final Quaternionfc ZERO_ROTATION = new Quaternionf();
    public static final Codec<Transformation> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ExtraCodecs.VECTOR3F.fieldOf("translation").forGetter((v0) -> {
            return v0.translation();
        }), ExtraCodecs.QUATERNIONF.fieldOf("left_rotation").forGetter((v0) -> {
            return v0.leftRotation();
        }), ExtraCodecs.VECTOR3F.fieldOf("scale").forGetter((v0) -> {
            return v0.scale();
        }), ExtraCodecs.QUATERNIONF.fieldOf("right_rotation").forGetter((v0) -> {
            return v0.rightRotation();
        })).apply(i, Transformation::new);
    });
    public static final Codec<Transformation> EXTENDED_CODEC = Codec.withAlternative(CODEC, ExtraCodecs.MATRIX4F.xmap(Transformation::new, (v0) -> {
        return v0.getMatrix();
    }));
    public static final Transformation IDENTITY = (Transformation) Util.make(() -> {
        Transformation identity = new Transformation(new Matrix4f());
        identity.translation = ZERO_TRANSLATION;
        identity.leftRotation = ZERO_ROTATION;
        identity.scale = UNIT_SCALE;
        identity.rightRotation = ZERO_ROTATION;
        identity.decomposed = true;
        return identity;
    });

    public Transformation(final Matrix4fc matrix) {
        this.matrix = matrix;
    }

    public Transformation(final Vector3fc translation, final Quaternionfc leftRotation, final Vector3fc scale, final Quaternionfc rightRotation) {
        this.matrix = compose(translation, leftRotation, scale, rightRotation);
        this.translation = (Vector3fc) Objects.requireNonNullElse(translation, ZERO_TRANSLATION);
        this.leftRotation = (Quaternionfc) Objects.requireNonNullElse(leftRotation, ZERO_ROTATION);
        this.scale = (Vector3fc) Objects.requireNonNullElse(scale, UNIT_SCALE);
        this.rightRotation = (Quaternionfc) Objects.requireNonNullElse(rightRotation, ZERO_ROTATION);
        this.decomposed = true;
    }

    public Transformation compose(final Transformation that) {
        Matrix4f matrix = getMatrixCopy();
        matrix.mul(that.getMatrix());
        return new Transformation(matrix);
    }

    public Transformation inverse() {
        if (this == IDENTITY) {
            return this;
        }
        Matrix4f matrix = getMatrixCopy().invertAffine();
        if (matrix.isFinite()) {
            return new Transformation(matrix);
        }
        return null;
    }

    private void ensureDecomposed() {
        if (!this.decomposed) {
            Vector3f translation = new Vector3f();
            Quaternionf leftRotation = new Quaternionf();
            Vector3f scale = new Vector3f();
            Quaternionf rightRotation = new Quaternionf();
            MatrixUtil.svdDecompose(this.matrix, translation, leftRotation, scale, rightRotation);
            this.translation = translation;
            this.leftRotation = leftRotation;
            this.scale = scale;
            this.rightRotation = rightRotation;
            this.decomposed = true;
        }
    }

    private static Matrix4f compose(final Vector3fc translation, final Quaternionfc leftRotation, final Vector3fc scale, final Quaternionfc rightRotation) {
        Matrix4f result = new Matrix4f();
        if (translation != null) {
            result.translation(translation);
        }
        if (leftRotation != null) {
            result.rotate(leftRotation);
        }
        if (scale != null) {
            result.scale(scale);
        }
        if (rightRotation != null) {
            result.rotate(rightRotation);
        }
        return result;
    }

    public Matrix4fc getMatrix() {
        return this.matrix;
    }

    public Matrix4f getMatrixCopy() {
        return new Matrix4f(this.matrix);
    }

    public Vector3fc translation() {
        ensureDecomposed();
        return this.translation;
    }

    public Quaternionfc leftRotation() {
        ensureDecomposed();
        return this.leftRotation;
    }

    public Vector3fc scale() {
        ensureDecomposed();
        return this.scale;
    }

    public Quaternionfc rightRotation() {
        ensureDecomposed();
        return this.rightRotation;
    }

    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Transformation that = (Transformation) o;
        return Objects.equals(this.matrix, that.matrix);
    }

    public int hashCode() {
        return Objects.hash(this.matrix);
    }

    public Transformation slerp(final Transformation that, final float progress) {
        return new Transformation(translation().lerp(that.translation(), progress, new Vector3f()), leftRotation().slerp(that.leftRotation(), progress, new Quaternionf()), scale().lerp(that.scale(), progress, new Vector3f()), rightRotation().slerp(that.rightRotation(), progress, new Quaternionf()));
    }

    public static Matrix4fc compose(final Matrix4fc parent, final Optional<Transformation> transform) {
        return transform.isPresent() ? parent.mul(transform.get().getMatrix(), new Matrix4f()) : parent;
    }
}
