package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/FillBucketDispenseBehavior.class */
public class FillBucketDispenseBehavior implements DispenseBehavior {
    public static final FillBucketDispenseBehavior INSTANCE = new FillBucketDispenseBehavior();
    public static final MapCodec<FillBucketDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private FillBucketDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        LevelAccessor level = source.level();
        BlockPos target = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        BlockState blockState = level.getBlockState(target);
        Block block = blockState.getBlock();
        if (block instanceof BucketPickup) {
            BucketPickup pickupSource = (BucketPickup) block;
            ItemStack pickup = pickupSource.pickupBlock(null, level, target, blockState);
            if (pickup.isEmpty()) {
                return DispenseBehavior.DispenseResult.failure();
            }
            pickupSource.getPickupSound().ifPresent(soundEvent -> {
                level.playSound((Entity) null, target, soundEvent, SoundSource.BLOCKS);
            });
            level.gameEvent((Entity) null, GameEvent.FLUID_PICKUP, target);
            return DispenseBehavior.consumeWithRemainder(source, dispensed, new ItemStack(pickup.getItem()));
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<FillBucketDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
