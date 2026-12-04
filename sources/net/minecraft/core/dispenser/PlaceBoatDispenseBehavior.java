package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/PlaceBoatDispenseBehavior.class */
public class PlaceBoatDispenseBehavior implements DispenseBehavior {
    public static final PlaceBoatDispenseBehavior INSTANCE = new PlaceBoatDispenseBehavior();
    public static final MapCodec<PlaceBoatDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private PlaceBoatDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        double yOffset;
        EntityType<?> type = TypedEntityData.getType(dispensed);
        if (type == null) {
            return DispenseBehavior.DispenseResult.failure();
        }
        Direction direction = (Direction) source.state().getValue(DispenserBlock.FACING);
        ServerLevel level = source.level();
        Vec3 center = source.center();
        double justOutsideDispenser = 0.5625d + (type.getWidth() / 2.0d);
        double spawnX = center.x() + (direction.getStepX() * justOutsideDispenser);
        double spawnY = center.y() + (direction.getStepY() * 1.125f);
        double spawnZ = center.z() + (direction.getStepZ() * justOutsideDispenser);
        BlockPos frontPos = source.pos().relative(direction);
        if (level.getFluidState(frontPos).is((TagKey) FluidTags.WATER)) {
            yOffset = 1.0d;
        } else if (level.getBlockState(frontPos).isAir() && level.getFluidState(frontPos.below()).is((TagKey) FluidTags.WATER)) {
            yOffset = 0.0d;
        } else {
            return DispenseBehavior.DispenseResult.failure();
        }
        Object create = type.create(level, EntitySpawnReason.DISPENSER);
        if (create instanceof AbstractBoat) {
            AbstractBoat boat = (AbstractBoat) create;
            boat.setInitialPos(spawnX, spawnY + yOffset, spawnZ);
            EntityType.createDefaultStackConfig(level, dispensed, null).apply(boat);
            boat.setYRot(direction.toYRot());
            level.addFreshEntity(boat);
            dispensed.shrink(1);
            return DispenseBehavior.DispenseResult.success(dispensed);
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<PlaceBoatDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
