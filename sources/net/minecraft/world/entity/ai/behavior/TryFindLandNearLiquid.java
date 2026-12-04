package net.minecraft.world.entity.ai.behavior;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.apache.commons.lang3.mutable.MutableLong;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TryFindLandNearLiquid.class */
public class TryFindLandNearLiquid {
    public static BehaviorControl<PathfinderMob> create(final int range, final float speedModifier, final TagKey<Fluid> fluidTag) {
        MutableLong nextOkStartTime = new MutableLong(0L);
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.ATTACK_TARGET), i.absent(MemoryModuleType.WALK_TARGET), i.registered(MemoryModuleType.LOOK_TARGET)).apply(i, memoryAccessor, walkTarget, lookTarget -> {
                return level, body, timestamp -> {
                    if (level.getFluidState(body.blockPosition()).isSourceOfType(fluidTag)) {
                        return false;
                    }
                    if (timestamp < nextOkStartTime.longValue()) {
                        nextOkStartTime.setValue(timestamp + 40);
                        return true;
                    }
                    CollisionContext context = CollisionContext.of(body);
                    BlockPos bodyBlockPos = body.blockPosition();
                    BlockPos.MutableBlockPos testPos = new BlockPos.MutableBlockPos();
                    level.findBlocksInBoxByManhattanDistance(bodyBlockPos, range).filterPos(pos -> {
                        return pos.differsHorizontally(bodyBlockPos);
                    }).findFirst(pos2, state -> {
                        if (!state.getCollisionShape(level, pos2, context).isEmpty() || level.getBlockState(testPos.setWithOffset(pos2, Direction.DOWN)).getCollisionShape(level, pos2, context).isEmpty()) {
                            return false;
                        }
                        Iterator i$ = Direction.Plane.HORIZONTAL.iterator();
                        while (i$.hasNext()) {
                            Direction direction = i$.next();
                            testPos.setWithOffset(pos2, direction);
                            if (level.getBlockState(testPos).isAir() && level.getBlockState(testPos.move(Direction.DOWN)).getFluidState().isSourceOfType(fluidTag)) {
                                return true;
                            }
                        }
                        return false;
                    }).ifPresent(pos3 -> {
                        BlockPos targetPos = pos3.immutable();
                        lookTarget.set(new BlockPosTracker(targetPos));
                        walkTarget.set(new WalkTarget(new BlockPosTracker(targetPos), speedModifier, 0));
                    });
                    nextOkStartTime.setValue(timestamp + 40);
                    return true;
                };
            });
        });
    }
}
