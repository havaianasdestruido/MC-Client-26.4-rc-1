package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/EmptyBucketDispenseBehavior.class */
public class EmptyBucketDispenseBehavior implements DispenseBehavior {
    public static final EmptyBucketDispenseBehavior INSTANCE = new EmptyBucketDispenseBehavior();
    public static final MapCodec<EmptyBucketDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private EmptyBucketDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        Item item = dispensed.getItem();
        if (!(item instanceof DispensibleContainerItem)) {
            return DispenseBehavior.DispenseResult.failure();
        }
        DispensibleContainerItem bucket = (DispensibleContainerItem) item;
        BlockPos target = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        Level level = source.level();
        if (bucket.emptyContents(null, level, target, null)) {
            bucket.checkExtraContent(null, level, dispensed, target);
            return DispenseBehavior.consumeWithRemainder(source, dispensed, new ItemStack(Items.BUCKET));
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<EmptyBucketDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
