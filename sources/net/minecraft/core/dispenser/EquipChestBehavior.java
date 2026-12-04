package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/EquipChestBehavior.class */
public class EquipChestBehavior implements DispenseBehavior {
    public static final EquipChestBehavior INSTANCE = new EquipChestBehavior();
    public static final MapCodec<EquipChestBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private EquipChestBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        SlotAccess slot;
        BlockPos pos = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        List<AbstractChestedHorse> entities = source.level().getEntitiesOfClass(AbstractChestedHorse.class, new AABB(pos), entity -> {
            return entity.isAlive() && !entity.hasChest();
        });
        for (AbstractChestedHorse abstractChestedHorse : entities) {
            if (abstractChestedHorse.isTamed() && (slot = abstractChestedHorse.getSlot(499)) != null && slot.set(dispensed)) {
                SoundEvent sound = abstractChestedHorse.getChestEquipSound();
                RandomSource random = source.level().getRandom();
                source.level().playSound((Entity) null, pos, sound, SoundSource.BLOCKS, 1.0f, ((random.nextFloat() - random.nextFloat()) * 0.2f) + 1.0f);
                dispensed.shrink(1);
                return DispenseBehavior.DispenseResult.success(dispensed);
            }
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<EquipChestBehavior> codec() {
        return MAP_CODEC;
    }
}
