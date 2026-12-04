package net.minecraft.world.entity.ai.attributes;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/attributes/RangedAttribute.class */
public class RangedAttribute extends Attribute {
    private final double minValue;
    private final double maxValue;

    public RangedAttribute(final String descriptionId, final double defaultValue, final double minValue, final double maxValue) {
        super(descriptionId, defaultValue);
        this.minValue = minValue;
        this.maxValue = maxValue;
        if (minValue > maxValue) {
            throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
        }
        if (defaultValue < minValue) {
            throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
        }
        if (defaultValue > maxValue) {
            throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
        }
    }

    public double getMinValue() {
        return this.minValue;
    }

    public double getMaxValue() {
        return this.maxValue;
    }

    @Override // net.minecraft.world.entity.ai.attributes.Attribute
    public double sanitizeValue(final double value) {
        if (Double.isNaN(value)) {
            return this.minValue;
        }
        return Math.clamp(value, this.minValue, this.maxValue);
    }
}
