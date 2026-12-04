package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/EatBlockGoal.class */
public class EatBlockGoal extends Goal {
    private static final int EAT_ANIMATION_TICKS = 40;
    private static final Predicate<BlockState> IS_EDIBLE = state -> {
        return state.is((TagKey) BlockTags.EDIBLE_FOR_SHEEP);
    };
    private final Mob mob;
    private final Level level;
    private int eatAnimationTick;

    public EatBlockGoal(final Mob mob) {
        this.mob = mob;
        this.level = mob.level();
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.mob.getRandom().nextInt(adjustedTickDelay(this.mob.isBaby() ? 50 : 1000)) != 0) {
            return false;
        }
        BlockPos pos = this.mob.blockPosition();
        if (IS_EDIBLE.test(this.level.getBlockState(pos)) || this.level.getBlockState(pos.below()).is((BlockState) Blocks.GRASS_BLOCK)) {
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        this.eatAnimationTick = adjustedTickDelay(40);
        this.level.broadcastEntityEvent(this.mob, (byte) 10);
        this.mob.getNavigation().stop();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        this.eatAnimationTick = 0;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.eatAnimationTick > 0;
    }

    public int getEatAnimationTick() {
        return this.eatAnimationTick;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
        if (this.eatAnimationTick != adjustedTickDelay(4)) {
            return;
        }
        BlockPos pos = this.mob.blockPosition();
        if (IS_EDIBLE.test(this.level.getBlockState(pos))) {
            if (((Boolean) getServerLevel(this.level).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                this.level.destroyBlock(pos, false);
            }
            this.mob.ate();
            return;
        }
        BlockPos below = pos.below();
        if (this.level.getBlockState(below).is((BlockState) Blocks.GRASS_BLOCK)) {
            if (((Boolean) getServerLevel(this.level).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
                LevelEvent.playParticlesAndSoundDestroyBlock(this.mob, this.level, below, Blocks.GRASS_BLOCK.defaultBlockState());
                this.level.setBlock(below, Blocks.DIRT.defaultBlockState(), 2);
            }
            this.mob.ate();
        }
    }
}
