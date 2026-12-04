package net.minecraft.world.level.storage.loot.providers.number.floats;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/floats/ContextFloatProviderTypes.class */
public class ContextFloatProviderTypes {
    public static void bootstrap(final WritableRegistry<MapCodec<? extends ContextFloatProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<Absolute>>) registry, "abs", Absolute.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Average>>) registry, "avg", Average.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Ceiling>>) registry, "ceil", Ceiling.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConditionalValue>>) registry, "conditional", ConditionalValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ConstantValue>>) registry, "constant", ConstantValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Cosine>>) registry, "cos", Cosine.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Difference>>) registry, "sub", Difference.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnchantmentLevelProvider>>) registry, "enchantment_level", EnchantmentLevelProvider.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EnvironmentAttributeValue>>) registry, "environment_attribute", EnvironmentAttributeValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Floor>>) registry, "floor", Floor.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FromInt>>) registry, "from_int", FromInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Length>>) registry, "length", Length.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Maximum>>) registry, "max", Maximum.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Minimum>>) registry, "min", Minimum.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Modulus>>) registry, "mod", Modulus.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Negate>>) registry, "negate", Negate.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<NumberDispatcher>>) registry, "number_dispatcher", NumberDispatcher.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Power>>) registry, "pow", Power.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Product>>) registry, "mul", Product.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Quotient>>) registry, "div", Quotient.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Round>>) registry, "round", Round.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Sine>>) registry, "sin", Sine.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<SquareRoot>>) registry, "sqrt", SquareRoot.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<StorageValue>>) registry, "storage", StorageValue.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Sum>>) registry, "add", Sum.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<Truncate>>) registry, "truncate", Truncate.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UniformGenerator>>) registry, "uniform", UniformGenerator.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WeightedListValue>>) registry, "weighted_list", WeightedListValue.MAP_CODEC);
    }
}
