package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SignBlock.class */
public abstract class SignBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.column(8.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);
    private final WoodType type;

    public abstract float getYRotationDegrees(final BlockState state);

    /* JADX INFO: Access modifiers changed from: protected */
    public SignBlock(final WoodType type, final BlockBehaviour.Properties properties) {
        super(properties);
        this.type = type;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override // net.minecraft.world.level.block.Block
    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return true;
    }

    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new SignBlockEntity(worldPosition, blockState);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        SignApplicator signApplicator;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity)) {
            return InteractionResult.PASS;
        }
        SignBlockEntity sign = (SignBlockEntity) blockEntity;
        Item item = itemStack.getItem();
        if (item instanceof SignApplicator) {
            SignApplicator applicator = (SignApplicator) item;
            signApplicator = applicator;
        } else {
            signApplicator = null;
        }
        SignApplicator signApplicator2 = signApplicator;
        boolean hasApplicatorToUse = signApplicator2 != null && player.mayBuild();
        if (!(level instanceof ServerLevel)) {
            return (hasApplicatorToUse || sign.isWaxed()) ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (!hasApplicatorToUse || sign.isWaxed() || otherPlayerIsEditingSign(player, sign)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        SignTextSlot textSlot = sign.getSlotPlayerIsFacing(player);
        if (signApplicator2.canApplyToSign(sign.getText(textSlot), itemStack, player) && signApplicator2.tryApplyToSign(serverLevel, sign, textSlot, itemStack, player)) {
            sign.executeClickCommandsIfPresent(serverLevel, player, pos, textSlot);
            player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
            serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, sign.getBlockPos(), GameEvent.Context.of(player, sign.getBlockState()));
            itemStack.consume(1, player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity)) {
            return InteractionResult.PASS;
        }
        SignBlockEntity sign = (SignBlockEntity) blockEntity;
        if (!(level instanceof ServerLevel)) {
            DevUtil.pauseInIde(new IllegalStateException("Expected to only call this on server"));
            return InteractionResult.CONSUME;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        SignTextSlot textSlot = sign.getSlotPlayerIsFacing(player);
        boolean executedClickCommand = sign.executeClickCommandsIfPresent(serverLevel, player, pos, textSlot);
        if (sign.isWaxed()) {
            serverLevel.playSound((Entity) null, sign.getBlockPos(), sign.getSignInteractionFailedSoundEvent(), SoundSource.BLOCKS);
            return InteractionResult.SUCCESS_SERVER;
        } else if (executedClickCommand) {
            return InteractionResult.SUCCESS_SERVER;
        } else {
            if (!otherPlayerIsEditingSign(player, sign) && player.mayBuild() && sign.getText(textSlot).hasEditableText(player.isTextFilteringEnabled())) {
                openTextEdit(player, sign, textSlot);
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.PASS;
        }
    }

    public Vec3 getSignHitboxCenterPosition(final BlockState state) {
        return new Vec3(0.5d, 0.5d, 0.5d);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public FluidState getFluidState(final BlockState state) {
        if (((Boolean) state.getValue(WATERLOGGED)).booleanValue()) {
            return Fluids.WATER.getSource();
        }
        return super.getFluidState(state);
    }

    public WoodType type() {
        return this.type;
    }

    public static WoodType getWoodType(final Block block) {
        if (block instanceof SignBlock) {
            SignBlock signBlock = (SignBlock) block;
            return signBlock.type();
        }
        return WoodType.OAK;
    }

    public void openTextEdit(final Player player, final SignBlockEntity sign, final SignTextSlot slot) {
        sign.setAllowedPlayerEditor(player.getUUID());
        player.openTextEdit(sign, slot);
    }

    private boolean otherPlayerIsEditingSign(final Player player, final SignBlockEntity sign) {
        UUID playerWhoMayEdit = sign.getPlayerWhoMayEdit();
        return (playerWhoMayEdit == null || playerWhoMayEdit.equals(player.getUUID())) ? false : true;
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        return createTickerHelper(type, BlockEntityTypes.SIGN, SignBlockEntity::tick);
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        if (!level.isClientSide() && (by instanceof ServerPlayer)) {
            ServerPlayer player = (ServerPlayer) by;
            Block block = state.getBlock();
            if (block instanceof SignBlock) {
                SignBlock sign = (SignBlock) block;
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof SignBlockEntity) {
                    SignBlockEntity signEntity = (SignBlockEntity) blockEntity;
                    if (!signEntity.isWaxed() && signEntity.getText(SignTextSlot.FRONT).hasEditableText(player.isTextFilteringEnabled())) {
                        sign.openTextEdit(player, signEntity, SignTextSlot.FRONT);
                    }
                }
            }
        }
    }
}
