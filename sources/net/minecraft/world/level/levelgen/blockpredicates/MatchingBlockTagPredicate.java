package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/MatchingBlockTagPredicate.class */
public class MatchingBlockTagPredicate extends StateTestingPredicate {
    public static final MapCodec<MatchingBlockTagPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return stateTestingCodec(i).and(TagKey.codec(Registries.BLOCK).fieldOf("tag").forGetter(c -> {
            return c.tag;
        })).apply(i, MatchingBlockTagPredicate::new);
    });
    private final TagKey<Block> tag;

    /* JADX INFO: Access modifiers changed from: protected */
    public MatchingBlockTagPredicate(final Vec3i offset, final TagKey<Block> tag) {
        super(offset);
        this.tag = tag;
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate
    protected boolean test(final BlockState state) {
        return state.is((TagKey) this.tag);
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BLOCK_TAG;
    }
}
