package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.apache.commons.lang3.mutable.MutableLong;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TryFindLand.class */
public class TryFindLand {
    private static final int COOLDOWN_TICKS = 60;

    public static BehaviorControl<PathfinderMob> create(final int range, final float speedModifier) {
        MutableLong nextOkStartTime = new MutableLong(0L);
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.ATTACK_TARGET), i.absent(MemoryModuleType.WALK_TARGET), i.registered(MemoryModuleType.LOOK_TARGET)).apply(i, attackTarget, walkTarget, lookTarget -> {
                return level, body, timestamp -> {
                    if (!level.getFluidState(body.blockPosition()).is((TagKey) FluidTags.WATER)) {
                        return false;
                    }
                    if (timestamp < nextOkStartTime.longValue()) {
                        nextOkStartTime.setValue(timestamp + 60);
                        return true;
                    }
                    BlockPos bodyBlockPos = body.blockPosition();
                    BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();
                    CollisionContext context = CollisionContext.of(body);
                    level.findBlocksInBoxByManhattanDistance(bodyBlockPos, range).filterPos(pos -> {
                        return pos.differsHorizontally(bodyBlockPos);
                    }).filterState(state -> {
                        return state.getFluidState().isEmpty();
                    }).findFirst(pos2, state2 -> {
                        return canStandOn(level, pos2, state2, context, belowPos);
                    }).ifPresent(pos3 -> {
                        BlockPos targetPos = pos3.immutable();
                        lookTarget.set(new BlockPosTracker(targetPos));
                        walkTarget.set(new WalkTarget(new BlockPosTracker(targetPos), speedModifier, 1));
                    });
                    nextOkStartTime.setValue(timestamp + 60);
                    return true;
                };
            });
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean canStandOn(final ServerLevel level, final BlockPos pos, final BlockState state, final CollisionContext context, final BlockPos.MutableBlockPos belowPos) {
        return state.getCollisionShape(level, pos, context).isEmpty() && level.getBlockState(belowPos.setWithOffset(pos, Direction.DOWN)).isFaceSturdy(level, belowPos, Direction.UP);
    }
}
