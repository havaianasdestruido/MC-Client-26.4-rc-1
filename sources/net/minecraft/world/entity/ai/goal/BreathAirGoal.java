package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/BreathAirGoal.class */
public class BreathAirGoal extends Goal {
    private final PathfinderMob mob;

    public BreathAirGoal(final PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return this.mob.getAirSupply() < 140;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean isInterruptable() {
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.mob.getNavigation().stop();
        findAirPosition();
    }

    private void findAirPosition() {
        Iterable<BlockPos> between = BlockPos.neighborColumn(this.mob.getBlockX(), this.mob.getBlockY(), this.mob.getBlockZ(), this.mob.getBlockY() + 8);
        BlockPos destinationPos = null;
        Iterator<BlockPos> it = between.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            BlockPos pos = it.next();
            if (givesAir(this.mob.level(), pos)) {
                destinationPos = pos;
                break;
            }
        }
        if (destinationPos == null) {
            destinationPos = BlockPos.containing(this.mob.getX(), this.mob.getY() + 8.0d, this.mob.getZ());
        }
        this.mob.getNavigation().moveTo(destinationPos.getX(), destinationPos.getY() + 1, destinationPos.getZ(), 1.0d);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        findAirPosition();
        this.mob.moveRelative(0.02f, new Vec3(this.mob.xxa, this.mob.yya, this.mob.zza));
        this.mob.move(MoverType.SELF, this.mob.getDeltaMovement());
    }

    private boolean givesAir(final LevelReader level, final BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return (level.getFluidState(pos).isEmpty() || state.is((BlockState) Blocks.BUBBLE_COLUMN)) && state.isPathfindable(PathComputationType.LAND);
    }
}
