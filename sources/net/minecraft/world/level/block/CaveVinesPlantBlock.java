package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CaveVinesPlantBlock.class */
public class CaveVinesPlantBlock extends GrowingPlantBodyBlock implements CaveVines {
    public CaveVinesPlantBlock(final BlockBehaviour.Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
        registerDefaultState(this.stateDefinition.any().setValue(BERRIES, false));
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBlock
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) Blocks.CAVE_VINES;
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBodyBlock
    protected BlockState updateHeadAfterConvertedFromBody(final BlockState bodyState, final BlockState headState) {
        return headState.setValue(BERRIES, (Boolean) bodyState.getValue(BERRIES));
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBodyBlock, net.minecraft.world.level.block.state.BlockBehaviour
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(Items.GLOW_BERRIES);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return CaveVines.use(player, state, level, pos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BERRIES);
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBodyBlock, net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return !((Boolean) state.getValue(BERRIES)).booleanValue();
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBodyBlock, net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.GrowingPlantBodyBlock, net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        level.setBlock(pos, state.setValue(BERRIES, true), 2);
    }
}
