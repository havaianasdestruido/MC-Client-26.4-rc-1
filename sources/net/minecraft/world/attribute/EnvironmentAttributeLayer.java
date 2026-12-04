package net.minecraft.world.attribute;

import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeLayer.class */
public interface EnvironmentAttributeLayer<Value> {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeLayer$Constant.class */
    public interface Constant<Value> extends EnvironmentAttributeLayer<Value> {
        Value applyConstant(Value baseValue);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeLayer$Positional.class */
    public interface Positional<Value> extends EnvironmentAttributeLayer<Value> {
        Value applyPositional(Value baseValue, Vec3 pos, SpatialAttributeInterpolator biomeInterpolator);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeLayer$TimeBased.class */
    public interface TimeBased<Value> extends EnvironmentAttributeLayer<Value> {
        Value applyTimeBased(Value baseValue, int cacheTickId);
    }
}
