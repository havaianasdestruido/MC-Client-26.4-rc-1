package net.minecraft.world.attribute;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeDebugger.class */
public final class EnvironmentAttributeDebugger {
    private EnvironmentAttributeDebugger() {
    }

    public static void setLayerDisabled(final Level level, final EnvironmentAttribute<?> attribute, final int layerIndex, final boolean disabled) {
        level.environmentAttributes().setLayerDisabled(attribute, layerIndex, disabled);
    }

    public static <Value> EnvironmentAttributeLayerValues getValuePerLayer(final Level level, final EnvironmentAttribute<Value> attribute, final Vec3 pos) {
        SpatialAttributeInterpolator spatialAttributeInterpolator;
        if (attribute.isSpatiallyInterpolated()) {
            spatialAttributeInterpolator = new SpatialAttributeInterpolator().sampleBiomes(level, pos);
        } else {
            spatialAttributeInterpolator = null;
        }
        SpatialAttributeInterpolator biomeInterpolator = spatialAttributeInterpolator;
        return level.environmentAttributes().getValuePerLayer(attribute, pos, biomeInterpolator);
    }
}
