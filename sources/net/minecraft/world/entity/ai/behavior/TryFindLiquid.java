package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Continuation;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.apache.commons.lang3.mutable.MutableLong;
import org.apache.commons.lang3.mutable.MutableObject;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TryFindLiquid.class */
public class TryFindLiquid {
    public static BehaviorControl<PathfinderMob> create(final int range, final float speedModifier, final TagKey<Fluid> fluidTag) {
        MutableLong nextOkStartTime = new MutableLong(0L);
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.ATTACK_TARGET), i.absent(MemoryModuleType.WALK_TARGET), i.registered(MemoryModuleType.LOOK_TARGET)).apply(i, memoryAccessor, walkTarget, lookTarget -> {
                return level, body, timestamp -> {
                    if (level.getFluidState(body.blockPosition()).isSourceOfType(fluidTag)) {
                        return false;
                    }
                    if (timestamp < nextOkStartTime.longValue()) {
                        nextOkStartTime.setValue(timestamp + 20 + 2);
                        return true;
                    }
                    MutableObject<BlockPos> foundPos = new MutableObject<>((Object) null);
                    BlockPos bodyBlockPos = body.blockPosition();
                    level.findBlocksInBoxByManhattanDistance(bodyBlockPos, range).filterPos(pos -> {
                        return pos.differsHorizontally(bodyBlockPos);
                    }).filterState(state -> {
                        return (state.getBlock() instanceof LiquidBlock) && state.getFluidState().isSourceOfType(fluidTag);
                    }).forEachUntil(pos2, blockState -> {
                        BlockState aboveState = level.getBlockState(pos2.above());
                        if (aboveState.isAir()) {
                            foundPos.setValue(pos2.immutable());
                            return Continuation.ABORT;
                        }
                        if (foundPos.get() == null && !pos2.closerToCenterThan(body.position(), 1.5d)) {
                            foundPos.setValue(pos2.immutable());
                        }
                        return Continuation.CONTINUE;
                    });
                    BlockPos blockPos = (BlockPos) foundPos.get();
                    if (blockPos != null) {
                        lookTarget.set(new BlockPosTracker(blockPos));
                        walkTarget.set(new WalkTarget(new BlockPosTracker(blockPos), speedModifier, 0));
                    }
                    nextOkStartTime.setValue(timestamp + 40);
                    return true;
                };
            });
        });
    }
}
