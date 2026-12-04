package net.minecraft.world.entity.ai.behavior;

import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/InsideBrownianWalk.class */
public class InsideBrownianWalk {
    public static BehaviorControl<PathfinderMob> create(final float speedModifier) {
        return BehaviorBuilder.create(i -> {
            return i.group(i.absent(MemoryModuleType.WALK_TARGET)).apply(i, walkTarget -> {
                return level, body, timestamp -> {
                    if (level.canSeeSky(body.blockPosition())) {
                        return false;
                    }
                    BlockPos bodyPos = body.blockPosition();
                    List<BlockPos> poses = (List) BlockPos.betweenClosedStream(bodyPos.offset(-1, -1, -1), bodyPos.offset(1, 1, 1)).map((v0) -> {
                        return v0.immutable();
                    }).collect(Util.toMutableList());
                    Collections.shuffle(poses);
                    poses.stream().filter(pos -> {
                        return !level.canSeeSky(pos);
                    }).filter(pos2 -> {
                        return level.loadedAndEntityCanStandOn(pos2, body);
                    }).filter(pos3 -> {
                        return level.noCollision(body);
                    }).findFirst().ifPresent(target -> {
                        walkTarget.set(new WalkTarget(target, speedModifier, 0));
                    });
                    return true;
                };
            });
        });
    }
}
