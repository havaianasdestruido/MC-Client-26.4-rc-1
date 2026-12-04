package net.minecraft.world.entity.ai.behavior;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FrogspawnBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TryLaySpawnOnFluidNearLand.class */
public class TryLaySpawnOnFluidNearLand {
    public static BehaviorControl<LivingEntity> create(final Block spawnBlock) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.ATTACK_TARGET), i.present(MemoryModuleType.WALK_TARGET), i.present(MemoryModuleType.IS_PREGNANT)).apply(i, attackTarget, walkTarget, pregnant -> {
                return level, body, timestamp -> {
                    if (body.isInWater() || !body.onGround()) {
                        return false;
                    }
                    BlockPos belowPos = body.blockPosition().below();
                    Iterator i$ = Direction.Plane.HORIZONTAL.iterator();
                    while (i$.hasNext()) {
                        Direction direction = i$.next();
                        BlockPos relativePos = belowPos.relative(direction);
                        if (level.getBlockState(relativePos).getCollisionShape(level, relativePos).getFaceShape(Direction.UP).isEmpty() && FrogspawnBlock.supportsFrogSpawn(level, relativePos)) {
                            BlockPos spawnPos = relativePos.above();
                            if (level.getBlockState(spawnPos).isAir()) {
                                BlockState newState = spawnBlock.defaultBlockState();
                                level.setBlockAndUpdate(spawnPos, newState);
                                level.gameEvent(GameEvent.BLOCK_PLACE, spawnPos, GameEvent.Context.of(body, newState));
                                level.playSound((Entity) null, body, SoundEvents.FROG_LAY_SPAWN, SoundSource.BLOCKS);
                                pregnant.erase();
                                return true;
                            }
                        }
                    }
                    return true;
                };
            });
        });
    }
}
