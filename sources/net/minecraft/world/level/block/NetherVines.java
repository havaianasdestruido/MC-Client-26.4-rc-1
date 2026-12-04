package net.minecraft.world.level.block;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/block/NetherVines.class */
public class NetherVines {
    private static final double BONEMEAL_GROW_PROBABILITY_DECREASE_RATE = 0.826d;
    public static final double GROW_PER_TICK_PROBABILITY = 0.1d;

    public static boolean isValidGrowthState(final BlockState state) {
        return state.isAir();
    }

    public static int getBlocksToGrowWhenBonemealed(final RandomSource random) {
        double growProbabilty = 1.0d;
        int count = 0;
        while (random.nextDouble() < growProbabilty) {
            growProbabilty *= BONEMEAL_GROW_PROBABILITY_DECREASE_RATE;
            count++;
        }
        return count;
    }
}
