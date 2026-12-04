package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/SleepInBed.class */
public class SleepInBed extends Behavior<LivingEntity> {
    public static final int COOLDOWN_AFTER_BEING_WOKEN = 100;
    private long nextOkStartTime;

    public SleepInBed() {
        super(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_PRESENT, MemoryModuleType.LAST_WOKEN, MemoryStatus.REGISTERED, MemoryModuleType.LAST_SLEPT, MemoryStatus.REGISTERED, MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED));
    }

    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity body) {
        if (body.isPassenger()) {
            return false;
        }
        Brain<?> brain = body.getBrain();
        GlobalPos target = (GlobalPos) brain.getMemory(MemoryModuleType.HOME).get();
        if (level.dimension() != target.dimension()) {
            return false;
        }
        Optional<U> memory = brain.getMemory(MemoryModuleType.LAST_WOKEN);
        if (memory.isPresent()) {
            long timeSinceLastWoken = level.getGameTime() - ((Long) memory.get()).longValue();
            if (timeSinceLastWoken > 0 && timeSinceLastWoken < 100) {
                return false;
            }
        }
        BlockState blockState = level.getBlockState(target.pos());
        return target.pos().closerToCenterThan(body.position(), 2.0d) && blockState.is((TagKey) BlockTags.VILLAGERS_CAN_SLEEP_ON_BED) && !((Boolean) blockState.getValueOrElse(AbstractBedBlock.OCCUPIED, false)).booleanValue();
    }

    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    protected boolean canStillUse(final ServerLevel level, final LivingEntity body, final long timestamp) {
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.HOME);
        if (memory.isEmpty()) {
            return false;
        }
        BlockPos bedPos = ((GlobalPos) memory.get()).pos();
        return body.getBrain().isActive(Activity.REST) && body.getY() > ((double) bedPos.getY()) + 0.4d && bedPos.closerToCenterThan(body.position(), 1.14d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final LivingEntity body, final long timestamp) {
        Optional empty;
        if (timestamp > this.nextOkStartTime) {
            Brain<?> brain = body.getBrain();
            if (brain.hasMemoryValue(MemoryModuleType.DOORS_TO_CLOSE)) {
                Set<GlobalPos> doors = (Set) brain.getMemory(MemoryModuleType.DOORS_TO_CLOSE).get();
                if (brain.hasMemoryValue(MemoryModuleType.NEAREST_LIVING_ENTITIES)) {
                    empty = brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
                } else {
                    empty = Optional.empty();
                }
                InteractWithDoor.closeDoorsThatIHaveOpenedOrPassedThrough(level, body, null, null, doors, empty);
            }
            if (body.startSleeping(((GlobalPos) body.getBrain().getMemory(MemoryModuleType.HOME).get()).pos())) {
                brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LAST_SLEPT, (MemoryModuleType) Long.valueOf(timestamp));
            }
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean timedOut(final long timestamp) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final LivingEntity body, final long timestamp) {
        if (body.isSleeping()) {
            body.stopSleeping();
            this.nextOkStartTime = timestamp + 40;
        }
    }
}
