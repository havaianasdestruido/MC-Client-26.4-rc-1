package net.minecraft.world.attribute;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeReader.class */
public interface EnvironmentAttributeReader {
    public static final EnvironmentAttributeReader EMPTY = new EnvironmentAttributeReader() { // from class: net.minecraft.world.attribute.EnvironmentAttributeReader.1
        @Override // net.minecraft.world.attribute.EnvironmentAttributeReader
        public <Value> Value getDimensionValue(final EnvironmentAttribute<Value> attribute) {
            return attribute.defaultValue();
        }

        @Override // net.minecraft.world.attribute.EnvironmentAttributeReader
        public <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final Vec3 pos, final SpatialAttributeInterpolator biomeInterpolator) {
            return attribute.defaultValue();
        }
    };

    <Value> Value getDimensionValue(EnvironmentAttribute<Value> attribute);

    <Value> Value getValue(EnvironmentAttribute<Value> attribute, Vec3 pos, SpatialAttributeInterpolator biomeInterpolator);

    default <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final BlockPos pos) {
        return (Value) getValue(attribute, Vec3.atCenterOf(pos));
    }

    default <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final Vec3 pos) {
        return (Value) getValue(attribute, pos, null);
    }

    default <Value> Value getValue(final LootContext context, final EnvironmentAttribute<Value> attribute) {
        if (attribute.isPositional()) {
            Vec3 position = (Vec3) context.getOptional(LootContextParams.ORIGIN);
            return position != null ? (Value) getValue(attribute, position) : attribute.defaultValue();
        }
        return (Value) getDimensionValue(attribute);
    }
}
