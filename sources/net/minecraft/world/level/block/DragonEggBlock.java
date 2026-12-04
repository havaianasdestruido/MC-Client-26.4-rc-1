package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/DragonEggBlock.class */
public class DragonEggBlock extends FallingBlock {
    public static final int HORIZONTAL_TELEPORT_RADIUS = 16;
    public static final int VERTICAL_TELEPORT_RADIUS = 8;
    private static final VoxelShape SHAPE = Block.column(14.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 16.0d);

    public DragonEggBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        teleport(state, level, pos);
        return InteractionResult.SUCCESS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        teleport(state, level, pos);
    }

    private void teleport(final BlockState state, final Level level, final BlockPos pos) {
        if (!level.isClientSide()) {
            WorldBorder worldBorder = level.getWorldBorder();
            RandomSource random = level.getRandom();
            for (int i = 0; i < 1000; i++) {
                BlockPos testPos = pos.offset(random.nextInt(16) - random.nextInt(16), random.nextInt(8) - random.nextInt(8), random.nextInt(16) - random.nextInt(16));
                if (level.getBlockState(testPos).isAir() && !level.getBlockState(testPos.below()).isAir() && worldBorder.isWithinBounds(testPos) && level.isInsideBuildHeight(testPos)) {
                    int packedDiff = BlockUtil.packDifferenceInPosition(pos, testPos, 16, 8, 16);
                    level.levelEvent(LevelEvent.PARTICLES_DRAGON_EGG_TELEPORT, pos, packedDiff);
                    level.setBlock(testPos, state, 2);
                    level.removeBlock(pos, false);
                    return;
                }
            }
        }
    }

    @Override // net.minecraft.world.level.block.FallingBlock
    protected int getDelayAfterPlace() {
        return 5;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }

    @Override // net.minecraft.world.level.block.FallingBlock
    public int getDustColor(final BlockState blockState, final BlockGetter level, final BlockPos pos) {
        return -16777216;
    }
}
