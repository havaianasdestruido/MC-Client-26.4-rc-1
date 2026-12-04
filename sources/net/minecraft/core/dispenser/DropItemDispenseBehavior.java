package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/DropItemDispenseBehavior.class */
public class DropItemDispenseBehavior implements DispenseBehavior {
    protected static final int DEFAULT_ACCURACY = 6;
    public static final DropItemDispenseBehavior INSTANCE = new DropItemDispenseBehavior();
    public static final MapCodec<DropItemDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private DropItemDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        ItemStack itemStack = dispensed.split(1);
        spawnItem(source, itemStack);
        return DispenseBehavior.DispenseResult.success(dispensed);
    }

    public static Direction spawnItem(final BlockSource source, final ItemStack itemStack) {
        Direction direction = (Direction) source.state().getValue(DispenserBlock.FACING);
        Position position = DispenserBlock.getDispensePosition(source);
        spawnItem(source.level(), itemStack, 6, direction, position);
        return direction;
    }

    public static void spawnItem(final Level level, final ItemStack itemStack, final int accuracy, final Direction direction, final Position position) {
        double spawnY;
        double spawnX = position.x();
        double spawnY2 = position.y();
        double spawnZ = position.z();
        if (direction.getAxis() == Direction.Axis.Y) {
            spawnY = spawnY2 - 0.125d;
        } else {
            spawnY = spawnY2 - 0.15625d;
        }
        ItemEntity itemEntity = new ItemEntity(level, spawnX, spawnY, spawnZ, itemStack);
        RandomSource random = level.getRandom();
        double pow = (random.nextDouble() * 0.1d) + 0.2d;
        itemEntity.setDeltaMovement(random.triangle(direction.getStepX() * pow, 0.0172275d * accuracy), random.triangle(0.2d, 0.0172275d * accuracy), random.triangle(direction.getStepZ() * pow, 0.0172275d * accuracy));
        level.addFreshEntity(itemEntity);
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<DropItemDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
