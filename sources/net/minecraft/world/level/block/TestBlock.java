package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/level/block/TestBlock.class */
public class TestBlock extends BaseEntityBlock implements GameMasterBlock {
    public static final EnumProperty<TestBlockMode> MODE = BlockStateProperties.TEST_BLOCK_MODE;

    public TestBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new TestBlockEntity(worldPosition, blockState);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        TestBlockMode mode;
        BlockItemStateProperties stateProperties = (BlockItemStateProperties) context.getItemInHand().get(DataComponents.BLOCK_STATE);
        BlockState toPlace = defaultBlockState();
        if (stateProperties != null && (mode = (TestBlockMode) stateProperties.get(MODE)) != null) {
            toPlace = toPlace.setValue(MODE, mode);
        }
        return toPlace;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TestBlockEntity)) {
            return InteractionResult.PASS;
        }
        TestBlockEntity testBlockEntity = (TestBlockEntity) blockEntity;
        if (!player.canUseGameMasterBlocks()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            player.openTestBlock(testBlockEntity);
        }
        return InteractionResult.SUCCESS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        TestBlockEntity testBlock = getServerTestBlockEntity(level, pos);
        if (testBlock == null) {
            return;
        }
        testBlock.reset();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        TestBlockEntity testBlock = getServerTestBlockEntity(level, pos);
        if (testBlock == null || testBlock.getMode() == TestBlockMode.START) {
            return;
        }
        boolean shouldTrigger = level.hasNeighborSignal(pos);
        boolean isPowered = testBlock.isPowered();
        if (shouldTrigger && !isPowered) {
            testBlock.setPowered(true);
            testBlock.trigger();
        } else if (!shouldTrigger && isPowered) {
            testBlock.setPowered(false);
        }
    }

    private static TestBlockEntity getServerTestBlockEntity(final Level level, final BlockPos pos) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
            if (blockEntity instanceof TestBlockEntity) {
                TestBlockEntity testBlockEntity = (TestBlockEntity) blockEntity;
                return testBlockEntity;
            }
            return null;
        }
        return null;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public int ownSignal(final BlockState state, final BlockGetter level, final BlockPos pos) {
        if (state.getValue(MODE) != TestBlockMode.START) {
            return 0;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TestBlockEntity) {
            TestBlockEntity testBlock = (TestBlockEntity) blockEntity;
            return testBlock.isPowered() ? 15 : 0;
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        ItemStack itemStack = super.getCloneItemStack(level, pos, state, includeData);
        return setModeOnStack(itemStack, (TestBlockMode) state.getValue(MODE));
    }

    public static ItemStack setModeOnStack(final ItemStack itemStack, final TestBlockMode mode) {
        itemStack.set(DataComponents.BLOCK_STATE, ((BlockItemStateProperties) itemStack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)).with(MODE, (EnumProperty<TestBlockMode>) mode));
        return itemStack;
    }
}
