package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/Control.class */
public interface Control {
    default float rotateTowards(final float fromAngle, final float toAngle, final float maxRot) {
        float diff = Mth.degreesDifference(fromAngle, toAngle);
        float diffClamped = Math.clamp(diff, -maxRot, maxRot);
        return fromAngle + diffClamped;
    }
}
