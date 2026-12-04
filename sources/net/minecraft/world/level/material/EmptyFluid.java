package net.minecraft.world.level.material;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/material/EmptyFluid.class */
public class EmptyFluid extends Fluid {
    /* JADX INFO: Access modifiers changed from: protected */
    public EmptyFluid(final Fluid.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
        return true;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public Vec3 getFlow(final BlockGetter level, final BlockPos pos, final FluidState fluidState) {
        return Vec3.ZERO;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public int getTickDelay(final LevelReader level) {
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.material.Fluid
    public boolean isEmpty() {
        return true;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public float getHeight(final FluidState fluidState, final BlockGetter level, final BlockPos pos) {
        return 0.0f;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public float getOwnHeight(final FluidState fluidState) {
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.material.Fluid
    public BlockState createLegacyBlock(final FluidState fluidState) {
        return Blocks.AIR.defaultBlockState();
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean isSource(final FluidState fluidState) {
        return false;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public boolean isFalling(final FluidState fluidState) {
        return false;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public int getAmount(final FluidState fluidState) {
        return 0;
    }

    @Override // net.minecraft.world.level.material.Fluid
    public VoxelShape getShape(final FluidState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.empty();
    }
}
