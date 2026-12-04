package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BellBlock.class */
public class BellBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<BellAttachType> ATTACHMENT = BlockStateProperties.BELL_ATTACHMENT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape BELL_SHAPE = Shapes.or(Block.column(6.0d, 6.0d, 13.0d), Block.column(8.0d, 4.0d, 6.0d));
    private static final VoxelShape SHAPE_CEILING = Shapes.or(BELL_SHAPE, Block.column(2.0d, 13.0d, 16.0d));
    private static final Map<Direction.Axis, VoxelShape> SHAPE_FLOOR = Shapes.rotateHorizontalAxis(Block.cube(16.0d, 16.0d, 8.0d));
    private static final Map<Direction.Axis, VoxelShape> SHAPE_DOUBLE_WALL = Shapes.rotateHorizontalAxis(Shapes.or(BELL_SHAPE, Block.column(2.0d, 16.0d, 13.0d, 15.0d)));
    private static final Map<Direction, VoxelShape> SHAPE_SINGLE_WALL = Shapes.rotateHorizontal(Shapes.or(BELL_SHAPE, Block.boxZ(2.0d, 13.0d, 15.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 13.0d)));
    public static final int EVENT_BELL_RING = 1;

    public BellBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ATTACHMENT, BellAttachType.FLOOR).setValue(POWERED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        boolean signal = level.hasNeighborSignal(pos);
        if (signal != ((Boolean) state.getValue(POWERED)).booleanValue()) {
            if (signal) {
                attemptToRing(level, pos, null);
            }
            level.setBlockAndUpdate(pos, state.setValue(POWERED, Boolean.valueOf(signal)));
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hitResult, final Projectile projectile) {
        Player player;
        Entity owner = projectile.getOwner();
        if (owner instanceof Player) {
            Player player2 = (Player) owner;
            player = player2;
        } else {
            player = null;
        }
        Player playerOwner = player;
        onHit(level, state, hitResult, playerOwner, true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return onHit(level, state, hitResult, player, true) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    public boolean onHit(final Level level, final BlockState state, final BlockHitResult hitResult, final Player player, final boolean requireHitFromCorrectSide) {
        Direction direction = hitResult.getDirection();
        BlockPos blockPos = hitResult.getBlockPos();
        boolean properHit = !requireHitFromCorrectSide || isProperHit(state, direction, hitResult.getLocation().y - ((double) blockPos.getY()));
        if (properHit) {
            boolean didRing = attemptToRing(player, level, blockPos, direction);
            if (didRing && player != null) {
                player.awardStat(Stats.BELL_RING);
                return true;
            }
            return true;
        }
        return false;
    }

    private boolean isProperHit(final BlockState state, final Direction clickedDirection, final double clickY) {
        if (clickedDirection.getAxis() == Direction.Axis.Y || clickY > 0.8123999834060669d) {
            return false;
        }
        Direction facing = (Direction) state.getValue(FACING);
        BellAttachType attachType = (BellAttachType) state.getValue(ATTACHMENT);
        switch (attachType) {
            case FLOOR:
                return facing.getAxis() == clickedDirection.getAxis();
            case SINGLE_WALL:
            case DOUBLE_WALL:
                return facing.getAxis() != clickedDirection.getAxis();
            case CEILING:
                return true;
            default:
                return false;
        }
    }

    public boolean attemptToRing(final Level level, final BlockPos pos, final Direction direction) {
        return attemptToRing(null, level, pos, direction);
    }

    public boolean attemptToRing(final Entity ringingEntity, final Level level, final BlockPos pos, Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!level.isClientSide() && (blockEntity instanceof BellBlockEntity)) {
            BellBlockEntity bellBlockEntity = (BellBlockEntity) blockEntity;
            if (direction == null) {
                direction = (Direction) level.getBlockState(pos).getValue(FACING);
            }
            bellBlockEntity.onHit(direction);
            level.playSound((Entity) null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0f, 1.0f);
            level.gameEvent(ringingEntity, GameEvent.BLOCK_CHANGE, pos);
            return true;
        }
        return false;
    }

    private VoxelShape getVoxelShape(final BlockState state) {
        Direction facing = (Direction) state.getValue(FACING);
        switch ((BellAttachType) state.getValue(ATTACHMENT)) {
            case FLOOR:
                return SHAPE_FLOOR.get(facing.getAxis());
            case SINGLE_WALL:
                return SHAPE_SINGLE_WALL.get(facing);
            case DOUBLE_WALL:
                return SHAPE_DOUBLE_WALL.get(facing.getAxis());
            case CEILING:
                return SHAPE_CEILING;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return getVoxelShape(state);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return getVoxelShape(state);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        Direction.Axis axis = clickedFace.getAxis();
        if (axis == Direction.Axis.Y) {
            BlockState state = defaultBlockState().setValue(ATTACHMENT, clickedFace == Direction.DOWN ? BellAttachType.CEILING : BellAttachType.FLOOR).setValue(FACING, context.getHorizontalDirection());
            if (state.canSurvive(context.getLevel(), pos)) {
                return state;
            }
            return null;
        }
        boolean doubleAttached = (axis == Direction.Axis.X && level.getBlockState(pos.west()).isFaceSturdy(level, pos.west(), Direction.EAST) && level.getBlockState(pos.east()).isFaceSturdy(level, pos.east(), Direction.WEST)) || (axis == Direction.Axis.Z && level.getBlockState(pos.north()).isFaceSturdy(level, pos.north(), Direction.SOUTH) && level.getBlockState(pos.south()).isFaceSturdy(level, pos.south(), Direction.NORTH));
        BlockState state2 = defaultBlockState().setValue(FACING, clickedFace.getOpposite()).setValue(ATTACHMENT, doubleAttached ? BellAttachType.DOUBLE_WALL : BellAttachType.SINGLE_WALL);
        if (state2.canSurvive(context.getLevel(), context.getClickedPos())) {
            return state2;
        }
        boolean canAttachBelow = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
        BlockState state3 = state2.setValue(ATTACHMENT, canAttachBelow ? BellAttachType.FLOOR : BellAttachType.CEILING);
        if (state3.canSurvive(context.getLevel(), context.getClickedPos())) {
            return state3;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
        if (explosion.canTriggerBlocks()) {
            attemptToRing(level, pos, null);
        }
        super.onExplosionHit(state, level, pos, explosion, onHit);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        BellAttachType attachment = (BellAttachType) state.getValue(ATTACHMENT);
        Direction connectedDirection = getConnectedDirection(state).getOpposite();
        if (connectedDirection == directionToNeighbour && !state.canSurvive(level, pos) && attachment != BellAttachType.DOUBLE_WALL) {
            return Blocks.AIR.defaultBlockState();
        }
        if (directionToNeighbour.getAxis() == ((Direction) state.getValue(FACING)).getAxis()) {
            if (attachment == BellAttachType.DOUBLE_WALL && !neighbourState.isFaceSturdy(level, neighbourPos, directionToNeighbour)) {
                return state.setValue(ATTACHMENT, BellAttachType.SINGLE_WALL).setValue(FACING, directionToNeighbour.getOpposite());
            }
            if (attachment == BellAttachType.SINGLE_WALL && connectedDirection.getOpposite() == directionToNeighbour && neighbourState.isFaceSturdy(level, neighbourPos, (Direction) state.getValue(FACING))) {
                return state.setValue(ATTACHMENT, BellAttachType.DOUBLE_WALL);
            }
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        Direction connectionDir = getConnectedDirection(state).getOpposite();
        if (connectionDir == Direction.UP) {
            return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
        }
        return FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, connectionDir);
    }

    private static Direction getConnectedDirection(final BlockState state) {
        switch ((BellAttachType) state.getValue(ATTACHMENT)) {
            case FLOOR:
                return Direction.UP;
            case CEILING:
                return Direction.DOWN;
            default:
                return ((Direction) state.getValue(FACING)).getOpposite();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ATTACHMENT, POWERED);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new BellBlockEntity(worldPosition, blockState);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityTypes.BELL, level.isClientSide() ? BellBlockEntity::clientTick : BellBlockEntity::serverTick);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(FACING, rotation.rotate((Direction) state.getValue(FACING)));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction) state.getValue(FACING)));
    }
}
