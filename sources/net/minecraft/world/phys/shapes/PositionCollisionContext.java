package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/world/phys/shapes/PositionCollisionContext.class */
public class PositionCollisionContext implements CollisionContext {
    private final double y;

    public PositionCollisionContext(final double y) {
        this.y = y;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isDescending() {
        return false;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isAbove(final VoxelShape shape, final BlockPos pos, final boolean defaultValue) {
        return this.y > (((double) pos.getY()) + shape.max(Direction.Axis.Y)) - 9.999999747378752E-6d;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean isHoldingItem(final Item item) {
        return false;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean alwaysCollideWithFluid() {
        return false;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public boolean canStandOnFluid(final FluidState fluidStateAbove, final FluidState fluid) {
        return false;
    }

    @Override // net.minecraft.world.phys.shapes.CollisionContext
    public VoxelShape getCollisionShape(final BlockState state, final CollisionGetter collisionGetter, final BlockPos pos) {
        return state.getCollisionShape(collisionGetter, pos, this);
    }
}
