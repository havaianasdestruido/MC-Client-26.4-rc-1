package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;

/* loaded from: client (1).jar:net/minecraft/util/valueproviders/FloatProviders.class */
public class FloatProviders {
    private static final Codec<Either<Float, FloatProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(Codec.FLOAT, BuiltInRegistries.FLOAT_PROVIDER_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, t -> {
        return t;
    }));
    public static final Codec<FloatProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(either -> {
        return (FloatProvider) either.map((v0) -> {
            return ConstantFloat.of(v0);
        }, f -> {
            return f;
        });
    }, f -> {
        if (f instanceof ConstantFloat) {
            ConstantFloat constantFloat = (ConstantFloat) f;
            return Either.left(Float.valueOf(constantFloat.value()));
        }
        return Either.right(f);
    });

    public static Codec<FloatProvider> codec(final float minValue, final float maxValue) {
        return CODEC.validate(value -> {
            if (value.min() < minValue) {
                return DataResult.error(() -> {
                    return "Value provider too low: " + minValue + " [" + value.min() + "-" + value.max() + "]";
                });
            }
            if (value.max() > maxValue) {
                return DataResult.error(() -> {
                    return "Value provider too high: " + maxValue + " [" + value.min() + "-" + value.max() + "]";
                });
            }
            return DataResult.success(value);
        });
    }

    public static Codec<FloatProvider> codec(final float minValue) {
        return CODEC.validate(value -> {
            if (value.min() < minValue) {
                return DataResult.error(() -> {
                    return "Value provider too low: " + minValue + " [" + value.min() + "-" + value.max() + "]";
                });
            }
            return DataResult.success(value);
        });
    }

    public static void bootstrap(final WritableRegistry<MapCodec<? extends FloatProvider>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<ConstantFloat>>) registry, "constant", ConstantFloat.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<UniformFloat>>) registry, "uniform", UniformFloat.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ClampedNormalFloat>>) registry, "clamped_normal", ClampedNormalFloat.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<TrapezoidFloat>>) registry, "trapezoid", TrapezoidFloat.MAP_CODEC);
    }
}
