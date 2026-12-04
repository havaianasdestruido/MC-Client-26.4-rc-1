package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CrackingIceBlock.class */
public abstract class CrackingIceBlock extends IceBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final int MAX_AGE = 3;

    protected abstract int getTickDelay(final RandomSource random);

    public CrackingIceBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void propagateMelting(final ServerLevel level, final BlockPos pos, final RandomSource random) {
        Direction[] values;
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            neighborPos.setWithOffset(pos, direction);
            BlockState neighbour = level.getBlockState(neighborPos);
            if (neighbour.is((BlockState) this) && !slightlyMelt(neighbour, level, neighborPos)) {
                level.scheduleTick(neighborPos, this, getTickDelay(random));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean slightlyMelt(final BlockState state, final Level level, final BlockPos pos) {
        int age = ((Integer) state.getValue(AGE)).intValue();
        if (age < 3) {
            level.setBlock(pos, state.setValue(AGE, Integer.valueOf(age + 1)), 2);
            SoundEvent crackingSound = getCrackingIceSound();
            if (crackingSound != null) {
                level.playSound((Entity) null, pos, crackingSound, SoundSource.BLOCKS);
            }
            playCrackingIceParticle(state, level, pos);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            return false;
        }
        melt(state, level, pos);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    protected void playCrackingIceParticle(final BlockState state, final Level level, final BlockPos pos) {
    }

    protected SoundEvent getCrackingIceSound() {
        return null;
    }
}
