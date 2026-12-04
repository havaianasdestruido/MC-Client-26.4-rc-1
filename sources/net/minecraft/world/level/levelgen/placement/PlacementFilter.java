package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/placement/PlacementFilter.class */
public interface PlacementFilter extends PlacementModifier {
    boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos origin);

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    MapCodec<? extends PlacementFilter> codec();

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    default void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
        if (shouldPlace(context, random, origin)) {
            output.accept(origin);
        }
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    default InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
        return inputDomain;
    }
}
