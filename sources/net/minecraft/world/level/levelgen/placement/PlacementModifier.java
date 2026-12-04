package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/placement/PlacementModifier.class */
public interface PlacementModifier {
    public static final Codec<PlacementModifier> CODEC = BuiltInRegistries.PLACEMENT_MODIFIER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, Function.identity());

    void modify(PlacementContext context, RandomSource random, BlockPos origin, Consumer<BlockPos> output);

    InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain);

    MapCodec<? extends PlacementModifier> codec();
}
