package net.minecraft.world.entity.ai.goal;

import java.util.function.Predicate;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/BreakDoorGoal.class */
public class BreakDoorGoal extends DoorInteractGoal {
    private static final int DEFAULT_DOOR_BREAK_TIME = 240;
    private final Predicate<Difficulty> validDifficulties;
    protected int breakTime;
    protected int lastBreakProgress;
    protected int doorBreakTime;

    public BreakDoorGoal(final Mob mob, final Predicate<Difficulty> validDifficulties) {
        super(mob);
        this.lastBreakProgress = -1;
        this.doorBreakTime = -1;
        this.validDifficulties = validDifficulties;
    }

    public BreakDoorGoal(final Mob mob, final int seconds, final Predicate<Difficulty> validDifficulties) {
        this(mob, validDifficulties);
        this.doorBreakTime = seconds;
    }

    protected int getDoorBreakTime() {
        return Math.max(240, this.doorBreakTime);
    }

    @Override // net.minecraft.world.entity.ai.goal.DoorInteractGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        return super.canUse() && ((Boolean) getServerLevel(this.mob).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && isValidDifficulty(this.mob.level().getDifficulty()) && !isOpen();
    }

    @Override // net.minecraft.world.entity.ai.goal.DoorInteractGoal, net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        super.start();
        this.breakTime = 0;
    }

    @Override // net.minecraft.world.entity.ai.goal.DoorInteractGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.breakTime <= getDoorBreakTime() && !isOpen() && this.doorPos.closerToCenterThan(this.mob.position(), 2.0d) && isValidDifficulty(this.mob.level().getDifficulty());
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        super.stop();
        this.mob.level().destroyBlockProgress(this.mob.getId(), this.doorPos, -1);
    }

    @Override // net.minecraft.world.entity.ai.goal.DoorInteractGoal, net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        super.tick();
        if (this.mob.getRandom().nextInt(20) == 0) {
            this.mob.level().levelEvent(LevelEvent.SOUND_ZOMBIE_WOODEN_DOOR, this.doorPos, 0);
            if (!this.mob.isSwinging()) {
                this.mob.swingForAttack(this.mob.getUsedItemHand());
            }
        }
        this.breakTime++;
        int progress = (int) ((this.breakTime / getDoorBreakTime()) * 10.0f);
        if (progress != this.lastBreakProgress) {
            this.mob.level().destroyBlockProgress(this.mob.getId(), this.doorPos, progress);
            this.lastBreakProgress = progress;
        }
        if (this.breakTime == getDoorBreakTime() && isValidDifficulty(this.mob.level().getDifficulty())) {
            this.mob.level().removeBlock(this.doorPos, false);
            if (!this.mob.isSilent()) {
                this.mob.level().levelEvent(LevelEvent.SOUND_ZOMBIE_DOOR_CRASH, this.doorPos, 0);
            }
            LevelEvent.playParticlesAndSoundDestroyBlock(this.mob, this.mob.level(), this.doorPos, this.mob.level().getBlockState(this.doorPos));
        }
    }

    private boolean isValidDifficulty(final Difficulty difficulty) {
        return this.validDifficulties.test(difficulty);
    }
}
