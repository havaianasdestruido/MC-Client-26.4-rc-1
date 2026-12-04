package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/BlockPosTracker.class */
public class BlockPosTracker implements PositionTracker {
    private final BlockPos blockPos;
    private final Vec3 centerPosition;

    public BlockPosTracker(final BlockPos blockPos) {
        this.blockPos = blockPos.immutable();
        this.centerPosition = Vec3.atCenterOf(blockPos);
    }

    public BlockPosTracker(final Vec3 vec) {
        this.blockPos = BlockPos.containing(vec);
        this.centerPosition = vec;
    }

    @Override // net.minecraft.world.entity.ai.behavior.PositionTracker
    public Vec3 currentPosition() {
        return this.centerPosition;
    }

    @Override // net.minecraft.world.entity.ai.behavior.PositionTracker
    public BlockPos currentBlockPosition() {
        return this.blockPos;
    }

    @Override // net.minecraft.world.entity.ai.behavior.PositionTracker
    public boolean isVisibleBy(final LivingEntity body) {
        return true;
    }

    public String toString() {
        return "BlockPosTracker{blockPos=" + String.valueOf(this.blockPos) + ", centerPosition=" + String.valueOf(this.centerPosition) + "}";
    }
}
