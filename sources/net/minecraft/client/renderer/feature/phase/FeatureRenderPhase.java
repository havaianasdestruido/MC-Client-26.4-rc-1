package net.minecraft.client.renderer.feature.phase;

import java.util.Collection;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/phase/FeatureRenderPhase.class */
public interface FeatureRenderPhase<Submit extends SubmitNode> {
    void submit(Submit submit);

    void sortInto(Output output);

    boolean isEmpty();

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/client/renderer/feature/phase/FeatureRenderPhase$Output.class */
    public interface Output {
        void accept(SubmitNode submit, boolean strictlyOrdered);

        default <Submit extends SubmitNode> void acceptFeatureGroup(final FeatureRendererType<Submit> featureType, final Collection<Submit> submits, final boolean strictlyOrdered) {
            for (Submit submit : submits) {
                if (submit.featureType() != featureType) {
                    throw new IllegalArgumentException(String.valueOf(submit) + " was not of feature type " + String.valueOf(featureType));
                }
                accept(submit, strictlyOrdered);
            }
        }
    }
}
