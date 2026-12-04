package net.minecraft.client.renderer.feature.phase;

import com.google.common.primitives.Floats;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.ints.IntArrays;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/phase/TranslucentFeatureRenderPhase.class */
public class TranslucentFeatureRenderPhase implements FeatureRenderPhase<TranslucentSubmit> {
    private final List<TranslucentSubmit> submits = new ArrayList();
    private final FloatList distances = new FloatArrayList();

    @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase
    public void submit(final TranslucentSubmit submit) {
        this.submits.add(submit);
        this.distances.add(submit.distanceToCameraSq());
    }

    @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase
    public void sortInto(final FeatureRenderPhase.Output output) {
        int[] sortIndices;
        if (this.submits.isEmpty()) {
            return;
        }
        for (int index : sortIndices()) {
            output.accept(this.submits.get(index), true);
        }
        this.submits.clear();
        this.distances.clear();
    }

    private int[] sortIndices() {
        int[] indices = new int[this.submits.size()];
        for (int i = 0; i < this.submits.size(); i++) {
            indices[i] = i;
        }
        IntArrays.unstableSort(indices, i1, i2 -> {
            int byDistance = Floats.compare(this.distances.getFloat(i2), this.distances.getFloat(i1));
            return byDistance != 0 ? byDistance : Integer.compare(i1, i2);
        });
        return indices;
    }

    @Override // net.minecraft.client.renderer.feature.phase.FeatureRenderPhase
    public boolean isEmpty() {
        return this.submits.isEmpty();
    }
}
