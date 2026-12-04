package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;

@Deprecated
/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/blockpredicates/SolidPredicate.class */
public class SolidPredicate extends StateTestingPredicate {
    public static final MapCodec<SolidPredicate> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return stateTestingCodec(i).apply(i, SolidPredicate::new);
    });

    public SolidPredicate(final Vec3i offset) {
        super(offset);
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.StateTestingPredicate
    protected boolean test(final BlockState state) {
        return state.isSolid();
    }

    @Override // net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate
    public BlockPredicateType<?> type() {
        return BlockPredicateType.SOLID;
    }
}
