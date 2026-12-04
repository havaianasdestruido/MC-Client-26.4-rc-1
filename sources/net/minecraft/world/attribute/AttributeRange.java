package net.minecraft.world.attribute;

import com.mojang.serialization.DataResult;

/* loaded from: client (1).jar:net/minecraft/world/attribute/AttributeRange.class */
public interface AttributeRange<Value> {
    public static final AttributeRange<Float> UNIT_FLOAT = ofFloat(0.0f, 1.0f);
    public static final AttributeRange<Float> UNIT_FLOAT_EPSILON = ofFloat(0.0f, 0.9999999f);
    public static final AttributeRange<Float> NON_NEGATIVE_FLOAT = ofFloat(0.0f, Float.POSITIVE_INFINITY);

    DataResult<Value> validate(Value value);

    Value sanitize(Value value);

    static <Value> AttributeRange<Value> any() {
        return new AttributeRange<Value>() { // from class: net.minecraft.world.attribute.AttributeRange.1
            @Override // net.minecraft.world.attribute.AttributeRange
            public DataResult<Value> validate(final Value value) {
                return DataResult.success(value);
            }

            @Override // net.minecraft.world.attribute.AttributeRange
            public Value sanitize(final Value value) {
                return value;
            }
        };
    }

    static AttributeRange<Float> ofFloat(final float minValue, final float maxValue) {
        return new AttributeRange<Float>() { // from class: net.minecraft.world.attribute.AttributeRange.2
            @Override // net.minecraft.world.attribute.AttributeRange
            public DataResult<Float> validate(final Float value) {
                if (value.floatValue() >= minValue && value.floatValue() <= maxValue) {
                    return DataResult.success(value);
                }
                float f = minValue;
                float f2 = maxValue;
                return DataResult.error(() -> {
                    return value + " is not in range [" + f + "; " + f2 + "]";
                });
            }

            @Override // net.minecraft.world.attribute.AttributeRange
            public Float sanitize(final Float value) {
                if (value.floatValue() >= minValue && value.floatValue() <= maxValue) {
                    return value;
                }
                return Float.valueOf(Math.clamp(value.floatValue(), minValue, maxValue));
            }
        };
    }
}
