package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CeilingHangingSignBlock.class */
public class CeilingHangingSignBlock extends SignBlock implements HangingSignBlock {
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;
    private static final VoxelShape SHAPE_DEFAULT = Block.column(10.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private static final Map<Integer, VoxelShape> SHAPES = (Map) Shapes.rotateHorizontal(Block.column(14.0d, 2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d)).entrySet().stream().collect(Collectors.toMap(e -> {
        return Integer.valueOf(RotationSegment.convertToSegment((Direction) e.getKey()));
    }, (v0) -> {
        return v0.getValue();
    }));

    public CeilingHangingSignBlock(final WoodType type, final BlockBehaviour.Properties properties) {
        super(type, properties.sound(type.hangingSignSoundSet()));
        registerDefaultState(this.stateDefinition.any().setValue(ROTATION, 8).setValue(ATTACHED, false).setValue(WATERLOGGED, false));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity) {
            SignBlockEntity signEntity = (SignBlockEntity) blockEntity;
            if (shouldTryToChainAnotherHangingSign(player, hitResult, signEntity, itemStack)) {
                return InteractionResult.PASS;
            }
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    private boolean shouldTryToChainAnotherHangingSign(final Player player, final BlockHitResult hitResult, final SignBlockEntity signEntity, final ItemStack itemStack) {
        return !signEntity.canExecuteClickCommands(signEntity.getSlotPlayerIsFacing(player), player) && (itemStack.getItem() instanceof HangingSignItem) && hitResult.getDirection().equals(Direction.DOWN);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN, SupportType.CENTER);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        Level level = context.getLevel();
        FluidState replacedFluidState = level.getFluidState(context.getClickedPos());
        BlockPos above = context.getClickedPos().above();
        BlockState stateAbove = level.getBlockState(above);
        boolean isBelowHangingSign = stateAbove.is((TagKey) BlockTags.ALL_HANGING_SIGNS);
        Direction direction = Direction.fromYRot(context.getRotation());
        boolean attachedToMiddle = !Block.isFaceFull(stateAbove.getCollisionShape(level, above), Direction.DOWN) || context.isSecondaryUseActive();
        if (isBelowHangingSign && !context.isSecondaryUseActive()) {
            if (stateAbove.hasProperty(WallHangingSignBlock.FACING)) {
                if (((Direction) stateAbove.getValue(WallHangingSignBlock.FACING)).getAxis().test(direction)) {
                    attachedToMiddle = false;
                }
            } else if (stateAbove.hasProperty(ROTATION)) {
                Optional<Direction> aboveDirection = RotationSegment.convertToDirection(((Integer) stateAbove.getValue(ROTATION)).intValue());
                if (aboveDirection.isPresent() && aboveDirection.get().getAxis().test(direction)) {
                    attachedToMiddle = false;
                }
            }
        }
        int rotationSegment = !attachedToMiddle ? RotationSegment.convertToSegment(direction.getOpposite()) : RotationSegment.convertToSegment(context.getRotation() + 180.0f);
        return defaultBlockState().setValue(ATTACHED, Boolean.valueOf(attachedToMiddle)).setValue(ROTATION, Integer.valueOf(rotationSegment)).setValue(WATERLOGGED, Boolean.valueOf(replacedFluidState.isSourceOfType(Fluids.WATER)));
    }

    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES.getOrDefault(state.getValue(ROTATION), SHAPE_DEFAULT);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return getShape(state, level, pos, CollisionContext.empty());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.UP && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.SignBlock
    public float getYRotationDegrees(final BlockState state) {
        return RotationSegment.convertToDegrees(((Integer) state.getValue(ROTATION)).intValue());
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(ROTATION, Integer.valueOf(rotation.rotate(((Integer) state.getValue(ROTATION)).intValue(), 16)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.setValue(ROTATION, Integer.valueOf(mirror.mirror(((Integer) state.getValue(ROTATION)).intValue(), 16)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, ATTACHED, WATERLOGGED);
    }

    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new HangingSignBlockEntity(worldPosition, blockState);
    }

    @Override // net.minecraft.world.level.block.SignBlock, net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityTypes.HANGING_SIGN, (v0, v1, v2, v3) -> {
            SignBlockEntity.tick(v0, v1, v2, v3);
        });
    }

    @Override // net.minecraft.world.level.block.HangingSignBlock
    public HangingSignBlock.Attachment attachmentPoint(final BlockState state) {
        return getAttachmentPoint(((Boolean) state.getValue(BlockStateProperties.ATTACHED)).booleanValue());
    }

    public static HangingSignBlock.Attachment getAttachmentPoint(final boolean isAttached) {
        return isAttached ? HangingSignBlock.Attachment.CEILING_MIDDLE : HangingSignBlock.Attachment.CEILING;
    }
}
