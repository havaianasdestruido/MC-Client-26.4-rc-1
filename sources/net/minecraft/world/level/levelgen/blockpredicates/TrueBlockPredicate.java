package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/TrueBlockPredicate.class */
public class TrueBlockPredicate implements BlockPredicate {
    public static final TrueBlockPredicate INSTANCE = new TrueBlockPredicate();
    public static final MapCodec<TrueBlockPredicate> CODEC = MapCodec.unit(() -> {
        return INSTANCE;
    });

    private TrueBlockPredicate() {
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor level, final BlockPos origin) {
        return true;
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.TRUE;
    }
}
