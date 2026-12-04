package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/FillBottleDispenseBehavior.class */
public class FillBottleDispenseBehavior implements DispenseBehavior {
    public static final FillBottleDispenseBehavior INSTANCE = new FillBottleDispenseBehavior();
    public static final MapCodec<FillBottleDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private FillBottleDispenseBehavior() {
    }

    private DispenseBehavior.DispenseResult takeLiquid(final BlockSource source, final ItemStack dispensed, final ItemStack filledItemStack) {
        ServerLevel level = source.level();
        level.gameEvent((Entity) null, GameEvent.FLUID_PICKUP, source.pos());
        return DispenseBehavior.consumeWithRemainder(source, dispensed, filledItemStack);
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public void playSuccessSound(final BlockSource source) {
        Vec3 pos = source.center().relative((Direction) source.state().getValue(DispenserBlock.FACING), 0.5d);
        source.level().playSound((Entity) null, pos.x(), pos.y(), pos.z(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS);
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos target = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        BlockState state = level.getBlockState(target);
        if (state.is(BlockTags.BEEHIVES, s -> {
            return s.getBlock() instanceof BeehiveBlock;
        }) && ((Integer) state.getValueOrElse(BeehiveBlock.HONEY_LEVEL, 0)).intValue() >= 5) {
            ((BeehiveBlock) state.getBlock()).releaseBeesAndResetHoneyLevel(level, state, target, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
            return takeLiquid(source, dispensed, new ItemStack(Items.HONEY_BOTTLE));
        } else if (level.getFluidState(target).is((TagKey) FluidTags.WATER)) {
            return takeLiquid(source, dispensed, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        } else {
            return DispenseBehavior.DispenseResult.failure();
        }
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<FillBottleDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
