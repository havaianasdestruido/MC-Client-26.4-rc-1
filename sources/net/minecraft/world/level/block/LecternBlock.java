package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/LecternBlock.class */
public class LecternBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty HAS_BOOK = BlockStateProperties.HAS_BOOK;
    private static final VoxelShape SHAPE_COLLISION = Shapes.or(Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 2.0d), Block.column(8.0d, 2.0d, 14.0d));
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(Block.boxZ(16.0d, 10.0d, 14.0d, 1.0d, 5.333333d), Block.boxZ(16.0d, 12.0d, 16.0d, 5.333333d, 9.666667d), Block.boxZ(16.0d, 14.0d, 18.0d, 9.666667d, 14.0d), SHAPE_COLLISION));
    private static final int PAGE_CHANGE_IMPULSE_TICKS = 2;

    /* JADX INFO: Access modifiers changed from: protected */
    public LecternBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(HAS_BOOK, false));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getOcclusionShape(final BlockState state) {
        return SHAPE_COLLISION;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        TypedEntityData<BlockEntityType<?>> blockEntityData;
        Level level = context.getLevel();
        ItemStack itemStack = context.getItemInHand();
        Player player = context.getPlayer();
        boolean hasBook = false;
        if (!level.isClientSide() && player != null && player.canUseGameMasterBlocks() && (blockEntityData = (TypedEntityData) itemStack.get(DataComponents.BLOCK_ENTITY_DATA)) != null && blockEntityData.contains("Book")) {
            hasBook = true;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(HAS_BOOK, Boolean.valueOf(hasBook));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE_COLLISION;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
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
        builder.add(FACING, POWERED, HAS_BOOK);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new LecternBlockEntity(worldPosition, blockState);
    }

    public static boolean tryPlaceBook(final LivingEntity sourceEntity, final Level level, final BlockPos pos, final BlockState state, final ItemStack item) {
        if (!((Boolean) state.getValue(HAS_BOOK)).booleanValue()) {
            if (!level.isClientSide()) {
                placeBook(sourceEntity, level, pos, state, item);
                return true;
            }
            return true;
        }
        return false;
    }

    private static void placeBook(final LivingEntity sourceEntity, final Level level, final BlockPos pos, final BlockState state, final ItemStack book) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof LecternBlockEntity) {
            LecternBlockEntity lectern = (LecternBlockEntity) entity;
            lectern.setBook(book.consumeAndReturn(1, sourceEntity));
            resetBookState(sourceEntity, level, pos, state, true);
            level.playSound((Entity) null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS);
        }
    }

    public static void resetBookState(final Entity sourceEntity, final Level level, final BlockPos pos, final BlockState state, final boolean hasBook) {
        BlockState newState = state.setValue(POWERED, false).setValue(HAS_BOOK, Boolean.valueOf(hasBook));
        level.setBlockAndUpdate(pos, newState);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(sourceEntity, newState));
        updateBelow(level, pos, state);
    }

    public static void signalPageChange(final Level level, final BlockPos pos, final BlockState state) {
        changePowered(level, pos, state, true);
        level.scheduleTick(pos, state.getBlock(), 2);
        level.levelEvent(LevelEvent.SOUND_PAGE_TURN, pos, 0);
    }

    private static void changePowered(final Level level, final BlockPos pos, final BlockState state, final boolean isPowered) {
        level.setBlockAndUpdate(pos, state.setValue(POWERED, Boolean.valueOf(isPowered)));
        updateBelow(level, pos, state);
    }

    private static void updateBelow(final Level level, final BlockPos pos, final BlockState state) {
        Orientation orientation = ExperimentalRedstoneUtils.initialOrientation(level, ((Direction) state.getValue(FACING)).getOpposite(), Direction.UP);
        level.updateNeighborsAt(pos.below(), state.getBlock(), orientation);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        changePowered(level, pos, state, false);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (((Boolean) state.getValue(POWERED)).booleanValue()) {
            updateBelow(level, pos, state);
        }
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return ((Boolean) state.getValue(POWERED)).booleanValue() ? 15 : 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return (direction == Direction.UP && ((Boolean) state.getValue(POWERED)).booleanValue()) ? 15 : 0;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (((Boolean) state.getValue(HAS_BOOK)).booleanValue()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof LecternBlockEntity) {
                LecternBlockEntity lecternBlockEntity = (LecternBlockEntity) blockEntity;
                return lecternBlockEntity.getRedstoneSignal();
            }
            return 0;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (((Boolean) state.getValue(HAS_BOOK)).booleanValue()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (itemStack.is((TagKey) ItemTags.LECTERN_BOOKS)) {
            return tryPlaceBook(player, level, pos, state, itemStack) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        } else if (itemStack.isEmpty() && hand == InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        } else {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (((Boolean) state.getValue(HAS_BOOK)).booleanValue()) {
            if (!level.isClientSide()) {
                openScreen(level, pos, player);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.BaseEntityBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
        if (!((Boolean) state.getValue(HAS_BOOK)).booleanValue()) {
            return null;
        }
        return super.getMenuProvider(state, level, pos);
    }

    private void openScreen(final Level level, final BlockPos pos, final Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof LecternBlockEntity) {
            LecternBlockEntity lecternBlockEntity = (LecternBlockEntity) blockEntity;
            player.openMenu(lecternBlockEntity);
            player.awardStat(Stats.INTERACT_WITH_LECTERN);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
