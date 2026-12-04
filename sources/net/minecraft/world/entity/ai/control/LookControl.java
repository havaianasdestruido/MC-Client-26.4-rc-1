package net.minecraft.world.entity.ai.control;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/control/LookControl.class */
public interface LookControl extends Control {
    void setLookAt(double x, double y, double z);

    void setLookAt(double x, double y, double z, float yMaxRotSpeed, float xMaxRotAngle);

    void tick();

    boolean isLookingAtTarget();

    Vec3 getWantedPosition();

    default void setLookAt(final Vec3 vec) {
        setLookAt(vec.x, vec.y, vec.z);
    }

    default void setLookAt(final Entity target) {
        setLookAt(target.getX(), target.getEyeY(), target.getZ());
    }

    default void setLookAt(final Entity target, final float yMaxRotSpeed, final float xMaxRotAngle) {
        setLookAt(target.getX(), target.getEyeY(), target.getZ(), yMaxRotSpeed, xMaxRotAngle);
    }
}
