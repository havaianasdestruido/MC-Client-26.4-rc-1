package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/GrowPlantDispenseBehavior.class */
public class GrowPlantDispenseBehavior implements DispenseBehavior {
    public static final GrowPlantDispenseBehavior INSTANCE = new GrowPlantDispenseBehavior();
    public static final MapCodec<GrowPlantDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private GrowPlantDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos target = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        if (BoneMealItem.growCrop(dispensed, level, target) || BoneMealItem.growWaterPlant(dispensed, level, target, null)) {
            level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, target, 15);
            return DispenseBehavior.DispenseResult.success(dispensed);
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<GrowPlantDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
