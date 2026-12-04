package net.minecraft.world.item;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/* loaded from: client (1).jar:net/minecraft/world/item/BucketItem.class */
public class BucketItem extends Item implements DispensibleContainerItem {
    protected final Fluid content;

    public BucketItem(final Fluid content, final Item.Properties properties) {
        super(properties);
        this.content = content;
    }

    @Override // net.minecraft.world.item.Item
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, getFluidContext());
        if (hitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        }
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hitResult.getBlockPos();
            Direction direction = hitResult.getDirection();
            BlockPos directionOffsetPos = pos.relative(direction);
            if (!level.mayInteract(player, pos) || !player.mayUseItemAt(directionOffsetPos, direction, itemStack)) {
                return InteractionResult.FAIL;
            }
            BlockState clicked = level.getBlockState(pos);
            BlockPos placePos = ((clicked.getBlock() instanceof LiquidBlockContainer) && this.content == Fluids.WATER) ? pos : directionOffsetPos;
            if (emptyContents(player, level, placePos, hitResult)) {
                checkExtraContent(player, level, itemStack, placePos);
                if (player instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer) player;
                    if (this.content != Fluids.EMPTY) {
                        CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, placePos, itemStack);
                    }
                }
                player.awardStat(Stats.ITEM_USED.get(this));
                ItemStack emptyResult = ItemUtils.createFilledResult(itemStack, player, getEmptySuccessItem(itemStack, player));
                return InteractionResult.SUCCESS.heldItemTransformedTo(emptyResult);
            }
            if (this.content == Fluids.EMPTY) {
                BlockState blockState = level.getBlockState(pos);
                Block block = blockState.getBlock();
                if (block instanceof BucketPickup) {
                    BucketPickup bucketPickupBlock = (BucketPickup) block;
                    ItemStack taken = bucketPickupBlock.pickupBlock(player, level, pos, blockState);
                    if (!taken.isEmpty()) {
                        player.awardStat(Stats.ITEM_USED.get(this));
                        Optional<SoundEvent> pickupSound = bucketPickupBlock.getPickupSound();
                        Objects.requireNonNull(player);
                        pickupSound.ifPresent(this::playSound);
                        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                        ItemStack result = ItemUtils.createFilledResult(itemStack, player, taken);
                        if (!level.isClientSide()) {
                            CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer) player, taken);
                        }
                        return InteractionResult.SUCCESS.heldItemTransformedTo(result);
                    }
                }
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    public ClipContext.Fluid getFluidContext() {
        return this.content == Fluids.EMPTY ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE;
    }

    public static ItemStack getEmptySuccessItem(final ItemStack itemStack, final Player player) {
        if (!player.hasInfiniteMaterials()) {
            return new ItemStack(Items.BUCKET);
        }
        return itemStack;
    }

    @Override // net.minecraft.world.item.DispensibleContainerItem
    public void checkExtraContent(final LivingEntity user, final Level level, final ItemStack itemStack, final BlockPos pos) {
    }

    /* JADX WARN: Code restructure failed: missing block: B:18:0x006c, code lost:
        if (r0.canPlaceLiquid(r20, r21, r22, r0, r19.content.defaultFluidState()) != false) goto L67;
     */
    /* JADX WARN: Removed duplicated region for block: B:33:0x0099  */
    /* JADX WARN: Removed duplicated region for block: B:40:0x00bb  */
    @Override // net.minecraft.world.item.DispensibleContainerItem
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean emptyContents(final net.minecraft.world.entity.LivingEntity r20, final net.minecraft.world.level.Level r21, final net.minecraft.core.BlockPos r22, final net.minecraft.world.phys.BlockHitResult r23) {
        /*
            Method dump skipped, instructions count: 451
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.BucketItem.emptyContents(net.minecraft.world.entity.LivingEntity, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.phys.BlockHitResult):boolean");
    }

    protected void playEmptySound(final LivingEntity user, final LevelAccessor level, final BlockPos pos) {
        SoundEvent soundEvent = this.content == Fluids.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
        level.playSound(user, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(user, GameEvent.FLUID_PLACE, pos);
    }

    public Fluid getContent() {
        return this.content;
    }
}
