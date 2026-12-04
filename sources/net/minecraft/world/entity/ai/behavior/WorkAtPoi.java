package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.villager.Villager;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/WorkAtPoi.class */
public class WorkAtPoi extends Behavior<Villager> {
    private static final int CHECK_COOLDOWN = 300;
    private static final double DISTANCE = 1.73d;
    private long lastCheck;

    public WorkAtPoi() {
        super(ImmutableMap.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final Villager body) {
        if (level.getGameTime() - this.lastCheck < 300 || level.getRandom().nextInt(2) != 0) {
            return false;
        }
        this.lastCheck = level.getGameTime();
        GlobalPos target = (GlobalPos) body.getBrain().getMemory(MemoryModuleType.JOB_SITE).get();
        return target.dimension() == level.dimension() && target.pos().closerToCenterThan(body.position(), DISTANCE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final Villager body, final long timestamp) {
        Brain<Villager> brain = body.getBrain();
        brain.setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LAST_WORKED_AT_POI, (MemoryModuleType) Long.valueOf(timestamp));
        brain.getMemory(MemoryModuleType.JOB_SITE).ifPresent(globalPos -> {
            brain.setMemory((MemoryModuleType<MemoryModuleType<PositionTracker>>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>) new BlockPosTracker(globalPos.pos()));
        });
        body.playWorkSound();
        useWorkstation(level, body);
        if (body.shouldRestock(level)) {
            body.restock();
        }
    }

    protected void useWorkstation(final ServerLevel level, final Villager body) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final Villager body, final long timestamp) {
        Optional<U> memory = body.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        if (memory.isEmpty()) {
            return false;
        }
        GlobalPos target = (GlobalPos) memory.get();
        return target.dimension() == level.dimension() && target.pos().closerToCenterThan(body.position(), DISTANCE);
    }
}
