package net.minecraft.world.level.block;

import java.lang.Enum;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Continuation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableInt;

/* loaded from: client (1).jar:net/minecraft/world/level/block/ChangeOverTimeBlock.class */
public interface ChangeOverTimeBlock<T extends Enum<T>> {
    public static final int SCAN_DISTANCE = 4;

    Optional<BlockState> getNext(BlockState state);

    float getChanceModifier();

    T getAge();

    default void changeOverTime(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextFloat() < 0.05688889f) {
            getNextState(state, level, pos, random).ifPresent(weatheredState -> {
                level.setBlockAndUpdate(pos, weatheredState);
            });
        }
    }

    default Optional<BlockState> getNextState(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int ownAge = getAge().ordinal();
        MutableInt sameAgeCount = new MutableInt(0);
        MutableInt olderCount = new MutableInt(0);
        boolean aborted = level.findBlocksInManhattan(pos, 4).filterPos(blockPos -> {
            return !blockPos.equals(pos);
        }).filterState(this::isSameAgeingType).forEachUntil(blockPos2, blockState -> {
            Block patt0$temp = level.getBlockState(blockPos2).getBlock();
            if (patt0$temp instanceof ChangeOverTimeBlock) {
                ChangeOverTimeBlock<?> neighborBlock = (ChangeOverTimeBlock) patt0$temp;
                int foundAge = neighborBlock.getAge().ordinal();
                if (foundAge < ownAge) {
                    return Continuation.ABORT;
                }
                if (foundAge > ownAge) {
                    olderCount.increment();
                } else {
                    sameAgeCount.increment();
                }
            }
            return Continuation.CONTINUE;
        });
        if (aborted) {
            return Optional.empty();
        }
        float chance = (olderCount.intValue() + 1) / ((olderCount.intValue() + sameAgeCount.intValue()) + 1);
        float actualChance = chance * chance * getChanceModifier();
        if (random.nextFloat() < actualChance) {
            return getNext(state);
        }
        return Optional.empty();
    }

    private default boolean isSameAgeingType(final BlockState state) {
        Block block = state.getBlock();
        if (block instanceof ChangeOverTimeBlock) {
            ChangeOverTimeBlock<?> neighborBlock = (ChangeOverTimeBlock) block;
            if (getAge().getClass() == neighborBlock.getAge().getClass()) {
                return true;
            }
        }
        return false;
    }
}
