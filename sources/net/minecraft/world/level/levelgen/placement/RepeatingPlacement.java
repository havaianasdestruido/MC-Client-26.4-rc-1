package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/placement/RepeatingPlacement.class */
public interface RepeatingPlacement extends PlacementModifier {
    int count(RandomSource random, BlockPos origin);

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    MapCodec<? extends RepeatingPlacement> codec();

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    default void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
        int count = count(random, origin);
        for (int i = 0; i < count; i++) {
            output.accept(origin);
        }
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    default InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
        return inputDomain;
    }
}
