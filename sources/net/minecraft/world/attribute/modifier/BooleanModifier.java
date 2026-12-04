package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.LerpFunction;

/* loaded from: client (1).jar:net/minecraft/world/attribute/modifier/BooleanModifier.class */
public enum BooleanModifier implements AttributeModifier<Boolean, Boolean> {
    AND,
    NAND,
    OR,
    NOR,
    XOR,
    XNOR;

    @Override // net.minecraft.world.attribute.modifier.AttributeModifier
    public Boolean apply(final Boolean subject, final Boolean argument) {
        switch (ordinal()) {
            case 0:
                return Boolean.valueOf(argument.booleanValue() && subject.booleanValue());
            case 1:
                return Boolean.valueOf((argument.booleanValue() && subject.booleanValue()) ? false : true);
            case 2:
                return Boolean.valueOf(argument.booleanValue() || subject.booleanValue());
            case 3:
                return Boolean.valueOf((argument.booleanValue() || subject.booleanValue()) ? false : true);
            case 4:
                return Boolean.valueOf(argument.booleanValue() ^ subject.booleanValue());
            case 5:
                return Boolean.valueOf(argument == subject);
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
    }

    @Override // net.minecraft.world.attribute.modifier.AttributeModifier
    public Codec<Boolean> argumentCodec(final EnvironmentAttribute<Boolean> type) {
        return Codec.BOOL;
    }

    @Override // net.minecraft.world.attribute.modifier.AttributeModifier
    public LerpFunction<Boolean> argumentKeyframeLerp(final EnvironmentAttribute<Boolean> type) {
        return LerpFunction.ofConstant();
    }
}
