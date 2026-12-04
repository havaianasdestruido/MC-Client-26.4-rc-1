package net.minecraft.client.renderer.feature;

import com.google.common.collect.Iterables;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/FeatureRendererMap.class */
public class FeatureRendererMap implements AutoCloseable {
    private FeatureRenderer<?>[] renderers = new FeatureRenderer[0];

    /* JADX WARN: Multi-variable type inference failed */
    public <Submit extends SubmitNode> void put(final FeatureRendererType<Submit> type, final FeatureRenderer<Submit> renderer) {
        if (this.renderers.length <= type.id()) {
            this.renderers = (FeatureRenderer[]) Arrays.copyOf(this.renderers, Mth.roundToward(type.id() + 1, 16));
        }
        this.renderers[type.id()] = renderer;
    }

    public <Submit extends SubmitNode> FeatureRenderer<Submit> get(final FeatureRendererType<Submit> type) {
        if (type.id() >= this.renderers.length) {
            return null;
        }
        return (FeatureRenderer<Submit>) this.renderers[type.id()];
    }

    public <Submit extends SubmitNode> FeatureRenderer<Submit> getOrThrow(final FeatureRendererType<Submit> type) {
        FeatureRenderer<Submit> renderer = get(type);
        if (renderer == null) {
            throw new IllegalArgumentException("No FeatureRenderer for type " + String.valueOf(type));
        }
        return renderer;
    }

    public Iterable<FeatureRenderer<?>> values() {
        return Iterables.filter(Arrays.asList(this.renderers), (v0) -> {
            return Objects.nonNull(v0);
        });
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        FeatureRenderer<?>[] featureRendererArr;
        for (FeatureRenderer<?> renderer : this.renderers) {
            if (renderer != null) {
                renderer.close();
            }
        }
    }
}
