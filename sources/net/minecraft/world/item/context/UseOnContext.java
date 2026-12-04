package net.minecraft.world.item.context;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/item/context/UseOnContext.class */
public class UseOnContext {
    private final Player player;
    private final InteractionHand hand;
    private final BlockHitResult hitResult;
    private final Level level;
    private final ItemStack itemStack;

    public UseOnContext(final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        this(player.level(), player, hand, player.getItemInHand(hand), hitResult);
    }

    public static UseOnContext nonPlayer(final Level level, final ItemStack stack, final BlockHitResult hitResult) {
        return new UseOnContext(level, null, InteractionHand.MAIN_HAND, stack, hitResult);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public UseOnContext(final Level level, final Player player, final InteractionHand hand, final ItemStack itemStack, final BlockHitResult hitResult) {
        this.player = player;
        this.hand = hand;
        this.hitResult = hitResult;
        this.itemStack = itemStack;
        this.level = level;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final BlockHitResult getHitResult() {
        return this.hitResult;
    }

    public BlockPos getClickedPos() {
        return this.hitResult.getBlockPos();
    }

    public BlockState getClickedBlockState() {
        return getLevel().getBlockState(getClickedPos());
    }

    public FluidState getClickedFluidState() {
        return getLevel().getFluidState(getClickedPos());
    }

    public Direction getClickedFace() {
        return this.hitResult.getDirection();
    }

    public Vec3 getClickLocation() {
        return this.hitResult.getLocation();
    }

    public boolean isInside() {
        return this.hitResult.isInside();
    }

    public ItemStack getItemInHand() {
        return this.itemStack;
    }

    public Player getPlayer() {
        return this.player;
    }

    public InteractionHand getHand() {
        return this.hand;
    }

    public Level getLevel() {
        return this.level;
    }

    public Direction getHorizontalDirection() {
        return this.player == null ? Direction.NORTH : this.player.getDirection();
    }

    public boolean isSecondaryUseActive() {
        return this.player != null && this.player.isSecondaryUseActive();
    }

    public float getRotation() {
        if (this.player == null) {
            return 0.0f;
        }
        return this.player.getYRot();
    }
}
