package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SporeBlossomBlock.class */
public class SporeBlossomBlock extends Block {
    private static final VoxelShape SHAPE = Block.column(12.0d, 13.0d, 16.0d);
    private static final int ADD_PARTICLE_ATTEMPTS = 14;
    private static final int PARTICLE_XZ_RADIUS = 10;
    private static final int PARTICLE_Y_MAX = 10;

    public SporeBlossomBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN) && !level.isWaterAt(pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.UP && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        int plantX = pos.getX();
        int plantY = pos.getY();
        int plantZ = pos.getZ();
        double xFalling = plantX + random.nextDouble();
        double yFalling = plantY + 0.7d;
        double zFalling = plantZ + random.nextDouble();
        level.addParticle(ParticleTypes.FALLING_SPORE_BLOSSOM, xFalling, yFalling, zFalling, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        BlockPos.MutableBlockPos ambientPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 14; i++) {
            ambientPos.set(plantX + Mth.nextInt(random, -10, 10), plantY - random.nextInt(10), plantZ + Mth.nextInt(random, -10, 10));
            BlockState particlePosState = level.getBlockState(ambientPos);
            if (!particlePosState.isCollisionShapeFullBlock(level, ambientPos)) {
                level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, ambientPos.getX() + random.nextDouble(), ambientPos.getY() + random.nextDouble(), ambientPos.getZ() + random.nextDouble(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }
}
