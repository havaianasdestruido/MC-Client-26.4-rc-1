package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableInt;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SetHiddenState.class */
public class SetHiddenState {
    private static final int HIDE_TIMEOUT = 300;

    public static BehaviorControl<LivingEntity> create(final int seconds, final int closeEnoughDist) {
        int stayHiddenTicks = seconds * 20;
        MutableInt ticksHidden = new MutableInt(0);
        return BehaviorBuilder.create(i -> {
            return i.group(i.present(MemoryModuleType.HIDING_PLACE), i.present(MemoryModuleType.HEARD_BELL_TIME)).apply(i, hidingPlace, heardBellTime -> {
                return level, body, timestamp -> {
                    long timeTriggered = ((Long) i.get(heardBellTime)).longValue();
                    boolean timedOutTryingToHide = timeTriggered + 300 <= timestamp;
                    if (ticksHidden.intValue() > stayHiddenTicks || timedOutTryingToHide) {
                        heardBellTime.erase();
                        hidingPlace.erase();
                        body.getBrain().updateActivityFromSchedule(level.environmentAttributes(), level.getGameTime(), body.position());
                        ticksHidden.setValue(0);
                        return true;
                    }
                    BlockPos hidePos = ((GlobalPos) i.get(hidingPlace)).pos();
                    if (hidePos.closerThan(body.blockPosition(), closeEnoughDist)) {
                        ticksHidden.increment();
                        return true;
                    }
                    return true;
                };
            });
        });
    }
}
