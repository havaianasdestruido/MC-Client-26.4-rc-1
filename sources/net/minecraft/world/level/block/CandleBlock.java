package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CandleBlock.class */
public class CandleBlock extends AbstractCandleBlock implements SimpleWaterloggedBlock {
    public static final int MIN_CANDLES = 1;
    public static final int MAX_CANDLES = 4;
    public static final IntegerProperty CANDLES = BlockStateProperties.CANDLES;
    public static final BooleanProperty LIT = AbstractCandleBlock.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final ToIntFunction<BlockState> LIGHT_EMISSION = state -> {
        if (((Boolean) state.getValue(LIT)).booleanValue()) {
            return 3 * ((Integer) state.getValue(CANDLES)).intValue();
        }
        return 0;
    };
    private static final Int2ObjectMap<List<Vec3>> PARTICLE_OFFSETS = (Int2ObjectMap) Util.make(new Int2ObjectOpenHashMap(4), map -> {
        map.put(1, List.of(new Vec3(8.0d, 8.0d, 8.0d).scale(0.0625d)));
        map.put(2, List.of(new Vec3(6.0d, 7.0d, 8.0d).scale(0.0625d), new Vec3(10.0d, 8.0d, 7.0d).scale(0.0625d)));
        map.put(3, List.of(new Vec3(8.0d, 5.0d, 10.0d).scale(0.0625d), new Vec3(6.0d, 7.0d, 8.0d).scale(0.0625d), new Vec3(9.0d, 8.0d, 7.0d).scale(0.0625d)));
        map.put(4, List.of(new Vec3(7.0d, 5.0d, 9.0d).scale(0.0625d), new Vec3(10.0d, 7.0d, 9.0d).scale(0.0625d), new Vec3(6.0d, 7.0d, 6.0d).scale(0.0625d), new Vec3(9.0d, 8.0d, 6.0d).scale(0.0625d)));
    });
    private static final VoxelShape[] SHAPES = {Block.column(2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d), Block.box(5.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d, 11.0d, 6.0d, 9.0d), Block.box(5.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 6.0d, 10.0d, 6.0d, 11.0d), Block.box(5.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 5.0d, 11.0d, 6.0d, 10.0d)};

    public CandleBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(CANDLES, 1).setValue(LIT, false).setValue(WATERLOGGED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (itemStack.isEmpty() && player.getAbilities().mayBuild && ((Boolean) state.getValue(LIT)).booleanValue()) {
            extinguish(player, state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        if (!context.isSecondaryUseActive() && context.getItemInHand().getItem() == asItem() && ((Integer) state.getValue(CANDLES)).intValue() < 4) {
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = context.getClickedBlockState();
        if (state.is((BlockState) this)) {
            return state.cycle(CANDLES);
        }
        FluidState replacedFluidState = context.getClickedFluidState();
        boolean isWaterSource = replacedFluidState.isSourceOfType(Fluids.WATER);
        return super.getStateForPlacement(context).setValue(WATERLOGGED, Boolean.valueOf(isWaterSource));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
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
        return SHAPES[((Integer) state.getValue(CANDLES)).intValue() - 1];
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CANDLES, LIT, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.SimpleWaterloggedBlock, net.minecraft.world.level.block.LiquidBlockContainer
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue() || !fluidState.isSourceOfType(Fluids.WATER)) {
            return false;
        }
        BlockState newState = state.setValue(WATERLOGGED, true);
        if (((Boolean) state.getValue(LIT)).booleanValue()) {
            extinguish(null, newState, level, pos);
        } else {
            level.setBlockAndUpdate(pos, newState);
        }
        level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
        return true;
    }

    public static boolean canLight(final BlockState state) {
        return (!state.is(BlockTags.CANDLES, s -> {
            return s.hasProperty(LIT) && s.hasProperty(WATERLOGGED);
        }) || ((Boolean) state.getValue(LIT)).booleanValue() || ((Boolean) state.getValue(WATERLOGGED)).booleanValue()) ? false : true;
    }

    @Override // net.minecraft.world.level.block.AbstractCandleBlock
    protected Iterable<Vec3> getParticleOffsets(final BlockState state) {
        return (Iterable) PARTICLE_OFFSETS.get(((Integer) state.getValue(CANDLES)).intValue());
    }

    @Override // net.minecraft.world.level.block.AbstractCandleBlock
    protected boolean canBeLit(final BlockState state) {
        return !((Boolean) state.getValue(WATERLOGGED)).booleanValue() && super.canBeLit(state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }
}
