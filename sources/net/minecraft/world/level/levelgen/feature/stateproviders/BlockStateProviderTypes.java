package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProviderTypes.class */
public interface BlockStateProviderTypes {
    static void bootstrap(final WritableRegistry<MapCodec<? extends BlockStateProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<CopyPropertiesProvider>>) registry, "copy_properties", CopyPropertiesProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<DualNoiseProvider>>) registry, "dual_noise", DualNoiseProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NoiseProvider>>) registry, "noise", NoiseProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NoiseThresholdProvider>>) registry, "noise_threshold", NoiseThresholdProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomBlockProvider>>) registry, "random_block", RandomBlockProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RandomizedIntStateProvider>>) registry, "randomized_int", RandomizedIntStateProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RotatedBlockProvider>>) registry, "rotated", RotatedBlockProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RuleBasedStateProvider>>) registry, "rule_based", RuleBasedStateProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SimpleStateProvider>>) registry, "simple", SimpleStateProvider.CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WeightedStateProvider>>) registry, "weighted", WeightedStateProvider.CODEC);
    }
}
