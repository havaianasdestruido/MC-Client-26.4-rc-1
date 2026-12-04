package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.HangingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/WallHangingSignBlock.class */
public class WallHangingSignBlock extends SignBlock implements HangingSignBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final Map<Direction.Axis, VoxelShape> SHAPES_PLANK = Shapes.rotateHorizontalAxis(Block.column(16.0d, 4.0d, 14.0d, 16.0d));
    private static final Map<Direction.Axis, VoxelShape> SHAPES = Shapes.rotateHorizontalAxis(Shapes.or(SHAPES_PLANK.get(Direction.Axis.Z), Block.column(14.0d, 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d)));

    public WallHangingSignBlock(final WoodType type, final BlockBehaviour.Properties properties) {
        super(type, properties.sound(type.hangingSignSoundSet()));
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity) {
            SignBlockEntity signEntity = (SignBlockEntity) blockEntity;
            if (shouldTryToChainAnotherHangingSign(state, player, hitResult, signEntity, itemStack)) {
                return InteractionResult.PASS;
            }
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    private boolean shouldTryToChainAnotherHangingSign(final BlockState state, final Player player, final BlockHitResult hitResult, final SignBlockEntity signEntity, final ItemStack itemStack) {
        return (signEntity.canExecuteClickCommands(signEntity.getSlotPlayerIsFacing(player), player) || !(itemStack.getItem() instanceof HangingSignItem) || isHittingEditableSide(hitResult, state)) ? false : true;
    }

    private boolean isHittingEditableSide(final BlockHitResult hitResult, final BlockState state) {
        return hitResult.getDirection().getAxis() == ((Direction) state.getValue(FACING)).getAxis();
    }

    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES.get(((Direction) state.getValue(FACING)).getAxis());
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return getShape(state, level, pos, CollisionContext.empty());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES_PLANK.get(((Direction) state.getValue(FACING)).getAxis());
    }

    public boolean canPlace(final BlockState state, final LevelReader level, final BlockPos pos) {
        Direction clockwise = ((Direction) state.getValue(FACING)).getClockWise();
        Direction counterClockwise = ((Direction) state.getValue(FACING)).getCounterClockWise();
        return canAttachTo(level, state, pos.relative(clockwise), counterClockwise) || canAttachTo(level, state, pos.relative(counterClockwise), clockwise);
    }

    public boolean canAttachTo(final LevelReader level, final BlockState state, final BlockPos attachPos, final Direction attachFace) {
        BlockState attachState = level.getBlockState(attachPos);
        if (attachState.is((TagKey) BlockTags.WALL_HANGING_SIGNS)) {
            return ((Direction) attachState.getValue(FACING)).getAxis().test((Direction) state.getValue(FACING));
        }
        return attachState.isFaceSturdy(level, attachPos, attachFace, SupportType.FULL);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Direction[] nearestLookingDirections;
        BlockState state = defaultBlockState();
        FluidState replacedFluidState = context.getClickedFluidState();
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal() && !direction.getAxis().test(context.getClickedFace())) {
                Direction facing = direction.getOpposite();
                state = state.setValue(FACING, facing);
                if (state.canSurvive(level, pos) && canPlace(state, level, pos)) {
                    return state.setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
                }
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour.getAxis() == ((Direction) state.getValue(FACING)).getClockWise().getAxis() && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.SignBlock
    public float getYRotationDegrees(final BlockState state) {
        return ((Direction) state.getValue(FACING)).toYRot();
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(FACING, rotation.rotate((Direction) state.getValue(FACING)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction) state.getValue(FACING)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new HangingSignBlockEntity(worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityTypes.HANGING_SIGN, (v0, v1, v2, v3) -> {
            SignBlockEntity.tick(v0, v1, v2, v3);
        });
    }

    @Override // net.minecraft.world.level.block.HangingSignBlock
    public HangingSignBlock.Attachment attachmentPoint(final BlockState state) {
        return HangingSignBlock.Attachment.WALL;
    }
}
