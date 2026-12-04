package net.minecraft.world.entity.ai.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/goal/RemoveBlockGoal.class */
public class RemoveBlockGoal extends MoveToBlockGoal {
    private final Block blockToRemove;
    private final Mob removerMob;
    private int ticksSinceReachedGoal;
    private static final int WAIT_AFTER_BLOCK_FOUND = 20;

    public RemoveBlockGoal(final Block blockToRemove, final PathfinderMob mob, final double speedModifier, final int verticalSearchRange) {
        super(mob, speedModifier, 24, verticalSearchRange);
        this.blockToRemove = blockToRemove;
        this.removerMob = mob;
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
    public boolean canUse() {
        if (!((Boolean) getServerLevel(this.removerMob).getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue()) {
            return false;
        }
        if (this.nextStartTick > 0) {
            this.nextStartTick--;
            return false;
        } else if (findNearestBlock()) {
            this.nextStartTick = reducedTickDelay(20);
            return true;
        } else {
            this.nextStartTick = nextStartTick(this.mob);
            return false;
        }
    }

    @Override // net.minecraft.world.entity.ai.goal.Goal
    public void stop() {
        super.stop();
        this.removerMob.fallDistance = 1.0d;
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
    public void start() {
        super.start();
        this.ticksSinceReachedGoal = 0;
    }

    public void playDestroyProgressSound(final LevelAccessor level, final BlockPos pos) {
    }

    public void playBreakSound(final Level level, final BlockPos pos) {
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal, net.minecraft.world.entity.ai.goal.Goal
    public void tick() {
        super.tick();
        Level level = this.removerMob.level();
        BlockPos mobPos = this.removerMob.blockPosition();
        BlockPos eatPos = getPosWithBlock(mobPos, level);
        RandomSource random = this.removerMob.getRandom();
        if (isReachedTarget() && eatPos != null) {
            if (this.ticksSinceReachedGoal > 0) {
                Vec3 movement = this.removerMob.getDeltaMovement();
                this.removerMob.setDeltaMovement(movement.x, 0.3d, movement.z);
                if (level instanceof ServerLevel) {
                    ServerLevel serverLevel = (ServerLevel) level;
                    serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.EGG), eatPos.getX() + 0.5d, eatPos.getY() + 0.7d, eatPos.getZ() + 0.5d, 3, (random.nextFloat() - 0.5d) * 0.08d, (random.nextFloat() - 0.5d) * 0.08d, (random.nextFloat() - 0.5d) * 0.08d, 0.15000000596046448d);
                }
            }
            if (this.ticksSinceReachedGoal % 2 == 0) {
                Vec3 movement2 = this.removerMob.getDeltaMovement();
                this.removerMob.setDeltaMovement(movement2.x, -0.3d, movement2.z);
                if (this.ticksSinceReachedGoal % 6 == 0) {
                    playDestroyProgressSound(level, this.blockPos);
                }
            }
            if (this.ticksSinceReachedGoal > 60) {
                level.removeBlock(eatPos, false);
                if (!level.isClientSide()) {
                    for (int i = 0; i < 20; i++) {
                        double xa = random.nextGaussian() * 0.02d;
                        double ya = random.nextGaussian() * 0.02d;
                        double za = random.nextGaussian() * 0.02d;
                        ((ServerLevel) level).sendParticles(ParticleTypes.POOF, eatPos.getX() + 0.5d, eatPos.getY(), eatPos.getZ() + 0.5d, 1, xa, ya, za, 0.15000000596046448d);
                    }
                    playBreakSound(level, eatPos);
                }
            }
            this.ticksSinceReachedGoal++;
        }
    }

    private BlockPos getPosWithBlock(final BlockPos pos, final BlockGetter level) {
        if (level.getBlockState(pos).is((BlockState) this.blockToRemove)) {
            return pos;
        }
        BlockPos[] neighbours = {pos.below(), pos.west(), pos.east(), pos.north(), pos.south(), pos.below().below()};
        for (BlockPos neighborPos : neighbours) {
            if (level.getBlockState(neighborPos).is((BlockState) this.blockToRemove)) {
                return neighborPos;
            }
        }
        return null;
    }

    @Override // net.minecraft.world.entity.ai.goal.MoveToBlockGoal
    protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
        ChunkAccess chunk = level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false);
        return chunk != null && chunk.getBlockState(pos).is((BlockState) this.blockToRemove) && chunk.getBlockState(pos.above()).isAir() && chunk.getBlockState(pos.above(2)).isAir();
    }
}
