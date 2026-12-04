package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/BrushArmadilloDispenseBehavior.class */
public class BrushArmadilloDispenseBehavior implements DispenseBehavior {
    public static final BrushArmadilloDispenseBehavior INSTANCE = new BrushArmadilloDispenseBehavior();
    public static final MapCodec<BrushArmadilloDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private BrushArmadilloDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos pos = source.pos().relative((Direction) source.state().getValue(DispenserBlock.FACING));
        List<Armadillo> armadillos = level.getEntitiesOfClass(Armadillo.class, new AABB(pos), EntitySelector.ENTITY_STILL_ALIVE);
        for (Armadillo armadillo : armadillos) {
            if (armadillo.brushOffScute(null, dispensed)) {
                dispensed.hurtAndBreak(16, level, null, item -> {
                });
                return DispenseBehavior.DispenseResult.success(dispensed);
            }
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<BrushArmadilloDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
