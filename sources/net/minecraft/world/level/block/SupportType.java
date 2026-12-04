package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SupportType.class */
public enum SupportType {
    FULL { // from class: net.minecraft.world.level.block.SupportType.1
        @Override // net.minecraft.world.level.block.SupportType
        public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
            return Block.isFaceFull(state.getBlockSupportShape(level, pos), direction);
        }
    },
    CENTER { // from class: net.minecraft.world.level.block.SupportType.2
        private final VoxelShape CENTER_SUPPORT_SHAPE = Block.column(2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 10.0d);

        @Override // net.minecraft.world.level.block.SupportType
        public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
            return !Shapes.joinIsNotEmpty(state.getBlockSupportShape(level, pos).getFaceShape(direction), this.CENTER_SUPPORT_SHAPE, BooleanOp.ONLY_SECOND);
        }
    },
    RIGID { // from class: net.minecraft.world.level.block.SupportType.3
        private final VoxelShape RIGID_SUPPORT_SHAPE = Shapes.join(Shapes.block(), Block.column(12.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d), BooleanOp.ONLY_FIRST);

        @Override // net.minecraft.world.level.block.SupportType
        public boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
            return !Shapes.joinIsNotEmpty(state.getBlockSupportShape(level, pos).getFaceShape(direction), this.RIGID_SUPPORT_SHAPE, BooleanOp.ONLY_SECOND);
        }
    };

    public abstract boolean isSupporting(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction);
}
