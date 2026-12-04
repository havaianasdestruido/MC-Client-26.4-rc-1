package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/CombiningPredicate.class */
public abstract class CombiningPredicate implements BlockPredicate {
    protected final List<BlockPredicate> predicates;

    /* JADX INFO: Access modifiers changed from: protected */
    public CombiningPredicate(final List<BlockPredicate> predicates) {
        this.predicates = predicates;
    }

    public static <T extends CombiningPredicate> MapCodec<T> codec(final Function<List<BlockPredicate>, T> constructor) {
        return RecordCodecBuilder.mapCodec(i -> {
            return i.group(BlockPredicate.CODEC.listOf().fieldOf("predicates").forGetter(p -> {
                return p.predicates;
            })).apply(i, constructor);
        });
    }
}
