package net.minecraft.client.animation;

import org.joml.Vector3f;

/* loaded from: client (1).jar:net/minecraft/client/animation/KeyframeAnimations.class */
public class KeyframeAnimations {
    public static Vector3f posVec(final float x, final float y, final float z) {
        return new Vector3f(x, -y, z);
    }

    public static Vector3f degreeVec(final float x, final float y, final float z) {
        return new Vector3f(x * 0.017453292f, y * 0.017453292f, z * 0.017453292f);
    }

    public static Vector3f scaleVec(final double x, final double y, final double z) {
        return new Vector3f((float) (x - 1.0d), (float) (y - 1.0d), (float) (z - 1.0d));
    }
}
