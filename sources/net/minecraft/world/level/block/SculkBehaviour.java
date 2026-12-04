package net.minecraft.world.level.block;

import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SculkBehaviour.class */
public interface SculkBehaviour {
    public static final SculkBehaviour DEFAULT = new SculkBehaviour() { // from class: net.minecraft.world.level.block.SculkBehaviour.1
        @Override // net.minecraft.world.level.block.SculkBehaviour
        public boolean attemptSpreadVein(final LevelAccessor level, final BlockPos pos, final BlockState state, final Collection<Direction> facings, final boolean postProcess) {
            if (facings == null) {
                return ((SculkVeinBlock) Blocks.SCULK_VEIN).getSameSpaceSpreader().spreadAll(level.getBlockState(pos), level, pos, postProcess) > 0;
            } else if (!facings.isEmpty()) {
                if (state.isAir() || state.getFluidState().isSourceOfType(Fluids.WATER)) {
                    return SculkVeinBlock.regrow(level, pos, state, facings);
                }
                return false;
            } else {
                return super.attemptSpreadVein(level, pos, state, facings, postProcess);
            }
        }

        @Override // net.minecraft.world.level.block.SculkBehaviour
        public int attemptUseCharge(final SculkSpreader.ChargeCursor cursor, final LevelAccessor level, final BlockPos originPos, final RandomSource random, final SculkSpreader spreader, final boolean spreadVeins) {
            if (cursor.getDecayDelay() > 0) {
                return cursor.getCharge();
            }
            return 0;
        }

        @Override // net.minecraft.world.level.block.SculkBehaviour
        public int updateDecayDelay(final int age) {
            return Math.max(age - 1, 0);
        }
    };

    int attemptUseCharge(SculkSpreader.ChargeCursor cursor, LevelAccessor level, BlockPos originPos, RandomSource random, SculkSpreader spreader, boolean spreadVeins);

    default byte getSculkSpreadDelay() {
        return (byte) 1;
    }

    default void onDischarged(final LevelAccessor level, final BlockState state, final BlockPos pos, final RandomSource random) {
    }

    default boolean depositCharge(final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        return false;
    }

    default boolean attemptSpreadVein(final LevelAccessor level, final BlockPos pos, final BlockState state, final Collection<Direction> facings, final boolean postProcess) {
        return ((MultifaceSpreadeableBlock) Blocks.SCULK_VEIN).getSpreader().spreadAll(state, level, pos, postProcess) > 0;
    }

    default boolean canChangeBlockStateOnSpread() {
        return true;
    }

    default int updateDecayDelay(final int age) {
        return 1;
    }
}
