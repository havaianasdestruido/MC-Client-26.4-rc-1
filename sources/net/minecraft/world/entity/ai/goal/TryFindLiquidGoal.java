package net.minecraft.world.entity.ai.goal;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.material.Fluid;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/TryFindLiquidGoal.class */
public class TryFindLiquidGoal extends Goal {
    private final PathfinderMob mob;
    private final TagKey<Fluid> fluidTag;

    public TryFindLiquidGoal(final PathfinderMob mob, final TagKey<Fluid> fluidTag) {
        this.mob = mob;
        this.fluidTag = fluidTag;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return this.mob.onGround() && !this.mob.level().getFluidState(this.mob.blockPosition()).isSourceOfType(this.fluidTag);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        BlockPos fluidPos = null;
        Iterable<BlockPos> between = BlockPos.betweenClosed(Mth.floor(this.mob.getX() - 2.0d), Mth.floor(this.mob.getY() - 2.0d), Mth.floor(this.mob.getZ() - 2.0d), Mth.floor(this.mob.getX() + 2.0d), this.mob.getBlockY(), Mth.floor(this.mob.getZ() + 2.0d));
        Iterator<BlockPos> it = between.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            BlockPos pos = it.next();
            if (this.mob.level().getFluidState(pos).isSourceOfType(this.fluidTag)) {
                fluidPos = pos;
                break;
            }
        }
        if (fluidPos != null) {
            this.mob.getMoveControl().setWantedPosition(fluidPos.getX(), fluidPos.getY(), fluidPos.getZ(), 1.0d);
        }
    }
}
