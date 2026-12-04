package net.minecraft.world.attribute;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.modifier.ColorModifier;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.attribute.modifier.FloatWithAlpha;
import net.minecraft.world.level.Level;
import net.minecraft.world.timeline.Timelines;

/* loaded from: client (1).jar:net/minecraft/world/attribute/WeatherAttributes.class */
public class WeatherAttributes {
    public static final EnvironmentAttributeMap RAIN = EnvironmentAttributeMap.builder().modify(EnvironmentAttributes.SKY_COLOR, ColorModifier.BLEND_TO_GRAY_RGB, new ColorModifier.BlendToGray(0.6f, 0.75f)).modify(EnvironmentAttributes.FOG_COLOR, ColorModifier.MULTIPLY_RGB, ARGB.vector3fFromRGB24(ARGB.colorFromFloat(1.0f, 0.5f, 0.5f, 0.6f))).modify(EnvironmentAttributes.CLOUD_COLOR, ColorModifier.BLEND_TO_GRAY_ARGB, new ColorModifier.BlendToGray(0.24f, 0.5f)).modify(EnvironmentAttributes.SKY_LIGHT_LEVEL, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(4.0f, 0.3125f)).modify(EnvironmentAttributes.SKY_LIGHT_COLOR, ColorModifier.ALPHA_BLEND_RGB, ARGB.vector4fFromARGB32(ARGB.color(0.3125f, Timelines.NIGHT_SKY_LIGHT_COLOR))).modify(EnvironmentAttributes.SKY_LIGHT_FACTOR, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(0.24f, 0.3125f)).set(EnvironmentAttributes.STAR_BRIGHTNESS, Float.valueOf(0.0f)).modify(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, ColorModifier.MULTIPLY_ARGB, ARGB.vector4fFromARGB32(ARGB.colorFromFloat(1.0f, 0.5f, 0.5f, 0.6f))).set(EnvironmentAttributes.BEES_STAY_IN_HIVE, true).build();
    public static final EnvironmentAttributeMap THUNDER = EnvironmentAttributeMap.builder().modify(EnvironmentAttributes.SKY_COLOR, ColorModifier.BLEND_TO_GRAY_RGB, new ColorModifier.BlendToGray(0.24f, 0.94f)).modify(EnvironmentAttributes.FOG_COLOR, ColorModifier.MULTIPLY_RGB, ARGB.vector3fFromRGB24(ARGB.colorFromFloat(1.0f, 0.25f, 0.25f, 0.3f))).modify(EnvironmentAttributes.CLOUD_COLOR, ColorModifier.BLEND_TO_GRAY_ARGB, new ColorModifier.BlendToGray(0.095f, 0.94f)).modify(EnvironmentAttributes.SKY_LIGHT_LEVEL, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(4.0f, 0.52734375f)).modify(EnvironmentAttributes.SKY_LIGHT_COLOR, ColorModifier.ALPHA_BLEND_RGB, ARGB.vector4fFromARGB32(ARGB.color(0.52734375f, Timelines.NIGHT_SKY_LIGHT_COLOR))).modify(EnvironmentAttributes.SKY_LIGHT_FACTOR, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(0.24f, 0.52734375f)).set(EnvironmentAttributes.STAR_BRIGHTNESS, Float.valueOf(0.0f)).modify(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, ColorModifier.MULTIPLY_ARGB, ARGB.vector4fFromARGB32(ARGB.colorFromFloat(1.0f, 0.25f, 0.25f, 0.3f))).set(EnvironmentAttributes.BEES_STAY_IN_HIVE, true).build();
    private static final Set<EnvironmentAttribute<?>> WEATHER_ATTRIBUTES = Sets.union(RAIN.keySet(), THUNDER.keySet());

    public static void addBuiltinLayers(final EnvironmentAttributeSystem.Builder builder, final WeatherAccess weatherAccess) {
        for (EnvironmentAttribute<?> attribute : WEATHER_ATTRIBUTES) {
            addLayer(builder, weatherAccess, attribute);
        }
    }

    private static <Value> void addLayer(final EnvironmentAttributeSystem.Builder builder, final WeatherAccess weatherAccess, final EnvironmentAttribute<Value> attribute) {
        EnvironmentAttributeMap.Entry<Value, ?> rainEntry = RAIN.get(attribute);
        EnvironmentAttributeMap.Entry<Value, ?> thunderEntry = THUNDER.get(attribute);
        builder.addTimeBasedLayer(attribute, result, cacheTickId -> {
            float thunderLevel = weatherAccess.thunderLevel();
            float rainLevel = weatherAccess.rainLevel() - thunderLevel;
            if (rainEntry != null && rainLevel > 0.0f) {
                result = attribute.type().stateChangeLerp().apply(rainLevel, result, rainEntry.applyModifier(result));
            }
            if (thunderEntry != null && thunderLevel > 0.0f) {
                result = attribute.type().stateChangeLerp().apply(thunderLevel, result, thunderEntry.applyModifier(result));
            }
            return result;
        });
    }

    /* loaded from: client (1).jar:net/minecraft/world/attribute/WeatherAttributes$WeatherAccess.class */
    public interface WeatherAccess {
        float rainLevel();

        float thunderLevel();

        static WeatherAccess from(final Level level) {
            return new WeatherAccess() { // from class: net.minecraft.world.attribute.WeatherAttributes.WeatherAccess.1
                @Override // net.minecraft.world.attribute.WeatherAttributes.WeatherAccess
                public float rainLevel() {
                    return Level.this.getRainLevel(1.0f);
                }

                @Override // net.minecraft.world.attribute.WeatherAttributes.WeatherAccess
                public float thunderLevel() {
                    return Level.this.getThunderLevel(1.0f);
                }
            };
        }
    }
}
