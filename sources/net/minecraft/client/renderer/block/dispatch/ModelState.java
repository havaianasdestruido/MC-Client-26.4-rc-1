package net.minecraft.client.renderer.block.dispatch;

import com.mojang.math.Transformation;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/ModelState.class */
public interface ModelState {
    public static final Matrix4fc NO_TRANSFORM = new Matrix4f();

    default Transformation transformation() {
        return Transformation.IDENTITY;
    }

    default Matrix4fc faceTransformation(final Direction face) {
        return NO_TRANSFORM;
    }

    default Matrix4fc inverseFaceTransformation(final Direction face) {
        return NO_TRANSFORM;
    }
}
