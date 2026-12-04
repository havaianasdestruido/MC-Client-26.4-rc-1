package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.LerpFunction;

/* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/IntegerModifier.class */
public interface IntegerModifier<Argument> extends AttributeModifier<Integer, Argument> {
    public static final IntegerModifier<Integer> ADD = (v0, v1) -> {
        return Integer.sum(v0, v1);
    };
    public static final IntegerModifier<Integer> SUBTRACT = a, b -> {
        return Integer.valueOf(a.intValue() - b.intValue());
    };
    public static final IntegerModifier<Integer> MULTIPLY = a, b -> {
        return Integer.valueOf(a.intValue() * b.intValue());
    };
    public static final IntegerModifier<Integer> MINIMUM = (v0, v1) -> {
        return Math.min(v0, v1);
    };
    public static final IntegerModifier<Integer> MAXIMUM = (v0, v1) -> {
        return Math.max(v0, v1);
    };

    /* renamed from: apply  reason: avoid collision after fix types in other method */
    Integer apply2(Integer integer, Argument argument);

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.world.attribute.modifier.AttributeModifier
    /* bridge */ /* synthetic */ default Integer apply(Integer integer, Object argument) {
        return apply2(integer, (Integer) argument);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/IntegerModifier$Simple.class */
    public interface Simple extends IntegerModifier<Integer> {
        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default Codec<Integer> argumentCodec(final EnvironmentAttribute<Integer> type) {
            return Codec.INT;
        }

        @Override // net.minecraft.world.attribute.modifier.AttributeModifier
        default LerpFunction<Integer> argumentKeyframeLerp(final EnvironmentAttribute<Integer> type) {
            return LerpFunction.ofInteger();
        }
    }
}
