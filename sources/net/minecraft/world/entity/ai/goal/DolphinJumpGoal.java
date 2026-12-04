package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/DolphinJumpGoal.class */
public class DolphinJumpGoal extends JumpGoal {
    private static final int[] STEPS_TO_CHECK = {0, 1, 4, 5, 6, 7};
    private final Dolphin dolphin;
    private final int interval;
    private boolean breached;

    public DolphinJumpGoal(final Dolphin dolphin, final int interval) {
        this.dolphin = dolphin;
        this.interval = reducedTickDelay(interval);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        int[] iArr;
        if (this.dolphin.getRandom().nextInt(this.interval) != 0) {
            return false;
        }
        Direction motion = this.dolphin.getMotionDirection();
        int stepX = motion.getStepX();
        int stepZ = motion.getStepZ();
        BlockPos dolphinPos = this.dolphin.blockPosition();
        for (int i : STEPS_TO_CHECK) {
            if (!waterIsClear(dolphinPos, stepX, stepZ, i) || !surfaceIsClear(dolphinPos, stepX, stepZ, i)) {
                return false;
            }
        }
        return true;
    }

    private boolean waterIsClear(final BlockPos dolphinPos, final int stepX, final int stepZ, final int currentStep) {
        BlockPos nextPos = dolphinPos.offset(stepX * currentStep, 0, stepZ * currentStep);
        return this.dolphin.level().getFluidState(nextPos).is((TagKey) FluidTags.WATER) && !this.dolphin.level().getBlockState(nextPos).is((TagKey) BlockTags.BLOCKS_DOLPHIN_JUMP);
    }

    private boolean surfaceIsClear(final BlockPos dolphinPos, final int stepX, final int stepZ, final int currentStep) {
        return this.dolphin.level().getBlockState(dolphinPos.offset(stepX * currentStep, 1, stepZ * currentStep)).isAir() && this.dolphin.level().getBlockState(dolphinPos.offset(stepX * currentStep, 2, stepZ * currentStep)).isAir();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        double yd = this.dolphin.getDeltaMovement().y;
        return (yd * yd >= 0.029999999329447746d || this.dolphin.getXRot() == 0.0f || Math.abs(this.dolphin.getXRot()) >= 10.0f || !this.dolphin.isInWater()) && !this.dolphin.onGround();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean isInterruptable() {
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        Direction direction = this.dolphin.getMotionDirection();
        this.dolphin.addDeltaMovement(direction.getStepX() * 0.6d, 0.7d, direction.getStepZ() * 0.6d);
        this.dolphin.getNavigation().stop();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.dolphin.setXRot(0.0f);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        boolean alreadyBreached = this.breached;
        if (!alreadyBreached) {
            FluidState fluidState = this.dolphin.level().getFluidState(this.dolphin.blockPosition());
            this.breached = fluidState.is((TagKey) FluidTags.WATER);
        }
        if (this.breached && !alreadyBreached) {
            this.dolphin.playSound(SoundEvents.DOLPHIN_JUMP);
        }
        Vec3 movement = this.dolphin.getDeltaMovement();
        if (movement.y * movement.y < 0.029999999329447746d && this.dolphin.getXRot() != 0.0f) {
            this.dolphin.setXRot(Mth.rotLerp(0.2f, this.dolphin.getXRot(), 0.0f));
        } else if (movement.length() > 9.999999747378752E-6d) {
            double horizontalDistance = movement.horizontalDistance();
            double rotation = Math.atan2(-movement.y, horizontalDistance) * 57.2957763671875d;
            this.dolphin.setXRot((float) rotation);
        }
    }
}
