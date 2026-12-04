package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/RingBell.class */
public class RingBell {
    private static final float BELL_RING_CHANCE = 0.95f;
    public static final int RING_BELL_FROM_DISTANCE = 3;

    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.MEETING_POINT)).apply(i, meetingPoint -> {
                return level, body, timestamp -> {
                    if (level.getRandom().nextFloat() <= BELL_RING_CHANCE) {
                        return false;
                    }
                    BlockPos pos = ((GlobalPos) i.get(meetingPoint)).pos();
                    if (pos.closerThan(body.blockPosition(), 3.0d)) {
                        BlockState state = level.getBlockState(pos);
                        if (state.is((BlockState) Blocks.BELL)) {
                            BellBlock bellBlock = (BellBlock) state.getBlock();
                            bellBlock.attemptToRing(body, level, pos, null);
                            return true;
                        }
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
