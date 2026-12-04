package net.minecraft.world.attribute;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeProbe.class */
public class EnvironmentAttributeProbe {
    private Level level;
    private Vec3 position;
    private final Map<EnvironmentAttribute<?>, ValueProbe<?>> valueProbes = new Reference2ObjectOpenHashMap();
    private final Function<EnvironmentAttribute<?>, ValueProbe<?>> valueProbeFactory = x$0 -> {
        return new ValueProbe(this, x$0);
    };
    private final SpatialAttributeInterpolator biomeInterpolator = new SpatialAttributeInterpolator();

    public void reset() {
        this.level = null;
        this.position = null;
        this.biomeInterpolator.clear();
        this.valueProbes.clear();
    }

    public void tick(final Level level, final Vec3 position) {
        this.level = level;
        this.position = position;
        this.valueProbes.values().removeIf((v0) -> {
            return v0.tick();
        });
        this.biomeInterpolator.sampleBiomes(level, position);
    }

    public <Value> Value getValue(final EnvironmentAttribute<Value> attribute, final float partialTicks) {
        return (Value) this.valueProbes.computeIfAbsent(attribute, this.valueProbeFactory).get(attribute, partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/attribute/EnvironmentAttributeProbe$ValueProbe.class */
    public class ValueProbe<Value> {
        private Value lastValue;
        private Value newValue;
        final /* synthetic */ EnvironmentAttributeProbe this$0;

        public ValueProbe(final EnvironmentAttributeProbe this$0, final EnvironmentAttribute<Value> attribute) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            Value value = getValueFromLevel(attribute);
            this.lastValue = value;
            this.newValue = value;
        }

        private Value getValueFromLevel(final EnvironmentAttribute<Value> attribute) {
            if (this.this$0.level == null || this.this$0.position == null) {
                return attribute.defaultValue();
            }
            return (Value) this.this$0.level.environmentAttributes().getValue(attribute, this.this$0.position, this.this$0.biomeInterpolator);
        }

        public boolean tick() {
            if (this.newValue == null) {
                return true;
            }
            this.lastValue = this.newValue;
            this.newValue = null;
            return false;
        }

        public Value get(final EnvironmentAttribute<Value> attribute, final float partialTicks) {
            if (this.newValue == null) {
                this.newValue = getValueFromLevel(attribute);
            }
            return attribute.type().partialTickLerp().apply(partialTicks, this.lastValue, this.newValue);
        }
    }
}
