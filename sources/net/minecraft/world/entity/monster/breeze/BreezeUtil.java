package net.minecraft.world.entity.monster.breeze;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/monster/breeze/BreezeUtil.class */
public class BreezeUtil {
    private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 50.0d;

    public static Vec3 randomPointBehindTarget(final LivingEntity enemy, final RandomSource random) {
        float viewAngle = enemy.yHeadRot + 180.0f + ((((float) random.nextGaussian()) * 90.0f) / 2.0f);
        float r = Mth.lerp(random.nextFloat(), 4.0f, 8.0f);
        Vec3 direction = Vec3.directionFromRotation(0.0f, viewAngle).scale(r);
        return enemy.position().add(direction);
    }

    public static boolean hasLineOfSight(final Breeze breeze, final Vec3 target) {
        Vec3 from = new Vec3(breeze.getX(), breeze.getY(), breeze.getZ());
        return target.distanceTo(from) <= getMaxLineOfSightTestRange(breeze) && breeze.level().clip(new ClipContext(from, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, breeze)).getType() == HitResult.Type.MISS;
    }

    private static double getMaxLineOfSightTestRange(final Breeze breeze) {
        return Math.max((double) MAX_LINE_OF_SIGHT_TEST_RANGE, breeze.getAttributeValue(Attributes.FOLLOW_RANGE));
    }
}
