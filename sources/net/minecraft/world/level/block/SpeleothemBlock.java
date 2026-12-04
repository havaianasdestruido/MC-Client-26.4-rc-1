package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SpeleothemBlock.class */
public abstract class SpeleothemBlock extends Block implements SimpleWaterloggedBlock, Fallable {
    private static final int DELAY_BEFORE_FALLING = 2;
    private static final double MIN_TRIDENT_VELOCITY_TO_BREAK_SPELEOTHEM = 0.6d;
    private static final float STALACTITE_DAMAGE_PER_FALL_DISTANCE_AND_SIZE = 1.0f;
    private static final int STALACTITE_MAX_DAMAGE = 40;
    private static final int MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION = 6;
    private static final float AVERAGE_DAYS_PER_GROWTH = 5.0f;
    private static final float GROWTH_PROBABILITY_PER_RANDOM_TICK = 0.011377778f;
    private static final int MAX_GROWTH_LENGTH = 7;
    private static final int MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING = 10;
    private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.5f;
    private static final int STALAGMITE_FALL_DAMAGE_MODIFIER = 2;
    protected final BlockState blockToGrowOn;
    public static final EnumProperty<Direction> TIP_DIRECTION = BlockStateProperties.VERTICAL_DIRECTION;
    public static final EnumProperty<SpeleothemThickness> THICKNESS = BlockStateProperties.SPELEOTHEM_THICKNESS;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE_TIP_MERGE = Block.column(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_TIP_UP = Block.column(6.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 11.0d);
    protected static final VoxelShape SHAPE_TIP_DOWN = Block.column(6.0d, 5.0d, 16.0d);
    private static final VoxelShape SHAPE_FRUSTUM = Block.column(8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_MIDDLE = Block.column(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final VoxelShape SHAPE_BASE = Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final double STALACTITE_DRIP_START_PIXEL = SHAPE_TIP_DOWN.min(Direction.Axis.Y);
    private static final float MAX_HORIZONTAL_OFFSET = (float) SHAPE_BASE.min(Direction.Axis.X);

    protected abstract int getStalactiteLandingSound();

    public SpeleothemBlock(final BlockState blockToGrowOn, final BlockBehaviour.Properties properties) {
        super(properties);
        this.blockToGrowOn = blockToGrowOn;
        registerDefaultState(this.stateDefinition.any().setValue(TIP_DIRECTION, Direction.UP).setValue(THICKNESS, SpeleothemThickness.TIP).setValue(WATERLOGGED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP_DIRECTION, THICKNESS, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isValidSpeleothemPlacement(level, pos, (Direction) state.getValue(TIP_DIRECTION));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (directionToNeighbour != Direction.UP && directionToNeighbour != Direction.DOWN) {
            return state;
        }
        Direction tipDirection = (Direction) state.getValue(TIP_DIRECTION);
        if (tipDirection == Direction.DOWN && ticks.getBlockTicks().hasScheduledTick(pos, this)) {
            return state;
        }
        if (directionToNeighbour == tipDirection.getOpposite() && !canSurvive(state, level, pos)) {
            if (tipDirection == Direction.DOWN) {
                ticks.scheduleTick(pos, this, 2);
            } else {
                ticks.scheduleTick(pos, this, 1);
            }
            return state;
        }
        boolean mergeOpposingTips = state.getValue(THICKNESS) == SpeleothemThickness.TIP_MERGE;
        SpeleothemThickness newThickness = calculateSpeleothemThickness(level, pos, tipDirection, mergeOpposingTips);
        return state.setValue(THICKNESS, newThickness);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        LevelAccessor level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction defaultTipDirection = context.getNearestLookingVerticalDirection().getOpposite();
        Direction tipDirection = calculateTipDirection(level, pos, defaultTipDirection);
        if (tipDirection == null) {
            return null;
        }
        boolean mergeOpposingTips = !context.isSecondaryUseActive();
        SpeleothemThickness thickness = calculateSpeleothemThickness(level, pos, tipDirection, mergeOpposingTips);
        return defaultBlockState().setValue(TIP_DIRECTION, tipDirection).setValue(THICKNESS, thickness).setValue(WATERLOGGED, Boolean.valueOf(level.getFluidState(pos).isSourceOfType(Fluids.WATER)));
    }

    private Direction calculateTipDirection(final LevelReader level, final BlockPos pos, final Direction defaultTipDirection) {
        Direction tipDirection;
        if (isValidSpeleothemPlacement(level, pos, defaultTipDirection)) {
            tipDirection = defaultTipDirection;
        } else if (isValidSpeleothemPlacement(level, pos, defaultTipDirection.getOpposite())) {
            tipDirection = defaultTipDirection.getOpposite();
        } else {
            return null;
        }
        return tipDirection;
    }

    private SpeleothemThickness calculateSpeleothemThickness(final LevelReader level, final BlockPos pos, final Direction tipDirection, final boolean mergeOpposingTips) {
        Direction baseDirection = tipDirection.getOpposite();
        BlockState inFrontState = level.getBlockState(pos.relative(tipDirection));
        if (isSpeleothemWithDirection(inFrontState, baseDirection) && inFrontState.is((BlockState) this)) {
            if (mergeOpposingTips || inFrontState.getValue(THICKNESS) == SpeleothemThickness.TIP_MERGE) {
                return SpeleothemThickness.TIP_MERGE;
            }
            return SpeleothemThickness.TIP;
        } else if (!isSpeleothemWithDirection(inFrontState, tipDirection)) {
            return SpeleothemThickness.TIP;
        } else {
            SpeleothemThickness inFrontThickness = (SpeleothemThickness) inFrontState.getValue(THICKNESS);
            if (inFrontThickness == SpeleothemThickness.TIP || inFrontThickness == SpeleothemThickness.TIP_MERGE) {
                return SpeleothemThickness.FRUSTUM;
            }
            BlockState behindState = level.getBlockState(pos.relative(baseDirection));
            if (!isSpeleothemWithDirection(behindState, tipDirection)) {
                return SpeleothemThickness.BASE;
            }
            return SpeleothemThickness.MIDDLE;
        }
    }

    private boolean isValidSpeleothemPlacement(final LevelReader level, final BlockPos pos, final Direction tipDirection) {
        BlockPos behindPos = pos.relative(tipDirection.getOpposite());
        BlockState behindState = level.getBlockState(behindPos);
        return behindState.isFaceSturdy(level, behindPos, tipDirection) || (isSpeleothemWithDirection(behindState, tipDirection) && behindState.is((BlockState) this));
    }

    private static boolean isSpeleothemWithDirection(final BlockState blockState, final Direction tipDirection) {
        return blockState.is((TagKey) BlockTags.SPELEOTHEMS) && (blockState.getBlock() instanceof SpeleothemBlock) && blockState.getValue(TIP_DIRECTION) == tipDirection;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile projectile) {
        if (level.isClientSide()) {
            return;
        }
        BlockPos blockPos = blockHit.getBlockPos();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (projectile.mayInteract(serverLevel, blockPos) && projectile.mayBreak(serverLevel, blockPos) && (projectile instanceof ThrownTrident) && projectile.getDeltaMovement().length() > 0.6d) {
                level.destroyBlock(blockPos, true);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (isStalagmite(state) && !canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        } else {
            spawnFallingStalactite(state, level, pos);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static void spawnFallingStalactite(final BlockState state, final ServerLevel level, final BlockPos pos) {
        BlockPos.MutableBlockPos fallPos = pos.mutable();
        BlockState blockState = state;
        while (true) {
            BlockState fallState = blockState;
            if (isStalactite(fallState)) {
                FallingBlockEntity entity = FallingBlockEntity.fall(level, fallPos, fallState);
                if (isTip(fallState, true)) {
                    int size = Math.max((1 + pos.getY()) - fallPos.getY(), 6);
                    float damagePerFallDistance = 1.0f * size;
                    entity.setHurtsEntities(damagePerFallDistance, 40);
                    return;
                }
                fallPos.move(Direction.DOWN);
                blockState = level.getBlockState(fallPos);
            } else {
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isStalagmite(final BlockState state) {
        return isSpeleothemWithDirection(state, Direction.UP);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isStalactite(final BlockState state) {
        return isSpeleothemWithDirection(state, Direction.DOWN);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isTip(final BlockState state, final boolean includeMergedTip) {
        if (!state.is((TagKey) BlockTags.SPELEOTHEMS) || !(state.getBlock() instanceof SpeleothemBlock)) {
            return false;
        }
        SpeleothemThickness thickness = (SpeleothemThickness) state.getValue(THICKNESS);
        return thickness == SpeleothemThickness.TIP || (includeMergedTip && thickness == SpeleothemThickness.TIP_MERGE);
    }

    @Override // net.minecraft.world.level.block.Fallable
    public void onBrokenAfterFall(final Level level, final BlockPos pos, final FallingBlockEntity entity) {
        if (!entity.isSilent()) {
            level.levelEvent(getStalactiteLandingSound(), pos, 0);
        }
    }

    @Override // net.minecraft.world.level.block.Fallable
    public DamageSource getFallDamageSource(final Entity entity) {
        return entity.damageSources().fallingStalactite(entity);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        VoxelShape voxelShape;
        switch ((SpeleothemThickness) state.getValue(THICKNESS)) {
            case TIP_MERGE:
                voxelShape = SHAPE_TIP_MERGE;
                break;
            case TIP:
                if (state.getValue(TIP_DIRECTION) != Direction.DOWN) {
                    voxelShape = SHAPE_TIP_UP;
                    break;
                } else {
                    voxelShape = SHAPE_TIP_DOWN;
                    break;
                }
            case FRUSTUM:
                voxelShape = SHAPE_FRUSTUM;
                break;
            case MIDDLE:
                voxelShape = SHAPE_MIDDLE;
                break;
            case BASE:
                voxelShape = SHAPE_BASE;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        VoxelShape shape = voxelShape;
        return shape.move(state.getOffset(pos));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return false;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected float getMaxHorizontalOffset() {
        return MAX_HORIZONTAL_OFFSET;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextFloat() < GROWTH_PROBABILITY_PER_RANDOM_TICK && isStalactiteStartPos(state, level, pos)) {
            growStalactiteOrStalagmiteIfPossible(state, level, pos, random);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isStalactiteStartPos(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isStalactite(state) && !level.getBlockState(pos.above()).is((BlockState) state.getBlock());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isStalagmiteStartPos(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isStalagmite(state) && !level.getBlockState(pos.below()).is((BlockState) state.getBlock());
    }

    @VisibleForTesting
    public void growStalactiteOrStalagmiteIfPossible(final BlockState stalactiteStartState, final ServerLevel level, final BlockPos stalactiteStartPos, final RandomSource random) {
        BlockPos stalactiteTipPos;
        Direction direction;
        if (!canGrow(level, stalactiteStartPos) || (stalactiteTipPos = findTip(stalactiteStartState, level, stalactiteStartPos, getMaxGrowthLength(), false)) == null) {
            return;
        }
        BlockState stalactiteTipState = level.getBlockState(stalactiteTipPos);
        if (!isFreeHangingStalactite(stalactiteTipState) || !canTipGrow(stalactiteTipState, level, stalactiteTipPos)) {
            return;
        }
        List<Direction> naturalGrowthDirections = getNaturalGrowthDirections();
        if (naturalGrowthDirections.isEmpty()) {
            direction = null;
        } else {
            direction = naturalGrowthDirections.get(random.nextInt(naturalGrowthDirections.size()));
        }
        Direction growthDirection = direction;
        if (growthDirection == Direction.DOWN) {
            grow(level, stalactiteTipPos, Direction.DOWN);
        } else if (growthDirection == Direction.UP) {
            growStalagmiteBelow(level, stalactiteTipPos);
        }
    }

    protected List<Direction> getNaturalGrowthDirections() {
        return TIP_DIRECTION.getPossibleValues();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canGrow(final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.above()).is((BlockState) this.blockToGrowOn.getBlock());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static BlockPos findTip(final BlockState speleothemState, final LevelAccessor level, final BlockPos speleothemPos, final int maxSearchLength, final boolean includeMergedTip) {
        if (isTip(speleothemState, includeMergedTip)) {
            return speleothemPos;
        }
        Direction searchDirection = (Direction) speleothemState.getValue(TIP_DIRECTION);
        BiPredicate<BlockPos, BlockState> pathPredicate = pos, state -> {
            return state.is((BlockState) speleothemState.getBlock()) && state.getValue(TIP_DIRECTION) == searchDirection;
        };
        return findBlockVertical(level, speleothemPos, searchDirection.getAxisDirection(), pathPredicate, speleothem -> {
            return isTip(speleothem, includeMergedTip);
        }, maxSearchLength).orElse(null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Optional<BlockPos> findBlockVertical(final LevelAccessor level, final BlockPos pos, final Direction.AxisDirection axisDirection, final BiPredicate<BlockPos, BlockState> pathPredicate, final Predicate<BlockState> targetPredicate, final int maxSteps) {
        Direction direction = Direction.get(axisDirection, Direction.Axis.Y);
        BlockPos.MutableBlockPos mutablePos = pos.mutable();
        for (int i = 1; i < maxSteps; i++) {
            mutablePos.move(direction);
            BlockState state = level.getBlockState(mutablePos);
            if (targetPredicate.test(state)) {
                return Optional.of(mutablePos.immutable());
            }
            if (level.isOutsideBuildHeight(mutablePos.getY()) || !pathPredicate.test(mutablePos, state)) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private boolean canTipGrow(final BlockState tipState, final ServerLevel level, final BlockPos tipPos) {
        Direction growDirection = (Direction) tipState.getValue(TIP_DIRECTION);
        BlockPos growPos = tipPos.relative(growDirection);
        BlockState stateAtGrowPos = level.getBlockState(growPos);
        if (!stateAtGrowPos.getFluidState().isEmpty()) {
            return false;
        }
        if (stateAtGrowPos.isAir()) {
            return true;
        }
        return isUnmergedTipWithDirection(stateAtGrowPos, growDirection.getOpposite());
    }

    private boolean isUnmergedTipWithDirection(final BlockState state, final Direction tipDirection) {
        return isTip(state, false) && state.getValue(TIP_DIRECTION) == tipDirection && state.is((BlockState) this);
    }

    private void grow(final ServerLevel level, final BlockPos growFromPos, final Direction growToDirection) {
        BlockPos targetPos = growFromPos.relative(growToDirection);
        BlockState existingStateAtTargetPos = level.getBlockState(targetPos);
        if (isUnmergedTipWithDirection(existingStateAtTargetPos, growToDirection.getOpposite()) && shouldMergeTips()) {
            createMergedTips(existingStateAtTargetPos, level, targetPos);
        } else if (existingStateAtTargetPos.isAir() || existingStateAtTargetPos.is((BlockState) Blocks.WATER)) {
            createSpeleothem(level, targetPos, growToDirection, SpeleothemThickness.TIP);
        }
    }

    protected boolean shouldMergeTips() {
        return true;
    }

    private void createSpeleothem(final LevelAccessor level, final BlockPos pos, final Direction direction, final SpeleothemThickness thickness) {
        BlockState state = defaultBlockState().setValue(TIP_DIRECTION, direction).setValue(THICKNESS, thickness).setValue(WATERLOGGED, Boolean.valueOf(level.getFluidState(pos).isSourceOfType(Fluids.WATER)));
        level.setBlockAndUpdate(pos, state);
    }

    private void createMergedTips(final BlockState tipState, final LevelAccessor level, final BlockPos tipPos) {
        BlockPos stalactitePos;
        BlockPos stalagmitePos;
        if (tipState.getValue(TIP_DIRECTION) == Direction.UP) {
            stalagmitePos = tipPos;
            stalactitePos = tipPos.above();
        } else {
            stalactitePos = tipPos;
            stalagmitePos = tipPos.below();
        }
        createSpeleothem(level, stalactitePos, Direction.DOWN, SpeleothemThickness.TIP_MERGE);
        createSpeleothem(level, stalagmitePos, Direction.UP, SpeleothemThickness.TIP_MERGE);
    }

    private void growStalagmiteBelow(final ServerLevel level, final BlockPos posAboveStalagmite) {
        BlockPos.MutableBlockPos pos = posAboveStalagmite.mutable();
        for (int i = 0; i < 10; i++) {
            pos.move(Direction.DOWN);
            BlockState state = level.getBlockState(pos);
            if (!state.getFluidState().isEmpty()) {
                return;
            }
            if (isUnmergedTipWithDirection(state, Direction.UP) && canTipGrow(state, level, pos)) {
                grow(level, pos, Direction.UP);
                return;
            } else if (isValidSpeleothemPlacement(level, pos, Direction.UP) && !level.isWaterAt(pos.below())) {
                grow(level, pos.below(), Direction.UP);
                return;
            } else if (blocksStalagmiteScan(level, pos, state)) {
                return;
            }
        }
    }

    protected boolean blocksStalagmiteScan(final LevelReader level, final BlockPos pos, final BlockState state) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isFreeHangingStalactite(final BlockState state) {
        return isStalactite(state) && state.getValue(THICKNESS) == SpeleothemThickness.TIP && !((Boolean) state.getValue(WATERLOGGED)).booleanValue();
    }

    protected int getMaxGrowthLength() {
        return 7;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void spawnDripParticle(final Level level, final BlockPos stalactiteTipPos, final BlockState stalactiteTipState, final BlockPos posAbove, final Fluid fluidAbove) {
        ParticleOptions dripParticle = getDripParticle(level, fluidAbove, posAbove);
        if (dripParticle == null) {
            return;
        }
        Vec3 offset = stalactiteTipState.getOffset(stalactiteTipPos);
        double x = stalactiteTipPos.getX() + 0.5d + offset.x;
        double y = (stalactiteTipPos.getY() + STALACTITE_DRIP_START_PIXEL) - 0.0625d;
        double z = stalactiteTipPos.getZ() + 0.5d + offset.z;
        level.addParticle(dripParticle, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    protected ParticleOptions getDripParticle(final Level level, final Fluid fluidAbove, final BlockPos posAbove) {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void fallOnDamage(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        if (state.getValue(TIP_DIRECTION) == Direction.UP && state.getValue(THICKNESS) == SpeleothemThickness.TIP) {
            entity.causeFallDamage(fallDistance + 2.5d, 2.0f, level.damageSources().stalagmite());
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }
}
