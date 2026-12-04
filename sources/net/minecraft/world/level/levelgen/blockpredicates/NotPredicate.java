package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/NotPredicate.class */
public class NotPredicate implements BlockPredicate {
    public static final MapCodec<NotPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockPredicate.CODEC.fieldOf("predicate").forGetter(p -> {
            return p.predicate;
        })).apply(i, NotPredicate::new);
    });
    private final BlockPredicate predicate;

    public NotPredicate(final BlockPredicate predicate) {
        this.predicate = predicate;
    }

    @Override // java.util.function.BiPredicate
    public boolean test(final LevelAccessor level, final BlockPos origin) {
        return !this.predicate.test(level, origin);
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.NOT;
    }
}
