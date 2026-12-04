package net.minecraft.core.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/core/dispenser/PlaceMinecartDispenseBehavior.class */
public class PlaceMinecartDispenseBehavior implements DispenseBehavior {
    public static final PlaceMinecartDispenseBehavior INSTANCE = new PlaceMinecartDispenseBehavior();
    public static final MapCodec<PlaceMinecartDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private PlaceMinecartDispenseBehavior() {
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
        double yOffset;
        Direction direction = (Direction) source.state().getValue(DispenserBlock.FACING);
        ServerLevel level = source.level();
        Vec3 center = source.center();
        double spawnX = center.x() + (direction.getStepX() * 1.125d);
        double spawnY = Math.floor(center.y()) + direction.getStepY();
        double spawnZ = center.z() + (direction.getStepZ() * 1.125d);
        BlockPos front = source.pos().relative(direction);
        BlockState blockFront = level.getBlockState(front);
        if (blockFront.is((TagKey) BlockTags.RAILS)) {
            if (getRailShape(blockFront).isSlope()) {
                yOffset = 0.6d;
            } else {
                yOffset = 0.1d;
            }
        } else if (blockFront.isAir()) {
            BlockState blockBelow = level.getBlockState(front.below());
            if (blockBelow.is((TagKey) BlockTags.RAILS)) {
                if (direction == Direction.DOWN || !getRailShape(blockBelow).isSlope()) {
                    yOffset = -0.9d;
                } else {
                    yOffset = -0.4d;
                }
            } else {
                return DispenseBehavior.DispenseResult.failure();
            }
        } else {
            return DispenseBehavior.DispenseResult.failure();
        }
        Vec3 spawnPos = new Vec3(spawnX, spawnY + yOffset, spawnZ);
        AbstractMinecart minecart = AbstractMinecart.createMinecart(level, spawnPos.x, spawnPos.y, spawnPos.z, EntitySpawnReason.DISPENSER, dispensed, null);
        if (minecart != null) {
            level.addFreshEntity(minecart);
            dispensed.shrink(1);
            return DispenseBehavior.DispenseResult.success(dispensed);
        }
        return DispenseBehavior.DispenseResult.failure();
    }

    private static RailShape getRailShape(final BlockState blockFront) {
        Block block = blockFront.getBlock();
        if (block instanceof BaseRailBlock) {
            BaseRailBlock railBlock = (BaseRailBlock) block;
            return (RailShape) blockFront.getValue(railBlock.getShapeProperty());
        }
        return RailShape.NORTH_SOUTH;
    }

    @Override // net.minecraft.core.dispenser.DispenseBehavior
    public MapCodec<PlaceMinecartDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
