package net.minecraft.world.level.storage.loot.providers.number.ints;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/ints/ContextIntProviderTypes.class */
public class ContextIntProviderTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends ContextIntProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<Absolute>>) registry, "abs", Absolute.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Average>>) registry, "avg", Average.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BinomialDistributionGenerator>>) registry, "binomial", BinomialDistributionGenerator.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConditionalValue>>) registry, "conditional", ConditionalValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConstantValue>>) registry, "constant", ConstantValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Difference>>) registry, "sub", Difference.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnvironmentAttributeValue>>) registry, "environment_attribute", EnvironmentAttributeValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FromFloat>>) registry, "from_float", FromFloat.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Maximum>>) registry, "max", Maximum.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Minimum>>) registry, "min", Minimum.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FloorModulus>>) registry, "floor_mod", FloorModulus.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FloorQuotient>>) registry, "floor_div", FloorQuotient.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Modulus>>) registry, "mod", Modulus.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Quotient>>) registry, "div", Quotient.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Negate>>) registry, "negate", Negate.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NumberDispatcher>>) registry, "number_dispatcher", NumberDispatcher.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Power>>) registry, "pow", Power.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Product>>) registry, "mul", Product.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ScoreboardValue>>) registry, "score", ScoreboardValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<StorageValue>>) registry, "storage", StorageValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Sum>>) registry, "add", Sum.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UniformGenerator>>) registry, "uniform", UniformGenerator.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WeightedListValue>>) registry, "weighted_list", WeightedListValue.MAP_CODEC);
    }
}
