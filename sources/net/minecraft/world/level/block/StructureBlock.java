package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/level/block/StructureBlock.class */
public class StructureBlock extends BaseEntityBlock implements GameMasterBlock {
    public static final EnumProperty<StructureMode> MODE = BlockStateProperties.STRUCTUREBLOCK_MODE;

    /* JADX INFO: Access modifiers changed from: protected */
    public StructureBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(MODE, StructureMode.LOAD));
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new StructureBlockEntity(worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof StructureBlockEntity) {
            StructureBlockEntity structureBlockEntity = (StructureBlockEntity) blockEntity;
            return structureBlockEntity.usedBy(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        if (!level.isClientSide() && by != null) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof StructureBlockEntity) {
                StructureBlockEntity structureBlockEntity = (StructureBlockEntity) blockEntity;
                structureBlockEntity.createdBy(by);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MODE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final Orientation orientation, final boolean movedByPiston) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof StructureBlockEntity)) {
            return;
        }
        StructureBlockEntity structureBlock = (StructureBlockEntity) blockEntity;
        boolean shouldTrigger = level.hasNeighborSignal(pos);
        boolean isPowered = structureBlock.isPowered();
        if (shouldTrigger && !isPowered) {
            structureBlock.setPowered(true);
            trigger(serverLevel, structureBlock);
        } else if (!shouldTrigger && isPowered) {
            structureBlock.setPowered(false);
        }
    }

    private void trigger(final ServerLevel level, final StructureBlockEntity structureBlock) {
        switch (structureBlock.getMode()) {
            case SAVE:
                structureBlock.saveStructure(false);
                return;
            case LOAD:
                structureBlock.placeStructure(level);
                return;
            case CORNER:
                structureBlock.unloadStructure();
                return;
            case DATA:
            default:
                return;
        }
    }
}
