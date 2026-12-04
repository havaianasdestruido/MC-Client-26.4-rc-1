package net.minecraft.world.attribute;

import com.mojang.serialization.Codec;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttribute.class */
public class EnvironmentAttribute<Value> {
    private final AttributeType<Value> type;
    private final Value defaultValue;
    private final AttributeRange<Value> valueRange;
    private final boolean isSyncable;
    private final boolean isPositional;
    private final boolean isSpatiallyInterpolated;

    private EnvironmentAttribute(final AttributeType<Value> type, final Value defaultValue, final AttributeRange<Value> valueRange, final boolean isSyncable, final boolean isPositional, final boolean isSpatiallyInterpolated) {
        this.type = type;
        this.defaultValue = defaultValue;
        this.valueRange = valueRange;
        this.isSyncable = isSyncable;
        this.isPositional = isPositional;
        this.isSpatiallyInterpolated = isSpatiallyInterpolated;
    }

    public static <Value> Builder<Value> builder(final AttributeType<Value> type) {
        return new Builder<>(type);
    }

    public AttributeType<Value> type() {
        return this.type;
    }

    public Value defaultValue() {
        return this.defaultValue;
    }

    public Codec<Value> valueCodec() {
        Codec<Value> valueCodec = this.type.valueCodec();
        AttributeRange<Value> attributeRange = this.valueRange;
        Objects.requireNonNull(attributeRange);
        return valueCodec.validate(this::validate);
    }

    public Value sanitizeValue(final Value value) {
        return this.valueRange.sanitize(value);
    }

    public boolean isSyncable() {
        return this.isSyncable;
    }

    public boolean isPositional() {
        return this.isPositional;
    }

    public boolean isSpatiallyInterpolated() {
        return this.isSpatiallyInterpolated;
    }

    public String toString() {
        return Util.getRegisteredName(BuiltInRegistries.ENVIRONMENT_ATTRIBUTE, this);
    }

    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttribute$Builder.class */
    public static class Builder<Value> {
        private final AttributeType<Value> type;
        private Value defaultValue;
        private AttributeRange<Value> valueRange = AttributeRange.any();
        private boolean isSyncable = false;
        private boolean isPositional = true;
        private boolean isSpatiallyInterpolated = false;

        public Builder(final AttributeType<Value> type) {
            this.type = type;
        }

        public Builder<Value> defaultValue(final Value defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder<Value> valueRange(final AttributeRange<Value> valueRange) {
            this.valueRange = valueRange;
            return this;
        }

        public Builder<Value> syncable() {
            this.isSyncable = true;
            return this;
        }

        public Builder<Value> notPositional() {
            this.isPositional = false;
            return this;
        }

        public Builder<Value> spatiallyInterpolated() {
            this.isSpatiallyInterpolated = true;
            return this;
        }

        public EnvironmentAttribute<Value> build() {
            return new EnvironmentAttribute<>(this.type, Objects.requireNonNull(this.defaultValue, "Missing default value"), this.valueRange, this.isSyncable, this.isPositional, this.isSpatiallyInterpolated);
        }
    }
}
