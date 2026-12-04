package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/LiquidBlock.class */
public class LiquidBlock extends Block implements BucketPickup {
    protected final FlowingFluid fluid;
    private final List<FluidState> stateCache;
    private static final int BUBBLE_COLUMN_CHECK_DELAY = 20;
    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;
    public static final ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS = ImmutableList.of(Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST);

    /* JADX INFO: Access modifiers changed from: protected */
    public LiquidBlock(final FlowingFluid fluid, final BlockBehaviour.Properties properties) {
        super(properties);
        this.fluid = fluid;
        this.stateCache = new ArrayList();
        this.stateCache.add(fluid.getSource());
        for (int level = 1; level < 8; level++) {
            this.stateCache.add(fluid.getFlowing(8 - level));
        }
        this.stateCache.add(fluid.getFlowing(8));
        registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        if (context.alwaysCollideWithFluid()) {
            return Shapes.block();
        }
        if (((Integer) state.getValue(LEVEL)).intValue() != 0) {
            return Shapes.empty();
        }
        return (VoxelShape) ifMobIsColliding(context).map((v0) -> {
            return v0.getLiquidCollisionShape();
        }).filter(liquidStableShape -> {
            return context.isAbove(liquidStableShape, pos, true) && context.canStandOnFluid(level.getFluidState(pos.above()), state.getFluidState());
        }).orElse(Shapes.empty());
    }

    private Optional<LivingEntity> ifMobIsColliding(final CollisionContext context) {
        if (context instanceof EntityCollisionContext) {
            EntityCollisionContext entityCollisionContext = (EntityCollisionContext) context;
            Entity entity = entityCollisionContext.getEntity();
            if (entity instanceof LivingEntity) {
                LivingEntity mob = (LivingEntity) entity;
                return Optional.of(mob);
            }
        }
        return Optional.empty();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getFluidState().isRandomlyTicking();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        state.getFluidState().randomTick(level, pos, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean propagatesSkylightDown(final BlockState state) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return this.fluid.isPathfindable();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        int level = ((Integer) state.getValue(LEVEL)).intValue();
        return this.stateCache.get(Math.min(level, 8));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        return neighborState.getFluidState().is((FluidState) this.fluid);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        return Collections.emptyList();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return Shapes.empty();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (shouldSpreadLiquid(level, pos, state)) {
            level.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
        }
        if (shouldBubbleColumnOccupy(state)) {
            BlockState stateBelow = level.getBlockState(pos.below());
            tryScheduleBubbleBlockColumn(level, pos, stateBelow);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (shouldBubbleColumnOccupy(state)) {
            BlockState stateBelow = level.getBlockState(pos.below());
            BubbleColumnBlock.updateColumn(Blocks.BUBBLE_COLUMN, level, pos, stateBelow);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (state.getFluidState().isSource() || neighbourState.getFluidState().isSource()) {
            ticks.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
        }
        if (directionToNeighbour == Direction.DOWN && shouldBubbleColumnOccupy(state)) {
            tryScheduleBubbleBlockColumn(ticks, pos, neighbourState);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    public static boolean shouldBubbleColumnOccupy(final BlockState state) {
        return state.getFluidState().isSourceOfType(FluidTags.BUBBLE_COLUMN_CAN_OCCUPY);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        if (shouldSpreadLiquid(level, pos, state)) {
            level.scheduleTick(pos, state.getFluidState().getType(), this.fluid.getTickDelay(level));
        }
        if (shouldBubbleColumnOccupy(state)) {
            BlockState stateBelow = level.getBlockState(pos.below());
            tryScheduleBubbleBlockColumn(level, pos, stateBelow);
        }
    }

    private void tryScheduleBubbleBlockColumn(final ScheduledTickAccess ticks, final BlockPos pos, final BlockState stateBelow) {
        if (stateBelow.is((TagKey) BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN) || stateBelow.is((TagKey) BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP)) {
            ticks.scheduleTick(pos, this, 20);
        }
    }

    private boolean shouldSpreadLiquid(final Level level, final BlockPos pos, final BlockState state) {
        if (this.fluid == Fluids.LAVA) {
            boolean isOverSoulSoil = level.getBlockState(pos.below()).is((BlockState) Blocks.SOUL_SOIL);
            UnmodifiableIterator it = POSSIBLE_FLOW_DIRECTIONS.iterator();
            while (it.hasNext()) {
                Direction direction = (Direction) it.next();
                BlockPos neighbourPos = pos.relative(direction.getOpposite());
                if (level.getFluidState(neighbourPos).is((TagKey) FluidTags.WATER)) {
                    Block convertToBlock = level.getFluidState(pos).isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE;
                    level.setBlockAndUpdate(pos, convertToBlock.defaultBlockState());
                    fizz(level, pos);
                    return false;
                } else if (isOverSoulSoil && level.getBlockState(neighbourPos).is((BlockState) Blocks.BLUE_ICE)) {
                    level.setBlockAndUpdate(pos, Blocks.BASALT.defaultBlockState());
                    fizz(level, pos);
                    return false;
                }
            }
        }
        if (this.fluid == Fluids.WATER) {
            Iterator<Direction> it2 = Direction.Plane.HORIZONTAL.iterator();
            while (it2.hasNext()) {
                Direction direction2 = it2.next();
                if (level.getBlockState(pos.relative(direction2.getOpposite())).is((BlockState) Blocks.BLUE_ICE)) {
                    level.setBlockAndUpdate(pos, Blocks.BRITTLE_ICE.defaultBlockState());
                    return false;
                }
            }
            return true;
        }
        return true;
    }

    private void fizz(final LevelAccessor level, final BlockPos pos) {
        level.levelEvent(LevelEvent.LAVA_FIZZ, pos, 0);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override // net.minecraft.world.level.block.BucketPickup
    public ItemStack pickupBlock(final LivingEntity user, final LevelAccessor level, final BlockPos pos, final BlockState state) {
        if (((Integer) state.getValue(LEVEL)).intValue() == 0) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            return new ItemStack(level.registryAccess().getOrThrow(this.fluid.getBucket()));
        }
        return ItemStack.EMPTY;
    }

    @Override // net.minecraft.world.level.block.BucketPickup
    public Optional<SoundEvent> getPickupSound() {
        return this.fluid.getPickupSound();
    }
}
