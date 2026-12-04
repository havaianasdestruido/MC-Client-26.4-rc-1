package net.minecraft.world.entity.ai.behavior;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/LongJumpUtil.class */
public final class LongJumpUtil {
    public static Optional<Vec3> calculateJumpVectorForAngle(final Mob body, final Vec3 targetPos, final float maxJumpVelocity, final int angle, final boolean checkCollision) {
        Vec3 mobPos = body.position();
        Vec3 directionVectorPlane = new Vec3(targetPos.x - mobPos.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, targetPos.z - mobPos.z).normalize().scale(0.5d);
        Vec3 targetPosition = targetPos.subtract(directionVectorPlane);
        Vec3 directionVector = targetPosition.subtract(mobPos);
        float angrad = (angle * 3.1415927f) / 180.0f;
        double xzAng = Math.atan2(directionVector.z, directionVector.x);
        double r2 = directionVector.subtract(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, directionVector.y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).lengthSqr();
        double r = Math.sqrt(r2);
        double y = directionVector.y;
        double g = body.getGravity();
        double sin2ang = Math.sin(2.0f * angrad);
        double cosangsqr = Math.pow(Math.cos(angrad), 2.0d);
        double sinangrad = Math.sin(angrad);
        double cosangrad = Math.cos(angrad);
        double sinxzAng = Math.sin(xzAng);
        double cosxzAng = Math.cos(xzAng);
        double v0sqr = (r2 * g) / ((r * sin2ang) - ((2.0d * y) * cosangsqr));
        if (v0sqr < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return Optional.empty();
        }
        double v0 = Math.sqrt(v0sqr);
        if (v0 > maxJumpVelocity) {
            return Optional.empty();
        }
        double v0r = v0 * cosangrad;
        double v0y = v0 * sinangrad;
        if (checkCollision) {
            int samples = Mth.ceil(r / v0r) * 2;
            double ri = 0.0d;
            Vec3 previousPos = null;
            EntityDimensions mobDimensions = body.getDimensions(Pose.LONG_JUMPING);
            for (int i = 0; i < samples - 1; i++) {
                ri += r / samples;
                double yi = ((sinangrad / cosangrad) * ri) - ((Math.pow(ri, 2.0d) * g) / ((2.0d * v0sqr) * Math.pow(cosangrad, 2.0d)));
                double xi = ri * cosxzAng;
                double zi = ri * sinxzAng;
                Vec3 samplePos = new Vec3(mobPos.x + xi, mobPos.y + yi, mobPos.z + zi);
                if (previousPos != null && !isClearTransition(body, mobDimensions, previousPos, samplePos)) {
                    return Optional.empty();
                }
                previousPos = samplePos;
            }
        }
        return Optional.of(new Vec3(v0r * cosxzAng, v0y, v0r * sinxzAng).scale(0.949999988079071d));
    }

    private static boolean isClearTransition(final Mob body, final EntityDimensions entityDimensions, final Vec3 position1, final Vec3 position2) {
        Vec3 direction = position2.subtract(position1);
        double minDimension = Math.min(entityDimensions.width(), entityDimensions.height());
        int checks = Mth.ceil(direction.length() / minDimension);
        Vec3 normalizedDirection = direction.normalize();
        Vec3 nextPointToCheck = position1;
        int i = 0;
        while (i < checks) {
            nextPointToCheck = i == checks - 1 ? position2 : nextPointToCheck.add(normalizedDirection.scale(minDimension * 0.8999999761581421d));
            if (body.level().noCollision(body, entityDimensions.makeBoundingBox(nextPointToCheck))) {
                i++;
            } else {
                return false;
            }
        }
        return true;
    }
}
