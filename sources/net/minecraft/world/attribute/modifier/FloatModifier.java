package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.LerpFunction;

/* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/FloatModifier.class */
public interface FloatModifier<Argument> extends AttributeModifier<Float, Argument> {
    public static final FloatModifier<FloatWithAlpha> ALPHA_BLEND = new FloatModifier<FloatWithAlpha>() { // from class: net.minecraft.world.attribute.modifier.FloatModifier.1
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public Float apply(final Float subject, final FloatWithAlpha argument) {
            return Float.valueOf(Mth.lerp(argument.alpha(), subject.floatValue(), argument.value()));
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public Codec<FloatWithAlpha> argumentCodec(final EnvironmentAttribute<Float> type) {
            return FloatWithAlpha.CODEC;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        public LerpFunction<FloatWithAlpha> argumentKeyframeLerp(final EnvironmentAttribute<Float> type) {
            return alpha, from, to -> {
                return new FloatWithAlpha(Mth.lerp(alpha, from.value(), to.value()), Mth.lerp(alpha, from.alpha(), to.alpha()));
            };
        }
    };
    public static final FloatModifier<Float> ADD = (v0, v1) -> {
        return Float.sum(v0, v1);
    };
    public static final FloatModifier<Float> SUBTRACT = a, b -> {
        return Float.valueOf(a.floatValue() - b.floatValue());
    };
    public static final FloatModifier<Float> MULTIPLY = a, b -> {
        return Float.valueOf(a.floatValue() * b.floatValue());
    };
    public static final FloatModifier<Float> MINIMUM = (v0, v1) -> {
        return Math.min(v0, v1);
    };
    public static final FloatModifier<Float> MAXIMUM = (v0, v1) -> {
        return Math.max(v0, v1);
    };

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/FloatModifier$Simple.class */
    public interface Simple extends FloatModifier<Float> {
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default Codec<Float> argumentCodec(final EnvironmentAttribute<Float> type) {
            return Codec.FLOAT;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default LerpFunction<Float> argumentKeyframeLerp(final EnvironmentAttribute<Float> type) {
            return LerpFunction.ofFloat();
        }
    }
}
