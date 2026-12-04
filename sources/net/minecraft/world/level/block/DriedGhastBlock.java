package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DriedGhastBlock.class */
public class DriedGhastBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final int MAX_HYDRATION_LEVEL = 3;
    public static final int HYDRATION_TICK_DELAY = 5000;
    public static final IntegerProperty HYDRATION_LEVEL = BlockStateProperties.DRIED_GHAST_HYDRATION_LEVELS;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.column(10.0d, 10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d);

    public DriedGhastBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HYDRATION_LEVEL, 0).setValue(WATERLOGGED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HYDRATION_LEVEL, WATERLOGGED);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    public int getHydrationLevel(final BlockState state) {
        return ((Integer) state.getValue(HYDRATION_LEVEL)).intValue();
    }

    private boolean isReadyToSpawn(final BlockState state) {
        return getHydrationLevel(state) == 3;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos position, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            tickWaterlogged(state, level, position, random);
            return;
        }
        int hydrationLevel = getHydrationLevel(state);
        if (hydrationLevel > 0) {
            level.setBlock(position, state.setValue(HYDRATION_LEVEL, Integer.valueOf(hydrationLevel - 1)), 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, position, GameEvent.Context.of(state));
        }
    }

    private void tickWaterlogged(final BlockState state, final ServerLevel level, final BlockPos position, final RandomSource random) {
        if (!isReadyToSpawn(state)) {
            level.playSound((Entity) null, position, SoundEvents.DRIED_GHAST_TRANSITION, SoundSource.BLOCKS);
            level.setBlock(position, state.setValue(HYDRATION_LEVEL, Integer.valueOf(getHydrationLevel(state) + 1)), 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, position, GameEvent.Context.of(state));
            return;
        }
        spawnGhastling(level, position, state);
    }

    private void spawnGhastling(final ServerLevel level, final BlockPos position, final BlockState state) {
        level.removeBlock(position, false);
        HappyGhast ghastling = EntityTypes.HAPPY_GHAST.create(level, EntitySpawnReason.BREEDING);
        if (ghastling != null) {
            Vec3 spawnAt = Vec3.atBottomCenterOf(position);
            ghastling.setBaby(true);
            float blockRotation = Direction.getYRot((Direction) state.getValue(FACING));
            ghastling.setYHeadRot(blockRotation);
            ghastling.snapTo(spawnAt.x(), spawnAt.y(), spawnAt.z(), blockRotation, 0.0f);
            level.addFreshEntity(ghastling);
            level.playSound((Entity) null, ghastling, SoundEvents.GHASTLING_SPAWN, SoundSource.BLOCKS);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        double x = pos.getX() + 0.5d;
        double y = pos.getY() + 0.5d;
        double z = pos.getZ() + 0.5d;
        if (!((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            if (random.nextInt(40) == 0 && level.getBlockState(pos.below()).is((TagKey) BlockTags.TRIGGERS_AMBIENT_DRIED_GHAST_BLOCK_SOUNDS)) {
                level.playLocalSound(x, y, z, SoundEvents.DRIED_GHAST_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            if (random.nextInt(6) == 0) {
                level.addParticle(ParticleTypes.WHITE_SMOKE, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.02d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                return;
            }
            return;
        }
        if (random.nextInt(40) == 0) {
            level.playLocalSound(x, y, z, SoundEvents.DRIED_GHAST_AMBIENT_WATER, SoundSource.BLOCKS, 1.0f, 1.0f, false);
        }
        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x + (((random.nextFloat() * 2.0f) - 1.0f) / 3.0f), y + 0.4d, z + (((random.nextFloat() * 2.0f) - 1.0f) / 3.0f), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, random.nextFloat(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if ((((Boolean) state.getValue(WATERLOGGED)).booleanValue() || ((Integer) state.getValue(HYDRATION_LEVEL)).intValue() > 0) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 5000);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        FluidState replacedFluidState = context.getClickedFluidState();
        boolean isWaterSource = replacedFluidState.isSourceOfType(Fluids.WATER);
        return super.getStateForPlacement(context).setValue(WATERLOGGED, Boolean.valueOf(isWaterSource)).setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    @Override // net.minecraft.world.level.block.SimpleWaterloggedBlock, net.minecraft.world.level.block.LiquidBlockContainer
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (((Boolean) state.getValue(BlockStateProperties.WATERLOGGED)).booleanValue() || !fluidState.isSourceOfType(Fluids.WATER)) {
            return false;
        }
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.WATERLOGGED, true));
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            level.playSound((Entity) null, pos, SoundEvents.DRIED_GHAST_PLACE_IN_WATER, SoundSource.BLOCKS, 1.0f, 1.0f);
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        super.setPlacedBy(level, pos, state, by, itemStack);
        level.playSound((Entity) null, pos, ((Boolean) state.getValue(WATERLOGGED)).booleanValue() ? SoundEvents.DRIED_GHAST_PLACE_IN_WATER : SoundEvents.DRIED_GHAST_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
