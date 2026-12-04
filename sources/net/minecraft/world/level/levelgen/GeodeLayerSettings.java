package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/GeodeLayerSettings.class */
public class GeodeLayerSettings {
    private static final Codec<Double> LAYER_RANGE = Codec.doubleRange(0.01d, 50.0d);
    public static final Codec<GeodeLayerSettings> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(LAYER_RANGE.optionalFieldOf("filling", Double.valueOf(1.7d)).forGetter(c -> {
            return Double.valueOf(c.filling);
        }), LAYER_RANGE.optionalFieldOf("inner_layer", Double.valueOf(2.2d)).forGetter(c2 -> {
            return Double.valueOf(c2.innerLayer);
        }), LAYER_RANGE.optionalFieldOf("middle_layer", Double.valueOf(3.2d)).forGetter(c3 -> {
            return Double.valueOf(c3.middleLayer);
        }), LAYER_RANGE.optionalFieldOf("outer_layer", Double.valueOf(4.2d)).forGetter(c4 -> {
            return Double.valueOf(c4.outerLayer);
        })).apply(i, (v1, v2, v3, v4) -> {
            return new GeodeLayerSettings(v1, v2, v3, v4);
        });
    });
    public final double filling;
    public final double innerLayer;
    public final double middleLayer;
    public final double outerLayer;

    public GeodeLayerSettings(final double filling, final double innerLayer, final double middleLayer, final double outerLayer) {
        this.filling = filling;
        this.innerLayer = innerLayer;
        this.middleLayer = middleLayer;
        this.outerLayer = outerLayer;
    }
}
