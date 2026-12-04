package com.mojang.blaze3d.vertex;

import com.mojang.math.Axis;
import com.mojang.math.MatrixUtil;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/* loaded from: client (1).jar:com/mojang/blaze3d/vertex/PoseStack.class */
public class PoseStack {
    private final List<Pose> poses = new ArrayList(16);
    private int lastIndex;

    public PoseStack() {
        this.poses.add(new Pose());
    }

    public void translate(final double xo, final double yo, final double zo) {
        translate((float) xo, (float) yo, (float) zo);
    }

    public void translate(final float xo, final float yo, final float zo) {
        last().translate(xo, yo, zo);
    }

    public void translate(final Vec3 offset) {
        translate(offset.x, offset.y, offset.z);
    }

    public void scale(final float xScale, final float yScale, final float zScale) {
        last().scale(xScale, yScale, zScale);
    }

    public void rotate(final Quaternionfc by) {
        last().rotate(by);
    }

    public void rotate(final Axis axis, final float angle) {
        last().rotate(axis, angle);
    }

    public void rotateDegrees(final Axis axis, final float angle) {
        last().rotateDegrees(axis, angle);
    }

    public void rotateAround(final Quaternionfc rotation, final float pivotX, final float pivotY, final float pivotZ) {
        last().rotateAround(rotation, pivotX, pivotY, pivotZ);
    }

    public void pushPose() {
        Pose lastPose = last();
        this.lastIndex++;
        if (this.lastIndex >= this.poses.size()) {
            this.poses.add(lastPose.copy());
        } else {
            this.poses.get(this.lastIndex).set(lastPose);
        }
    }

    public void popPose() {
        if (this.lastIndex == 0) {
            throw new NoSuchElementException();
        }
        this.lastIndex--;
    }

    public Pose last() {
        return this.poses.get(this.lastIndex);
    }

    public boolean isEmpty() {
        return this.lastIndex == 0;
    }

    public void setIdentity() {
        last().setIdentity();
    }

    public void mulPose(final Matrix4fc matrix) {
        last().mulPose(matrix);
    }

    public void mulPose(final Transformation matrix) {
        last().mulPose(matrix);
    }

    /* loaded from: client (1).jar:com/mojang/blaze3d/vertex/PoseStack$Pose.class */
    public static final class Pose {
        private final Matrix4f pose = new Matrix4f();
        private final Matrix3f normal = new Matrix3f();
        private boolean trustedNormals = true;

        private void computeNormalMatrix() {
            this.normal.set(this.pose).invert().transpose();
            this.trustedNormals = false;
        }

        public void set(final Pose pose) {
            this.pose.set(pose.pose);
            this.normal.set(pose.normal);
            this.trustedNormals = pose.trustedNormals;
        }

        public Matrix4f pose() {
            return this.pose;
        }

        public Matrix3f normal() {
            return this.normal;
        }

        public Vector3f transformNormal(final Vector3fc normal, final Vector3f destination) {
            return transformNormal(normal.x(), normal.y(), normal.z(), destination);
        }

        public Vector3f transformNormal(final float x, final float y, final float z, final Vector3f destination) {
            Vector3f result = this.normal.transform(x, y, z, destination);
            return this.trustedNormals ? result : result.normalize();
        }

        public Matrix4f translate(final float xo, final float yo, final float zo) {
            return this.pose.translate(xo, yo, zo);
        }

        public void scale(final float xScale, final float yScale, final float zScale) {
            this.pose.scale(xScale, yScale, zScale);
            if (Math.abs(xScale) == Math.abs(yScale) && Math.abs(yScale) == Math.abs(zScale)) {
                if (xScale < 0.0f || yScale < 0.0f || zScale < 0.0f) {
                    this.normal.scale(Math.signum(xScale), Math.signum(yScale), Math.signum(zScale));
                    return;
                }
                return;
            }
            this.normal.scale(1.0f / xScale, 1.0f / yScale, 1.0f / zScale);
            this.trustedNormals = false;
        }

        public void rotate(final Quaternionfc by) {
            this.pose.rotate(by);
            this.normal.rotate(by);
        }

        public void rotate(final Axis axis, final float angle) {
            axis.rotate(this.pose, angle);
            axis.rotate(this.normal, angle);
        }

        public void rotateDegrees(final Axis axis, final float angle) {
            axis.rotateDegrees(this.pose, angle);
            axis.rotateDegrees(this.normal, angle);
        }

        public void rotateAround(final Quaternionfc rotation, final float pivotX, final float pivotY, final float pivotZ) {
            this.pose.rotateAround(rotation, pivotX, pivotY, pivotZ);
            this.normal.rotate(rotation);
        }

        public void setIdentity() {
            this.pose.identity();
            this.normal.identity();
            this.trustedNormals = true;
        }

        public void mulPose(final Matrix4fc matrix) {
            this.pose.mul(matrix);
            if (!MatrixUtil.isPureTranslation(matrix)) {
                if (MatrixUtil.checkPropertyRaw(matrix, 16)) {
                    this.normal.mul(new Matrix3f(matrix));
                } else {
                    computeNormalMatrix();
                }
            }
        }

        public void mulPose(final Transformation transformation) {
            mulPose(transformation.getMatrix());
        }

        public Pose copy() {
            Pose pose = new Pose();
            pose.set(this);
            return pose;
        }
    }
}
