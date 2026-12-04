package net.minecraft.client.renderer.feature.submit;

import net.minecraft.client.renderer.feature.FeatureRendererType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/submit/BatchableSubmit.class */
public interface BatchableSubmit extends SubmitNode {
    Object batchKey();

    @Override // net.minecraft.client.renderer.feature.submit.SubmitNode
    FeatureRendererType<? extends BatchableSubmit> featureType();
}
