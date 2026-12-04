package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Continuation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableBoolean;

/* loaded from: client (1).jar:net/minecraft/world/level/block/NetherrackBlock.class */
public class NetherrackBlock extends Block implements BonemealableBlock {
    public NetherrackBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
        if (!level.getBlockState(pos.above()).propagatesSkylightDown()) {
            return false;
        }
        return level.findBlocksIn(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).filterState(blockState -> {
            return blockState.is((TagKey) BlockTags.NYLIUM);
        }).anyMatched();
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        return true;
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
        MutableBoolean foundRed = new MutableBoolean();
        MutableBoolean foundBlue = new MutableBoolean();
        level.findBlocksIn(pos.offset(-1, -1, -1), pos.offset(1, 1, 1)).filterState(blockState -> {
            return blockState.is((TagKey) BlockTags.NYLIUM);
        }).forEachUntil(blockPos, blockState2 -> {
            if (blockState2.is((BlockState) Blocks.WARPED_NYLIUM)) {
                foundBlue.setTrue();
            } else if (blockState2.is((BlockState) Blocks.CRIMSON_NYLIUM)) {
                foundRed.setTrue();
            }
            return Continuation.abortIf(foundBlue.isTrue() && foundRed.isTrue());
        });
        if (foundBlue.isTrue() && foundRed.isTrue()) {
            level.setBlockAndUpdate(pos, random.nextBoolean() ? Blocks.WARPED_NYLIUM.defaultBlockState() : Blocks.CRIMSON_NYLIUM.defaultBlockState());
        } else if (foundBlue.isTrue()) {
            level.setBlockAndUpdate(pos, Blocks.WARPED_NYLIUM.defaultBlockState());
        } else if (foundRed.isTrue()) {
            level.setBlockAndUpdate(pos, Blocks.CRIMSON_NYLIUM.defaultBlockState());
        }
    }

    @Override // net.minecraft.world.level.block.BonemealableBlock
    public BonemealableBlock.Type getType() {
        return BonemealableBlock.Type.NEIGHBOR_SPREADER;
    }
}
