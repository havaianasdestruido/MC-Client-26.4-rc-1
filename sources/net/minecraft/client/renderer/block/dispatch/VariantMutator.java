package net.minecraft.client.renderer.block.dispatch;

import com.mojang.math.Quadrant;
import java.util.function.UnaryOperator;
import net.minecraft.resources.Identifier;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/VariantMutator.class */
public interface VariantMutator extends UnaryOperator<Variant> {
    public static final VariantProperty<Quadrant> X_ROT = (v0, v1) -> {
        return v0.withXRot(v1);
    };
    public static final VariantProperty<Quadrant> Y_ROT = (v0, v1) -> {
        return v0.withYRot(v1);
    };
    public static final VariantProperty<Quadrant> Z_ROT = (v0, v1) -> {
        return v0.withZRot(v1);
    };
    public static final VariantProperty<Identifier> MODEL = (v0, v1) -> {
        return v0.withModel(v1);
    };
    public static final VariantProperty<Boolean> UV_LOCK = (v0, v1) -> {
        return v0.withUvLock(v1);
    };

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/block/dispatch/VariantMutator$VariantProperty.class */
    public interface VariantProperty<T> {
        Variant apply(Variant input, T value);

        default VariantMutator withValue(final T value) {
            return variant -> {
                return apply(variant, value);
            };
        }
    }

    default VariantMutator then(final VariantMutator other) {
        return variant -> {
            return (Variant) other.apply((Variant) apply(variant));
        };
    }
}
