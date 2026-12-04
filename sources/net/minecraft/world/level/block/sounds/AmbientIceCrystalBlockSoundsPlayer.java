package net.minecraft.world.level.block.sounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/* loaded from: client (1).jar:net/minecraft/world/level/block/sounds/AmbientIceCrystalBlockSoundsPlayer.class */
public class AmbientIceCrystalBlockSoundsPlayer {
    private static final int IDLE_SOUND_CHANCE = 250;

    public static void playAmbientIceCrystalSounds(final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(250) == 0 && shouldPlayAmbientIceCrystalSound(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ICE_CRYSTAL_AMBIENT, SoundSource.AMBIENT, 1.0f, 1.0f, false);
        }
    }

    private static boolean shouldPlayAmbientIceCrystalSound(final Level level, final BlockPos pos) {
        return level.getBlockState(pos.below()).is((TagKey) BlockTags.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS);
    }
}
