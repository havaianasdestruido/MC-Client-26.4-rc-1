package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/placement/InSquarePlacement.class */
public class InSquarePlacement implements PlacementModifier {
    private static final InSquarePlacement INSTANCE = new InSquarePlacement();
    public static final MapCodec<InSquarePlacement> CODEC = MapCodec.unit(() -> {
        return INSTANCE;
    });

    public static InSquarePlacement spread() {
        return INSTANCE;
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    public void modify(final PlacementContext context, final RandomSource random, final BlockPos origin, final Consumer<BlockPos> output) {
        int x = random.nextInt(16) + origin.getX();
        int z = random.nextInt(16) + origin.getZ();
        output.accept(new BlockPos(x, origin.getY(), z));
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    public InclusiveRange<Integer> modifyXzDomain(final InclusiveRange<Integer> inputDomain) {
        return new InclusiveRange<>(inputDomain.minInclusive(), Integer.valueOf((inputDomain.maxInclusive().intValue() + 16) - 1));
    }

    @Override // net.minecraft.world.level.levelgen.placement.PlacementModifier
    public MapCodec<InSquarePlacement> codec() {
        return CODEC;
    }
}
