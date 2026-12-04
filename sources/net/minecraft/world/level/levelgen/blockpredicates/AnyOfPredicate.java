package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/AnyOfPredicate.class */
public class AnyOfPredicate extends CombiningPredicate {
    public static final MapCodec<AnyOfPredicate> CODEC = codec(AnyOfPredicate::new);

    public AnyOfPredicate(final List<BlockPredicate> predicates) {
        super(predicates);
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor level, final BlockPos origin) {
        for (BlockPredicate predicate : this.predicates) {
            if (predicate.test(level, origin)) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.ANY_OF;
    }
}
