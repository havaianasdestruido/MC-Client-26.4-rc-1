package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/FenceGateBlock.class */
public class FenceGateBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty IN_WALL = BlockStateProperties.IN_WALL;
    private static final Map<Direction.Axis, VoxelShape> SHAPES = Shapes.rotateHorizontalAxis(Block.cube(16.0d, 16.0d, 4.0d));
    private static final Map<Direction.Axis, VoxelShape> SHAPES_WALL = new EnumMap(Util.mapValues(SHAPES, v -> {
        return Shapes.join(v, Block.column(16.0d, 13.0d, 16.0d), BooleanOp.ONLY_FIRST);
    }));
    private static final Map<Direction.Axis, VoxelShape> SHAPE_COLLISION = Shapes.rotateHorizontalAxis(Block.column(16.0d, 4.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 24.0d));
    private static final Map<Direction.Axis, VoxelShape> SHAPE_SUPPORT = Shapes.rotateHorizontalAxis(Block.column(16.0d, 4.0d, 5.0d, 24.0d));
    private static final Map<Direction.Axis, VoxelShape> SHAPE_OCCLUSION = Shapes.rotateHorizontalAxis(Shapes.or(Block.box(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 5.0d, 7.0d, 2.0d, 16.0d, 9.0d), Block.box(14.0d, 5.0d, 7.0d, 16.0d, 16.0d, 9.0d)));
    private static final Map<Direction.Axis, VoxelShape> SHAPE_OCCLUSION_WALL = new EnumMap(Util.mapValues(SHAPE_OCCLUSION, v -> {
        return v.move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.1875d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).optimize();
    }));
    private final WoodType type;

    public FenceGateBlock(final WoodType type, final BlockBehaviour.Properties properties) {
        super(properties.sound(type.blockSoundSet()));
        this.type = type;
        registerDefaultState(this.stateDefinition.any().setValue(OPEN, false).setValue(POWERED, false).setValue(IN_WALL, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        Direction.Axis axis = ((Direction) state.getValue(FACING)).getAxis();
        return (((Boolean) state.getValue(IN_WALL)).booleanValue() ? SHAPES_WALL : SHAPES).get(axis);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        Direction.Axis axis = directionToNeighbour.getAxis();
        if (((Direction) state.getValue(FACING)).getClockWise().getAxis() == axis) {
            boolean inWall = isWall(neighbourState) || isWall(level.getBlockState(pos.relative(directionToNeighbour.getOpposite())));
            return state.setValue(IN_WALL, Boolean.valueOf(inWall));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        Direction.Axis axis = ((Direction) state.getValue(FACING)).getAxis();
        return ((Boolean) state.getValue(OPEN)).booleanValue() ? Shapes.empty() : SHAPE_SUPPORT.get(axis);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        Direction.Axis axis = ((Direction) state.getValue(FACING)).getAxis();
        return ((Boolean) state.getValue(OPEN)).booleanValue() ? Shapes.empty() : SHAPE_COLLISION.get(axis);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getOcclusionShape(final BlockState state) {
        Direction.Axis axis = ((Direction) state.getValue(FACING)).getAxis();
        return (((Boolean) state.getValue(IN_WALL)).booleanValue() ? SHAPE_OCCLUSION_WALL : SHAPE_OCCLUSION).get(axis);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        switch (type) {
            case LAND:
                return ((Boolean) state.getValue(OPEN)).booleanValue();
            case WATER:
                return false;
            case AIR:
                return ((Boolean) state.getValue(OPEN)).booleanValue();
            default:
                return false;
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean isOpen = level.hasNeighborSignal(pos);
        Direction direction = context.getHorizontalDirection();
        Direction.Axis axis = direction.getAxis();
        boolean inWall = (axis == Direction.Axis.Z && (isWall(level.getBlockState(pos.west())) || isWall(level.getBlockState(pos.east())))) || (axis == Direction.Axis.X && (isWall(level.getBlockState(pos.north())) || isWall(level.getBlockState(pos.south()))));
        return defaultBlockState().setValue(FACING, direction).setValue(OPEN, Boolean.valueOf(isOpen)).setValue(POWERED, Boolean.valueOf(isOpen)).setValue(IN_WALL, Boolean.valueOf(inWall));
    }

    private boolean isWall(final BlockState state) {
        return state.is((TagKey) BlockTags.WALLS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        BlockState state2;
        if (((Boolean) state.getValue(OPEN)).booleanValue()) {
            state2 = state.setValue(OPEN, false);
            level.setBlock(pos, state2, 10);
        } else {
            Direction direction = player.getDirection();
            if (state.getValue(FACING) == direction.getOpposite()) {
                state = state.setValue(FACING, direction);
            }
            state2 = state.setValue(OPEN, true);
            level.setBlock(pos, state2, 10);
        }
        boolean opens = ((Boolean) state2.getValue(OPEN)).booleanValue();
        level.playSound(player, pos, opens ? this.type.fenceGateOpen() : this.type.fenceGateClose(), SoundSource.BLOCKS, 1.0f, (level.getRandom().nextFloat() * 0.1f) + 0.9f);
        level.gameEvent(player, opens ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.SUCCESS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
        if (explosion.canTriggerBlocks() && !((Boolean) state.getValue(POWERED)).booleanValue()) {
            boolean open = ((Boolean) state.getValue(OPEN)).booleanValue();
            level.setBlockAndUpdate(pos, state.setValue(OPEN, Boolean.valueOf(!open)));
            level.playSound((Entity) null, pos, open ? this.type.fenceGateClose() : this.type.fenceGateOpen(), SoundSource.BLOCKS, 1.0f, (level.getRandom().nextFloat() * 0.1f) + 0.9f);
            level.gameEvent(open ? GameEvent.BLOCK_CLOSE : GameEvent.BLOCK_OPEN, pos, GameEvent.Context.of(state));
        }
        super.onExplosionHit(state, level, pos, explosion, onHit);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        boolean hasPower;
        if (!level.isClientSide() && ((Boolean) state.getValue(POWERED)).booleanValue() != (hasPower = level.hasNeighborSignal(pos))) {
            level.setBlock(pos, state.setValue(POWERED, Boolean.valueOf(hasPower)).setValue(OPEN, Boolean.valueOf(hasPower)), 2);
            if (((Boolean) state.getValue(OPEN)).booleanValue() != hasPower) {
                level.playSound((Entity) null, pos, hasPower ? this.type.fenceGateOpen() : this.type.fenceGateClose(), SoundSource.BLOCKS, 1.0f, (level.getRandom().nextFloat() * 0.1f) + 0.9f);
                level.gameEvent((Entity) null, hasPower ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, IN_WALL);
    }

    public static boolean connectsToDirection(final BlockState state, final Direction direction) {
        return ((Direction) state.getValue(FACING)).getAxis() == direction.getClockWise().getAxis();
    }
}
