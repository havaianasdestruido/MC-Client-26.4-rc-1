package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LevelReader;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/MoveToBlockGoal.class */
public abstract class MoveToBlockGoal extends Goal {
    private static final int GIVE_UP_TICKS = 1200;
    private static final int STAY_TICKS = 1200;
    private static final int INTERVAL_TICKS = 200;
    protected final PathfinderMob mob;
    public final double speedModifier;
    protected int nextStartTick;
    protected int tryTicks;
    private int maxStayTicks;
    protected BlockPos blockPos;
    private boolean reachedTarget;
    private final int searchRange;
    private final int verticalSearchRange;
    protected int verticalSearchStart;

    protected abstract boolean isValidTarget(LevelReader level, BlockPos pos);

    public MoveToBlockGoal(final PathfinderMob mob, final double speedModifier, final int searchRange) {
        this(mob, speedModifier, searchRange, 1);
    }

    public MoveToBlockGoal(final PathfinderMob mob, final double speedModifier, final int searchRange, final int verticalSearchRange) {
        this.blockPos = BlockPos.ZERO;
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.searchRange = searchRange;
        this.verticalSearchStart = 0;
        this.verticalSearchRange = verticalSearchRange;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (this.nextStartTick > 0) {
            this.nextStartTick--;
            return false;
        }
        this.nextStartTick = nextStartTick(this.mob);
        return findNearestBlock();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int nextStartTick(final PathfinderMob mob) {
        return reducedTickDelay(200 + mob.getRandom().nextInt(200));
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean canContinueToUse() {
        return this.tryTicks >= (-this.maxStayTicks) && this.tryTicks <= 1200 && isValidTarget(this.mob.level(), this.blockPos);
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        moveMobToBlock();
        this.tryTicks = 0;
        this.maxStayTicks = this.mob.getRandom().nextInt(this.mob.getRandom().nextInt(1200) + 1200) + 1200;
    }

    protected void moveMobToBlock() {
        this.mob.getNavigation().moveTo(this.blockPos.getX() + 0.5d, this.blockPos.getY() + 1, this.blockPos.getZ() + 0.5d, this.speedModifier);
    }

    public double acceptedDistance() {
        return 1.0d;
    }

    protected BlockPos getMoveToTarget() {
        return this.blockPos.above();
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        BlockPos moveToTarget = getMoveToTarget();
        if (!moveToTarget.closerToCenterThan(this.mob.position(), acceptedDistance())) {
            this.reachedTarget = false;
            this.tryTicks++;
            if (shouldRecalculatePath()) {
                this.mob.getNavigation().moveTo(moveToTarget.getX() + 0.5d, moveToTarget.getY(), moveToTarget.getZ() + 0.5d, this.speedModifier);
                return;
            }
            return;
        }
        this.reachedTarget = true;
        this.tryTicks--;
    }

    public boolean shouldRecalculatePath() {
        return this.tryTicks % 40 == 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isReachedTarget() {
        return this.reachedTarget;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x00a1, code lost:
        if (r13 <= 0) goto L39;
     */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x00a4, code lost:
        r0 = -r13;
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x00aa, code lost:
        r0 = 1 - r13;
     */
    /* JADX WARN: Code restructure failed: missing block: B:36:0x00b3, code lost:
        r12 = r12 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean findNearestBlock() {
        /*
            Method dump skipped, instructions count: 207
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.goal.MoveToBlockGoal.findNearestBlock():boolean");
    }
}
