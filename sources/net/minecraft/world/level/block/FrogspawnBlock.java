package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/FrogspawnBlock.class */
public class FrogspawnBlock extends Block {
    private static final int MIN_TADPOLES_SPAWN = 2;
    private static final int MAX_TADPOLES_SPAWN = 5;
    private static final VoxelShape SHAPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.5d);
    private static final int DEFAULT_MIN_HATCH_TICK_DELAY = 3600;
    private static int minHatchTickDelay = DEFAULT_MIN_HATCH_TICK_DELAY;
    private static final int DEFAULT_MAX_HATCH_TICK_DELAY = 12000;
    private static int maxHatchTickDelay = DEFAULT_MAX_HATCH_TICK_DELAY;

    public FrogspawnBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return mayPlaceOn(level, pos.below());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        level.scheduleTick(pos, this, getFrogspawnHatchDelay(level.getRandom()));
    }

    private static int getFrogspawnHatchDelay(final RandomSource random) {
        return random.nextInt(minHatchTickDelay, maxHatchTickDelay);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            destroyBlock(level, pos);
        } else {
            hatchFrogspawn(level, pos, random);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (entity.is((Entity) EntityTypes.FALLING_BLOCK)) {
            destroyBlock(level, pos);
        }
    }

    private static boolean mayPlaceOn(final BlockGetter level, final BlockPos pos) {
        FluidState fluidAbove = level.getFluidState(pos.above());
        return supportsFrogSpawn(level, pos) && fluidAbove.is((FluidState) Fluids.EMPTY);
    }

    public static boolean supportsFrogSpawn(final BlockGetter level, final BlockPos pos) {
        return level.getFluidState(pos).isSourceOfType(FluidTags.SUPPORTS_FROGSPAWN) || level.getBlockState(pos).is((TagKey) BlockTags.SUPPORTS_FROGSPAWN);
    }

    private void hatchFrogspawn(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        destroyBlock(level, pos);
        level.playSound((Entity) null, pos, SoundEvents.FROGSPAWN_HATCH, SoundSource.BLOCKS);
        spawnTadpoles(level, pos, random);
    }

    private void destroyBlock(final Level level, final BlockPos pos) {
        level.destroyBlock(pos, false);
    }

    private void spawnTadpoles(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int tadpoleAmount = random.nextInt(2, 6);
        for (int i = 1; i <= tadpoleAmount; i++) {
            Tadpole tadpole = EntityTypes.TADPOLE.create(level, EntitySpawnReason.BREEDING);
            if (tadpole != null) {
                double xPos = pos.getX() + getRandomTadpolePositionOffset(random);
                double zPos = pos.getZ() + getRandomTadpolePositionOffset(random);
                int yRot = random.nextInt(1, 361);
                tadpole.snapTo(xPos, pos.getY() - 0.5d, zPos, yRot, 0.0f);
                tadpole.setPersistenceRequired();
                level.addFreshEntity(tadpole);
            }
        }
    }

    private double getRandomTadpolePositionOffset(final RandomSource random) {
        return Math.clamp(random.nextDouble(), 0.20000000298023224d, 0.7999999970197678d);
    }

    @VisibleForTesting
    public static void setHatchDelay(final int minDelay, final int maxDelay) {
        minHatchTickDelay = minDelay;
        maxHatchTickDelay = maxDelay;
    }

    @VisibleForTesting
    public static void setDefaultHatchDelay() {
        minHatchTickDelay = DEFAULT_MIN_HATCH_TICK_DELAY;
        maxHatchTickDelay = DEFAULT_MAX_HATCH_TICK_DELAY;
    }
}
