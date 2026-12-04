package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BubbleColumnUpParticleOptions;
import net.minecraft.core.particles.WaterCurrentDownParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BubbleColumnBlock.class */
public class BubbleColumnBlock extends Block implements BucketPickup {
    public static final BooleanProperty DRAG_DOWN = BlockStateProperties.DRAG;
    private static final int CHECK_PERIOD = 5;

    public BubbleColumnBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(DRAG_DOWN, true));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (isPrecise) {
            BlockState stateAbove = level.getBlockState(pos.above());
            boolean nothingAbove = stateAbove.getCollisionShape(level, pos).isEmpty() && stateAbove.getFluidState().isEmpty();
            if (nothingAbove) {
                entity.onAboveBubbleColumn(((Boolean) state.getValue(DRAG_DOWN)).booleanValue(), pos);
            } else {
                entity.onInsideBubbleColumn(((Boolean) state.getValue(DRAG_DOWN)).booleanValue());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        updateColumn(this, level, pos, state, level.getBlockState(pos.below()));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        return Fluids.WATER.getSource();
    }

    public static void updateColumn(final Block bubbleColumn, final LevelAccessor level, final BlockPos occupyAt, final BlockState belowState) {
        updateColumn(bubbleColumn, level, occupyAt, level.getBlockState(occupyAt), belowState);
    }

    public static void updateColumn(final Block bubbleColumn, final LevelAccessor level, final BlockPos occupyAt, final BlockState occupyState, final BlockState belowState) {
        if (!canOccupy(bubbleColumn, occupyState)) {
            return;
        }
        BlockState columnState = getColumnState(bubbleColumn, belowState, occupyState);
        level.setBlock(occupyAt, columnState, 2);
        BlockPos.MutableBlockPos pos = occupyAt.mutable().move(Direction.UP);
        while (canOccupy(bubbleColumn, level.getBlockState(pos)) && level.setBlock(pos, columnState, 2)) {
            pos.move(Direction.UP);
        }
    }

    private static boolean canOccupy(final Block bubbleColumn, final BlockState occupyState) {
        if (occupyState.is((BlockState) bubbleColumn)) {
            return true;
        }
        return (occupyState.getBlock() instanceof LiquidBlock) && LiquidBlock.shouldBubbleColumnOccupy(occupyState);
    }

    private static BlockState getColumnState(final Block bubbleColumn, final BlockState belowState, final BlockState occupyState) {
        if (belowState.is((BlockState) bubbleColumn)) {
            return belowState;
        }
        if (belowState.is((TagKey) BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP)) {
            return bubbleColumn.defaultBlockState().setValue(DRAG_DOWN, false);
        }
        if (belowState.is((TagKey) BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN)) {
            return bubbleColumn.defaultBlockState().setValue(DRAG_DOWN, true);
        }
        if (occupyState.is((BlockState) bubbleColumn)) {
            return Blocks.WATER.defaultBlockState();
        }
        return occupyState;
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        if (((Boolean) state.getValue(DRAG_DOWN)).booleanValue()) {
            level.addAlwaysVisibleParticle(WaterCurrentDownParticleOptions.DEFAULT, x + 0.5d, y + 0.8d, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (random.nextInt(200) == 0) {
                level.playLocalSound(x, y, z, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.BLOCKS, 0.2f + (random.nextFloat() * 0.2f), 0.9f + (random.nextFloat() * 0.15f), false);
                return;
            }
            return;
        }
        level.addAlwaysVisibleParticle(BubbleColumnUpParticleOptions.HALF_POP, x + 0.5d, y, z + 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.04d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        level.addAlwaysVisibleParticle(BubbleColumnUpParticleOptions.HALF_POP, x + random.nextFloat(), y + random.nextFloat(), z + random.nextFloat(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.04d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        if (random.nextInt(200) == 0) {
            level.playLocalSound(x, y, z, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.2f + (random.nextFloat() * 0.2f), 0.9f + (random.nextFloat() * 0.15f), false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (!state.canSurvive(level, pos) || directionToNeighbour == Direction.DOWN || (directionToNeighbour == Direction.UP && !neighbourState.is((BlockState) this) && canOccupy(this, neighbourState))) {
            ticks.scheduleTick(pos, this, 5);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockState belowState = level.getBlockState(pos.below());
        return belowState.is((BlockState) this) || belowState.is((TagKey) BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP) || belowState.is((TagKey) BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DRAG_DOWN);
    }

    @Override // net.minecraft.world.level.block.BucketPickup
    public ItemStack pickupBlock(final LivingEntity user, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        return new ItemStack(Items.WATER_BUCKET);
    }

    @Override // net.minecraft.world.level.block.BucketPickup
    public Optional<SoundEvent> getPickupSound() {
        return Fluids.WATER.getPickupSound();
    }
}
