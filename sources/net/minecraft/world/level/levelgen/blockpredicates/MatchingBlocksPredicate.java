package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/MatchingBlocksPredicate.class */
public class MatchingBlocksPredicate extends StateTestingPredicate {
    public static final MapCodec<MatchingBlocksPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return stateTestingCodec(i).and(RegistryCodecs.holderSet(Registries.BLOCK).fieldOf(StructureTemplate.BLOCKS_TAG).forGetter(c -> {
            return c.blocks;
        })).apply(i, MatchingBlocksPredicate::new);
    });
    private final HolderSet<Block> blocks;

    public MatchingBlocksPredicate(final Vec3i offset, final HolderSet<Block> blocks) {
        super(offset);
        this.blocks = blocks;
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate
    protected boolean test(final BlockState state) {
        return state.is((HolderSet) this.blocks);
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BLOCKS;
    }
}
