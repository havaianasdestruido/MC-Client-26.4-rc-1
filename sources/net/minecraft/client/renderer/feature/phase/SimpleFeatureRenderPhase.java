package net.minecraft.client.renderer.feature.phase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.BatchableSubmit;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.ArrayUtils;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase.class */
public class SimpleFeatureRenderPhase implements FeatureRenderPhase<SubmitNode> {
    private FeatureSubmits<?>[] submitsByFeature = new FeatureSubmits[0];

    @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase
    public void submit(final SubmitNode submit) {
        FeatureRendererType<? extends SubmitNode> type = submit.featureType();
        if (this.submitsByFeature.length <= type.id()) {
            this.submitsByFeature = (FeatureSubmits[]) Arrays.copyOf(this.submitsByFeature, Mth.roundToward(type.id() + 1, 16));
        }
        FeatureSubmits<?> submits = this.submitsByFeature[type.id()];
        if (submits == null) {
            submits = new FeatureSubmits<>(type);
            this.submitsByFeature[type.id()] = submits;
        }
        submits.addUnchecked(submit);
    }

    @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase
    public void sortInto(final FeatureRenderPhase.Output output) {
        FeatureSubmits<?>[] featureSubmitsArr;
        for (FeatureSubmits<?> submits : (FeatureSubmits[]) maybeShuffle(this.submitsByFeature)) {
            if (submits != null) {
                sortFeatureInto(output, submits);
            }
        }
        clear();
    }

    private static <Submit extends SubmitNode> void sortFeatureInto(final FeatureRenderPhase.Output output, final FeatureSubmits<Submit> submits) {
        output.acceptFeatureGroup(((FeatureSubmits) submits).featureType, maybeShuffle(((FeatureSubmits) submits).unbatched), false);
        for (List<Submit> batch : maybeShuffle(((FeatureSubmits) submits).batches.values())) {
            output.acceptFeatureGroup(((FeatureSubmits) submits).featureType, maybeShuffle(batch), false);
        }
    }

    private static <V> Collection<V> maybeShuffle(final Collection<V> collection) {
        if (SharedConstants.DEBUG_SHUFFLE_MODELS) {
            List<V> shuffled = new ArrayList<>((Collection<? extends V>) collection);
            Collections.shuffle(shuffled);
            return shuffled;
        }
        return collection;
    }

    private static <V> V[] maybeShuffle(final V[] array) {
        if (SharedConstants.DEBUG_SHUFFLE_MODELS) {
            V[] shuffled = (V[]) Arrays.copyOf(array, array.length);
            ArrayUtils.shuffle(shuffled);
            return shuffled;
        }
        return array;
    }

    public void clear() {
        for (int i = 0; i < this.submitsByFeature.length; i++) {
            FeatureSubmits<?> submits = this.submitsByFeature[i];
            if (submits != null) {
                if (submits.isEmpty()) {
                    this.submitsByFeature[i] = null;
                } else {
                    submits.clear();
                }
            }
        }
    }

    @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase
    public boolean isEmpty() {
        FeatureSubmits<?>[] featureSubmitsArr;
        for (FeatureSubmits<?> submits : this.submitsByFeature) {
            if (submits != null && !submits.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase$FeatureSubmits.class */
    public static class FeatureSubmits<Submit extends SubmitNode> {
        private final FeatureRendererType<Submit> featureType;
        private final List<Submit> unbatched = new ArrayList();
        private final Map<Object, List<Submit>> batches = new HashMap();

        private FeatureSubmits(final FeatureRendererType<Submit> featureType) {
            this.featureType = featureType;
        }

        /* JADX WARN: Multi-variable type inference failed */
        public void addUnchecked(final SubmitNode submit) {
            add(submit);
        }

        public void add(final Submit submit) {
            Object key = batchKey(submit);
            if (key == null) {
                this.unbatched.add(submit);
            } else {
                this.batches.computeIfAbsent(key, obj -> {
                    return new ArrayList();
                }).add(submit);
            }
        }

        private static Object batchKey(final SubmitNode submit) {
            if (submit instanceof BatchableSubmit) {
                BatchableSubmit batchable = (BatchableSubmit) submit;
                return batchable.batchKey();
            }
            return null;
        }

        public boolean isEmpty() {
            if (!this.unbatched.isEmpty()) {
                return false;
            }
            for (List<Submit> submits : this.batches.values()) {
                if (!submits.isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        public void clear() {
            this.unbatched.clear();
            this.batches.values().removeIf(submits -> {
                if (submits.isEmpty()) {
                    return true;
                }
                submits.clear();
                return false;
            });
        }
    }
}
