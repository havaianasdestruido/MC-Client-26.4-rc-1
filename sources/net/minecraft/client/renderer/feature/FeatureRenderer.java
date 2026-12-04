package net.minecraft.client.renderer.feature;

import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.List;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.oit.OitStage;

/* loaded from: client (1).jar:net/minecraft/client/renderer/feature/FeatureRenderer.class */
public interface FeatureRenderer<Submit extends SubmitNode> extends AutoCloseable {
    void prepareGroup(FeatureFrameContext context, List<Submit> submits, boolean strictlyOrdered);

    void executeGroup(FeatureFrameContext context, OitStage stage, RenderPass renderPass, int groupIndex, List<Submit> submits, boolean strictlyOrdered);

    default void beginPrepare(final FeatureFrameContext context) {
    }

    default void finishPrepare(final FeatureFrameContext context) {
    }

    default void finishExecute(final FeatureFrameContext context) {
    }

    @Override // java.lang.AutoCloseable
    default void close() {
    }
}
