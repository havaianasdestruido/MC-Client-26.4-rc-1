package net.minecraft.world.level.block.sounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/sounds/AmbientIceBlockSoundsPlayer.class */
public class AmbientIceBlockSoundsPlayer {
    private static final int IDLE_SOUND_CHANCE = 10000;
    private static final int SURROUNDING_BLOCKS_DISTANCE_HORIZONTAL_CHECK = 8;

    public static void playAmbientIceSounds(final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(10000) == 0 && shouldPlayAmbientIceSound(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ICE_BLOCK_AMBIENT, SoundSource.AMBIENT, 1.0f, 1.0f, false);
        }
    }

    private static boolean shouldPlayAmbientIceSound(final Level level, final BlockPos pos) {
        if (!level.getBlockState(pos.below()).is((BlockState) Blocks.WATER) || !level.getBlockState(pos.above()).isAir()) {
            return false;
        }
        return level.findBlocksIn(BlockPos.horizontalRays(pos, 8)).filterState(state -> {
            return state.is((TagKey) BlockTags.TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS);
        }).allMatched();
    }
}
