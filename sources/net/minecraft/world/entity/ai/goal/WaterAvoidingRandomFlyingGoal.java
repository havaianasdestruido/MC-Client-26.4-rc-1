package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/WaterAvoidingRandomFlyingGoal.class */
public class WaterAvoidingRandomFlyingGoal extends WaterAvoidingRandomStrollGoal {
    public WaterAvoidingRandomFlyingGoal(final PathfinderMob mob, final double speedModifier) {
        super(mob, speedModifier);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal, net.minecraft.world.entity.ai.goal.RandomStrollGoal
    public Vec3 getPosition() {
        Vec3 wanderDirection = this.mob.getViewVector(0.0f);
        Vec3 groundBasedPosition = HoverRandomPos.getPos(this.mob, 8, 7, wanderDirection.x, wanderDirection.z, 1.5707964f, 3, 1);
        if (groundBasedPosition != null) {
            return groundBasedPosition;
        }
        return AirAndWaterRandomPos.getPos(this.mob, 8, 4, -2, wanderDirection.x, wanderDirection.z, 1.5707963705062866d);
    }
}
