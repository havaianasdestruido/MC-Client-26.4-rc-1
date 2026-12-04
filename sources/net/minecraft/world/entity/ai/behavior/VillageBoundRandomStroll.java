package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/VillageBoundRandomStroll.class */
public class VillageBoundRandomStroll {
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;

    public static OneShot<PathfinderMob> create(final float speedModifier) {
        return create(speedModifier, 10, 7);
    }

    public static OneShot<PathfinderMob> create(final float speedModifier, final int maxXyDist, final int maxYDist) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.WALK_TARGET)).apply(i, walkTarget -> {
                return level, body, timestamp -> {
                    Vec3 landPos;
                    BlockPos bodyPos = body.blockPosition();
                    if (level.isVillage(bodyPos)) {
                        landPos = LandRandomPos.getPos(body, maxXyDist, maxYDist);
                    } else {
                        SectionPos sectionPos = SectionPos.of(bodyPos);
                        SectionPos optimalSectionPos = BehaviorUtils.findSectionClosestToVillage(level, sectionPos, 2);
                        if (optimalSectionPos != sectionPos) {
                            landPos = DefaultRandomPos.getPosTowards(body, maxXyDist, maxYDist, Vec3.atBottomCenterOf(optimalSectionPos.center()), 1.5707963705062866d);
                        } else {
                            landPos = LandRandomPos.getPos(body, maxXyDist, maxYDist);
                        }
                    }
                    walkTarget.setOrErase(Optional.ofNullable(landPos).map(pos -> {
                        return new WalkTarget(pos, speedModifier, 0);
                    }));
                    return true;
                };
            });
        });
    }
}
