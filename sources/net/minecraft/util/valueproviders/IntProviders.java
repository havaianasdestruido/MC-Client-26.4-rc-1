package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;

/* loaded from: client (1).jar:net/minecraft/util/valueproviders/IntProviders.class */
public class IntProviders {
    private static final Codec<Either<Integer, IntProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(Codec.INT, BuiltInRegistries.INT_PROVIDER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, t -> {
        return t;
    }));
    public static final Codec<IntProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(either -> {
        return (IntProvider) either.map((v0) -> {
            return ConstantInt.of(v0);
        }, f -> {
            return f;
        });
    }, f -> {
        if (f instanceof ConstantInt) {
            ConstantInt constantInt = (ConstantInt) f;
            return Either.left(Integer.valueOf(constantInt.value()));
        }
        return Either.right(f);
    });
    public static final Codec<IntProvider> NON_NEGATIVE_CODEC = codec(0, Integer.MAX_VALUE);
    public static final Codec<IntProvider> POSITIVE_CODEC = codec(1, Integer.MAX_VALUE);

    public static Codec<IntProvider> codec(final int minValue, final int maxValue) {
        return validateCodec(minValue, maxValue, CODEC);
    }

    public static <T extends IntProvider> Codec<T> validateCodec(final int minValue, final int maxValue, final Codec<T> codec) {
        return codec.validate(value -> {
            return validate(minValue, maxValue, value);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static <T extends IntProvider> DataResult<T> validate(final int minValue, final int maxValue, final T value) {
        if (value.minInclusive() < minValue) {
            return DataResult.error(() -> {
                return "Value provider too low: " + minValue + " [" + value.minInclusive() + "-" + value.maxInclusive() + "]";
            });
        }
        if (value.maxInclusive() > maxValue) {
            return DataResult.error(() -> {
                return "Value provider too high: " + maxValue + " [" + value.minInclusive() + "-" + value.maxInclusive() + "]";
            });
        }
        return DataResult.success(value);
    }

    public static void bootstrap(final WritableRegistry<MapCodec<? extends IntProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<ConstantInt>>) registry, "constant", ConstantInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UniformInt>>) registry, "uniform", UniformInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<BiasedToBottomInt>>) registry, "biased_to_bottom", BiasedToBottomInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<VeryBiasedToBottomInt>>) registry, "very_biased_to_bottom", VeryBiasedToBottomInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ClampedInt>>) registry, "clamped", ClampedInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<WeightedListInt>>) registry, "weighted_list", WeightedListInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ClampedNormalInt>>) registry, "clamped_normal", ClampedNormalInt.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TrapezoidInt>>) registry, "trapezoid", TrapezoidInt.MAP_CODEC);
    }
}
